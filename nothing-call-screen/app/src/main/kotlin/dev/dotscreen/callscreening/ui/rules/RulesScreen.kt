package dev.dotscreen.callscreening.ui.rules

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.dotscreen.callscreening.DotScreenApp
import dev.dotscreen.callscreening.data.BlockRule
import dev.dotscreen.callscreening.data.MatchType
import dev.dotscreen.callscreening.data.RuleType
import dev.dotscreen.callscreening.data.ScreeningSettings
import dev.dotscreen.callscreening.ui.LambdaViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RulesViewModel(context: Context) : ViewModel() {
    private val app = context.applicationContext as DotScreenApp
    private val settingsRepo = app.settingsRepository
    private val ruleDao = app.database.blockRuleDao()

    val settings: StateFlow<ScreeningSettings> = settingsRepo.settingsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ScreeningSettings(),
    )

    val rules: StateFlow<List<BlockRule>> = ruleDao.observeAll().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList(),
    )

    fun setAllowContacts(v: Boolean) = viewModelScope.launch { settingsRepo.setAllowContacts(v) }
    fun setBlockUnknown(v: Boolean) = viewModelScope.launch { settingsRepo.setBlockUnknown(v) }
    fun setBlockHidden(v: Boolean) = viewModelScope.launch { settingsRepo.setBlockHiddenNumber(v) }
    fun setSilentBlock(v: Boolean) = viewModelScope.launch { settingsRepo.setSilentlyBlock(v) }

    fun addRule(pattern: String, ruleType: RuleType) = viewModelScope.launch {
        val trimmed = pattern.trim()
        if (trimmed.isEmpty()) return@launch
        ruleDao.insert(BlockRule(pattern = trimmed, matchType = MatchType.PREFIX, ruleType = ruleType))
    }

    fun deleteRule(rule: BlockRule) = viewModelScope.launch { ruleDao.delete(rule) }
}

@Composable
fun RulesScreen() {
    val context = LocalContext.current
    val viewModel: RulesViewModel = viewModel(factory = LambdaViewModelFactory { RulesViewModel(context) })
    val settings by viewModel.settings.collectAsState()
    val rules by viewModel.rules.collectAsState()
    var newNumber by remember { mutableStateOf("") }
    var newRuleType by remember { mutableStateOf(RuleType.BLOCK) }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> viewModel.setAllowContacts(granted) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Filters", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            SettingRow(
                label = "Allow known contacts",
                checked = settings.allowContacts,
                onChange = { enable ->
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_CONTACTS,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (enable && !hasPermission) {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    } else {
                        viewModel.setAllowContacts(enable)
                    }
                },
            )
            SettingRow("Silence unknown numbers", settings.blockUnknown, viewModel::setBlockUnknown)
            SettingRow("Silence hidden caller ID", settings.blockHiddenNumber, viewModel::setBlockHidden)
            SettingRow("Silently block (skip log & notification)", settings.silentlyBlock, viewModel::setSilentBlock)

            Spacer(Modifier.height(24.dp))
            Text("Custom rules", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = newNumber,
                onValueChange = { newNumber = it },
                label = { Text("Number or prefix") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = newRuleType == RuleType.BLOCK,
                    onClick = { newRuleType = RuleType.BLOCK },
                    label = { Text("Block") },
                )
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = newRuleType == RuleType.ALLOW,
                    onClick = { newRuleType = RuleType.ALLOW },
                    label = { Text("Allow") },
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    viewModel.addRule(newNumber, newRuleType)
                    newNumber = ""
                }) { Text("Add") }
            }
            Spacer(Modifier.height(16.dp))
        }

        items(rules, key = { it.id }) { rule ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(rule.pattern)
                    Text(rule.ruleType.name, style = MaterialTheme.typography.labelSmall)
                }
                TextButton(onClick = { viewModel.deleteRule(rule) }) { Text("Remove") }
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
