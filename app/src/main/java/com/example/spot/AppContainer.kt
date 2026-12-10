package com.example.spot
import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.spot.auth.data.*
import com.example.spot.auth.data.local.*
import com.example.spot.auth.data.remote.*
import com.example.spot.core.data.remote.Api
import com.example.spot.core.NetworkMonitor
import com.example.spot.spot.data.*
import com.example.spot.spot.data.local.*
import com.example.spot.spot.data.remote.*
object AppContainer{
    lateinit var context:Context
        private set
    @Synchronized fun initialize(context:Context){this.context=context.applicationContext}
    val session by lazy{SessionDataStore(context)}
    val database by lazy{Room.databaseBuilder(context,SpotDatabase::class.java,"spot-v3.db").addMigrations(object:Migration(1,2){
        override fun migrate(db:SupportSQLiteDatabase){db.execSQL("ALTER TABLE spots ADD COLUMN pending INTEGER NOT NULL DEFAULT 0")}
    }).build()}
    val authRepository by lazy{AuthRepository(AuthDataSource(),session)}
    val spotRepository by lazy{SpotRepository(Api.retrofit.create(SpotService::class.java),database.spotDao(),session,NetworkMonitor(context))}
}