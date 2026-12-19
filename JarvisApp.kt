package com.jarvis.ai.ui
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.ai.AiClient
import com.jarvis.ai.SecureKeyStore
import kotlinx.coroutines.launch
import java.util.Locale

private val bg = Color(0xFF080D17)
private val panel = Color(0xFF121D2C)
private val cyan = Color(0xFF39DDF2)
private data class Line(val fromUser: Boolean, val text: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun JarvisApp() {
 val ctx = LocalContext.current
 val store = remember { SecureKeyStore(ctx) }
 var apiKey by remember { mutableStateOf(store.read()) }
 var settings by remember { mutableStateOf(false) }
 var draft by remember { mutableStateOf("") }
 var busy by remember { mutableStateOf(false) }
 var status by remember { mutableStateOf("SYSTEM ONLINE") }
 val chat = remember { mutableStateListOf(Line(false,"Good day. JARVIS systems are ready. How may I assist?")) }
 val scope = rememberCoroutineScope()
 val tts = remember { TextToSpeech(ctx) {} }
 DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
 val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
  draft = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: draft
 }
 MaterialTheme(colorScheme = darkColorScheme(primary=cyan, background=bg, surface=panel, onSurface=Color.White)) {
  Scaffold(containerColor=bg, topBar={
   TopAppBar(title={ Column {
    Text("J.A.R.V.I.S",color=cyan,fontWeight=FontWeight.Bold,letterSpacing=3.sp)
    Text(status,color=Color(0xFF83A8B5),fontSize=10.sp,letterSpacing=2.sp)
   } }, actions={ IconButton(onClick={settings=true}) { Icon(Icons.Default.Settings,"Settings",tint=cyan) } },
    colors=TopAppBarDefaults.topAppBarColors(containerColor=bg))
  }) { pad ->
   Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
    Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth()) {
     Column(Modifier.padding(18.dp)) {
      Text("PERSONAL AI ASSISTANT",color=Color(0xFF8BA7B8),fontSize=11.sp)
      Spacer(Modifier.height(8.dp)); Text("At your service.",color=Color.White,fontSize=25.sp,fontWeight=FontWeight.SemiBold)
      Spacer(Modifier.height(8.dp)); Text("Chat, ask questions, or use voice input.",color=Color(0xFFB8C8D4),fontSize=13.sp)
     }
    }
    Spacer(Modifier.height(14.dp)); Text("CONVERSATION",color=cyan,fontSize=11.sp,letterSpacing=2.sp)
    Spacer(Modifier.height(8.dp))
    LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
     items(chat) { line ->
      Row(Modifier.fillMaxWidth(),horizontalArrangement=if(line.fromUser) Arrangement.End else Arrangement.Start) {
       Surface(color=if(line.fromUser) Color(0xFF123746) else panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.widthIn(max=310.dp)) {
        Text(line.text,Modifier.padding(13.dp),color=Color.White,fontSize=14.sp)
       }
      }
     }
     if(busy) item { Text("JARVIS is thinking…",color=cyan,fontSize=12.sp) }
    }
    Row(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
     Box(Modifier.weight(1f).padding(horizontal=8.dp)) {
      if(draft.isEmpty()) Text("Message JARVIS…",color=Color.Gray)
      BasicTextField(draft,{draft=it},Modifier.fillMaxWidth(),textStyle=androidx.compose.ui.text.TextStyle(color=Color.White,fontSize=14.sp),maxLines=4)
     }
     IconButton(onClick={
      val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
       putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
       putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault())
       putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak to JARVIS")
      }
      try { voice.launch(i) } catch (_:Exception) { status="VOICE INPUT UNAVAILABLE" }
     }) { Icon(Icons.Default.Mic,"Voice input",tint=cyan) }
     IconButton(enabled=!busy && draft.isNotBlank(),onClick={
      val q=draft.trim(); draft=""; chat.add(Line(true,q)); busy=true; status="PROCESSING"
      scope.launch {
       try {
        val hist=chat.dropLast(1).takeLast(10).map { (if(it.fromUser) "user" else "assistant") to it.text }
        val answer=AiClient.ask(apiKey,q,hist); chat.add(Line(false,answer))
        tts.language=Locale.getDefault(); tts.speak(answer,TextToSpeech.QUEUE_FLUSH,null,"jarvis-answer")
        status="SYSTEM ONLINE"
       } catch(e:Exception) { chat.add(Line(false,e.message ?: "Something went wrong.")); status="CHECK SETTINGS" }
       finally { busy=false }
      }
     }) { Icon(Icons.Default.Send,"Send",tint=cyan) }
    }
    Spacer(Modifier.height(6.dp)); Text("Voice input opens your phone's speech service when tapped.",color=Color(0xFF718898),fontSize=10.sp)
   }
  }
  if(settings) {
   var keyDraft by remember { mutableStateOf(apiKey) }
   AlertDialog(onDismissRequest={settings=false},title={Text("JARVIS Settings")},
    text={ Column {
     Text("OpenAI API key"); Spacer(Modifier.height(8.dp))
     OutlinedTextField(keyDraft,{keyDraft=it},placeholder={Text("Paste your API key")},singleLine=true)
     Spacer(Modifier.height(8.dp)); Text("Stored encrypted on this device. Never put your key in GitHub.",fontSize=11.sp,color=Color.Gray)
    } },
    confirmButton={TextButton(onClick={store.save(keyDraft);apiKey=keyDraft;settings=false}){Text("Save")}},
    dismissButton={TextButton(onClick={settings=false}){Text("Cancel")}})
  }
 }
}
