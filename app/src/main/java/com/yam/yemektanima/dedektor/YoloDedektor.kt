package com.yam.yemektanima.dedektor

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.content.Context
import android.graphics.Bitmap
import com.yam.yemektanima.analiz.Tespit
import java.io.Closeable

/** assets içindeki YOLOv8 ONNX modelini cihazda çalıştırır. */
class YoloDedektor(context: Context, modelDosyasi: String = MODEL_DOSYASI) : Closeable {
    private val env = OrtEnvironment.getEnvironment()
    private val oturum: OrtSession =
        env.createSession(context.assets.open(modelDosyasi).use { it.readBytes() }, OrtSession.SessionOptions())
    private val girdiAdi: String = oturum.inputNames.first()
    private val boyut: Int = (oturum.inputInfo.getValue(girdiAdi).info as TensorInfo).shape
        .getOrNull(2)?.toInt()?.takeIf { it > 0 } ?: VARSAYILAN_BOYUT
    private val siniflar: List<String> =
        sinifAdlariniCoz(oturum.metadata.customMetadata["names"]) ?: VARSAYILAN_SINIFLAR

    fun tespitEt(goruntu: Bitmap): List<Tespit> {
        val (girdi, lb) = modelGirdisi(goruntu, boyut)
        val sekil = longArrayOf(1, 3, boyut.toLong(), boyut.toLong())
        OnnxTensor.createTensor(env, girdi, sekil).use { tensor ->
            oturum.run(mapOf(girdiAdi to tensor)).use { sonuc ->
                val cikti = sonuc[0] as OnnxTensor
                val (_, kanal, n) = (cikti.info as TensorInfo).shape.map { it.toInt() } // [1, 14, 8400]
                val dizi = cikti.floatBuffer.let { buf -> FloatArray(buf.remaining()).also { buf.get(it) } }
                return yoloCikisiniCoz(dizi, kanal, n, siniflar, lb)
            }
        }
    }

    override fun close() = oturum.close()

    companion object {
        const val MODEL_DOSYASI = "best.onnx"
        private const val VARSAYILAN_BOYUT = 640
    }
}
