package dev.baseio.android

import dev.baseio.common.App
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import dev.baseio.common.WindowInfo

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // LocalConfiguration changes on rotation / resize, which recomposes with the new size.
            val config = LocalConfiguration.current
            App(WindowInfo(config.screenWidthDp.dp, config.screenHeightDp.dp))
        }
    }
}