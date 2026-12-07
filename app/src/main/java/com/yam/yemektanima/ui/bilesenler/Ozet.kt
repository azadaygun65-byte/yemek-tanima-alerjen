package com.yam.yemektanima.ui.bilesenler

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yam.yemektanima.analiz.Bolge
import com.yam.yemektanima.analiz.Durum
import com.yam.yemektanima.ui.tema.Renk
import com.yam.yemektanima.ui.tema.renk

/** Bölge sayıları: "3 yemek bölgesi · 2 tanındı · 1 kararsız · 0 diğer". */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Ozet(bolgeler: List<Bolge>) {
    if (bolgeler.isEmpty()) {
        Text("Fotoğrafta yemek bölgesi bulunamadı.", color = Renk.Ikincil, fontSize = 13.sp)
        return
    }
    fun sayi(d: Durum) = bolgeler.count { it.durum == d }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Hap("${bolgeler.size} yemek bölgesi", Renk.Bordo)
        Hap("${sayi(Durum.KESIN)} tanındı", Durum.KESIN.renk())
        Hap("${sayi(Durum.KARARSIZ)} kararsız", Durum.KARARSIZ.renk())
        Hap("${sayi(Durum.TANINAMADI)} diğer", Durum.TANINAMADI.renk())
    }
}

@Composable
fun AlerjenUyarisi() {
    Text(
        "Alerjen bilgisi görüntüden tespit edilmez; tanınan yemeğin internetten derlenen reçetesinden " +
            "türetilmiş olası alerjen uyarısıdır. Yemekhanedeki tarif farklı olabilir; kesin bilgi için " +
            "yemekhane personeline danışın.",
        color = Renk.Ikincil, fontSize = 12.sp, lineHeight = 16.sp,
    )
}
