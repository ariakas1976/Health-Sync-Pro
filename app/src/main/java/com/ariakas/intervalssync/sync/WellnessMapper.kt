package com.ariakas.intervalssync.sync
import com.ariakas.intervalssync.model.HealthJob
import org.json.JSONObject
object WellnessMapper{
 private fun has(o:JSONObject,k:String)=o.has(k)&&!o.isNull(k)&&o.optString(k).isNotBlank()
 private fun n(o:JSONObject,k:String)=o.optDouble(k)
 fun map(w:JSONObject):List<HealthJob>{val date=w.optString("id");if(date.isBlank())return emptyList();val dt=w.optString("date_time").ifBlank{"${date}T08:00:00Z"};val jobs=mutableListOf<HealthJob>();fun add(ep:String,p:JSONObject)=jobs.add(HealthJob(date,ep,p.toString()))
  if(has(w,"hrv"))add("metrics/hrv",JSONObject().put("date_time",dt).put("rmssd",n(w,"hrv")).put("measurement_type","unknown").put("source","api"))
  if(has(w,"restingHR"))add("metrics/heartRateRest",JSONObject().put("date_time",dt).put("heart_rate",n(w,"restingHR").toInt()).put("source","api"))
  val sleep=JSONObject().put("date_time",dt).put("is_nap",false).put("source","api");fun mins(src:String,dst:String){if(has(w,src))sleep.put(dst,(n(w,src)/60.0).toInt())};mins("sleepSecs","duration");for((a,b) in listOf("sleepRemSecs" to "rem_duration","remSleepSecs" to "rem_duration","sleepLightSecs" to "light_sleep_duration","lightSleepSecs" to "light_sleep_duration","sleepDeepSecs" to "deep_sleep_duration","deepSleepSecs" to "deep_sleep_duration","sleepAwakeSecs" to "awake_duration","awakeSleepSecs" to "awake_duration"))mins(a,b);if(has(w,"sleepScore"))sleep.put("quality_100",n(w,"sleepScore").toInt().coerceIn(0,100));if(has(w,"avgSleepingHR"))sleep.put("hr_average",n(w,"avgSleepingHR").toInt());if(has(w,"spO2"))sleep.put("spo2_average",n(w,"spO2")) else if(has(w,"spo2"))sleep.put("spo2_average",n(w,"spo2"));if(sleep.length()>3)add("metrics/sleep",sleep)
  if(has(w,"systolic")&&has(w,"diastolic"))add("metrics/bloodPressure",JSONObject().put("date_time",dt).put("systolic",n(w,"systolic").toInt()).put("diastolic",n(w,"diastolic").toInt()).put("source","api"))
  if(has(w,"bloodGlucose"))add("metrics/bloodGlucose",JSONObject().put("date_time",dt).put("blood_glucose",n(w,"bloodGlucose")).put("source","api"))
  for(k in listOf("bodyTemperature","bodyTemp","temperature"))if(has(w,k)){val t=n(w,k);if(t in 30.0..45.0)add("metrics/bodyTemperature",JSONObject().put("date_time",dt).put("temperature",t).put("location","unknown"));break}
  val mental=JSONObject().put("date",date);for(k in listOf("fatigue","stress","mood"))if(has(w,k))mental.put(k,n(w,k).toInt().coerceIn(0,10));if(mental.length()>1)add("metrics/mental",mental);return jobs
 }
}
