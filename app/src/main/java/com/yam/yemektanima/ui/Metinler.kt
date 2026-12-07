package com.yam.yemektanima.ui

import com.yam.yemektanima.analiz.AnalizAyarlari
import com.yam.yemektanima.analiz.Bolge
import com.yam.yemektanima.analiz.Durum
import com.yam.yemektanima.recete.ReceteDb
import kotlin.math.roundToInt

/** Ekranda ve kutu etiketlerinde kullanılan ortak metin üreticileri. */

const val DIGER_ADI = "Diğer"

fun yuzde(skor: Float) = "%${(skor * 100).roundToInt()}"

/** Tek bir sınıfın kullanıcıya gösterilen adı ("diger" -> "Diğer"). */
fun ReceteDb.gorunenAd(sinif: String) = if (sinif == AnalizAyarlari.DIGER) DIGER_ADI else yemekAdi(sinif)

/** Bölgenin başlığı: tanındıysa yemek adı, kararsızsa "A / B", tanınamadıysa "Diğer". */
fun ReceteDb.bolgeAdi(b: Bolge) =
    if (b.durum == Durum.TANINAMADI) DIGER_ADI else b.gosterilenSiniflar.joinToString(" / ") { gorunenAd(it) }

/** Bölgedeki yemeklerin üst kategorisi; tanınamadıysa null. */
fun ReceteDb.kategori(b: Bolge): String? =
    b.gosterilenSiniflar.mapNotNull { kategori(it) }.distinct().takeIf { it.isNotEmpty() }?.joinToString(" / ")

/** Fotoğraftaki kutunun etiketi, ör. "1 · Yardımcı yemek → Bulgur Pilavı %83". */
fun ReceteDb.kutuEtiketi(no: Int, b: Bolge) =
    "$no · ${kategori(b)?.let { "$it → " }.orEmpty()}${bolgeAdi(b)} ${yuzde(b.enIyi.skor)}"

/** "Mercimek Çorbası %60 · Ezogelin Çorbası %35" */
fun ReceteDb.adaySatiri(b: Bolge) = b.adaylar.take(2).joinToString(" · ") { "${gorunenAd(it.sinif)} ${yuzde(it.skor)}" }
