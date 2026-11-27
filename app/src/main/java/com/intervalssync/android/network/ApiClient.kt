package com.intervalssync.android.network

import com.google.gson.JsonParser
import com.intervalssync.android.storage.Keys
import okhttp3.*
import java.io.IOException
import java.util.Base64

class ApiException(val service:String,val code:Int,val bodyText:String):IOException("$service: HTTP $code - $bodyText")
data class StravaToken(val accessToken:String)

class ApiClient(private val keys:Keys){
 private val http=OkHttpClient.Builder().build()
 private fun execute(service:String, request:Request):Response { val r=http.newCall(request).execute(); if(!r.isSuccessful) { val body=r.body?.string().orEmpty(); r.close(); throw ApiException(service,r.code,body) }; return r }
 fun testIntervals(){ val basic=Base64.getEncoder().encodeToString("${keys.intervals}:".toByteArray()); execute("Intervals",Request.Builder().url("https://intervals.icu/api/v1/athlete/0").header("Authorization","Basic $basic").build()).close() }
 fun refreshStrava():StravaToken { val body=FormBody.Builder().add("client_id",keys.clientId).add("client_secret",keys.clientSecret).add("refresh_token",keys.refreshToken).add("grant_type","refresh_token").build(); execute("Strava",Request.Builder().url("https://www.strava.com/oauth/token").post(body).build()).use { r -> val json=JsonParser.parseString(r.body!!.string()).asJsonObject; return StravaToken(json["access_token"].asString) } }
 fun testRunalyze(){ execute("Runalyze",Request.Builder().url("https://runalyze.com/api/v1/activities").header("token",keys.runalyze).header("Accept","application/json").build()).close() }
 fun uploadHealth(endpoint:String,payload:String):Pair<Boolean,Boolean>{ val body=payload.toRequestBody("application/json".toMediaType()); val req=Request.Builder().url("https://runalyze.com/api/v1/$endpoint").header("token",keys.runalyze).header("Accept","application/json").post(body).build(); http.newCall(req).execute().use { r -> val text=r.body?.string().orEmpty(); if(r.isSuccessful)return true to false; if(r.code==422 && text.contains("duplicate",true))return false to true; throw ApiException("Runalyze $endpoint",r.code,text) } }
}
