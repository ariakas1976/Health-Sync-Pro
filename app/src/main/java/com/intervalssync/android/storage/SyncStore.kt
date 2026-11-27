package com.intervalssync.android.storage
import android.content.Context
class SyncStore(context:Context){ private val p=context.getSharedPreferences("synced_items",Context.MODE_PRIVATE); fun isSynced(key:String)=p.getBoolean(key,false); fun markSynced(key:String)=p.edit().putBoolean(key,true).apply() }
