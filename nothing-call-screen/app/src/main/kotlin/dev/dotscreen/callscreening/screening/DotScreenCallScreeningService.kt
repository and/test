package dev.dotscreen.callscreening.screening

import android.telecom.Call
import android.telecom.CallScreeningService
import dev.dotscreen.callscreening.DotScreenApp
import dev.dotscreen.callscreening.data.ScreenedCall
import dev.dotscreen.callscreening.data.ScreeningDecision
import kotlinx.coroutines.launch

/**
 * Android's hook for third-party call screening (Settings > Apps > Default apps >
 * Caller ID & spam protection app on stock/Nothing OS). Telecom binds this service
 * and calls onScreenCall for every new incoming call once the user has granted us
 * RoleManager.ROLE_CALL_SCREENING — see HomeScreen for the request flow.
 *
 * respondToCall must be called quickly; the rules snapshot in ScreeningRules keeps
 * this path free of disk/DB I/O so the decision itself is just in-memory lookups.
 */
class DotScreenCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart
        val outcome = ScreeningEngine.evaluate(applicationContext, number)

        val shouldBlock = outcome.decision != ScreeningDecision.ALLOWED
        val silently = outcome.decision == ScreeningDecision.SILENCED && ScreeningRules.settings.silentlyBlock

        val response = CallScreeningService.CallResponse.Builder()
            .setDisallowCall(shouldBlock)
            .setRejectCall(shouldBlock)
            .setSkipCallLog(shouldBlock && silently)
            .setSkipNotification(shouldBlock && silently)
            .build()

        respondToCall(callDetails, response)

        val app = applicationContext as DotScreenApp
        app.applicationScope.launch {
            app.database.screenedCallDao().insert(
                ScreenedCall(
                    number = number ?: "Unknown",
                    timestamp = System.currentTimeMillis(),
                    decision = outcome.decision,
                    reason = outcome.reason,
                ),
            )
        }
    }
}
