# Yemek Tanıma ve Olası Alerjen Tespiti — Android

İstanbul Sabahattin Zaim Üniversitesi · YAM Makine Görmesi dersi projesi

Yemekhane tepsisinin fotoğrafını çekin. Uygulama tepsideki yemekleri **YOLOv8s** modeliyle doğrudan telefonda tespit eder. Her yemeğin üst kategorisini (Çorba / Ana yemek / Yardımcı yemek), adını ve güven yüzdesini gösterir. Reçete veritabanından da **olası alerjen** uyarısı üretir.

<p align="center">
  <img src="ekran_goruntuleri/1_ana_ekran.png" width="23%" />
  <img src="ekran_goruntuleri/2_sonuc_kutular.png" width="23%" />
  <img src="ekran_goruntuleri/3_sonuc_kartlar.png" width="23%" />
  <img src="ekran_goruntuleri/4_uygulama_simgesi.png" width="23%" />
</p>

## Özellikler

- 📷 Kameradan çekme veya galeriden seçme
- 🧠 Model cihazda çalışır (ONNX Runtime); **internet gerekmez**, fotoğraf hiçbir yere gönderilmez
- 🟩 Fotoğraf üzerinde numaralı kutular: `1 · Yardımcı yemek → Pirinç Pilavı %83`
- 🟨 Model iki yemek arasında kalırsa **kararsız** olarak iki adayı da gösterir
- ⬜ Tanımadığı yemekleri **Diğer** olarak işaretler ve alerjen bilgisi üretmez
- ⚠️ Güven %50'nin altındaysa en yakın diğer seçeneği yüzdesiyle gösterir
- 🥜 Reçeteye göre olası alerjenler (TGK Ek-1'deki 14 alerjen grubu); kaynaklar karta dokununca açılır

**Tanınan sınıflar (10):** Bulgur Pilavı, Pirinç Pilavı, Makarna, Izgara Köfte, Tavuk Izgara, Kuru Fasulye, Ezogelin Çorbası, Mercimek Çorbası, Yayla Çorbası, Diğer

## Telefona kurmak (kod gerekmeden)

1. [Releases](../../releases) sayfasından `YemekTanima.apk` dosyasını telefona indirin.
2. Dosyaya dokunun → **Yükle**.
3. "Bilinmeyen kaynak" veya "Play Protect" uyarısı çıkarsa **İzin ver / Yine de yükle** deyin.

> Çok eski (32-bit) telefonlarda kurulum hatası alırsanız `YemekTanima-eski-telefonlar.apk` dosyasını deneyin.

## Koddan çalıştırmak

**Gerekenler:** [Android Studio](https://developer.android.com/studio) (JDK onunla birlikte gelir), Android 8.0+ telefon veya emülatör.

1. Depoyu indirin:
   ```bash
   git clone <bu-deponun-adresi>
   ```
2. Android Studio → **Open** → indirilen klasörü seçin. Gradle senkronizasyonu bitene kadar bekleyin.
3. Telefonda **Geliştirici seçenekleri → USB hata ayıklama**'yı açıp telefonu bağlayın (ya da bir emülatör başlatın).
4. Üstteki **▶ Run** düğmesine basın.

Komut satırından da derlenebilir:

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/
./gradlew assembleRelease      # app/build/outputs/apk/release/ (mimariye göre ayrı APK'lar)
./gradlew testDebugUnitTest    # birim testleri
```

> Windows'ta `./gradlew` yerine `gradlew.bat` kullanın.

### Modeli güncellemek (isteğe bağlı)

Eğitilmiş model depoda hazır gelir: `app/src/main/assets/best.onnx`. Yeni bir `best.pt` eğitirseniz ONNX'e şöyle çevirin:

```python
from ultralytics import YOLO
YOLO("best.pt").export(format="onnx", imgsz=640, opset=17, simplify=True)
```

Oluşan `best.onnx` dosyasını aynı yere koyun. Sınıf adları ONNX dosyasının içinde taşındığı için ayrıca bir etiket dosyası gerekmez.

## Nasıl çalışır?

```
Fotoğraf → EXIF yönü düzeltme → Letterbox (640×640) → YOLOv8s (ONNX) → NMS
        → aynı yerdeki kutuları birleştirme → karar (kesin / kararsız / diğer)
        → reçete veritabanı (yemek → malzeme → alerjen) → ekran
```

| Parametre | Değer |
|---|---|
| Ham tahmin eşiği / NMS IoU | 0,05 / 0,7 |
| Aynı bölge birleştirme IoU | 0,6 |
| Güven eşiği τ | 0,10 |
| Kararsızlık oranı ρ | 0,5 (2. aday ≥ 0,5 × 1. aday ise kararsız) |

Tüm eşikler `analiz/AnalizAyarlari.kt` içindedir ve eğitim notebook'undaki `tepsi_analizi` fonksiyonuyla aynıdır.

**Alerjenler görüntüden tespit edilmez.** Tanınan yemeğin internetten derlenen reçetesinden türetilmiş *olası* alerjen uyarısıdır. Veritabanı: `app/src/main/assets/receteler.json`. Yemekhanedeki tarif farklı olabilir; kesin bilgi için yemekhane personeline danışın.

## Proje yapısı

```
app/src/main/
├── assets/
│   ├── best.onnx            # eğitilmiş YOLOv8s modeli
│   └── receteler.json       # yemek → malzeme, malzeme → alerjen tabloları
└── java/com/yam/yemektanima/
    ├── analiz/              # eşikler, veri modelleri, IoU, bölge birleştirme + karar
    ├── dedektor/            # letterbox, ONNX çalıştırma, YOLO çıktısı çözme + NMS
    ├── recete/              # reçete / alerjen veritabanı
    ├── goruntu/             # fotoğrafı EXIF yönüne göre okuma
    ├── ui/                  # ViewModel, metinler, tema ve ekran bileşenleri
    └── MainActivity.kt
araclar/
├── onnx_disa_aktar.py       # best.pt → best.onnx
├── onnx_kontrol.py          # modeli bilgisayarda aynı mantıkla çalıştırma
└── galeriye_gonder.bat      # emülatör galerisine fotoğraf atma
```

### Bilgisayarda modeli denemek

```bash
pip install onnxruntime pillow numpy
python araclar/onnx_kontrol.py app/src/main/assets/best.onnx tepsi.jpg
```

Uygulamayla aynı ön işleme ve karar mantığını çalıştırıp sonuçları yazdırır.

## Teknolojiler

Kotlin · Jetpack Compose · Material 3 · ONNX Runtime Android 1.22 · Ultralytics YOLOv8s
