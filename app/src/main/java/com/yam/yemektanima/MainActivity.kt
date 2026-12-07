package com.yam.yemektanima

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yam.yemektanima.ui.AnaEkran
import com.yam.yemektanima.ui.tema.YemekTanimaTema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bordo başlık üzerinde durum çubuğu simgeleri beyaz olsun
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent { YemekTanimaTema { AnaEkran() } }
    }
}
