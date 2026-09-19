package dev.dotscreen.callscreening.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter fun fromRuleType(v: RuleType): String = v.name
    @TypeConverter fun toRuleType(v: String): RuleType = RuleType.valueOf(v)
    @TypeConverter fun fromMatchType(v: MatchType): String = v.name
    @TypeConverter fun toMatchType(v: String): MatchType = MatchType.valueOf(v)
    @TypeConverter fun fromDecision(v: ScreeningDecision): String = v.name
    @TypeConverter fun toDecision(v: String): ScreeningDecision = ScreeningDecision.valueOf(v)
}

@Database(entities = [BlockRule::class, ScreenedCall::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockRuleDao(): BlockRuleDao
    abstract fun screenedCallDao(): ScreenedCallDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun build(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dotscreen.db",
                ).build().also { instance = it }
            }
    }
}
