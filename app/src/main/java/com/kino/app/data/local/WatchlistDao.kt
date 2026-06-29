package com.kino.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val id: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String?,
    val isWatched: Boolean,
    val addedAt: Long
)

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist WHERE isWatched = 1 ORDER BY addedAt DESC")
    fun observeWatched(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist WHERE isWatched = 0 ORDER BY addedAt DESC")
    fun observeUnwatched(): Flow<List<WatchlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE id = :id)")
    fun observeIsInWatchlist(id: Int): Flow<Boolean>

    @Query("SELECT isWatched FROM watchlist WHERE id = :id LIMIT 1")
    fun observeIsWatched(id: Int): Flow<Boolean?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("UPDATE watchlist SET isWatched = :isWatched WHERE id = :id")
    suspend fun setWatched(id: Int, isWatched: Boolean)
}
