package com.example.spot.spot.data
import com.example.spot.auth.data.local.*
import com.example.spot.spot.data.local.*
import com.example.spot.spot.data.remote.SpotService
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
class SpotRepository(private val service:SpotService,private val dao:SpotDao,private val session:SessionDataStore){
    private val mutex=Mutex()
    fun observe(owner:String)=dao.observeAll(owner).map{rows->rows.map{it.toSpot()}}
    suspend fun sync(s:Session):Int=mutex.withLock{
        val spots=service.find("Bearer ${s.token}")
        if(session.get()==s) dao.replaceAll(s.owner,spots.map{it.toEntity(s.owner)})
        spots.size
    }
    suspend fun read(s:Session,id:String):Spot=mutex.withLock{
        dao.read(s.owner,id)?.toSpot() ?: service.read("Bearer ${s.token}",id).also{
            if(session.get()==s)dao.insert(listOf(it.toEntity(s.owner)))
        }
    }
    suspend fun save(s:Session,id:String?,spot:SpotRequest):Spot=mutex.withLock{
        val saved=if(id==null)service.create("Bearer ${s.token}",spot) else service.update("Bearer ${s.token}",id,spot)
        if(session.get()==s)dao.insert(listOf(saved.toEntity(s.owner)))
        saved
    }
}