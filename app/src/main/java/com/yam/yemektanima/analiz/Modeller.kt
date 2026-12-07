package com.yam.yemektanima.analiz

/** Bir sınıf adı ve modelin ona verdiği skor (0-1). */
data class Aday(val sinif: String, val skor: Float)

/**
 * Modelin tek bir kutu tahmini. [kutu] normalize (0-1) x1, y1, x2, y2.
 * [alternatif]: model aynı kutu için ikinci en yüksek skoru hangi sınıfa verdi.
 */
data class Tespit(val kutu: FloatArray, val sinif: String, val skor: Float, val alternatif: Aday? = null)

enum class Durum { KESIN, KARARSIZ, TANINAMADI }

/** Tepsideki bir yemek bölgesi ve bu bölge için verilen karar. */
data class Bolge(
    val kutu: FloatArray,
    /** Bu bölgeye düşen farklı sınıflar, skora göre azalan sırada. */
    val adaylar: List<Aday>,
    val durum: Durum,
    /** En yakın diğer seçenek: bölgedeki 2. aday ya da en iyi kutunun 2. sınıfı (hangisi yüksekse). */
    val enYakinAlternatif: Aday? = null,
) {
    val enIyi: Aday get() = adaylar.first()

    /** Kullanıcıya yemek olarak gösterilecek sınıflar: kesinse 1, kararsızsa 2, tanınamadıysa hiç. */
    val gosterilenSiniflar: List<String>
        get() = when (durum) {
            Durum.KESIN -> listOf(adaylar[0].sinif)
            Durum.KARARSIZ -> listOf(adaylar[0].sinif, adaylar[1].sinif)
            Durum.TANINAMADI -> emptyList()
        }

    /** Güven düşükse gösterilecek alternatif; kararsız bölgeler iki adayı zaten gösterdiği için hariç. */
    val dusukGuvenAlternatifi: Aday?
        get() = enYakinAlternatif?.takeIf {
            enIyi.skor < AnalizAyarlari.DUSUK_GUVEN && durum != Durum.KARARSIZ && it.skor >= ANLAMLI_SKOR
        }

    private companion object {
        /** %0 olarak yuvarlanacak alternatifler gösterilmez. */
        const val ANLAMLI_SKOR = 0.005f
    }
}
