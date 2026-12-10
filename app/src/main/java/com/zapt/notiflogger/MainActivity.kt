package com.zapt.notiflogger

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.zapt.notiflogger.service.ZaptNotificationListenerService
import com.zapt.notiflogger.ui.MainScreen
import com.zapt.notiflogger.ui.ZaptViewModel
import com.zapt.notiflogger.ui.theme.ZaptTheme
import com.zapt.notiflogger.util.ColorOsHelper
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private val viewModel: ZaptViewModel by viewModels()
    private var listenerEnabled by mutableStateOf(false)
    private var isUnlocked by mutableStateOf(false)

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportToJson(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshListenerState()

        lifecycleScope.launch {
            val lockEnabled = (application as ZaptApp).preferences.currentSettings().biometricLock
            if (lockEnabled) {
                promptBiometric()
            } else {
                isUnlocked = true
            }
        }

        setContent {
            ZaptTheme {
                val settings by viewModel.settings.collectAsState()
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (settings.biometricLock && !isUnlocked) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Zapt is locked", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { promptBiometric() }) {
                                    Text("Unlock")
                                }
                            }
                        }
                    } else {
                        MainScreen(
                            viewModel = viewModel,
                            listenerEnabled = listenerEnabled,
                            onRequestExport = {
                                exportLauncher.launch("zapt-notifications-export.json")
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshListenerState()
    }

    private fun refreshListenerState() {
        listenerEnabled = ColorOsHelper.isNotificationListenerEnabled(this)
        if (listenerEnabled) {
            ZaptNotificationListenerService.requestRebindIfNeeded(this)
        }
    }

    private fun promptBiometric() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val manager = BiometricManager.from(this)
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            isUnlocked = true
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    isUnlocked = true
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Zapt")
            .setSubtitle("Authenticate to view your notification log")
            .setAllowedAuthenticators(authenticators)
            .build()

        prompt.authenticate(promptInfo)
    }
}
