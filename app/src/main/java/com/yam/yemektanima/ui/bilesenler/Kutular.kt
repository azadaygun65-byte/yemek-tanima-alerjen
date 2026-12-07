package com.yam.yemektanima.ui.bilesenler

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yam.yemektanima.R
import com.yam.yemektanima.ui.tema.Olcu
import com.yam.yemektanima.ui.tema.Renk

/** Fotoğraf gelmeden önce ve analiz sırasında görünen 4:3 kutu. */
@Composable
private fun YerTutucu(icerik: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(Olcu.KartKose)
            .background(Renk.Kart)
            .border(1.dp, Renk.Cizgi, Olcu.KartKose),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = icerik,
    )
}

@Composable
fun BosKutu() = YerTutucu {
    Box(
        Modifier.size(64.dp).clip(CircleShape).background(Renk.Bordo.copy(alpha = .1f)),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(R.drawable.ic_yemek), contentDescription = null, tint = Renk.Bordo, modifier = Modifier.size(30.dp)) }
    Spacer(Modifier.height(14.dp))
    Text(
        "Tepsinin tamamı görünecek şekilde\ntepeden veya hafif eğik çekin",
        color = Renk.Ikincil, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center,
    )
}

@Composable
fun YukleniyorKutu() = YerTutucu {
    CircularProgressIndicator(color = Renk.Bordo, strokeWidth = 3.dp)
    Spacer(Modifier.height(12.dp))
    Text("Analiz ediliyor…", color = Renk.Ikincil)
}

@Composable
fun BilgiKutusu(metin: String, zemin: Color, yazi: Color) {
    Surface(color = zemin, shape = Olcu.KutuKose, modifier = Modifier.fillMaxWidth()) {
        Text(metin, color = yazi, fontSize = 14.sp, lineHeight = 19.sp, modifier = Modifier.padding(12.dp))
    }
}

/** Renkli zeminli küçük etiket (yüzde, özet sayıları, alerjenler). */
@Composable
fun Hap(metin: String, renk: Color, modifier: Modifier = Modifier, yaziBoyu: Int = 12) {
    Surface(color = renk.copy(alpha = .12f), shape = CircleShape, modifier = modifier) {
        Text(
            metin, color = renk, fontSize = yaziBoyu.sp, lineHeight = (yaziBoyu + 4).sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
