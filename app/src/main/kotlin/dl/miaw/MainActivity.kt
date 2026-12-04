package dl.miaw

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.MobileAds
import dl.miaw.ui.MainScreen
import dl.miaw.utils.AnalyticsManager

class MainActivity : ComponentActivity() {

    private var sharedText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Init Mobile Ads
        MobileAds.initialize(this) {}

        // Init Firebase Analytics
        AnalyticsManager.init(this)
        AnalyticsManager.trackEvent("App_Opened")

        sharedText = extractSharedText(intent)

        setContent {
            MainScreen(
                sharedText = sharedText,
                onSharedTextHandled = { sharedText = null }
            )
        }
    }

    // Share sheet hands us the link while the activity is already alive.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        sharedText = extractSharedText(intent)
    }

    private fun extractSharedText(intent: Intent?): String? =
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else null
}
