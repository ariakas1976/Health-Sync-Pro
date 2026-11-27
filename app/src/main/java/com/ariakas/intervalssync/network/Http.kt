package com.ariakas.intervalssync.network
import com.ariakas.intervalssync.model.HttpFailure
import java.net.HttpURLConnection
import java.net.URL

data class HttpResult(val code:Int,val bytes:ByteArray,val message:String){val text:String get()=String(bytes)}
object Http {
 fun call(service:String,url:String,method:String="GET",headers:Map<String,String> = emptyMap(),body:ByteArray?=null,contentType:String?=null):HttpResult{
  val c=URL(url).openConnection() as HttpURLConnection
  try{c.requestMethod=method;c.connectTimeout=20000;c.readTimeout=60000;headers.forEach{(k,v)->c.setRequestProperty(k,v)};if(contentType!=null)c.setRequestProperty("Content-Type",contentType);if(body!=null){c.doOutput=true;c.outputStream.use{it.write(body)}};val code=c.responseCode;val bytes=(if(code in 200..299)c.inputStream else c.errorStream)?.use{it.readBytes()}?:ByteArray(0);return HttpResult(code,bytes,c.responseMessage.orEmpty())}finally{c.disconnect()}
 }
 fun requireSuccess(service:String,endpoint:String,r:HttpResult,payload:String?=null):HttpResult{if(r.code !in 200..299)throw HttpFailure(service,endpoint,r.code,r.text.take(1200),payload);return r}
}
