package com.portfolio.focusstream
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
class InboxViewModel(app:Application):AndroidViewModel(app){
 private val store=InboxStore(app)
 private val _items=MutableStateFlow(store.items());val items=_items.asStateFlow()
 private val _enabled=MutableStateFlow(store.enabled);val enabled=_enabled.asStateFlow()
 private val _summary=MutableStateFlow("");val summary=_summary.asStateFlow()
 private val _busy=MutableStateFlow(false);val busy=_busy.asStateFlow()
 fun refresh(){_items.value=store.items()}
 fun enable(value:Boolean){store.enabled=value;_enabled.value=value}
 fun clear(){store.clear();refresh();_summary.value=""}
 fun summarise(endpoint:String,token:String){if(_busy.value)return;_busy.value=true;val counts=_items.value.groupingBy{it.category}.eachCount().toString();viewModelScope.launch {
  _summary.value=try{withContext(Dispatchers.IO){
   val url=URL(endpoint.trimEnd('/')+"/assistant");require(url.protocol in listOf("https","http"))
   val c=url.openConnection() as HttpURLConnection;c.requestMethod="POST";c.connectTimeout=10000;c.readTimeout=90000;c.doOutput=true;c.setRequestProperty("Content-Type","application/json");if(token.isNotBlank())c.setRequestProperty("Authorization","Bearer "+token)
   try{c.outputStream.use{it.write(JSONObject().put("task","notifications").put("text","Counts by local category: "+counts).toString().toByteArray())};val status=c.responseCode;val response=(if(status in 200..299)c.inputStream else c.errorStream).bufferedReader().use{it.readText()};val json=JSONObject(response);if(status !in 200..299)error(json.optString("error","Request failed"));json.getString("reply")}finally{c.disconnect()}
  }}catch(e:Exception){e.message?:"Provider unavailable"};_busy.value=false
 }}
}
