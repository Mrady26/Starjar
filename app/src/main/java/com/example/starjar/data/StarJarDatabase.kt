package com.example.starjar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Child::class, StarTransaction::class, ShopItem::class, Order::class,
        DailyAction::class, ActionCompletion::class, Goal::class,
        Adventure::class, TreasureOption::class, Sticker::class
    ],
    version = 4,
    exportSchema = false
)
abstract class StarJarDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun starDao(): StarDao
    abstract fun shopDao(): ShopDao
    abstract fun orderDao(): OrderDao
    abstract fun actionDao(): ActionDao
    abstract fun goalDao(): GoalDao
    abstract fun adventureDao(): AdventureDao
    abstract fun stickerDao(): StickerDao
    abstract fun backupDao(): BackupDao

    companion object {
        fun build(context: Context): StarJarDatabase =
            Room.databaseBuilder(context, StarJarDatabase::class.java, "starjar.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .addCallback(object : RoomDatabase.Callback() {
                    // Brand-new installs start with a few sample daily actions.
                    override fun onCreate(db: SupportSQLiteDatabase) = insertDefaultActions(db)
                })
                .build()
    }
}

/** Must stay identical to what Room generates (a unit test checks this). */
val MIGRATION_1_2_SQL = listOf(
    "CREATE TABLE IF NOT EXISTS `daily_actions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nameEn` TEXT NOT NULL, `nameAr` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `stars` INTEGER NOT NULL, `isActive` INTEGER NOT NULL)",
    "CREATE TABLE IF NOT EXISTS `action_completions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `actionId` INTEGER NOT NULL, `day` INTEGER NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
    "CREATE UNIQUE INDEX IF NOT EXISTS `index_action_completions_actionId_day` ON `action_completions` (`actionId`, `day`)"
)

/** Existing installs keep all their data and just gain the two new tables. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_1_2_SQL.forEach { db.execSQL(it) }
        insertDefaultActions(db)
    }
}

/** Must stay identical to what Room generates (a unit test checks this). */
val MIGRATION_2_3_SQL = listOf(
    "CREATE TABLE IF NOT EXISTS `goals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `titleEn` TEXT NOT NULL, `titleAr` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `targetCount` INTEGER NOT NULL, `rewardStars` INTEGER NOT NULL, `actionId` INTEGER, `startDay` INTEGER NOT NULL, `manualProgress` INTEGER NOT NULL, `status` TEXT NOT NULL)",
    "ALTER TABLE `children` ADD COLUMN `photoPath` TEXT"
)

/** Adds goals and the child's photo; all existing data is kept. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_2_3_SQL.forEach { db.execSQL(it) }
    }
}

/** Must stay identical to what Room generates (a unit test checks this). */
val MIGRATION_3_4_SQL = listOf(
    "CREATE TABLE IF NOT EXISTS `adventures` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `lengthStars` INTEGER NOT NULL, `startEarned` INTEGER NOT NULL, `characterKey` TEXT NOT NULL, `chosenOptionId` INTEGER, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
    "CREATE TABLE IF NOT EXISTS `treasure_options` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `adventureId` INTEGER NOT NULL, `titleEn` TEXT NOT NULL, `titleAr` TEXT NOT NULL, `iconKey` TEXT NOT NULL)",
    "CREATE TABLE IF NOT EXISTS `stickers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `kindKey` TEXT NOT NULL, `titleEn` TEXT NOT NULL, `titleAr` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `earnedAt` INTEGER NOT NULL, `seen` INTEGER NOT NULL, `gift` INTEGER NOT NULL)",
    "CREATE UNIQUE INDEX IF NOT EXISTS `index_stickers_kindKey` ON `stickers` (`kindKey`)"
)

/** Adds adventures and stickers; all existing data is kept. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_3_4_SQL.forEach { db.execSQL(it) }
    }
}

private val DEFAULT_ACTIONS = listOf(
    arrayOf<Any>("Brush teeth", "تنظيف الأسنان", "teeth", 1),
    arrayOf<Any>("Make the bed", "ترتيب السرير", "bed", 1),
    arrayOf<Any>("Tidy toys", "ترتيب الألعاب", "clean", 1),
    arrayOf<Any>("Eat well", "تناول الطعام جيداً", "restaurant", 1)
)

fun insertDefaultActions(db: SupportSQLiteDatabase) {
    DEFAULT_ACTIONS.forEach {
        db.execSQL(
            "INSERT INTO daily_actions (nameEn, nameAr, iconKey, stars, isActive) VALUES (?, ?, ?, ?, 1)",
            it
        )
    }
}
