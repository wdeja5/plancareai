package com.example.plancareai.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class PlantDiseaseClassifier(private val context: Context) {
    data class DetectionResult(val label: String, val confidence: Float)

    private data class ModelAssets(val modelFile: String, val labelFile: String)

    private val modelAssets = mapOf(
        "Mısır" to ModelAssets("corn_model.tflite", "corn_labels.txt"),
        "Pirinç" to ModelAssets("rice_model.tflite", "rice_labels.txt"),
        "Domates" to ModelAssets("tomato_model.tflite", "tomato_labels.txt"),
        "Buğday" to ModelAssets("wheat_model.tflite", "wheat_labels.txt"),
        "Ayçiçeği" to ModelAssets("sunflower_model.tflite", "sunflower_labels.txt"),
        "Arpa" to ModelAssets("barley_model.tflite", "barley_labels.txt")
    )

    fun classify(uri: Uri, plant: String): DetectionResult {
        val assets = modelAssets[plant] ?: modelAssets.getValue("Mısır")
        val labels = loadLabels(assets.labelFile)
        val interpreter = Interpreter(loadModelFile(assets.modelFile))

        return try {
            val input = bitmapToInputBuffer(loadBitmap(uri))
            val outputShape = interpreter.getOutputTensor(0).shape()
            val channelCount = outputShape[1]
            val boxCount = outputShape[2]
            val classCount = channelCount - BOX_CHANNELS
            val output = Array(1) { Array(channelCount) { FloatArray(boxCount) } }

            interpreter.run(input, output)
            decode(output[0], labels, classCount, boxCount)
        } finally {
            interpreter.close()
        }
    }

    private fun decode(
        output: Array<FloatArray>,
        labels: List<String>,
        classCount: Int,
        boxCount: Int
    ): DetectionResult {
        if (classCount <= 0 || boxCount <= 0) {
            return DetectionResult("Sonuç bulunamadı", 0f)
        }

        var bestScore = Float.NEGATIVE_INFINITY
        var bestClass = 0

        for (boxIndex in 0 until boxCount) {
            for (classIndex in 0 until classCount) {
                val score = output[BOX_CHANNELS + classIndex][boxIndex]
                if (score > bestScore) {
                    bestScore = score
                    bestClass = classIndex
                }
            }
        }

        val label = labels.getOrNull(bestClass) ?: "Sınıf $bestClass"
        return DetectionResult(label, bestScore.coerceIn(0f, 1f))
    }

    private fun bitmapToInputBuffer(bitmap: Bitmap): ByteBuffer {
        val resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        resized.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        val input = ByteBuffer
            .allocateDirect(INPUT_SIZE * INPUT_SIZE * COLOR_CHANNELS * FLOAT_BYTES)
            .order(ByteOrder.nativeOrder())

        for (pixel in pixels) {
            input.putFloat(((pixel shr 16) and 0xFF) / 255f)
            input.putFloat(((pixel shr 8) and 0xFF) / 255f)
            input.putFloat((pixel and 0xFF) / 255f)
        }

        input.rewind()
        return input
    }

    private fun loadBitmap(uri: Uri): Bitmap {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }

        return bitmap.copy(Bitmap.Config.ARGB_8888, false)
    }

    private fun loadLabels(fileName: String): List<String> {
        return context.assets.open(fileName).bufferedReader().useLines { lines ->
            lines.map { it.trim() }.filter { it.isNotEmpty() }.toList()
        }
    }

    private fun loadModelFile(fileName: String): MappedByteBuffer {
        context.assets.openFd(fileName).use { descriptor ->
            FileInputStream(descriptor.fileDescriptor).use { inputStream ->
                return inputStream.channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    descriptor.startOffset,
                    descriptor.declaredLength
                )
            }
        }
    }

    companion object {
        private const val INPUT_SIZE = 416
        private const val COLOR_CHANNELS = 3
        private const val FLOAT_BYTES = 4
        private const val BOX_CHANNELS = 4
    }
}
