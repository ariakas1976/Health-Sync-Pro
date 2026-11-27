package com.intervalssync.android.sync

import com.intervalssync.android.network.ApiClient
import com.intervalssync.android.storage.Keys
import com.intervalssync.android.storage.SyncStore

class SyncManager(private val api:ApiClient, private val store:SyncStore){
 data class Totals(var sent:Int=0,var skipped:Int=0,var errors:Int=0)
 /** Punto de integración. La fuente de salud debe proporcionar endpoint, fecha ISO y JSON compatible con Runalyze. */
 fun syncHealth(items:List<Triple<String,String,String>>, progress:(String)->Unit):Totals { val t=Totals(); items.forEachIndexed { i,(endpoint,date,payload)-> val key="health|$endpoint|$date"; progress("Salud ${i+1}/${items.size}..."); if(store.isSynced(key)){t.skipped++}else try { val (sent,duplicate)=api.uploadHealth(endpoint,payload); if(sent)t.sent++ else if(duplicate)t.skipped++; store.markSynced(key) } catch(e:Exception){t.errors++; progress("❌ $date | $endpoint | ${e.message} | Payload: $payload")}}; return t }
}
