package dev.dotscreen.callscreening.screening

import dev.dotscreen.callscreening.data.BlockRule
import dev.dotscreen.callscreening.data.MatchType
import dev.dotscreen.callscreening.data.RuleType
import dev.dotscreen.callscreening.data.ScreeningSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * In-memory snapshot of settings + rules, kept warm by [attach] so that
 * DotScreenCallScreeningService.onScreenCall (which must respond fast, on the
 * main thread, before Telecom hangs up waiting) never has to touch Room/DataStore.
 */
object ScreeningRules {

    @Volatile var settings: ScreeningSettings = ScreeningSettings()
        private set

    @Volatile var rules: List<BlockRule> = emptyList()
        private set

    fun attach(
        scope: CoroutineScope,
        settingsFlow: Flow<ScreeningSettings>,
        ruleFlow: Flow<List<BlockRule>>,
    ) {
        scope.launch {
            combine(settingsFlow, ruleFlow) { s, r -> s to r }.collect { (s, r) ->
                settings = s
                rules = r
            }
        }
    }

    fun matches(number: String, ruleType: RuleType): BlockRule? =
        rules.firstOrNull { it.ruleType == ruleType && matchesPattern(number, it) }

    private fun matchesPattern(number: String, rule: BlockRule): Boolean {
        val normalizedNumber = normalize(number)
        val normalizedPattern = normalize(rule.pattern)
        if (normalizedPattern.isEmpty()) return false
        return when (rule.matchType) {
            MatchType.EXACT -> normalizedNumber == normalizedPattern
            MatchType.PREFIX -> normalizedNumber.startsWith(normalizedPattern)
            MatchType.CONTAINS -> normalizedNumber.contains(normalizedPattern)
        }
    }

    private fun normalize(raw: String): String = raw.filter { it.isDigit() || it == '+' }
}
