package com.yam.yemektanima.ui.bilesenler

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yam.yemektanima.R
import com.yam.yemektanima.ui.tema.Olcu
import com.yam.yemektanima.ui.tema.Renk

/** Bordo başlık: okul logosu, uygulama adı, açıklama ve fotoğraf düğmeleri. */
@Composable
fun Baslik(dugmelerAktif: Boolean, onFotografCek: () -> Unit, onGaleridenSec: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Renk.BaslikGecisi)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = Olcu.Kenar, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.izu_logo),
                contentDescription = "İZÜ logosu",
                modifier = Modifier.size(54.dp).clip(CircleShape).background(Color.White).padding(7.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Yemek Tanıma", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("İZÜ Yemekhane", color = Color.White.copy(alpha = .75f), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Tepsinin fotoğrafını çekin; yemekler ve reçeteye göre olası alerjenler listelensin.",
            color = Color.White.copy(alpha = .9f), fontSize = 14.sp, lineHeight = 20.sp,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onFotografCek,
                enabled = dugmelerAktif,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = Olcu.KutuKose,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White, contentColor = Renk.Bordo,
                    disabledContainerColor = Color.White.copy(alpha = .5f), disabledContentColor = Renk.Bordo.copy(alpha = .6f),
                ),
            ) { DugmeIcerigi(R.drawable.ic_kamera, "Fotoğraf Çek") }
            OutlinedButton(
                onClick = onGaleridenSec,
                enabled = dugmelerAktif,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = Olcu.KutuKose,
                border = BorderStroke(1.dp, Color.White.copy(alpha = .7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White, disabledContentColor = Color.White.copy(alpha = .5f),
                ),
            ) { DugmeIcerigi(R.drawable.ic_galeri, "Galeriden Seç") }
        }
    }
}

@Composable
private fun DugmeIcerigi(@DrawableRes ikon: Int, metin: String) {
    Icon(painterResource(ikon), contentDescription = null, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(metin, fontWeight = FontWeight.SemiBold)
}
