package com.example.spot.spot.ui.items
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spot.AppContainer
import com.example.spot.core.NetworkMonitor
import com.example.spot.spot.data.Spot
import com.example.spot.worker.SyncScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import retrofit2.HttpException
class SpotsViewModel:ViewModel(){
    private val session=requireNotNull(AppContainer.authRepository.state.value)
    private val network=NetworkMonitor(AppContainer.context)
    var spots by mutableStateOf(emptyList<Spot>());private set
    var online by mutableStateOf(network.isOnline());private set
    var busy by mutableStateOf(false);private set
    var error by mutableStateOf<String?>(null);private set
    init{
        viewModelScope.launch{AppContainer.spotRepository.observe(session.owner).collect{spots=it}}
        viewModelScope.launch{network.observe().collect{connected->val wasOffline=!online;online=connected;if(connected){if(wasOffline)SyncScheduler.syncAfterReconnect(AppContainer.context) else refresh()}}}
    }
    fun refresh(){if(busy||!network.isOnline())return;busy=true;error=null
        viewModelScope.launch{try{AppContainer.spotRepository.sync(session)}
        catch(e:CancellationException){throw e}
        catch(e:HttpException){if(e.code()==401)AppContainer.authRepository.logout() else error="Server error (${e.code()})."}
        catch(e:Exception){error="Server unavailable. Showing cached spots."}
        finally{busy=false}}
    }
    fun backgroundSync(){SyncScheduler.syncNow(AppContainer.context)}
}