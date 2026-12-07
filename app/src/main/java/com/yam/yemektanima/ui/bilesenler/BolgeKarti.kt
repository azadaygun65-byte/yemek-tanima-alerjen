package com.yam.yemektanima.ui.bilesenler

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yam.yemektanima.analiz.Bolge
import com.yam.yemektanima.analiz.Durum
import com.yam.yemektanima.recete.OlasiAlerjen
import com.yam.yemektanima.recete.ReceteDb
import com.yam.yemektanima.ui.adaySatiri
import com.yam.yemektanima.ui.bolgeAdi
import com.yam.yemektanima.ui.gorunenAd
import com.yam.yemektanima.ui.kategori
import com.yam.yemektanima.ui.tema.Olcu
import com.yam.yemektanima.ui.tema.Renk
import com.yam.yemektanima.ui.tema.renk
import com.yam.yemektanima.ui.yuzde

/** Bir yemek bölgesinin kartı. Dokununca reçete kaynakları açılır/kapanır. */
@Composable
fun BolgeKarti(no: Int, b: Bolge, db: ReceteDb) {
    var acik by remember { mutableStateOf(false) }
    val renk = b.durum.renk()
    Surface(
        shape = Olcu.KartKose,
        color = Renk.Kart,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .clickable { acik = !acik }
                .drawBehind { drawRect(renk, size = Size(5.dp.toPx(), size.height)) }
                .padding(start = 19.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        ) {
            KartBasligi(no, b, db)
            b.dusukGuvenAlternatifi?.let { alt ->
                Spacer(Modifier.height(10.dp))
                BilgiKutusu(
                    "Düşük güven (${yuzde(b.enIyi.skor)}). En yakın diğer seçenek: ${db.gorunenAd(alt.sinif)} ${yuzde(alt.skor)}",
                    Renk.Zemin, Renk.Yazi,
                )
            }
            when (b.durum) {
                Durum.TANINAMADI -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Model bu yemeği tanıdığı sınıflardan birine güvenle atayamadı. Alerjen bilgisi " +
                            "üretilmedi; lütfen yemekhane personeline danışın.",
                        color = Renk.Ikincil, fontSize = 13.sp, lineHeight = 18.sp,
                    )
                }
                Durum.KARARSIZ -> {
                    Spacer(Modifier.height(10.dp))
                    BilgiKutusu(
                        "Kararsız: model benzer iki yemek arasında kaldı (${db.adaySatiri(b)}). " +
                            "Her iki yemeğin içerik ve alerjenleri gösteriliyor.",
                        Renk.UyariZemin, Renk.UyariYazi,
                    )
                    b.gosterilenSiniflar.forEach { YemekDetayi(it, db, baslikGoster = true, kaynakGoster = acik) }
                }
                Durum.KESIN -> YemekDetayi(b.gosterilenSiniflar[0], db, baslikGoster = false, kaynakGoster = acik)
            }
            if (b.durum != Durum.TANINAMADI && !acik) {
                Spacer(Modifier.height(8.dp))
                Text("Kaynakları görmek için dokunun", color = Renk.Gri, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun KartBasligi(no: Int, b: Bolge, db: ReceteDb) {
    val renk = b.durum.renk()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(30.dp).background(renk, CircleShape), contentAlignment = Alignment.Center) {
            Text("$no", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(db.kategori(b) ?: "Üst kategori belirlenemedi", color = Renk.Ikincil, fontSize = 12.sp)
            Text(db.bolgeAdi(b), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Renk.Yazi)
        }
        Hap(yuzde(b.enIyi.skor), renk, yaziBoyu = 15)
    }
}

@Composable
private fun YemekDetayi(sinif: String, db: ReceteDb, baslikGoster: Boolean, kaynakGoster: Boolean) {
    val r = db.recete(sinif) ?: return
    Spacer(Modifier.height(10.dp))
    HorizontalDivider(color = Renk.Cizgi)
    Spacer(Modifier.height(10.dp))
    if (baslikGoster) {
        Text(r.ad, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Renk.Yazi)
        Spacer(Modifier.height(4.dp))
    }
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("İçindekiler: ") }
            append(r.malzemeler.joinToString(", ") { if (it.baziTariflerde) "${it.ad} (bazı tariflerde)" else it.ad })
        },
        fontSize = 13.sp, lineHeight = 18.sp, color = Renk.Yazi,
    )
    Spacer(Modifier.height(8.dp))
    Text("⚠ Olası alerjen (reçeteye göre)", color = Renk.Hata, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    AlerjenListesi(db.alerjenler(sinif))
    if (kaynakGoster) {
        Spacer(Modifier.height(8.dp))
        Text("Kaynaklar:", fontSize = 11.sp, color = Renk.Ikincil, fontWeight = FontWeight.SemiBold)
        r.kaynaklar.forEach { Text("• $it", fontSize = 11.sp, color = Renk.Ikincil, lineHeight = 15.sp) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlerjenListesi(alerjenler: List<OlasiAlerjen>) {
    if (alerjenler.isEmpty()) {
        Text(
            "Reçete kaynaklarında listelenen alerjen bulunamadı; kesin bilgi için personele danışın.",
            fontSize = 13.sp, lineHeight = 18.sp, color = Renk.Ikincil,
        )
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        alerjenler.forEach { a ->
            val kaynak = a.malzemeler.joinToString(", ")
            Hap(
                if (a.kesin) "${a.grup} ($kaynak)" else "${a.grup} — bazı tariflerde ($kaynak)",
                if (a.kesin) Renk.Hata else Renk.UyariYazi,
            )
        }
    }
}
