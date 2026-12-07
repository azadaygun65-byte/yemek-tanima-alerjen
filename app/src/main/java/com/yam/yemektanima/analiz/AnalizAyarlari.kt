package com.yam.yemektanima.analiz

/** Model çıktısını yorumlamada kullanılan tüm eşikler tek yerde (notebook'taki değerlerle aynı). */
object AnalizAyarlari {
    /** Modelin ham tahmin eşiği (predict conf=0.05). */
    const val TAHMIN_CONF = 0.05f

    /** Sınıf bazında NMS IoU sınırı (predict iou=0.7). */
    const val NMS_IOU = 0.7f

    /** NMS sonrası en fazla tespit sayısı (Ultralytics max_det). */
    const val MAKS_TESPIT = 300

    /** Aynı yere düşen farklı sınıf kutularını tek bölgede toplama IoU sınırı. */
    const val BOLGE_IOU = 0.6f

    /** Valid kümesinde taranarak seçilen güven eşiği (THR). Altındaki bölgeler yok sayılır. */
    const val GUVEN_ESIGI = 0.10f

    /** 2. aday skoru >= 1. adayın bu oranı ise iki yemek birlikte gösterilir (KARARSIZ_ORAN). */
    const val KARARSIZ_ORAN = 0.5f

    /** Bu güvenin altındaki sonuçlarda en yakın diğer seçenek de gösterilir. */
    const val DUSUK_GUVEN = 0.5f

    /** Kapsam dışı yemeklerin sınıf adı. */
    const val DIGER = "diger"
}
