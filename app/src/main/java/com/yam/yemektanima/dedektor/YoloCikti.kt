package com.yam.yemektanima.dedektor

import com.yam.yemektanima.analiz.Aday
import com.yam.yemektanima.analiz.AnalizAyarlari
import com.yam.yemektanima.analiz.Tespit
import com.yam.yemektanima.analiz.iou

/**
 * YOLOv8 ONNX çıktısı [1, 4+nc, N] (cx, cy, w, h, sınıf skorları) -> NMS sonrası tespitler.
 * Ultralytics non_max_suppression ile aynı: her anchor en yüksek sınıfını alır, NMS sınıf bazındadır.
 */
fun yoloCikisiniCoz(
    cikti: FloatArray,
    kanal: Int,
    n: Int,
    siniflar: List<String>,
    lb: Letterbox,
    conf: Float = AnalizAyarlari.TAHMIN_CONF,
    nmsIou: Float = AnalizAyarlari.NMS_IOU,
    maksTespit: Int = AnalizAyarlari.MAKS_TESPIT,
): List<Tespit> {
    val ham = YoloCikti(cikti, n).guvenliAnchorlar(kanal - 4, lb, conf)
        .sortedByDescending { it.skor }
        .take(NMS_ONCESI_SINIR)
    fun ad(c: Int) = siniflar.getOrElse(c) { "sinif_$it" }
    return sinifBazindaNms(ham, nmsIou, maksTespit).map { h ->
        Tespit(h.kutu, ad(h.sinif), h.skor, h.ikinci?.let { Aday(ad(it), h.ikinciSkor) })
    }
}

/** Ultralytics max_nms: NMS'e girecek en fazla kutu sayısı. */
private const val NMS_ONCESI_SINIR = 30000

private class HamTespit(
    val kutu: FloatArray, val sinif: Int, val skor: Float, val ikinci: Int?, val ikinciSkor: Float,
)

/** [cikti] düz dizisine kanal-öncelikli (CHW gibi) erişim. */
private class YoloCikti(private val cikti: FloatArray, private val n: Int) {
    operator fun get(kanal: Int, anchor: Int) = cikti[kanal * n + anchor]

    /** Her anchor'ın en yüksek iki sınıfı; en iyi skoru [conf] üstünde olanlar döner. */
    fun guvenliAnchorlar(sinifSayisi: Int, lb: Letterbox, conf: Float): List<HamTespit> = (0 until n).mapNotNull { i ->
        var enIyi = 0
        var ikinci: Int? = null
        for (c in 1 until sinifSayisi) {
            when {
                this[4 + c, i] > this[4 + enIyi, i] -> { ikinci = enIyi; enIyi = c }
                ikinci == null || this[4 + c, i] > this[4 + ikinci, i] -> ikinci = c
            }
        }
        val skor = this[4 + enIyi, i]
        if (skor <= conf) null
        else HamTespit(kutu(i, lb), enIyi, skor, ikinci, ikinci?.let { this[4 + it, i] } ?: 0f)
    }

    /** cx, cy, w, h (model pikseli) -> orijinal görüntüde normalize x1, y1, x2, y2. */
    private fun kutu(i: Int, lb: Letterbox): FloatArray {
        val cx = this[0, i]; val cy = this[1, i]; val yw = this[2, i] / 2; val yh = this[3, i] / 2
        return floatArrayOf(lb.xNormalize(cx - yw), lb.yNormalize(cy - yh), lb.xNormalize(cx + yw), lb.yNormalize(cy + yh))
    }
}

private fun sinifBazindaNms(adaylar: List<HamTespit>, nmsIou: Float, maksTespit: Int): List<HamTespit> {
    val secilen = ArrayList<HamTespit>()
    val bastirildi = BooleanArray(adaylar.size)
    for (i in adaylar.indices) {
        if (bastirildi[i]) continue
        secilen += adaylar[i]
        if (secilen.size >= maksTespit) break
        for (k in i + 1 until adaylar.size) {
            if (!bastirildi[k] && adaylar[k].sinif == adaylar[i].sinif && iou(adaylar[i].kutu, adaylar[k].kutu) > nmsIou) {
                bastirildi[k] = true
            }
        }
    }
    return secilen
}
