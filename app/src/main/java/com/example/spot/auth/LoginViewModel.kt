package com.example.spot.auth
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spot.AppContainer
import kotlinx.coroutines.*
import retrofit2.HttpException
class LoginViewModel:ViewModel(){
    var busy by mutableStateOf(false);private set
    var error by mutableStateOf<String?>(null);private set
    fun submit(register:Boolean,name:String,email:String,password:String){
        if(busy)return
        if(email.isBlank()||password.isBlank()||(register&&(name.trim().length<2||password.length<8))){error="Complete all fields (password: at least 8 characters).";return}
        busy=true;error=null
        viewModelScope.launch{try{
            if(register)AppContainer.authRepository.register(name.trim(),email.trim(),password)
            else AppContainer.authRepository.login(email.trim(),password)
        }catch(e:CancellationException){throw e}catch(e:HttpException){error=if(e.code()==409)"Email already registered." else "Invalid credentials or input (${e.code()})."}catch(e:Exception){error="Cannot connect to server."}finally{busy=false}}
    }
}