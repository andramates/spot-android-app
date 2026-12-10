package com.example.spot.auth.data
import com.example.spot.AppContainer
import com.example.spot.auth.data.local.*
import com.example.spot.auth.data.remote.*
import com.example.spot.core.data.remote.Api
import com.example.spot.worker.SyncScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
class AuthRepository(private val source: AuthDataSource, private val session: SessionDataStore) {
    private val current = MutableStateFlow<Session?>(null)
    val state = current.asStateFlow()
    suspend fun restoreSession() { current.value=session.get(); Api.tokenInterceptor.token=current.value?.token
        if(current.value!=null) SyncScheduler.schedule(AppContainer.context) }
    private suspend fun accept(holder: TokenHolder) {
        val s=Session(holder.user._id,holder.token,holder.user.name)
        session.save(s); Api.tokenInterceptor.token=s.token; current.value=s
        SyncScheduler.schedule(AppContainer.context)
    }
    suspend fun login(email:String,password:String)=accept(source.login(email,password))
    suspend fun register(name:String,email:String,password:String)=accept(source.register(name,email,password))
    suspend fun logout() { session.clear(); Api.tokenInterceptor.token=null; current.value=null; SyncScheduler.cancel(AppContainer.context) }
}