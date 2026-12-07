package com.yam.yemektanima.analiz

import kotlin.math.max
import kotlin.math.min

/** İki xyxy kutunun kesişim / birleşim oranı. NMS ve bölge birleştirme aynı fonksiyonu kullanır. */
fun iou(a: FloatArray, b: FloatArray): Float {
    val kesisim = max(0f, min(a[2], b[2]) - max(a[0], b[0])) * max(0f, min(a[3], b[3]) - max(a[1], b[1]))
    val birlesim = alan(a) + alan(b) - kesisim
    return kesisim / max(birlesim, 1e-9f)
}

private fun alan(k: FloatArray) = max(0f, k[2] - k[0]) * max(0f, k[3] - k[1])
