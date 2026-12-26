package com.example.plancareai.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.plancareai.R
import kotlin.math.roundToInt

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val result = intent.getStringExtra("result") ?: "Sonuç alınamadı"
        val confidence = intent.getFloatExtra("confidence", 0f)

        val treatments = mapOf(
            "Corn__CommonRust" to "Mısırda pas belirtisi olabilir. Dayanıklı çeşit tercih edin, yoğun bulaşmada ruhsatlı fungisit kullanın ve bitki artıklarını temizleyin.",
            "Corn__GrayLeafSpot" to "Gri yaprak lekesi belirtisi olabilir. Sulamayı yaprakları ıslatmayacak şekilde düzenleyin, münavebe uygulayın ve gerekirse fungisit kullanın.",
            "Corn__Healthy" to "Mısır sağlıklı görünüyor. Düzenli sulama, dengeli gübreleme ve yaprak kontrolüne devam edin.",
            "Corn__NorthernLeafBlight" to "Mısır yaprak yanıklığı belirtisi olabilir. Enfekte yaprakları uzaklaştırın, tarlada hava sirkülasyonunu artırın ve uygun fungisit uygulamasını değerlendirin.",
            "Bacteria_Leaf_Blight" to "Pirinçte bakteriyel yanıklık belirtisi olabilir. Temiz tohum kullanın, aşırı azottan kaçının ve enfekte bitki artıklarını uzaklaştırın.",
            "Brown_Spot" to "Pirinçte kahverengi leke belirtisi olabilir. Dengeli gübreleme yapın, tarladaki su yönetimini kontrol edin ve hastalıklı yaprakları takip edin.",
            "Leaf_smut" to "Pirinçte yaprak smutu belirtisi olabilir. Temiz tohum kullanın, bulaşık bitki artıklarını uzaklaştırın ve gerekirse uzman ilaçlama önerisi alın.",
            "Downy_mildew" to "Ayçiçeğinde mildiyö belirtisi olabilir. Hastalıklı fideleri ayırın, iyi drenaj sağlayın ve uygun koruyucu ilaçlama yapın.",
            "Fresh_Leaf" to "Ayçiçeği sağlıklı görünüyor. Düzenli gözlem ve dengeli bakım yeterli.",
            "Gray_mold" to "Ayçiçeğinde gri küf belirtisi olabilir. Nem yoğunluğunu azaltın, bitki aralığını koruyun ve enfekte kısımları temizleyin.",
            "Leaf_scars" to "Ayçiçeğinde yaprak hasarı/izleri algılandı. Zararlı kontrolü yapın ve yeni belirtileri takip edin.",
            "Bacterial_spot" to "Domateste bakteriyel leke belirtisi olabilir. Yaprakları kuru tutun, enfekte kısımları uzaklaştırın ve bakırlı preparatları uzman önerisiyle değerlendirin.",
            "Early_blight" to "Domateste erken yanıklık belirtisi olabilir. Alt yaprakları temizleyin, hava sirkülasyonunu artırın ve uygun fungisit programı uygulayın.",
            "Late_blight" to "Domateste geç yanıklık belirtisi olabilir. Nemli koşullarda hızlı yayılır; hastalıklı kısımları uzaklaştırın ve koruyucu ilaçlamayı geciktirmeyin.",
            "Leaf_Mold" to "Domateste yaprak küfü belirtisi olabilir. Sera havalandırmasını artırın, yaprak ıslaklığını azaltın ve enfekte yaprakları temizleyin.",
            "Septoria_leaf_spot" to "Domateste septorya yaprak lekesi belirtisi olabilir. Alt yaprakları budayın, sıçramalı sulamadan kaçının ve bitki artıklarını uzaklaştırın.",
            "Spider_mites_Two_spotted_spider_mite" to "Domateste iki noktalı kırmızı örümcek zararı olabilir. Yaprak altlarını kontrol edin, nem dengesini sağlayın ve uygun mücadele yöntemini seçin.",
            "Target_Spot" to "Domateste hedef leke belirtisi olabilir. Hastalıklı yaprakları temizleyin, bitki aralığını koruyun ve gerekirse fungisit kullanın.",
            "Tomato_Yellow_Leaf_Curl_Virus" to "Domateste sarı yaprak kıvırcıklığı virüsü belirtisi olabilir. Beyaz sinek kontrolü yapın, hastalıklı bitkileri ayırın ve dayanıklı çeşitleri tercih edin.",
            "Tomato_mosaic_virus" to "Domateste mozaik virüsü belirtisi olabilir. Temasla bulaşmayı azaltın, ekipman hijyenine dikkat edin ve hastalıklı bitkileri uzaklaştırın.",
            "healthy" to "Domates sağlıklı görünüyor. Düzenli sulama, havalandırma ve yaprak kontrolüne devam edin.",
            "Brown_rust" to "Buğdayda kahverengi pas belirtisi olabilir. Dayanıklı çeşit, tarla takibi ve uygun dönemde fungisit uygulaması değerlendirilmelidir.",
            "Healthy" to "Buğday sağlıklı görünüyor. Düzenli gözlem, dengeli gübreleme ve yabancı ot kontrolüne devam edin.",
            "Loose_Smut" to "Buğdayda açık rastık belirtisi olabilir. Temiz ve sertifikalı tohum kullanın, tohum ilaçlamasını ve münavebeyi değerlendirin.",
            "Septoria" to "Buğdayda septorya belirtisi olabilir. Sık ekimden kaçının, bitki artıklarını yönetin ve hastalık basıncında fungisit uygulaması planlayın.",
            "Yellow_rust" to "Buğdayda sarı pas belirtisi olabilir. Erken dönemde tarla kontrolü yapın, dayanıklı çeşit kullanın ve yoğun bulaşmada fungisit uygulayın.",
            "Barley-GgjB" to "Arpa modelinde hastalık belirtisi algılandı. Veri seti çok küçük olduğu için sonucu elle kontrol edin; enfekte yaprakları uzaklaştırıp uygun fungisit danışmanlığı alın."
        )

        val confidenceText = if (confidence > 0f) {
            "\nGüven: %${(confidence * 100).roundToInt()}"
        } else {
            ""
        }

        findViewById<TextView>(R.id.resultText).text = result + confidenceText

        findViewById<TextView>(R.id.treatmentText).text =
            treatments[result] ?: "Tedavi bilgisi yok. Sonucu görsel olarak kontrol edin."
    }
}
