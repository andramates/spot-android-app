package com.example.spot.spot.data.local
import androidx.room.*
@Database(entities=[SpotEntity::class],version=2,exportSchema=false)
abstract class SpotDatabase:RoomDatabase(){abstract fun spotDao():SpotDao}