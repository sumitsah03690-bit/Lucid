package com.sumitsah03690.lucid.db

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.metrolist.shared.db.JdbcSQLiteDriver
import com.metrolist.shared.utils.XdgUtils
import kotlinx.coroutines.Dispatchers
import java.io.File

actual fun getLucidDatabaseBuilder(context: Any?): RoomDatabase.Builder<LucidDatabase> {
    val dbFile = context as? File ?: File(XdgUtils.getXdgDataHome(), "lucid/$LUCID_DATABASE_NAME")
    dbFile.parentFile.mkdirs()
    return Room
        .databaseBuilder<LucidDatabase>(name = dbFile.absolutePath)
        .setDriver(JdbcSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
}
