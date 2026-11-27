package com.intervalssync.android.storage

import android.content.Context

data class Keys(val intervals:String, val runalyze:String, val clientId:String, val clientSecret:String, val refreshToken:String)
class Prefs(context: Context) {
 private val p=context.getSharedPreferences("credentials",Context.MODE_PRIVATE)
 fun save(k:Keys)=p.edit().putString("intervals",k.intervals).putString("runalyze",k.runalyze).putString("clientId",k.clientId).putString("clientSecret",k.clientSecret).putString("refreshToken",k.refreshToken).apply()
 fun load()=Keys(p.getString("intervals","")!!,p.getString("runalyze","")!!,p.getString("clientId","")!!,p.getString("clientSecret","")!!,p.getString("refreshToken","")!!)
}
