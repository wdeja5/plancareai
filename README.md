# PlanCareAI

Yaprak fotoğrafından bitki hastalığı tahmini yapan Android uygulaması. Yapay zekâ modelleri telefonun içinde çalışır, internet gerekmez.

> 🚧 **Geliştirme sürüyor.** Uygulama çalışıyor, ancak modellerin doğruluk oranı şu an çok düşük. Yeni veri setleri eklenecek ve modeller yeniden eğitilecek. Sonuçlar gerçek teşhis yerine geçmez.

| Fotoğraf seçimi | Sonuç |
|---|---|
| <img src="docs/images/ana-ekran.png" width="280"> | <img src="docs/images/sonuc.png" width="280"> |

*Ekran görüntülerinde deneme için çizilmiş bir yaprak resmi kullanıldı.*

## Nasıl çalışır?

1. Kullanıcı bitki türünü ve bir yaprak fotoğrafı seçer.
2. Fotoğraf 416×416 boyutuna getirilir ve o bitkinin modeline verilir.
3. En yüksek puanlı sınıf, güven oranı ve bakım önerisiyle gösterilir.

## Desteklenen bitkiler

| Bitki | Tanınan sınıflar |
|---|---|
| Mısır | Pas, gri yaprak lekesi, yaprak yanıklığı, sağlıklı |
| Pirinç | Bakteriyel yanıklık, kahverengi leke, yaprak smutu |
| Domates | Bakteriyel leke, erken ve geç yanıklık, yaprak küfü, septorya, kırmızı örümcek, hedef leke, iki virüs, sağlıklı |
| Buğday | Kahverengi pas, sarı pas, açık rastık, septorya, sağlıklı |
| Ayçiçeği | Mildiyö, gri küf, yaprak izleri, sağlıklı |
| Arpa | Tek hastalık sınıfı |

## Teknik yapı

- **Kotlin**, Android 7.0 ve üstü (minSdk 24)
- **TensorFlow Lite 2.16.1**, her bitki için ayrı bir YOLOv8n modeli (yaklaşık 12 MB)
- Analiz, arayüzü dondurmamak için coroutine ile arka planda çalışır
- İnternet izni istemez, fotoğraf telefondan çıkmaz

```
app/src/main/
├── assets/                       6 model ve etiket dosyaları
└── java/com/example/plancareai/
    ├── ml/PlantDiseaseClassifier.kt   Görüntü hazırlama ve model çalıştırma
    └── ui/                            Seçim ve sonuç ekranları
```

## Çalıştırma

Android Studio ile aç ve çalıştır, ya da:

```bash
./gradlew assembleDebug
```

APK `app/build/outputs/apk/debug/` klasörüne çıkar.

## Bilinen sınırlar

- Modeller hızlı bir deneme için verinin bir kısmıyla ve 1 epoch eğitildi. **Sonuçlar tahmindir, gerçek teşhis yerine geçmez.**
- Güven oranı çok düşük olsa bile uygulama bir sonuç gösterir.
- Arpa modeli çok küçük bir veriyle eğitildi.
- 16 KB bellek sayfası kullanan yeni Android sürümlerinde açılışta uyumluluk uyarısı çıkar. Uygulama yine çalışır.

## Sıradaki işler

1. Yeni veri setleri eklemek
2. Modelleri tüm veriyle ve daha uzun süre eğitmek
3. Doğruluğu ayrı bir test verisiyle ölçüp burada yayımlamak
4. Düşük güvende "emin değilim" demek
5. TensorFlow Lite sürümünü yenilemek

## Kaynak hakkında not

İlk proje klasörü kaybolduğu için bu depo, uygulamanın APK dosyasından ve geliştirme kayıtlarından geri toplandı. Kotlin kodu, ekranlar ve modeller son sürümden alındı. Uygulama ikonunun XML dosyaları, yedekleme kuralları, `proguard-rules.pro` ve `.gitignore` yeniden yazıldı. Toplanan proje derlendi ve Android emülatöründe altı bitkinin hepsiyle sonuç ekranına kadar denendi.

---

**English summary:** An offline Android app that estimates plant diseases from leaf photos for six crops, using on-device YOLOv8n models with TensorFlow Lite. **Work in progress:** the app runs, but the models are quick prototypes trained for one epoch and their accuracy is currently very low. More datasets will be added and the models retrained. Results are not a diagnosis.
