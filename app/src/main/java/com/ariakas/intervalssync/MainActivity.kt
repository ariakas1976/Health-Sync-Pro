package com.ariakas.intervalssync
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ariakas.intervalssync.databinding.ActivityMainBinding
import com.ariakas.intervalssync.model.Keys
import com.ariakas.intervalssync.network.*
import com.ariakas.intervalssync.storage.*
import com.ariakas.intervalssync.sync.SyncManager
import kotlin.concurrent.thread
class MainActivity:AppCompatActivity(){private lateinit var b:ActivityMainBinding;private lateinit var prefs:Prefs
 override fun onCreate(s:Bundle?){super.onCreate(s);b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);prefs=Prefs(this);fill(prefs.load());b.save.setOnClickListener{prefs.save(read());say("✅ Claves guardadas")};b.test.setOnClickListener{work{testAll(read())}};b.sync.setOnClickListener{work{val k=read();prefs.save(k);val (a,h)=SyncManager(k,SyncStore(this)){say(it,true)}.run();say("Actividades: enviadas ${a.sent}, omitidas ${a.skipped}, errores ${a.errors}
Salud: enviadas ${h.sent}, omitidas ${h.skipped}, errores ${h.errors}",true)}}}
 private fun read()=Keys(b.intervals.text.toString().trim(),b.runalyze.text.toString().trim(),b.clientId.text.toString().trim(),b.clientSecret.text.toString().trim(),b.refreshToken.text.toString().trim(),(b.days.text.toString().toIntOrNull()?:14).coerceIn(1,90))
 private fun fill(k:Keys){b.intervals.setText(k.intervals);b.runalyze.setText(k.runalyze);b.clientId.setText(k.clientId);b.clientSecret.setText(k.clientSecret);b.refreshToken.setText(k.refreshToken);b.days.setText(k.days.toString())}
 private fun testAll(k:Keys){try{IntervalsApi(k.intervals).test();say("✅ Intervals conectado",true)}catch(e:Exception){say("❌ Intervals falla: ${e.message}",true)};try{StravaApi(k).accessToken();say("✅ Strava conectado",true)}catch(e:Exception){say("❌ Strava falla: ${e.message}",true)};try{RunalyzeApi(k.runalyze).test();say("✅ Runalyze conectado",true)}catch(e:Exception){say("❌ Runalyze falla: ${e.message}",true)}}
 private fun work(block:()->Unit){b.test.isEnabled=false;b.sync.isEnabled=false;say("Trabajando…");thread{try{block()}catch(e:Exception){say("❌ ${e.javaClass.simpleName}: ${e.message}",true)}finally{runOnUiThread{b.test.isEnabled=true;b.sync.isEnabled=true}}}}
 private fun say(t:String,append:Boolean=false)=runOnUiThread{if(append)b.status.append("$t
")else b.status.text=t}
}
