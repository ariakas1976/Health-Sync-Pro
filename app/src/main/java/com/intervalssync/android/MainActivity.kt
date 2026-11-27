package com.intervalssync.android

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.intervalssync.android.databinding.ActivityMainBinding
import com.intervalssync.android.network.ApiClient
import com.intervalssync.android.storage.Keys
import com.intervalssync.android.storage.Prefs
import com.intervalssync.android.storage.SyncStore
import kotlin.concurrent.thread

class MainActivity:AppCompatActivity(){
 private lateinit var b:ActivityMainBinding; private lateinit var prefs:Prefs
 override fun onCreate(s:Bundle?){super.onCreate(s); b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);prefs=Prefs(this);fill(prefs.load());b.btnSave.setOnClickListener{prefs.save(read());log("✅ Claves guardadas")};b.btnTest.setOnClickListener{test()};b.btnSync.setOnClickListener{log("ℹ️ No se inició la sincronización: configure una fuente de actividades/salud. Consulte README.md.")}}
 private fun read()=Keys(b.etIntervals.text.toString().trim(),b.etRunalyze.text.toString().trim(),b.etClientId.text.toString().trim(),b.etClientSecret.text.toString().trim(),b.etRefreshToken.text.toString().trim())
 private fun fill(k:Keys){b.etIntervals.setText(k.intervals);b.etRunalyze.setText(k.runalyze);b.etClientId.setText(k.clientId);b.etClientSecret.setText(k.clientSecret);b.etRefreshToken.setText(k.refreshToken)}
 private fun test(){prefs.save(read());b.btnTest.isEnabled=false;thread{val api=ApiClient(read());runTest("Intervals"){api.testIntervals()};runTest("Strava"){api.refreshStrava()};runTest("Runalyze"){api.testRunalyze()};runOnUiThread{b.btnTest.isEnabled=true}}}
 private fun runTest(service:String,block:()->Unit){try{block();log("✅ $service conectado")}catch(e:Exception){log("❌ $service error: ${e.message ?: e.javaClass.simpleName}")}}
 private fun log(s:String)=runOnUiThread{b.txtLog.append("$s
")}
}
