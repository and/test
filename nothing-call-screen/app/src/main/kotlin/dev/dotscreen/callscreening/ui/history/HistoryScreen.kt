package dev.dotscreen.callscreening.ui.history

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.dotscreen.callscreening.DotScreenApp
import dev.dotscreen.callscreening.data.ScreenedCall
import dev.dotscreen.callscreening.data.ScreeningDecision
import dev.dotscreen.callscreening.ui.LambdaViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.text.DateFormat
import java.util.Date

class HistoryViewModel(context: Context) : ViewModel() {
    private val dao = (context.applicationContext as DotScreenApp).database.screenedCallDao()

    val calls: StateFlow<List<ScreenedCall>> = dao.observeRecent().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList(),
    )
}

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val viewModel: HistoryViewModel = viewModel(factory = LambdaViewModelFactory { HistoryViewModel(context) })
    val calls by viewModel.calls.collectAsState()

    if (calls.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No calls screened yet", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(calls, key = { it.id }) { call ->
            CallRow(call)
            HorizontalDivider()
        }
    }
}

@Composable
private fun CallRow(call: ScreenedCall) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(call.number, fontWeight = FontWeight.Bold)
            DecisionBadge(call.decision)
        }
        Spacer(Modifier.height(4.dp))
        Text(call.reason, style = MaterialTheme.typography.bodySmall)
        Text(
            DateFormat.getDateTimeInstance().format(Date(call.timestamp)),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun DecisionBadge(decision: ScreeningDecision) {
    val (text, color) = when (decision) {
        ScreeningDecision.ALLOWED -> "ALLOWED" to MaterialTheme.colorScheme.secondary
        ScreeningDecision.BLOCKED -> "BLOCKED" to MaterialTheme.colorScheme.primary
        ScreeningDecision.SILENCED -> "SILENCED" to MaterialTheme.colorScheme.primary
    }
    Text(text, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
}
