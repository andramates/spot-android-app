package com.example.spot.spot.data.local
import androidx.room.Entity
import com.example.spot.spot.data.Spot
@Entity(tableName="spots",primaryKeys=["owner","id"])
data class SpotEntity(val owner:String,val id:String,val name:String,val description:String,val category:String,val latitude:Double,val longitude:Double,val createdAt:String,val isFavorite:Boolean, @androidx.room.ColumnInfo(defaultValue="0") val pending:Int=0) {
    fun toSpot()=Spot(id,name,description,category,latitude,longitude,createdAt,isFavorite,pending)
}
fun Spot.toEntity(owner:String)=SpotEntity(owner,_id,name,description,category,latitude,longitude,createdAt,isFavorite)