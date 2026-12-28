package com.northfield.beadcheck.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.northfield.beadcheck.domain.model.MachineBrand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        WelderMachineEntity::class,
        WeldRecipeEntity::class,
        BeadAuditEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BeadCheckDatabase : RoomDatabase() {
    abstract fun beadCheckDao(): BeadCheckDao

    companion object {
        @Volatile
        private var instance: BeadCheckDatabase? = null

        fun getInstance(context: Context): BeadCheckDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(appContext: Context): BeadCheckDatabase {
            lateinit var db: BeadCheckDatabase
            db = Room.databaseBuilder(
                appContext,
                BeadCheckDatabase::class.java,
                "beadcheck.db",
            ).addCallback(
                object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            db.beadCheckDao().upsertMachine(
                                WelderMachineEntity(
                                    id = "default_miller_211",
                                    name = "Shop Welder (Miller 211)",
                                    brandName = MachineBrand.MILLER.name,
                                    maxAmps = 230,
                                    maxVolts = 28.0,
                                    supportedProcessesCsv = "GMAW,FCAW",
                                    isActive = true,
                                    updatedAtMs = System.currentTimeMillis(),
                                ),
                            )
                        }
                    }
                },
            ).build()
            return db
        }
    }
}
