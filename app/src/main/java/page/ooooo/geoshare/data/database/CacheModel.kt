package page.ooooo.geoshare.data.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Query
import androidx.room.Upsert

@Entity(primaryKeys = ["namespace", "key"])
data class Cache(
    val namespace: String,
    val key: String,
    val value: String,
    val expiresAt: Long,
)

@Dao
interface CacheDao {
    @Query("SELECT * FROM cache WHERE namespace = :namespace AND `key` = :key")
    suspend fun get(namespace: String, key: String): Cache?

    @Upsert
    suspend fun set(cache: Cache)

    @Query("DELETE FROM cache WHERE expiresAt <= :now")
    suspend fun deleteExpired(now: Long)
}
