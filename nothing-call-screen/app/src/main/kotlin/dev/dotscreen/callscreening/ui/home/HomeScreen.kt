package dev.dotscreen.callscreening.ui.home

import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.dotscreen.callscreening.DotScreenApp
import dev.dotscreen.callscreening.data.ScreeningSettings
import dev.dotscreen.callscreening.ui.LambdaViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(context: Context) : ViewModel() {
    private val repo = (context.applicationContext as DotScreenApp).settingsRepository

    val settings: StateFlow<ScreeningSettings> = repo.settingsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ScreeningSettings(),
    )

    fun setEnabled(value: Boolean) = viewModelScope.launch { repo.setEnabled(value) }
}

private fun isRoleHeld(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    val roleManager = context.getSystemService(RoleManager::class.java) ?: return false
    return roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(factory = LambdaViewModelFactory { HomeViewModel(context) })
    val settings by viewModel.settings.collectAsState()

    var roleGranted by remember { mutableStateOf(isRoleHeld(context)) }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        roleGranted = isRoleHeld(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "DOT SCREEN",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Monospace),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (roleGranted) "ACTIVE — screening calls" else "NOT ACTIVE",
            color = if (roleGranted) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(32.dp))

        if (!roleGranted) {
            Button(onClick = {
                val roleManager = context.getSystemService(RoleManager::class.java)
                val intent = roleManager?.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                if (intent != null) roleLauncher.launch(intent)
            }) {
                Text("Set as call screening app")
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Required so Android asks Dot Screen before your phone rings for unknown or spam callers.",
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            Row {
                Text("Screening enabled")
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { viewModel.setEnabled(it) },
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Tune what gets silenced under the Rules tab.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
