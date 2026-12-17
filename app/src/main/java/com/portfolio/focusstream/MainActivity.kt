package com.portfolio.focusstream
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.delay
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF176D65),surface=Color(0xFFF3F7F5))){InboxScreen{startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))}}}}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun InboxScreen(openSettings:()->Unit,vm:InboxViewModel=viewModel()){
 val notices by vm.items.collectAsStateWithLifecycle();val enabled by vm.enabled.collectAsStateWithLifecycle();val summary by vm.summary.collectAsStateWithLifecycle();val busy by vm.busy.collectAsStateWithLifecycle()
 var filter by remember{mutableStateOf("All")};var endpoint by remember{mutableStateOf("http://10.0.2.2:8787")};var token by remember{mutableStateOf("")};var confirm by remember{mutableStateOf(false)}
 LaunchedEffect(Unit){while(true){vm.refresh();delay(1500)}}
 if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text("Summarise categories?")},text={Text("Only aggregate category counts are sent to the configured provider. Message text remains on the device.")},confirmButton={TextButton(onClick={confirm=false;vm.summarise(endpoint,token)}){Text("Send counts")}},dismissButton={TextButton(onClick={confirm=false}){Text("Cancel")}})
 Scaffold(topBar={TopAppBar(title={Text("Focus Stream")})}){padding->
 LazyColumn(modifier=Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 item{Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF12393D))){Column(Modifier.fillMaxWidth().padding(20.dp)){Text("NOTIFICATION OVERVIEW",color=Color(0xFFB5E4D8));Text("${notices.size} captured · ${notices.count{it.category=="Priority"}} priority",color=Color.White,style=MaterialTheme.typography.headlineSmall);Text("Local classification · private by default",color=Color.White)}}}
 item{Card{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Capture notifications");Switch(checked=enabled,onCheckedChange=vm::enable)};Text("Grant Android notification access separately. Capture begins only when enabled. Disable or revoke access any time.");OutlinedButton(onClick=openSettings){Text("Manage Android access")};OutlinedButton(onClick=vm::clear){Text("Clear local inbox")}}}}
 item{Text("Filter",style=MaterialTheme.typography.titleMedium);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("All","Priority","Planning").forEach{v->FilterChip(selected=filter==v,onClick={filter=v},label={Text(v)})}};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Updates","Promotions","General").forEach{v->FilterChip(selected=filter==v,onClick={filter=v},label={Text(v)})}}}
 items(notices.filter{filter=="All"||it.category==filter},key={it.key}){n->Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(15.dp)){Text(n.category,color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.labelMedium);Text(n.title.ifBlank{n.source},style=MaterialTheme.typography.titleMedium);Text(n.text);Text(n.source,style=MaterialTheme.typography.labelSmall)}}}
 item{Card{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text("Optional AI summary",style=MaterialTheme.typography.titleMedium);OutlinedTextField(endpoint,{endpoint=it},label={Text("Model bridge URL")},singleLine=true);OutlinedTextField(token,{token=it},label={Text("Optional access token")},visualTransformation=PasswordVisualTransformation(),singleLine=true);Button(onClick={confirm=true},enabled=!busy){Text(if(busy)"Summarising…" else "Summarise category counts")};if(summary.isNotBlank())Text(summary)}}}
 }}
}
