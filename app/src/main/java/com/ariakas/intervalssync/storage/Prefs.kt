package com.ariakas.intervalssync.storage
import android.content.Context
import com.ariakas.intervalssync.model.Keys
class Prefs(context:Context){
 private val p=context.getSharedPreferences("keys",Context.MODE_PRIVATE)
 fun save(k:Keys){p.edit().putString("intervals",k.intervals).putString("runalyze",k.runalyze).putString("clientId",k.clientId).putString("clientSecret",k.clientSecret).putString("refreshToken",k.refreshToken).putInt("days",k.days).apply()}
 fun load()=Keys(p.getString("intervals","").orEmpty(),p.getString("runalyze","").orEmpty(),p.getString("clientId","").orEmpty(),p.getString("clientSecret","").orEmpty(),p.getString("refreshToken","").orEmpty(),p.getInt("days",14))
}
