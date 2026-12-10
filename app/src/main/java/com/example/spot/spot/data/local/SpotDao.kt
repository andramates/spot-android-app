package com.example.spot.spot.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface SpotDao {
    @Query("SELECT * FROM spots WHERE owner=:owner ORDER BY name") fun observeAll(owner:String):Flow<List<SpotEntity>>
    @Query("SELECT * FROM spots WHERE owner=:owner AND id=:id") suspend fun read(owner:String,id:String):SpotEntity?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(items:List<SpotEntity>)
    @Query("DELETE FROM spots WHERE owner=:owner") suspend fun clear(owner:String)
    @Transaction suspend fun replaceAll(owner:String,items:List<SpotEntity>){clear(owner);insert(items)}
}