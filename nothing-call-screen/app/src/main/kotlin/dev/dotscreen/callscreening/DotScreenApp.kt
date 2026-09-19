package dev.dotscreen.callscreening

import android.app.Application
import dev.dotscreen.callscreening.data.AppDatabase
import dev.dotscreen.callscreening.data.SettingsRepository
import dev.dotscreen.callscreening.screening.ScreeningRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class DotScreenApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        ScreeningRules.attach(
            scope = applicationScope,
            settingsFlow = settingsRepository.settingsFlow,
            ruleFlow = database.blockRuleDao().observeAll(),
        )
    }
}
