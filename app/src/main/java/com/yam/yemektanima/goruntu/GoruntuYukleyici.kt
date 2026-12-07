package com.yam.yemektanima.goruntu

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlin.math.max

/** Görüntüyü uzun kenarı en fazla ~[maksKenar] px olacak şekilde okur ve EXIF yönünü uygular. */
fun ContentResolver.goruntuYukle(uri: Uri, maksKenar: Int = 2048): Bitmap {
    val bmp = openInputStream(uri).use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = ornekleme(uri, maksKenar) })
    } ?: error("Görüntü okunamadı")
    val yon = openInputStream(uri).use { ExifInterface(it!!) }
        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    val m = yonMatrisi(yon) ?: return bmp
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
}

/** Belleği korumak için 2'nin kuvveti olarak alt örnekleme oranı. */
private fun ContentResolver.ornekleme(uri: Uri, maksKenar: Int): Int {
    val sinir = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    openInputStream(uri).use { BitmapFactory.decodeStream(it, null, sinir) }
    var ornek = 1
    while (max(sinir.outWidth, sinir.outHeight) / (ornek * 2) >= maksKenar) ornek *= 2
    return ornek
}

/** EXIF yön etiketini dönüşüm matrisine çevirir; dönüşüm gerekmiyorsa null. */
private fun yonMatrisi(yon: Int): Matrix? = Matrix().apply {
    when (yon) {
        ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { postRotate(90f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_TRANSVERSE -> { postRotate(270f); postScale(-1f, 1f) }
        else -> return null
    }
}
