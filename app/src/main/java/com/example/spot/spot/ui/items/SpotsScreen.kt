package com.example.spot.spot.ui.items
import androidx.compose.foundation.layout.*
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import android.widget.Toast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spot.core.ShakeDetector
import com.example.spot.AppContainer
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun SpotsScreen(onItem:(String)->Unit,onAdd:()->Unit,onLogout:()->Unit,vm:SpotsViewModel=viewModel()){
    var query by rememberSaveable{mutableStateOf("")}
    var selectedFilter by rememberSaveable{mutableStateOf("All")}
    val session by AppContainer.authRepository.state.collectAsStateWithLifecycle()
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle,vm){
        val detector=ShakeDetector(context){
            vm.backgroundSync()
            Toast.makeText(context,"Shake detected! Synchronization scheduled.",Toast.LENGTH_SHORT).show()
        }
        val observer=LifecycleEventObserver{_,event->when(event){Lifecycle.Event.ON_RESUME->detector.start();Lifecycle.Event.ON_PAUSE->detector.stop();else->Unit}}
        lifecycle.addObserver(observer)
        onDispose{lifecycle.removeObserver(observer);detector.stop()}
    }
    Scaffold(topBar={TopAppBar(title={Text("Spot")},actions={Text(session?.name?.take(1)?.uppercase().orEmpty(),color=MaterialTheme.colorScheme.primary);TextButton(onClick=onLogout){Text("Logout")}})},floatingActionButton={FloatingActionButton(onClick=onAdd){Text("+")}}){padding->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
            Text("Discover spots",style=MaterialTheme.typography.headlineMedium)
            AnimatedContent(targetState=vm.online,label="Network status"){online->
                Text(if(online)"● Online" else "● Offline",color=if(online)Color(0xFF16803C) else Color(0xFFB45309))
            }
            AnimatedVisibility(visible=!vm.online){Text("Offline · changes saved locally",color=MaterialTheme.colorScheme.error)}
            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Search spots")},singleLine=true)
            Row{TextButton(onClick=vm::refresh,enabled=vm.online&&!vm.busy){Text("Refresh")};TextButton(onClick={vm.backgroundSync();Toast.makeText(context,"Background sync scheduled",Toast.LENGTH_SHORT).show()}){Text("Sync in background")}}
            Text("Shake your device to synchronize.",style=MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf("All","Favorites","Other").forEach{filter->FilterChip(selected=selectedFilter==filter,onClick={selectedFilter=filter},label={Text(filter)})}
            }
            AnimatedVisibility(visible=vm.busy){LinearProgressIndicator(Modifier.fillMaxWidth())}
            vm.error?.let{Text(it,color=MaterialTheme.colorScheme.error)}
            AnimatedContent(targetState=selectedFilter,modifier=Modifier.weight(1f),label="Spot filter"){filter->
                val filtered=vm.spots.filter{spot->
                    val matches=spot.name.contains(query,true)||spot.description.contains(query,true)||spot.category.contains(query,true)
                    matches && when(filter){"Favorites"->spot.isFavorite;"Other"->!spot.isFavorite;else->true}
                }
                if(filtered.isEmpty()&&!vm.busy)Text("No spots found.") else SpotList(filtered,onItem)
            }
        }
    }
}