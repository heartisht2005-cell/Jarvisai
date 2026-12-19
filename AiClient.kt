package com.jarvis.ai
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AiClient {
 suspend fun ask(key: String, prompt: String, history: List<Pair<String,String>>): String = withContext(Dispatchers.IO) {
  require(key.isNotBlank()) { "Add your API key in Settings first." }
  val c = URL("https://api.openai.com/v1/chat/completions").openConnection() as HttpURLConnection
  c.requestMethod = "POST"; c.connectTimeout = 20000; c.readTimeout = 60000; c.doOutput = true
  c.setRequestProperty("Authorization", "Bearer $key"); c.setRequestProperty("Content-Type", "application/json")
  try {
   val msgs = JSONArray().put(JSONObject().put("role","system").put("content","You are JARVIS, a helpful, calm, concise personal AI assistant."))
   history.takeLast(10).forEach { (role, text) -> msgs.put(JSONObject().put("role",role).put("content",text)) }
   msgs.put(JSONObject().put("role","user").put("content",prompt))
   val body = JSONObject().put("model","gpt-4o-mini").put("messages",msgs).put("temperature",0.7)
   c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
   val code = c.responseCode; val stream = if (code in 200..299) c.inputStream else c.errorStream
   val raw = stream.bufferedReader().use { it.readText() }
   if (code !in 200..299) throw IllegalStateException(
    try { JSONObject(raw).optJSONObject("error")?.optString("message") ?: "HTTP $code" } catch (_:Exception) { "HTTP $code" })
   JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim()
  } finally { c.disconnect() }
 }
}
