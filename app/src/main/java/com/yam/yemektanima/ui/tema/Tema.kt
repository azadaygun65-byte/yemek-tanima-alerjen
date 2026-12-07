package com.yam.yemektanima.ui.tema

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yam.yemektanima.analiz.Durum

/** Uygulama renkleri: İZÜ bordosu ve sonuç durum renkleri. */
object Renk {
    val Bordo = Color(0xFF8E1B30)
    val BordoKoyu = Color(0xFF5C0E1D)
    val Zemin = Color(0xFFF7F3F1)
    val Kart = Color.White
    val Cizgi = Color(0xFFEAE3E0)
    val Yazi = Color(0xFF1F1A1B)
    val Ikincil = Color(0xFF6E6466)
    val Yesil = Color(0xFF2E7D32)
    val Sari = Color(0xFFD99A00)
    val Gri = Color(0xFF8A8A8A)
    val Hata = Color(0xFFB3261E)
    val HataZemin = Color(0xFFFDECEA)
    val UyariYazi = Color(0xFF7A5600)
    val UyariZemin = Color(0xFFFFF6E0)

    val BaslikGecisi = Brush.verticalGradient(listOf(Bordo, BordoKoyu))
}

object Olcu {
    val Kenar = 20.dp
    val KartKose = RoundedCornerShape(18.dp)
    val KutuKose = RoundedCornerShape(12.dp)
}

fun Durum.renk() = when (this) {
    Durum.KESIN -> Renk.Yesil
    Durum.KARARSIZ -> Renk.Sari
    Durum.TANINAMADI -> Renk.Gri
}

@Composable
fun YemekTanimaTema(icerik: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Renk.Bordo,
            onPrimary = Color.White,
            background = Renk.Zemin,
            surface = Renk.Kart,
            onSurface = Renk.Yazi,
        ),
        content = icerik,
    )
}
