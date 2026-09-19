package dev.dotscreen.callscreening.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ScreeningDecision { ALLOWED, BLOCKED, SILENCED }

@Entity(tableName = "screened_calls")
data class ScreenedCall(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val timestamp: Long,
    val decision: ScreeningDecision,
    val reason: String,
)
