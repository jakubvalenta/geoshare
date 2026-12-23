package page.ooooo.geoshare.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Server::class, Link::class, Cache::class],
    version = 16,
    autoMigrations = [
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 9, to = 10),
        AutoMigration(from = 15, to = 16),
    ]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun getLinkDao(): LinkDao
    abstract fun getServerDao(): ServerDao
    abstract fun getCacheDao(): CacheDao
}
