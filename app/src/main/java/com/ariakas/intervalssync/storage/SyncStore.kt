package com.ariakas.intervalssync.storage
import android.content.Context
class SyncStore(context:Context){private val p=context.getSharedPreferences("sync_state",Context.MODE_PRIVATE);fun isDone(k:String)=p.getBoolean(k,false);fun markDone(k:String)=p.edit().putBoolean(k,true).commit()}
