package dev.dotscreen.callscreening.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RuleType { BLOCK, ALLOW }
enum class MatchType { EXACT, PREFIX, CONTAINS }

@Entity(tableName = "rules")
data class BlockRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val matchType: MatchType,
    val ruleType: RuleType,
    val label: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
