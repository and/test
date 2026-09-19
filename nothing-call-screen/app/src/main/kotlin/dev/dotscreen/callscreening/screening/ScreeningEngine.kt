package dev.dotscreen.callscreening.screening

import android.content.Context
import dev.dotscreen.callscreening.data.ContactsHelper
import dev.dotscreen.callscreening.data.RuleType
import dev.dotscreen.callscreening.data.ScreeningDecision

data class ScreeningOutcome(
    val decision: ScreeningDecision,
    val reason: String,
)

/**
 * Pure decision logic for a single incoming call. Order matters:
 * explicit allow rules and known contacts always win, then explicit block
 * rules, then the broad "unknown"/"hidden number" toggles.
 */
object ScreeningEngine {

    fun evaluate(context: Context, number: String?): ScreeningOutcome {
        val settings = ScreeningRules.settings

        if (!settings.enabled) {
            return ScreeningOutcome(ScreeningDecision.ALLOWED, "Screening disabled")
        }

        if (number.isNullOrBlank()) {
            return if (settings.blockHiddenNumber) {
                ScreeningOutcome(ScreeningDecision.SILENCED, "Hidden / no caller ID")
            } else {
                ScreeningOutcome(ScreeningDecision.ALLOWED, "Hidden number allowed by settings")
            }
        }

        ScreeningRules.matches(number, RuleType.ALLOW)?.let { rule ->
            return ScreeningOutcome(ScreeningDecision.ALLOWED, "Matched allow rule: ${rule.label.ifBlank { rule.pattern }}")
        }

        if (settings.allowContacts && ContactsHelper.isKnownContact(context, number)) {
            return ScreeningOutcome(ScreeningDecision.ALLOWED, "Known contact")
        }

        ScreeningRules.matches(number, RuleType.BLOCK)?.let { rule ->
            return ScreeningOutcome(ScreeningDecision.BLOCKED, "Matched block rule: ${rule.label.ifBlank { rule.pattern }}")
        }

        if (settings.blockUnknown) {
            return ScreeningOutcome(ScreeningDecision.SILENCED, "Unknown number")
        }

        return ScreeningOutcome(ScreeningDecision.ALLOWED, "No rule matched")
    }
}
