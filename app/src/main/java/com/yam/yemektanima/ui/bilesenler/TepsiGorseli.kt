package com.yam.yemektanima.ui.bilesenler

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.yam.yemektanima.analiz.Bolge
import com.yam.yemektanima.ui.EkranDurumu
import com.yam.yemektanima.ui.tema.Olcu
import com.yam.yemektanima.ui.tema.renk

/** Tepsi fotoğrafı ve üzerine çizilmiş, numaralı ve etiketli bölge kutuları. */
@Composable
fun TepsiGorseli(sonuc: EkranDurumu.Sonuc, etiket: (no: Int, Bolge) -> String) {
    val bmp = sonuc.goruntu
    Surface(shape = Olcu.KartKose, shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().aspectRatio(bmp.width.toFloat() / bmp.height)) {
            Image(
                bitmap = remember(bmp) { bmp.asImageBitmap() },
                contentDescription = "Tepsi fotoğrafı",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize(),
            )
            Canvas(Modifier.matchParentSize()) {
                // Önce tüm kutular, sonra etiketler (etiketler çizgilerin altında kalmasın)
                sonuc.bolgeler.forEach { kutuCiz(it) }
                sonuc.bolgeler.forEachIndexed { i, b -> etiketCiz(b, etiket(i + 1, b)) }
            }
        }
    }
}

private fun DrawScope.kutuCiz(b: Bolge) {
    drawRect(
        b.durum.renk(),
        Offset(b.kutu[0] * size.width, b.kutu[1] * size.height),
        Size((b.kutu[2] - b.kutu[0]) * size.width, (b.kutu[3] - b.kutu[1]) * size.height),
        style = Stroke(width = 2.5.dp.toPx()),
    )
}

/** Etiketi kutunun üstüne çizer; üstte yer yoksa kutunun içine, sığmazsa yazıyı küçülterek. */
private fun DrawScope.etiketCiz(b: Bolge, metin: String) {
    val pay = 4.dp.toPx()
    val paint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        isFakeBoldText = true
        textSize = 12.dp.toPx()
    }
    while (paint.measureText(metin) + 2 * pay > size.width && paint.textSize > 7.dp.toPx()) {
        paint.textSize -= 0.5.dp.toPx()
    }
    val gen = paint.measureText(metin) + 2 * pay
    val yuk = paint.textSize + 2 * pay
    val x1 = b.kutu[0] * size.width
    val y1 = b.kutu[1] * size.height
    val ex = x1.coerceIn(0f, maxOf(0f, size.width - gen))
    val ey = if (y1 - yuk >= 0f) y1 - yuk else y1
    drawRect(b.durum.renk(), Offset(ex, ey), Size(gen, yuk))
    drawContext.canvas.nativeCanvas.drawText(metin, ex + pay, ey + pay + paint.textSize * 0.82f, paint)
}
