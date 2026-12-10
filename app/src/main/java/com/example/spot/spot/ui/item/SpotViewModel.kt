package com.example.spot.spot.ui.item
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spot.AppContainer
import com.example.spot.core.*
import com.example.spot.worker.SyncScheduler
import com.example.spot.spot.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import retrofit2.HttpException
class SpotViewModel:ViewModel(){
    private val session=requireNotNull(AppContainer.authRepository.state.value)
    private val network=NetworkMonitor(AppContainer.context)
    var online by mutableStateOf(network.isOnline());private set
    var loaded by mutableStateOf(false);private set
    var busy by mutableStateOf(false);private set
    var error by mutableStateOf<String?>(null);private set
    var name by mutableStateOf("");var description by mutableStateOf("");var category by mutableStateOf("")
    var latitude by mutableStateOf("");var longitude by mutableStateOf("");var favorite by mutableStateOf(false)
    var photo by mutableStateOf<Bitmap?>(null);private set
    private var photoChanged=false
    fun changePhoto(bitmap:Bitmap){photo=bitmap;photoChanged=true}
    private var id:String?=null
    private var initialized=false
    init{viewModelScope.launch{network.observe().collect{online=it}}}
    fun load(spotId:String?){if(initialized)return;initialized=true;id=spotId
        if(spotId==null){loaded=true;return}
        busy=true
        viewModelScope.launch{try{
            val spot=AppContainer.spotRepository.read(session,spotId)
            name=spot.name;description=spot.description;category=spot.category;latitude=spot.latitude.toString();longitude=spot.longitude.toString();favorite=spot.isFavorite
            photo=withContext(Dispatchers.IO){PhotoStorage.load(AppContainer.context,session.owner,spotId)}
            loaded=true
        }catch(e:CancellationException){throw e}catch(e:Exception){error="Could not load spot.";initialized=false}finally{busy=false}}
    }
    fun save(onClose:()->Unit){
        if(busy||!loaded)return
        val lat=latitude.replace(',','.').toDoubleOrNull();val lng=longitude.replace(',','.').toDoubleOrNull()
        if(name.trim().length !in 1..100||description.trim().length !in 1..1000||category.isBlank()||lat==null||lng==null||lat !in -90.0..90.0||lng !in -180.0..180.0){error="Complete all fields and enter valid coordinates.";return}
        busy=true;error=null
        viewModelScope.launch{try{
            val saved=AppContainer.spotRepository.save(session,id,SpotRequest(name.trim(),description.trim(),category.trim(),lat,lng,favorite))
            id=saved._id
            SyncScheduler.syncNow(AppContainer.context)
            if(photoChanged)photo?.let{bitmap->withContext(Dispatchers.IO){PhotoStorage.save(AppContainer.context,session.owner,saved._id,bitmap)};photoChanged=false}
            onClose()
        }catch(e:CancellationException){throw e}catch(e:HttpException){if(e.code()==401)AppContainer.authRepository.logout() else error="Save failed (${e.code()})."}catch(e:Exception){error="Could not save spot or local photo."}finally{busy=false}}
    }
}