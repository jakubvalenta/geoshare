package page.ooooo.geoshare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import page.ooooo.geoshare.data.cache.CacheCleanupWorker
import page.ooooo.geoshare.ui.BillingViewModel
import page.ooooo.geoshare.ui.MainNavigation
import page.ooooo.geoshare.ui.MainViewModel
import page.ooooo.geoshare.ui.UserPreferenceViewModel
import page.ooooo.geoshare.ui.theme.AppTheme

@AndroidEntryPoint
class ConversionActivity : ComponentActivity() {
    private val billingViewModel: BillingViewModel by viewModels()
    private val mainViewModel: MainViewModel by viewModels()
    private val userPreferenceViewModel: UserPreferenceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        CacheCleanupWorker.schedule(this)

        Log.i(TAG, "Creating activity with intent ${intent.action} ${intent.data}")
        mainViewModel.consumeIntent(intent)

        enableEdgeToEdge()
        setContent {
            val dynamicColor by userPreferenceViewModel.dynamicColor.collectAsStateWithLifecycle()

            // See MainActivity.onCreate()
            AppTheme(dynamicColor = dynamicColor) {
                MainNavigation(
                    billingViewModel,
                    mainViewModel,
                    onFinish = {
                        Log.i(TAG, "Finishing activity")
                        finish()
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        billingViewModel.onResume(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.i(TAG, "New intent ${intent.action} ${intent.data}")
        mainViewModel.consumeIntent(intent)
    }

    private companion object {
        const val TAG = "ConversionActivity"
    }
}
