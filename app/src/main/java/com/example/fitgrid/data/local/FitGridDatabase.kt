
package com.example.fitgrid.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "service_cache")
data class ServiceCacheEntity(
    @PrimaryKey
    val id: Int = 1,
    val servicesJson: String,
    val updatedAt: Long
)

@Dao
interface ServiceCacheDao {

    @Query("SELECT * FROM service_cache WHERE id = 1")
    suspend fun getCache(): ServiceCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCache(cache: ServiceCacheEntity)
}

@Database(
    entities = [ServiceCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FitGridDatabase : RoomDatabase() {

    abstract fun serviceCacheDao(): ServiceCacheDao
}
