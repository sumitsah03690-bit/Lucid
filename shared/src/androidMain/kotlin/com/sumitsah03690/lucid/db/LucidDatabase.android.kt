package com.sumitsah03690.lucid.db

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.Dispatchers
import org.koin.mp.KoinPlatform

actual fun getLucidDatabaseBuilder(context: Any?): RoomDatabase.Builder<LucidDatabase> {
    val appContext = (context as? Context ?: KoinPlatform.getKoin().get<Context>()).applicationContext
    return Room
        .databaseBuilder<LucidDatabase>(
            context = appContext,
            name = appContext.getDatabasePath(LUCID_DATABASE_NAME).absolutePath,
        ).setDriver(AndroidSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
}
