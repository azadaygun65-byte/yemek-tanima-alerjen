package com.yam.yemektanima.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yam.yemektanima.analiz.Durum
import com.yam.yemektanima.recete.ReceteDb
import com.yam.yemektanima.ui.bilesenler.AlerjenUyarisi
import com.yam.yemektanima.ui.bilesenler.Baslik
import com.yam.yemektanima.ui.bilesenler.BilgiKutusu
import com.yam.yemektanima.ui.bilesenler.BolgeKarti
import com.yam.yemektanima.ui.bilesenler.BosKutu
import com.yam.yemektanima.ui.bilesenler.Ozet
import com.yam.yemektanima.ui.bilesenler.TepsiGorseli
import com.yam.yemektanima.ui.bilesenler.YukleniyorKutu
import com.yam.yemektanima.ui.tema.Olcu
import com.yam.yemektanima.ui.tema.Renk
import java.io.File

@Composable
fun AnaEkran(vm: AnalizViewModel = viewModel()) {
    val context = LocalContext.current
    var bekleyenUri by rememberSaveable { mutableStateOf<String?>(null) }

    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { basarili ->
        bekleyenUri?.takeIf { basarili }?.let { vm.analizEt(Uri.parse(it)) }
    }
    val galeri = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::analizEt)
    }

    Box(Modifier.fillMaxSize().background(Renk.Zemin)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Baslik(
                    dugmelerAktif = vm.durum !is EkranDurumu.Analiz,
                    onFotografCek = {
                        val uri = yeniFotografUri(context)
                        bekleyenUri = uri.toString()
                        kamera.launch(uri)
                    },
                    onGaleridenSec = {
                        galeri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                )
            }
            when (val d = vm.durum) {
                EkranDurumu.Bos -> icerik { BosKutu() }
                EkranDurumu.Analiz -> icerik { YukleniyorKutu() }
                is EkranDurumu.Hata -> icerik { BilgiKutusu(d.mesaj, Renk.HataZemin, Renk.Hata) }
                is EkranDurumu.Sonuc -> sonucListesi(d, vm.receteDb)
            }
        }
        // Kaydırılan içerik durum çubuğunun altında görünmesin
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Renk.Bordo))
    }
}

/** Kameranın fotoğrafı yazacağı, FileProvider ile paylaşılan önbellek dosyası. */
private fun yeniFotografUri(context: Context): Uri {
    val klasor = File(context.cacheDir, "fotograflar").apply { mkdirs() }
    val dosya = File(klasor, "tepsi_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", dosya)
}

/** Başlık dışındaki her öğe aynı yatay kenar boşluğuyla eklenir. */
private fun LazyListScope.icerik(oge: @Composable () -> Unit) = item { KenarBosluklu(oge) }

@Composable
private fun KenarBosluklu(oge: @Composable () -> Unit) {
    Box(Modifier.padding(horizontal = Olcu.Kenar)) { oge() }
}

private fun LazyListScope.sonucListesi(d: EkranDurumu.Sonuc, db: ReceteDb) {
    icerik { TepsiGorseli(d) { no, b -> db.kutuEtiketi(no, b) } }
    icerik { Ozet(d.bolgeler) }
    itemsIndexed(d.bolgeler) { i, b -> KenarBosluklu { BolgeKarti(i + 1, b, db) } }
    if (d.bolgeler.any { it.durum != Durum.TANINAMADI }) icerik { AlerjenUyarisi() }
}
