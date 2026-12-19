package com.irontrack.app
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.LocalDate

private data class Ex(val en:String,val fa:String,val sets:String)
private data class Day(val en:String,val fa:String,val ex:List<Ex>)
private val plan=listOf(
 Day("Chest & Triceps","سینه و پشت بازو",listOf(Ex("Bench Press","پرس سینه هالتر","4 × 6–10"),Ex("Incline Dumbbell Press","پرس بالا سینه دمبل","3 × 8–12"),Ex("Cable Fly","قفسه سیم‌کش","3 × 12–15"),Ex("Triceps Pushdown","پشت بازو سیم‌کش","3 × 10–12"))),
 Day("Back & Biceps","پشت و جلو بازو",listOf(Ex("Lat Pulldown","لت سیم‌کش","4 × 8–12"),Ex("Barbell Row","زیر بغل هالتر","3 × 6–10"),Ex("Cable Row","قایقی","3 × 10–12"),Ex("Dumbbell Curl","جلو بازو دمبل","3 × 10–12"))),
 Day("Legs & Abs","پا و شکم",listOf(Ex("Squat","اسکوات","4 × 6–10"),Ex("Romanian Deadlift","ددلیفت رومانیایی","3 × 8–10"),Ex("Leg Press","پرس پا","3 × 10–12"),Ex("Leg Curl","پشت پا دستگاه","3 × 10–12"))),
 Day("Shoulders & Arms","سرشانه و بازو",listOf(Ex("Overhead Press","پرس سرشانه","4 × 6–10"),Ex("Lateral Raise","نشر جانب","3 × 12–15"),Ex("Rear Delt Fly","نشر خم","3 × 12–15"),Ex("EZ Curl","جلو بازو EZ","3 × 8–12")))
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{IronApp(getSharedPreferences("iron_track",Context.MODE_PRIVATE))}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun IronApp(p:android.content.SharedPreferences){
 var fa by remember{mutableStateOf(p.getBoolean("fa",true))};var tab by remember{mutableIntStateOf(0)};var day by remember{mutableIntStateOf(0)}
 var done by remember { mutableStateOf<Set<String>>(p.getStringSet("done", emptySet())?.toSet() ?: emptySet()) }; var sessions by remember { mutableStateOf<Set<String>>(p.getStringSet("sessions", emptySet())?.toSet() ?: emptySet()) }; var weights by remember { mutableStateOf<List<String>>(p.getStringSet("weights", emptySet())?.toList()?.sorted() ?: emptyList()) }
 var weight by remember{mutableStateOf("")};var rest by remember{mutableIntStateOf(90)};var left by remember{mutableIntStateOf(90)};var running by remember{mutableStateOf(false)}
 LaunchedEffect(running,left){if(running&&left>0){delay(1000);left--}else if(left==0)running=false}
 val green=Color(0xFFB7F36B);val bg=Color(0xFF0B0D0B);val panel=Color(0xFF171B17);val muted=Color(0xFF9AA397);val total=plan.sumOf{it.ex.size}
 fun tr(a:String,b:String)=if(fa)a else b
 MaterialTheme(colorScheme=darkColorScheme(primary=green,onPrimary=Color.Black,background=bg,surface=panel,onSurface=Color.White,onSurfaceVariant=muted,surfaceVariant=Color(0xFF252D24))){
 Scaffold(containerColor = bg, topBar = { TopAppBar(title = { Column { Text("IRON TRACK", fontWeight = FontWeight.Black); Text(tr("تمرین هوشمند · پیشرفت واقعی", "TRAIN SMART · GET STRONGER"), style = MaterialTheme.typography.labelSmall, color = muted) } }, actions = { TextButton(onClick = { fa = !fa; p.edit().putBoolean("fa", fa).apply() }) { Text(if (fa) "EN" else "فا") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = bg)) }, bottomBar = { NavigationBar(containerColor = panel) { NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Text("▣") }, label = { Text(tr("تمرین", "Train")) }); NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Text("▥") }, label = { Text(tr("آمار و تحلیل", "Insights")) }) } }) { padding ->
 if(tab==0) LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 item{Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text(tr("وقت قوی‌تر شدنه","TIME TO GET STRONGER"),color=green,fontWeight=FontWeight.Bold);Text(tr("برنامه هفتگی تو","YOUR WEEKLY PLAN"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Black);Text("${done.size} / $total  "+tr("حرکت تکمیل‌شده","EXERCISES DONE"),style=MaterialTheme.typography.titleLarge);LinearProgressIndicator(progress={done.size.toFloat()/total},modifier=Modifier.fillMaxWidth().height(8.dp));Text(tr("جلسه‌های ثبت‌شده: ","Saved workouts: ")+sessions.size,color=muted)}}}
 item{Text(tr("انتخاب جلسه","WORKOUT SPLIT"),fontWeight=FontWeight.Bold)}
 item{Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){plan.forEachIndexed{i,d->FilterChip(selected=day==i,onClick={day=i},label={Text(tr("روز ","DAY ")+(i+1))},shape=RoundedCornerShape(12.dp))}}}
 item{Text(if(fa)plan[day].fa else plan[day].en,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)}
 items(plan[day].ex){e->val key="$day-${e.en}";val c=key in done;Card(shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=if(c)Color(0xFF202B1B) else panel)){Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically){Checkbox(checked=c,onCheckedChange={v->done=if(v)done+key else done-key;p.edit().putStringSet("done",done).apply()},colors=CheckboxDefaults.colors(checkedColor=green));Column(Modifier.weight(1f)){Text(if(fa)e.fa else e.en,fontWeight=FontWeight.SemiBold);Text(e.sets,color=muted,style=MaterialTheme.typography.bodySmall)}}}}
 item { Button(onClick = { val sessionKey = "${LocalDate.now()}-$day"; sessions = sessions + sessionKey; p.edit().putStringSet("sessions", sessions).apply() }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = Color.Black)) { Text(tr("ثبت پایان جلسه", "SAVE WORKOUT"), fontWeight = FontWeight.Black) } }
 item{Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(17.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){Text(tr("تایمر استراحت","REST TIMER"),color=green,fontWeight=FontWeight.Bold);Text("%02d:%02d".format(left/60,left%60),style=MaterialTheme.typography.displayMedium);Row{listOf(60,90,120).forEach{s->OutlinedButton(onClick={rest=s;left=s;running=false}){Text("${s}s")}}};Row{Button(onClick={if(left==0)left=rest;running=!running}){Text(if(running)tr("توقف","Pause") else tr("شروع","Start"))};OutlinedButton(onClick={running=false;left=rest}){Text(tr("بازنشانی","Reset"))}}}}}
 }else LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 item{Text(tr("داشبورد عملکرد","PERFORMANCE DASHBOARD"),color=green,fontWeight=FontWeight.Bold);Text(tr("آمار و تحلیل","Stats & Insights"),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Black)}
 item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric(tr("جلسه‌ها","Sessions"),sessions.size.toString(),Modifier.weight(1f));Metric(tr("حرکت‌ها","Exercises"),"${done.size}/$total",Modifier.weight(1f))}}
 item{Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(tr("پیشرفت برنامه","PROGRAM PROGRESS"),color=green,fontWeight=FontWeight.Bold);Text("${done.size*100/total}%",style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Black);LinearProgressIndicator(progress={done.size.toFloat()/total},modifier=Modifier.fillMaxWidth().height(8.dp));Text(tr("با تکمیل حرکت‌ها و ثبت جلسات، آمار به‌روز می‌شود.","Check off exercises and save workouts to update stats."),color=muted)}}}
 item { Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = panel)) { Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(tr("ثبت وزن بدن", "BODY WEIGHT LOG"), color = green, fontWeight = FontWeight.Bold); OutlinedTextField(value = weight, onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, label = { Text(tr("وزن (کیلوگرم)", "Weight (kg)")) }, modifier = Modifier.fillMaxWidth(), singleLine = true); Button(onClick = { val n = weight.replace(',', '.').toFloatOrNull(); if (n != null && n in 30f..300f) { weights = (weights + "${LocalDate.now()}|$n").distinct().sorted(); p.edit().putStringSet("weights", weights.toSet()).apply(); weight = "" } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = Color.Black)) { Text(tr("ذخیره وزن", "SAVE WEIGHT")) }; val nums = weights.mapNotNull { it.substringAfter("|", "").toFloatOrNull() }; if (nums.size > 1) Text(tr("تغییر از اولین ثبت: ", "Change since first log: ") + "%+.1f kg".format(nums.last() - nums.first()), color = green, fontWeight = FontWeight.Bold) } } }
 item{Text(tr("سوابق وزن","WEIGHT HISTORY"),fontWeight=FontWeight.Bold)}
 if(weights.isEmpty())item{Text(tr("هنوز وزنی ثبت نکردی.","No weigh-ins yet."),color=muted)}else items(weights.sortedDescending().take(10)){w->Card(shape=RoundedCornerShape(14.dp),colors=CardDefaults.cardColors(containerColor=panel)){Row(Modifier.fillMaxWidth().padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(w.substringBefore("|"),color=muted);Text(w.substringAfter("|")+" kg",color=green,fontWeight=FontWeight.Bold)}}}
 item{Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF202B1B)),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(16.dp)){Text(tr("تحلیل فعلی","CURRENT INSIGHT"),color=green,fontWeight=FontWeight.Bold);Text(if(sessions.isEmpty())tr("اولین جلسه‌ات را ثبت کن تا روند تمرینت تحلیل شود.","Save your first workout to start tracking consistency.") else tr("وزن و جلساتت را منظم ثبت کن تا روند پیشرفتت را ببینی.","Log body weight and workouts regularly to track progress."),color=Color.White)}}}
 }
}}
}
@Composable private fun Metric(label:String,value:String,modifier:Modifier){Card(modifier=modifier,shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF171B17))){Column(Modifier.padding(16.dp)){Text(label,color=Color(0xFF9AA397));Text(value,color=Color(0xFFB7F36B),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Black)}}}
