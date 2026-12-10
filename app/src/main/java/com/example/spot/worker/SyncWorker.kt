package com.example.spot.worker
import android.content.Context
import androidx.work.*
import com.example.spot.AppContainer
import com.example.spot.core.NotificationHelper
import com.example.spot.core.NetworkMonitor
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit
class SyncWorker(context:Context,params:WorkerParameters):CoroutineWorker(context,params){
    override suspend fun doWork():Result {
        AppContainer.initialize(applicationContext)
        return try{
            val s=AppContainer.session.get() ?: return Result.success()
            if(!NetworkMonitor(applicationContext).isOnline())return Result.retry()
            val count=AppContainer.spotRepository.sync(s)
            if(AppContainer.session.get()==s)NotificationHelper.synced(applicationContext,count)
            Result.success()
        }catch(e:CancellationException){throw e}
        catch(e:HttpException){if(e.code()>=500)Result.retry() else Result.failure()}
        catch(e:IOException){Result.retry()}
        catch(e:Exception){Result.failure()}
    }
}
object SyncScheduler{
    private val constraints=Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    fun schedule(context:Context){WorkManager.getInstance(context).enqueueUniquePeriodicWork("spot-periodic",ExistingPeriodicWorkPolicy.KEEP,PeriodicWorkRequestBuilder<SyncWorker>(15,TimeUnit.MINUTES).setConstraints(constraints).build())}
    fun syncNow(context:Context){WorkManager.getInstance(context).enqueueUniqueWork("spot-manual",ExistingWorkPolicy.APPEND_OR_REPLACE,OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(constraints).build())}
    fun syncAfterReconnect(context:Context){WorkManager.getInstance(context).enqueueUniqueWork("spot-manual",ExistingWorkPolicy.REPLACE,OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(constraints).build())}
    fun cancel(context:Context){val w=WorkManager.getInstance(context);w.cancelUniqueWork("spot-periodic");w.cancelUniqueWork("spot-manual")}
}