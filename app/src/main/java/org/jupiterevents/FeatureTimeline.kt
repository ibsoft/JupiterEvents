package org.jupiterevents

import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.jupiterevents.core.*
import java.time.*
import java.time.format.DateTimeFormatter
import kotlin.math.*

@Composable internal fun FeatureTimeline(start:Instant,end:Instant,time:Instant,site:Site,onTime:(Instant)->Unit){
 val context=LocalContext.current;val prefs=context.getSharedPreferences("features",0)
 var editor by remember{mutableStateOf(false)};var revision by remember{mutableIntStateOf(0)}
 val features=remember(revision){listOf("GRS","Oval BA").mapNotNull{name->runCatching{FeatureReference(name,prefs.getString(name+"lon","")!!.toDouble(),Instant.parse(prefs.getString("epoch","")!!),prefs.getString(name+"drift","0")!!.toDouble())}.getOrNull()}}
 var transits by remember{mutableStateOf<List<Pair<FeatureReference,List<Instant>>>>(emptyList())}
 LaunchedEffect(features,start,end){transits=withContext(Dispatchers.Default){features.map{it to science.featureTransits(it,start,end)}}}
 val c=MaterialTheme.colorScheme;val span=Duration.between(start,end).seconds.toDouble()
 Panel(L("GRS / OVAL BA TRANSITS","ΔΙΕΛΕΥΣΕΙΣ GRS / OVAL BA")){
  if(features.isEmpty())Text(L("Set a dated System II longitude to calculate local transit markers. No current longitude is assumed.","Ορίστε χρονολογημένο μήκος Συστήματος II για υπολογισμό διελεύσεων. Δεν υποθέτουμε σημερινό μήκος."))
  else{
   Canvas(Modifier.fillMaxWidth().height((features.size*38+28).dp).pointerInput(transits){detectTapGestures{p->val row=(p.y/38.dp.toPx()).toInt();val left=65.dp.toPx();val instant=start.plusSeconds((((p.x-left)/(size.width-left)).coerceIn(0f,1f)*span).toLong());transits.getOrNull(row)?.second?.minByOrNull{abs(Duration.between(it,instant).seconds)}?.let{onTime(it)}}}){
    val left=65.dp.toPx();val right=size.width-3.dp.toPx();fun x(t:Instant)=left+(Duration.between(start,t).seconds/span*(right-left)).toFloat()
    val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{color=c.onSurface.toArgb();textSize=10.dp.toPx()}
    transits.forEachIndexed{i,p->val y=(i*38+18).dp.toPx();drawContext.canvas.nativeCanvas.drawText(p.first.name,0f,y,paint);drawLine(c.outlineVariant,Offset(left,y),Offset(right,y));p.second.forEach{t->drawLine(c.primary,Offset(x(t),y-9.dp.toPx()),Offset(x(t),y+9.dp.toPx()),3.dp.toPx())}}
    drawLine(c.secondary,Offset(x(time),0f),Offset(x(time),(features.size*38).dp.toPx()))
    (0..4).forEach{i->val t=start.plusSeconds((span*i/4).toLong());paint.textAlign=when(i){0->android.graphics.Paint.Align.LEFT;4->android.graphics.Paint.Align.RIGHT;else->android.graphics.Paint.Align.CENTER};drawContext.canvas.nativeCanvas.drawText(t.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm")),x(t),size.height-5.dp.toPx(),paint)}
   }
   transits.forEach{(feature,times)->Text(feature.name+" · "+times.joinToString(" / "){it.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm"))});Text(L("Reference UTC: ","Αναφορά UTC: ")+feature.epoch.toString()+" · ${feature.driftDegreesPerDay}°/day",style=MaterialTheme.typography.labelSmall)}
   Text(L("Model transits from your dated longitude and linear drift. Update references as clouds evolve; these are not official catalogue events.","Μοντελοποιημένες διελεύσεις από το μήκος και τη γραμμική ολίσθησή σας. Ενημερώνετε τις αναφορές καθώς αλλάζουν τα νέφη· δεν είναι επίσημα γεγονότα καταλόγου."),style=MaterialTheme.typography.bodySmall)
  }
  OutlinedButton(onClick={editor=true}){Text(L("Set feature longitudes","Ορισμός μηκών χαρακτηριστικών"))}
 }
 if(editor){
  var epoch by remember{mutableStateOf(prefs.getString("epoch",time.toString())!!)}
  var grs by remember{mutableStateOf(prefs.getString("GRSlon","")!!)};var ba by remember{mutableStateOf(prefs.getString("Oval BAlon","")!!)}
  var grsDrift by remember{mutableStateOf(prefs.getString("GRSdrift","0")!!)};var baDrift by remember{mutableStateOf(prefs.getString("Oval BAdrift","0")!!)}
  fun valid(v:String,d:String)=v.isBlank()||(v.toDoubleOrNull()?.let{it.isFinite()&&it>=0&&it<360}==true&&d.toDoubleOrNull()?.let{it.isFinite()&&abs(it)<=20}==true)
  val valid=runCatching{Instant.parse(epoch)}.isSuccess&&valid(grs,grsDrift)&&valid(ba,baDrift)
  AlertDialog(onDismissRequest={editor=false},title={Text(L("Dated feature reference","Χρονολογημένη αναφορά χαρακτηριστικού"))},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text(L("West longitude in System II, 0–360°. Leave blank to disable. Drift is degrees per day; positive westward. Zero assumes no drift.","Δυτικό μήκος Συστήματος II, 0–360°. Κενό για απενεργοποίηση. Ολίσθηση σε μοίρες/ημέρα· θετική προς δυσμάς. Μηδέν σημαίνει χωρίς ολίσθηση."),style=MaterialTheme.typography.bodySmall)
   Field(L("Reference UTC","Αναφορά UTC"),epoch){epoch=it}
   Field("GRS · II °",grs){grs=it};Field("GRS · °/day",grsDrift){grsDrift=it}
   Field("Oval BA · II °",ba){ba=it};Field("Oval BA · °/day",baDrift){baDrift=it}
  }},confirmButton={TextButton(enabled=valid,onClick={prefs.edit().putString("epoch",epoch).putString("GRSlon",grs).putString("GRSdrift",grsDrift).putString("Oval BAlon",ba).putString("Oval BAdrift",baDrift).apply();revision++;editor=false;AppFeedback.show(context,"Feature references saved.","Οι αναφορές χαρακτηριστικών αποθηκεύτηκαν.")}){Text(L("Save","Αποθήκευση"))}},dismissButton={TextButton(onClick={editor=false}){Text(L("Cancel","Ακύρωση"))}})
 }
}
