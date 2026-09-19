package dev.dotscreen.callscreening.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenedCallDao {
    @Query("SELECT * FROM screened_calls ORDER BY timestamp DESC LIMIT 200")
    fun observeRecent(): Flow<List<ScreenedCall>>

    @Insert
    suspend fun insert(call: ScreenedCall)

    @Query("DELETE FROM screened_calls")
    suspend fun clearAll()
}
