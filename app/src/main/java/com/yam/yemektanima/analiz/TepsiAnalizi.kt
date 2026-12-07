package com.yam.yemektanima.analiz

/**
 * Notebook'taki tepsi_analizi fonksiyonunun Kotlin karşılığı:
 *  1) aynı yere düşen (IoU >= 0.6) farklı sınıf kutularını tek bölgede toplar,
 *  2) güven eşiği ve kararsızlık kuralıyla her bölgeye bir [Durum] verir.
 */
fun tepsiAnalizi(
    tespitler: List<Tespit>,
    esik: Float = AnalizAyarlari.GUVEN_ESIGI,
    kararsizOran: Float = AnalizAyarlari.KARARSIZ_ORAN,
): List<Bolge> = bolgelereAyir(tespitler).mapNotNull { it.karar(esik, kararsizOran) }

/** Karar verilmemiş bölge: ortak kutu, adaylar ve en yakın alternatif. */
private class HamBolge(val kutu: FloatArray, val adaylar: List<Aday>, val alternatif: Aday?)

private fun bolgelereAyir(tespitler: List<Tespit>): List<HamBolge> {
    val kullanildi = BooleanArray(tespitler.size)
    val bolgeler = mutableListOf<HamBolge>()
    for (j in tespitler.indices.sortedByDescending { tespitler[it].skor }) {
        if (kullanildi[j]) continue
        val ayniBolge = tespitler.indices.filter {
            !kullanildi[it] && iou(tespitler[j].kutu, tespitler[it].kutu) >= AnalizAyarlari.BOLGE_IOU
        }
        ayniBolge.forEach { kullanildi[it] = true }

        val adaylar = ayniBolge.sortedByDescending { tespitler[it].skor }
            .map { Aday(tespitler[it].sinif, tespitler[it].skor) }
            .distinctBy { it.sinif } // her sınıfın en yüksek skorlu kutusu kalır
        val alternatif = (adaylar.drop(1) + listOfNotNull(tespitler[j].alternatif))
            .filter { it.sinif != adaylar[0].sinif }
            .maxByOrNull { it.skor }
        bolgeler += HamBolge(tespitler[j].kutu, adaylar, alternatif)
    }
    return bolgeler
}

private fun HamBolge.karar(esik: Float, kararsizOran: Float): Bolge? {
    val ilk = adaylar[0]
    if (ilk.skor < esik) return null // çok düşük güvenli tahmin: bölge yok sayılır
    val ikinci = adaylar.getOrNull(1)
    val durum = when {
        ilk.sinif == AnalizAyarlari.DIGER -> Durum.TANINAMADI
        ikinci != null && ikinci.sinif != AnalizAyarlari.DIGER && ikinci.skor >= kararsizOran * ilk.skor ->
            Durum.KARARSIZ
        else -> Durum.KESIN
    }
    return Bolge(kutu, adaylar, durum, alternatif)
}
