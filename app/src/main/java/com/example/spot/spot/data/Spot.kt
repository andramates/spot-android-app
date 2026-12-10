package com.example.spot.spot.data
data class Spot(val _id:String, val name:String,val description:String,val category:String,val latitude:Double,val longitude:Double,val createdAt:String,val isFavorite:Boolean, val pending:Int=0)
data class SpotRequest(val name:String,val description:String,val category:String,val latitude:Double,val longitude:Double,val isFavorite:Boolean,val clientId:String?=null)

data class SpotPage(val items:List<Spot>, val total:Int, val page:Int, val hasMore:Boolean)
