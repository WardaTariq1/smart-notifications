package com.portfolio.focusstream
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
data class Notice(val key:String,val source:String,val title:String,val text:String,val category:String,val time:Long)
class InboxStore(context:Context){
 private val prefs=context.getSharedPreferences("focus_inbox",Context.MODE_PRIVATE)
 var enabled:Boolean
  get()=prefs.getBoolean("enabled",false)
  set(v){prefs.edit().putBoolean("enabled",v).apply()}
 fun items():List<Notice> = synchronized(lock){
  try{val a=JSONArray(prefs.getString("items","[]"));(0 until a.length()).mapNotNull{index->val j=a.optJSONObject(index)?:return@mapNotNull null;Notice(j.getString("key"),j.getString("source"),j.getString("title"),j.getString("text"),j.getString("category"),j.getLong("time"))}}catch(_:Exception){emptyList()}
 }
 fun append(item:Notice)= synchronized(lock){
  val data=(listOf(item)+items().filter{it.key!=item.key}).take(200)
  val array=JSONArray();data.forEach{v->array.put(JSONObject().put("key",v.key).put("source",v.source).put("title",v.title).put("text",v.text).put("category",v.category).put("time",v.time))}
  prefs.edit().putString("items",array.toString()).apply()
 }
 fun clear(){synchronized(lock){prefs.edit().remove("items").apply()}}
 companion object {private val lock=Any()}
}
