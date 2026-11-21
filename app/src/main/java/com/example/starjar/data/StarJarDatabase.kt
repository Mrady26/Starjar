package com.example.starjar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Child::class, StarTransaction::class, ShopItem::class, Order::class],
    version = 1,
    exportSchema = false
)
abstract class StarJarDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun starDao(): StarDao
    abstract fun shopDao(): ShopDao
    abstract fun orderDao(): OrderDao

    companion object {
        fun build(context: Context): StarJarDatabase =
            Room.databaseBuilder(context, StarJarDatabase::class.java, "starjar.db").build()
    }
}
