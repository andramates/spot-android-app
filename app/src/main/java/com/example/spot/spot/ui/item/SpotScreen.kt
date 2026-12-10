package com.example.spot.spot.ui.item
import androidx.compose.animation.animateContentSize
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spot.camera.SpotPhotoPicker
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun SpotScreen(id:String?,onClose:()->Unit,vm:SpotViewModel=viewModel()){
    LaunchedEffect(id){vm.load(id)}
    BackHandler(enabled=vm.busy) {}
    Scaffold(topBar={TopAppBar(title={Text(if(id==null)"New spot" else "Edit spot")},navigationIcon={TextButton(onClick=onClose,enabled=!vm.busy){Text("Back")}})}){padding->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp).animateContentSize(),verticalArrangement=Arrangement.spacedBy(12.dp)){
            if(!vm.loaded){if(vm.busy)CircularProgressIndicator() else {Text(vm.error.orEmpty());TextButton(onClick={vm.load(id)}){Text("Retry")}}}
            else{
                OutlinedTextField(vm.name,{vm.name=it},Modifier.fillMaxWidth(),label={Text("Name")},enabled=!vm.busy)
                OutlinedTextField(vm.description,{vm.description=it},Modifier.fillMaxWidth(),label={Text("Description")},minLines=3,enabled=!vm.busy)
                OutlinedTextField(vm.category,{vm.category=it},Modifier.fillMaxWidth(),label={Text("Category")},enabled=!vm.busy)
                OutlinedTextField(vm.latitude,{vm.latitude=it},Modifier.fillMaxWidth(),label={Text("Latitude")},enabled=!vm.busy)
                OutlinedTextField(vm.longitude,{vm.longitude=it},Modifier.fillMaxWidth(),label={Text("Longitude")},enabled=!vm.busy)
                Row{Text("Favorite",Modifier.weight(1f));Switch(vm.favorite,{vm.favorite=it},enabled=!vm.busy)}
                SpotPhotoPicker(vm.photo,!vm.busy,vm::changePhoto)
                if(!vm.online)Text("Offline — changes will synchronize when connected.")
                vm.error?.let{Text(it,color=MaterialTheme.colorScheme.error)}
                Button(onClick={vm.save(onClose)},enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text(if(vm.busy)"Saving..." else "Save spot")}
            }
        }
    }
}