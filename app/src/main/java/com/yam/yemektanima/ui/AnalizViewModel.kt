package com.yam.yemektanima.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yam.yemektanima.analiz.Bolge
import com.yam.yemektanima.analiz.tepsiAnalizi
import com.yam.yemektanima.dedektor.YoloDedektor
import com.yam.yemektanima.goruntu.goruntuYukle
import com.yam.yemektanima.recete.ReceteDb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException

sealed interface EkranDurumu {
    data object Bos : EkranDurumu
    data object Analiz : EkranDurumu
    data class Sonuc(val goruntu: Bitmap, val bolgeler: List<Bolge>, val sureMs: Long) : EkranDurumu
    data class Hata(val mesaj: String) : EkranDurumu
}

class AnalizViewModel(app: Application) : AndroidViewModel(app) {
    var durum by mutableStateOf<EkranDurumu>(EkranDurumu.Bos)
        private set

    val receteDb: ReceteDb by lazy {
        ReceteDb(app.assets.open(RECETE_DOSYASI).bufferedReader(Charsets.UTF_8).use { it.readText() })
    }

    /** Model ilk analizde yüklenir; yüklenemezse sonraki denemede yeniden denenir. */
    private var dedektor: YoloDedektor? = null

    fun analizEt(uri: Uri) {
        durum = EkranDurumu.Analiz
        viewModelScope.launch {
            durum = try {
                withContext(Dispatchers.Default) { analiz(uri) }
            } catch (e: FileNotFoundException) {
                EkranDurumu.Hata(
                    "Model dosyası bulunamadı (assets/${YoloDedektor.MODEL_DOSYASI}). README'deki dışa aktarma adımına bakın.",
                )
            } catch (e: Throwable) {
                EkranDurumu.Hata("Analiz yapılamadı: ${e.message ?: e::class.simpleName}")
            }
        }
    }

    private fun analiz(uri: Uri): EkranDurumu.Sonuc {
        val bmp = getApplication<Application>().contentResolver.goruntuYukle(uri)
        val d = dedektor ?: YoloDedektor(getApplication()).also { dedektor = it }
        val bas = System.currentTimeMillis()
        val bolgeler = tepsiAnalizi(d.tespitEt(bmp))
        return EkranDurumu.Sonuc(bmp, bolgeler, System.currentTimeMillis() - bas)
    }

    override fun onCleared() {
        dedektor?.close()
    }

    private companion object {
        const val RECETE_DOSYASI = "receteler.json"
    }
}
