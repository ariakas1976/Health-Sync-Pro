package com.ariakas.intervalssync.network
import android.util.Base64
import com.ariakas.intervalssync.model.ActivityItem
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
class IntervalsApi(private val key:String){
 private fun auth()="Basic "+Base64.encodeToString("API_KEY:$key".toByteArray(),Base64.NO_WRAP)
 private fun get(path:String)=Http.requireSuccess("Intervals",path,Http.call("Intervals","https://intervals.icu/api/v1/$path",headers=mapOf("Authorization" to auth(),"Accept" to "application/json")))
 fun test(){get("athlete/0")}
 fun activities(oldest:LocalDate,newest:LocalDate):List<ActivityItem>{val text=get("athlete/0/activities?oldest=$oldest&newest=$newest").text;val a=if(text.trim().startsWith("["))JSONArray(text) else JSONObject(text).optJSONArray("items")?:JSONArray();return (0 until a.length()).mapNotNull{i->a.optJSONObject(i)?.let{o->o.optString("id").takeIf{it.isNotBlank()}?.let{ActivityItem(it,o.optString("name","Actividad"))}}}}
 fun wellness(oldest:LocalDate,newest:LocalDate):JSONArray{val text=get("athlete/0/wellness?oldest=$oldest&newest=$newest").text;return if(text.trim().startsWith("["))JSONArray(text) else JSONObject(text).optJSONArray("items")?:JSONArray()}
 fun activityFile(id:String):ByteArray=get("activity/$id/file").bytes
}
