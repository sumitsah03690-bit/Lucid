package com.sumitsah03690.lucid.db

import androidx.room3.RoomDatabase

expect fun getLucidDatabaseBuilder(context: Any? = null): RoomDatabase.Builder<LucidDatabase>
