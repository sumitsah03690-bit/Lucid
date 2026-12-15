package com.sumitsah03690.lucid.migration

import androidx.sqlite.driver.AndroidSQLiteDriver
import com.sumitsah03690.lucid.db.MeldDatabase
import com.metrolist.shared.youtube.logging.YtLogger
import org.koin.mp.KoinPlatform
import java.io.File

/** Upstream's legacy conversion calls this on the copy it is about to convert; see [importLegacyMeldDatabase]. */
suspend fun prepareLegacyMeldDatabase(legacy: File) {
    AndroidSQLiteDriver().open(legacy.path).use { connection ->
        importLegacyMeldDatabase(connection, KoinPlatform.getKoin().get<MeldDatabase>()) { YtLogger.w("MeldMigration", it) }
    }
}
