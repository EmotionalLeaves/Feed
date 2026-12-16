package dev.pfeed.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ItemEntity::class,
        LibraryEntity::class,
        SignalEntity::class,
        TagAffinityEntity::class,
        CreatorAffinityEntity::class,
        FollowEntity::class,
        BlockEntity::class,
        CredentialEntity::class,
        KvEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun libraryDao(): LibraryDao
    abstract fun signalDao(): SignalDao
    abstract fun affinityDao(): AffinityDao
    abstract fun followDao(): FollowDao
    abstract fun blockDao(): BlockDao
    abstract fun credentialDao(): CredentialDao
    abstract fun kvDao(): KvDao

    companion object {
        /**
         * Every schema change gets a written migration here (and a test in MigrationTest). There is
         * deliberately no destructive fallback: a missing migration must fail the build's tests, never
         * wipe someone's library.
         */
        val MIGRATIONS: Array<Migration> = arrayOf(
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `kv` (`key` TEXT NOT NULL, `value` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`key`))")
                    // The next-launch feed cache used to borrow a row of the credentials table. It's
                    // short-lived (hours), so it isn't copied: the next session writes a fresh one.
                    db.execSQL("DELETE FROM `credentials` WHERE `sourceId` = '__pool_cache'")
                }
            },
        )
    }
}
