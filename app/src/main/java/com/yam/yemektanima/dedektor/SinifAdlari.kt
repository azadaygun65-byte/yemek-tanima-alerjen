package com.yam.yemektanima.dedektor

/** Eğitimdeki sınıf sırası (data.yaml). ONNX metadata'sında "names" yoksa bu kullanılır. */
val VARSAYILAN_SINIFLAR = listOf(
    "Bulgur_Pilav", "Ezogelin", "Izgara_kofte", "Kuru_Fasulye", "Makarna",
    "Mercimek", "Pirinc_Pilav", "Tavuk Izgara", "Yayla", "diger",
)

private val SINIF_KAYDI = Regex("""(\d+)\s*:\s*(['"])(.*?)\2""")

/** Ultralytics metadata'sındaki "{0: 'Bulgur_Pilav', 1: 'Ezogelin', ...}" metnini listeye çevirir. */
fun sinifAdlariniCoz(metin: String?): List<String>? {
    if (metin.isNullOrBlank()) return null
    val sozluk = SINIF_KAYDI.findAll(metin).associate { it.groupValues[1].toInt() to it.groupValues[3] }
    if (sozluk.isEmpty()) return null
    return List(sozluk.size) { sozluk[it] ?: return null }
}
