package com.ariakas.intervalssync.network
import com.ariakas.intervalssync.model.HttpFailure
class RunalyzeApi(private val token:String){
 private val headers=mapOf("token" to token,"Accept" to "application/json")
 fun test(){val r=Http.call("Runalyze","https://runalyze.com/api/v1/activities/uploads/1",headers=headers);if(r.code==401||r.code==403)throw HttpFailure("Runalyze","activities/uploads/1",r.code,r.text)}
 fun uploadActivity(file:ByteArray,title:String){val boundary="----IntervalsSync${System.currentTimeMillis()}";val out=java.io.ByteArrayOutputStream();fun s(v:String){out.write(v.toByteArray())};s("--$boundary
Content-Disposition: form-data; name="title"

$title
");s("--$boundary
Content-Disposition: form-data; name="file"; filename="activity.fit"
Content-Type: application/octet-stream

");out.write(file);s("
--$boundary--
");val r=Http.call("Runalyze","https://runalyze.com/api/v1/activities/uploads","POST",headers,out.toByteArray(),"multipart/form-data; boundary=$boundary");Http.requireSuccess("Runalyze","activities/uploads",r,"FIT binary (${file.size} bytes)")}
 fun postHealth(endpoint:String,payload:String):Boolean{val r=Http.call("Runalyze","https://runalyze.com/api/v1/$endpoint","POST",headers,payload.toByteArray(),"application/json");if(r.code in 200..299)return false;if(r.code==422&&r.text.contains("duplicate",true))return true;throw HttpFailure("Runalyze",endpoint,r.code,r.text,payload)}
}
