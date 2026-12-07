package com.yam.yemektanima

import com.yam.yemektanima.analiz.Aday
import com.yam.yemektanima.analiz.Durum
import com.yam.yemektanima.analiz.Tespit
import com.yam.yemektanima.analiz.tepsiAnalizi
import com.yam.yemektanima.dedektor.Letterbox
import com.yam.yemektanima.dedektor.VARSAYILAN_SINIFLAR
import com.yam.yemektanima.dedektor.sinifAdlariniCoz
import com.yam.yemektanima.dedektor.yoloCikisiniCoz
import com.yam.yemektanima.recete.ReceteDb
import com.yam.yemektanima.ui.bolgeAdi
import com.yam.yemektanima.ui.kategori
import com.yam.yemektanima.ui.kutuEtiketi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AnalizTest {
    private val db = ReceteDb(File("src/main/assets/receteler.json").readText())

    private fun t(x1: Float, y1: Float, x2: Float, y2: Float, s: String, p: Float) =
        Tespit(floatArrayOf(x1, y1, x2, y2), s, p)

    @Test
    fun kesinKararsizVeTaninamadi() {
        val b = tepsiAnalizi(
            listOf(
                t(0f, 0f, .4f, .4f, "Mercimek", .60f),
                t(0f, 0f, .4f, .41f, "Ezogelin", .35f),       // aynı bölge, 0.35 >= 0.5*0.60 -> kararsız
                t(.5f, .5f, .9f, .9f, "Bulgur_Pilav", .81f),
                t(.5f, .5f, .9f, .9f, "diger", .30f),         // 2. aday diger -> kesin kalır
                t(.5f, 0f, .9f, .4f, "diger", .86f),          // tanınamadı
                t(0f, .5f, .4f, .9f, "Makarna", .08f),        // eşik altı -> atılır
            ),
        )
        assertEquals(3, b.size)
        assertEquals(Durum.TANINAMADI, b[0].durum)
        assertEquals(null, db.kategori(b[0]))
        assertEquals(Durum.KESIN, b[1].durum)
        assertEquals("Yardımcı yemek", db.kategori(b[1]))
        assertEquals(Durum.KARARSIZ, b[2].durum)
        assertEquals(listOf("Mercimek", "Ezogelin"), b[2].gosterilenSiniflar)
        assertEquals("Çorba", db.kategori(b[2]))
        assertEquals("Diğer", db.bolgeAdi(b[0]))
        assertEquals("2 · Yardımcı yemek → Bulgur Pilavı %81", db.kutuEtiketi(2, b[1]))
        assertEquals("Mercimek Çorbası / Ezogelin Çorbası", db.bolgeAdi(b[2]))
    }

    @Test
    fun ikinciAdayZayifsaKesin() {
        val b = tepsiAnalizi(
            listOf(
                t(0f, 0f, .4f, .4f, "Pirinc_Pilav", .80f),
                t(0f, 0f, .4f, .4f, "Bulgur_Pilav", .30f),
            ),
        )
        assertEquals(Durum.KESIN, b.single().durum)
    }

    @Test
    fun sinifAdlariMetadatadanOkunur() {
        val m = "{0: 'Bulgur_Pilav', 1: 'Ezogelin', 2: 'Izgara_kofte', 3: 'Kuru_Fasulye', 4: 'Makarna', " +
            "5: 'Mercimek', 6: 'Pirinc_Pilav', 7: 'Tavuk Izgara', 8: 'Yayla', 9: 'diger'}"
        assertEquals(VARSAYILAN_SINIFLAR, sinifAdlariniCoz(m))
    }

    @Test
    fun yoloCiktisiNmsVeLetterbox() {
        // 2 sınıf, 3 anchor; 640x640 girdi, 1280x960 görüntü -> oran 0.5, padY 80
        val n = 3
        val c = FloatArray(6 * n)
        fun set(i: Int, cx: Float, cy: Float, w: Float, h: Float, s0: Float, s1: Float) {
            c[i] = cx; c[n + i] = cy; c[2 * n + i] = w; c[3 * n + i] = h; c[4 * n + i] = s0; c[5 * n + i] = s1
        }
        set(0, 320f, 320f, 100f, 100f, .9f, .1f)
        set(1, 322f, 320f, 100f, 100f, .8f, .1f)  // aynı sınıf, örtüşüyor -> bastırılır
        set(2, 321f, 320f, 100f, 100f, .1f, .7f)  // farklı sınıf aynı yer -> kalır
        val r = yoloCikisiniCoz(c, 6, n, listOf("A", "B"), Letterbox.hesapla(1280, 960, 640))
        assertEquals(listOf("A", "B"), r.map { it.sinif })
        val k = r[0].kutu
        assertEquals((270f / .5f) / 1280, k[0], 1e-4f)
        assertEquals(((270f - 80) / .5f) / 960, k[1], 1e-4f)
    }

    @Test
    fun receteAlerjenleriTuretilir() {
        for (s in VARSAYILAN_SINIFLAR.filter { it != "diger" }) {
            assertTrue("$s için reçete yok", db.recete(s) != null)
            assertTrue("$s için alerjen yok", db.alerjenler(s).isNotEmpty())
        }
        val pirinc = db.alerjenler("Pirinc_Pilav").associateBy { it.grup }
        assertTrue(pirinc.getValue("Süt (laktoz dahil)").kesin)
        assertTrue(!pirinc.getValue("Gluten içeren tahıllar").kesin)
        assertEquals("Pirinç Pilavı", db.yemekAdi("Pirinc_Pilav"))
    }

    @Test
    fun enYakinAlternatif() {
        // Tek kutu: bölgede rakip yok, alternatif kutunun 2. sınıfından gelir
        val tek = tepsiAnalizi(listOf(
            Tespit(floatArrayOf(0f, 0f, .4f, .4f), "Makarna", .42f, Aday("Pirinc_Pilav", .20f)),
        )).single()
        assertEquals(Aday("Pirinc_Pilav", .20f), tek.enYakinAlternatif)
        // Bölgede daha güçlü rakip varsa o seçilir
        val iki = tepsiAnalizi(listOf(
            Tespit(floatArrayOf(0f, 0f, .4f, .4f), "diger", .45f, Aday("Mercimek", .10f)),
            Tespit(floatArrayOf(0f, 0f, .4f, .4f), "Ezogelin", .30f),
        )).single()
        assertEquals(Aday("Ezogelin", .30f), iki.enYakinAlternatif)
    }

    @Test
    fun ciktidaIkinciSinifSaklanir() {
        val n = 1
        val c = floatArrayOf(320f, 320f, 100f, 100f, .2f, .6f, .3f)
        val r = yoloCikisiniCoz(c, 7, n, listOf("A", "B", "C"), Letterbox(1f, 0, 0, 640, 640)).single()
        assertEquals("B", r.sinif)
        assertEquals(Aday("C", .3f), r.alternatif)
    }
}
