package com.ariakas.intervalssync.network
import com.ariakas.intervalssync.model.HttpFailure
import com.ariakas.intervalssync.model.Keys
import org.json.JSONObject
import java.net.URLEncoder
class StravaApi(private val k:Keys){
 fun accessToken():String{val body="client_id=${enc(k.clientId)}&client_secret=${enc(k.clientSecret)}&refresh_token=${enc(k.refreshToken)}&grant_type=refresh_token".toByteArray();val r=Http.call("Strava","https://www.strava.com/oauth/token","POST",body=body,contentType="application/x-www-form-urlencoded");Http.requireSuccess("Strava","oauth/token",r,String(body));return JSONObject(r.text).getString("access_token")}
 fun upload(token:String,file:ByteArray,title:String){val boundary="----IntervalsSync${System.currentTimeMillis()}";val b=multipart(boundary,file,title);val r=Http.call("Strava","https://www.strava.com/api/v3/uploads","POST",mapOf("Authorization" to "Bearer $token","Accept" to "application/json"),b,"multipart/form-data; boundary=$boundary");Http.requireSuccess("Strava","api/v3/uploads",r,"FIT binary (${file.size} bytes)")}
 private fun enc(v:String)=URLEncoder.encode(v,"UTF-8")
 private fun multipart(boundary:String,file:ByteArray,title:String):ByteArray{val out=java.io.ByteArrayOutputStream();fun s(v:String){out.write(v.toByteArray())};s("--$boundary
Content-Disposition: form-data; name="data_type"

fit
");s("--$boundary
Content-Disposition: form-data; name="name"

$title
");s("--$boundary
Content-Disposition: form-data; name="file"; filename="activity.fit"
Content-Type: application/octet-stream

");out.write(file);s("
--$boundary--
");return out.toByteArray()}
}
