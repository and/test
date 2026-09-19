package dev.dotscreen.callscreening.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockRuleDao {
    @Query("SELECT * FROM rules ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BlockRule>>

    @Insert
    suspend fun insert(rule: BlockRule): Long

    @Delete
    suspend fun delete(rule: BlockRule)
}
