package com.yam.yemektanima.dedektor

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import java.nio.FloatBuffer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Ultralytics LetterBox dönüşümü: görüntü oranı korunarak kare girdiye ortalanır.
 * Model pikseli -> orijinal piksel: (p - pad) / oran
 */
data class Letterbox(val oran: Float, val padX: Int, val padY: Int, val gen: Int, val yuk: Int) {

    /** Model girdisindeki x, y koordinatını orijinal görüntüde 0-1 aralığına çevirir. */
    fun xNormalize(x: Float) = ((x - padX) / oran).coerceIn(0f, gen.toFloat()) / gen
    fun yNormalize(y: Float) = ((y - padY) / oran).coerceIn(0f, yuk.toFloat()) / yuk

    companion object {
        fun hesapla(gen: Int, yuk: Int, boyut: Int): Letterbox {
            val oran = min(boyut.toFloat() / gen, boyut.toFloat() / yuk)
            val padX = ((boyut - (gen * oran).roundToInt()) / 2f - 0.1f).roundToInt()
            val padY = ((boyut - (yuk * oran).roundToInt()) / 2f - 0.1f).roundToInt()
            return Letterbox(oran, padX, padY, gen, yuk)
        }
    }
}

private const val DOLGU_GRISI = 114

/** Görüntüyü letterbox'lanmış, RGB, 0-1 aralığında, CHW sıralı model girdisine çevirir. */
fun modelGirdisi(bmp: Bitmap, boyut: Int): Pair<FloatBuffer, Letterbox> {
    val lb = Letterbox.hesapla(bmp.width, bmp.height, boyut)
    val pikseller = letterboxPikselleri(bmp, lb, boyut)

    val alan = boyut * boyut
    val buf = FloatBuffer.allocate(3 * alan)
    for (i in 0 until alan) {
        val p = pikseller[i]
        buf.put(i, kanal(p, 16))
        buf.put(alan + i, kanal(p, 8))
        buf.put(2 * alan + i, kanal(p, 0))
    }
    return buf to lb
}

private fun kanal(piksel: Int, kaydirma: Int) = ((piksel shr kaydirma) and 0xFF) / 255f

private fun letterboxPikselleri(bmp: Bitmap, lb: Letterbox, boyut: Int): IntArray {
    val kare = Bitmap.createBitmap(boyut, boyut, Bitmap.Config.ARGB_8888)
    Canvas(kare).apply {
        drawColor(Color.rgb(DOLGU_GRISI, DOLGU_GRISI, DOLGU_GRISI))
        val olcekli = Bitmap.createScaledBitmap(
            bmp, max(1, (bmp.width * lb.oran).roundToInt()), max(1, (bmp.height * lb.oran).roundToInt()), true,
        )
        drawBitmap(olcekli, lb.padX.toFloat(), lb.padY.toFloat(), Paint(Paint.FILTER_BITMAP_FLAG))
        if (olcekli !== bmp) olcekli.recycle()
    }
    return IntArray(boyut * boyut).also {
        kare.getPixels(it, 0, boyut, 0, 0, boyut, boyut)
        kare.recycle()
    }
}
