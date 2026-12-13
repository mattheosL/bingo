package br.edu.ifce.ads.poc_bingo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import br.edu.ifce.ads.poc_bingo.ui.BingoScreen
import br.edu.ifce.ads.poc_bingo.ui.theme.PocbingoTheme
import br.edu.ifce.ads.poc_bingo.ui.theme.XpFace

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF0997FF.toInt()),
            navigationBarStyle = SystemBarStyle.light(0xFFECE9D8.toInt(), 0xFFECE9D8.toInt()),
        )
        setContent {
            PocbingoTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = XpFace,
                ) { innerPadding ->
                    BingoScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}
