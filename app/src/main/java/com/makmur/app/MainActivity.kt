package com.makmur.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.makmur.app.navigation.MakMurNavHost
import com.makmur.app.ui.theme.MakMurTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    // Seluruh teks MakMur berbahasa Indonesia, jadi bagian bawaan Android seperti kalender ikut disamakan.
    // Hanya bahasanya yang diganti. Ukuran layar dan huruf tetap mengikuti pengaturan HP.
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        applyOverrideConfiguration(Configuration().apply { setLocale(Locale.forLanguageTag("id-ID")) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Aplikasi selalu terang, jadi ikon status bar dibuat gelap.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            MakMurTheme {
                MakMurNavHost()
            }
        }
    }
}