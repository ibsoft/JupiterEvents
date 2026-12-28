package org.jupiterevents

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.jupiterevents.core.*
import org.jupiterevents.core.Target
import java.time.*
import java.time.format.DateTimeFormatter
import kotlin.math.*

/** No WebView, website, downloaded scripts or network access: native first-page dashboard. */
@Composable internal fun NativeNight(time:Instant,site:Site,system:JovianSystem,meridians:CentralMeridians,onTime:(Instant)->Unit,onWeather:()->Unit){
 val context=LocalContext.current
 val red=LocalRed.current
 val night=forecastNight(time,site.zone)
 val start=night.first;val end=night.second;val span=Duration.between(start,end).seconds
 var playing by rememberSaveable{mutableStateOf(false)}
 var speed by rememberSaveable{mutableIntStateOf(1)}
 val latest by rememberUpdatedState(time)
 val onClock by rememberUpdatedState(onTime)
 LaunchedEffect(playing,speed,start){while(playing){delay(250);val next=latest.plusSeconds(300L*speed);if(next>=end){playing=false;onClock(end.minusSeconds(1))}else onClock(next)}}
 var data by remember{mutableStateOf<List<SkySample>>(emptyList())}
 var events by remember{mutableStateOf<List<CatalogueEvent>>(emptyList())}
 LaunchedEffect(start,end,site){
  data=withContext(Dispatchers.Default){(0..96).map{i->val t=start.plusSeconds(span*i/96);SkySample(t,science.position(t,site).altitude,science.position(t,site,Target.SUN).altitude)}}
  events=withContext(Dispatchers.IO){context.assets.open("events-2026-2030.tsv").bufferedReader().use{EventCatalogue.parse(it.lineSequence())}.filter{it.end>=start&&it.begin<end}}
 }
 val prefs=context.getSharedPreferences("weather",0);val fetched=prefs.getLong("fetched",0)
 val cacheKey="${site.latitude},${site.longitude},${site.elevation}"
 val weather=remember(cacheKey,fetched){runCatching{if(prefs.getString("key","")==cacheKey)WeatherData.parse(prefs.getString("json","")!!)else emptyList()}.getOrDefault(emptyList())}
 Panel(L("LOCAL NIGHT ANIMATION","ΤΟΠΙΚΗ ΚΙΝΗΣΗ ΤΗΣ ΝΥΧΤΑΣ")){
  Text(time.atZone(site.zone).format(DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm:ss xxx",java.util.Locale.forLanguageTag(LocalLanguage.current))),style=MaterialTheme.typography.titleMedium)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
   OutlinedButton(enabled=time>Instant.parse("2000-01-03T00:00:00Z"),onClick={playing=false;onTime(time.atZone(site.zone).minusDays(1).toInstant())}){Text("‹ 1 "+L("day","ημέρα"))}
   Button(onClick={playing=!playing}){Text(if(playing)L("Pause","Παύση")else L("Play","Αναπαραγωγή"))}
   OutlinedButton(enabled=time<Instant.parse("2050-12-20T00:00:00Z"),onClick={playing=false;onTime(time.atZone(site.zone).plusDays(1).toInstant())}){Text("1 "+L("day","ημέρα")+" ›")}
  }
  Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
   listOf(1,4,12).forEach{s->FilterChip(speed==s,{speed=s},label={Text("×$s")})}
   TextButton(onClick={playing=false;onTime(Instant.now())}){Text(L("Return to now","Επιστροφή στο τώρα"))}
  }
  Slider((Duration.between(start,time).seconds.toFloat()/span).coerceIn(0f,1f),{playing=false;onTime(start.plusSeconds((it*span).roundToLong()))},modifier=Modifier.semantics{contentDescription="Local night time slider"})
  Text(L("×1 = 20 simulated minutes per second · all charts share this clock","×1 = 20 λεπτά προσομοίωσης ανά δευτερόλεπτο · κοινό ρολόι για όλα τα διαγράμματα"),style=MaterialTheme.typography.labelSmall)
 }
 LocalGlobe(meridians.systemIII,red)
 if(weather.isNotEmpty())Text(L("Forecast retrieved ","Λήψη πρόγνωσης ")+Instant.ofEpochSecond(fetched).atZone(site.zone).format(DateTimeFormatter.ofPattern("dd/MM HH:mm xxx"))+if(Instant.now().epochSecond-fetched>21600)L(" · OLD CACHE (>6h)"," · ΠΑΛΙΑ ΑΠΟΘΗΚΕΥΣΗ (>6ω)")else "",style=MaterialTheme.typography.labelSmall)
 NativeAltitudeChart(data,weather,start,end,time,site,onSelect={playing=false;onTime(it)})
 OutlinedButton(onClick=onWeather){Text(L("Open / refresh weather","Άνοιγμα / ανανέωση καιρού"))}
 NativeEventTimeline(events,start,end,time,site,onSelect={playing=false;onTime(it)})
 FeatureTimeline(start,end,time,site){playing=false;onTime(it)}
 MoonSystem(system,red)
}

/** Orthographic historical-photo illustration. No generated cloud bands or inferred current GRS location. */
private class GlobeTexture(val pixels:IntArray,val width:Int,val height:Int){
 private val side=400
 private val latitude=IntArray(side*side){-1}
 private val longitude=DoubleArray(side*side)
 private val shade=DoubleArray(side*side)
 init {for(y in 0 until side)for(x in 0 until side){
  val xx=(x+.5-side/2)/(side*.47);val yy=-(y+.5-side/2)/(side*.47*POLAR_RATIO)
  val q=1-xx*xx-yy*yy
  if(q>=0){val i=y*side+x;val z=sqrt(q);latitude[i]=((.5-asin(yy)/Math.PI)*height).toInt().coerceIn(0,height-1);longitude[i]=atan2(xx,z)/(2*Math.PI);shade[i]=.32+.68*z.pow(.35)}
 }}
 fun render(cm:Double,red:Boolean):Bitmap{
  val out=IntArray(side*side)
  for(i in out.indices){val row=latitude[i];if(row<0)continue
   // West-positive longitude increases towards the right in a north-up Earth view.
   val u=((1-cm/360-longitude[i])%1+1)%1
   val c=pixels[row*width+(u*width).toInt().coerceIn(0,width-1)];val k=shade[i]
   val r=(c shr 16 and 255);val g=(c shr 8 and 255);val b=c and 255
   out[i]=if(red){val v=((r*.3+g*.59+b*.11)*k).toInt();android.graphics.Color.rgb(v,(v*.23).toInt(),(v*.18).toInt())}else android.graphics.Color.rgb((r*k).toInt(),(g*k).toInt(),(b*k).toInt())
  }
  return Bitmap.createBitmap(out,side,side,Bitmap.Config.ARGB_8888)
 }
}
@Composable private fun LocalGlobe(cm:Double,red:Boolean){
 val context=LocalContext.current
 var texture by remember{mutableStateOf<GlobeTexture?>(null)}
 var globe by remember{mutableStateOf<ImageBitmap?>(null)}
 LaunchedEffect(Unit){texture=withContext(Dispatchers.IO){val b=context.assets.open("jupiter-map-2019.png").use{BitmapFactory.decodeStream(it)};val pixels=IntArray(b.width*b.height);b.getPixels(pixels,0,b.width,0,0,b.width,b.height);GlobeTexture(pixels,b.width,b.height).also{b.recycle()}}}
 LaunchedEffect(texture,cm,red){val t=texture?:return@LaunchedEffect;globe=withContext(Dispatchers.Default){t.render(cm,red).asImageBitmap()}}
 globe?.let{Image(it,L("Locally rendered Jupiter globe","Τοπική απεικόνιση της σφαίρας του Δία"),Modifier.fillMaxWidth().aspectRatio(1f))}
 Text(L("Real Hubble map · 27 Jun 2019 · NASA/ESA/A. Simon/M. H. Wong. Historical clouds on an illustrative equatorial globe; not today's GRS position. Polar map gaps remain black.","Πραγματικός χάρτης Hubble · 27 Ιουν 2019 · NASA/ESA/A. Simon/M. H. Wong. Ιστορικά νέφη σε ενδεικτική ισημερινή σφαίρα· όχι σημερινή θέση GRS. Τα πολικά κενά παραμένουν μαύρα."),style=MaterialTheme.typography.labelSmall)
}

@Composable private fun NativeAltitudeChart(samples:List<SkySample>,weather:List<WeatherHour>,start:Instant,end:Instant,selected:Instant,site:Site,onSelect:(Instant)->Unit){
 val colors=MaterialTheme.colorScheme;val red=LocalRed.current
 val span=Duration.between(start,end).seconds.toDouble()
 val labels=listOf(L("High","Υψηλά"),L("Middle","Μέσα"),L("Low","Χαμηλά"),L("Humidity","Υγρασία"),L("Dew point","Σημείο δρόσου"),L("Wind","Άνεμος"),L("Jet stream","Αεροχείμαρρος"))
 val hours=weather.filter{it.time>=start.minusSeconds(3600)&&it.time<end}
 Panel(L("ALTITUDE & HOURLY CONDITIONS","ΥΨΟΣ ΚΑΙ ΩΡΙΑΙΕΣ ΣΥΝΘΗΚΕΣ")){
  Text(L("Tap the chart to change time · local time","Πατήστε το διάγραμμα για αλλαγή χρόνου · τοπική ώρα"),style=MaterialTheme.typography.bodySmall)
  Canvas(Modifier.fillMaxWidth().height(300.dp).semantics{contentDescription="Native altitude and hourly conditions chart"}.pointerInput(start,end){detectTapGestures{p->val left=64.dp.toPx();val f=((p.x-left)/(size.width-left)).coerceIn(0f,1f);onSelect(start.plusSeconds((f*span).roundToLong()))}}){
   val left=64.dp.toPx();val right=size.width-3.dp.toPx();val width=right-left
   val rowHeight=15.dp.toPx();val chartTop=119.dp.toPx();val bottom=size.height-26.dp.toPx()
   fun x(t:Instant)=left+(Duration.between(start,t).seconds/span*width).toFloat()
   fun y(a:Double)=bottom-((a+20)/110*(bottom-chartTop)).toFloat()
   val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=colors.onSurfaceVariant.toArgb();textSize=9.dp.toPx()}
   fun risk(r:Int)=if(red)colors.primary.copy(alpha=when(r){0->.3f;1->.6f;2->1f;else->.1f})else when(r){0->Color(0xFF53BDA8);1->Color(0xFFF2C869);2->Color(0xFFF07572);else->colors.outlineVariant}
   labels.forEachIndexed{i,label->
    val top=i*rowHeight
    drawContext.canvas.nativeCanvas.drawText(label,0f,top+11.dp.toPx(),paint)
    drawRect(colors.outlineVariant.copy(alpha=.2f),Offset(left,top),Size(width,rowHeight-2.dp.toPx()))
    hours.forEach{h->val value=when(i){0->h.high;1->h.middle;2->h.low;else->null};val tint=if(i<3){if(value==null)colors.outlineVariant else if(red)colors.primary.copy(alpha=(.12+.88*value/100).toFloat())else Color.White.copy(alpha=(.08+.82*value/100).toFloat())}else risk(when(i){3->humidityRisk(h.humidity);4->dewRisk(h.temperature,h.dewPoint);5->windRisk(h.wind?.times(.6),h.gust?.times(.75));else->jetRisk(h.jet250?:h.jet300)})
     val a=max(left,x(h.time));val b=min(right,x(h.time.plusSeconds(3600)));if(b>a)drawRect(tint,Offset(a,top),Size(b-a,rowHeight-2.dp.toPx()))
    }
   }
   for(a in listOf(-20.0,0.0,30.0,60.0,90.0)){drawLine(colors.outlineVariant,Offset(left,y(a)),Offset(right,y(a)));drawContext.canvas.nativeCanvas.drawText("${a.toInt()}°",28.dp.toPx(),y(a)+3.dp.toPx(),paint)}
   samples.zipWithNext().forEach{(a,b)->if(a.sunAltitude<=-12)drawRect(colors.secondary.copy(alpha=.09f),Offset(x(a.instant),chartTop),Size(x(b.instant)-x(a.instant),bottom-chartTop))}
   for(sun in listOf(false,true)){val path=Path();samples.forEachIndexed{i,s->val xx=x(s.instant);val yy=y((if(sun)s.sunAltitude else s.altitude).coerceIn(-20.0,90.0));if(i==0)path.moveTo(xx,yy)else path.lineTo(xx,yy)};drawPath(path,if(sun)colors.secondary else colors.primary,style=Stroke(2.dp.toPx(),pathEffect=if(sun)PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(),4.dp.toPx()))else null))}
   drawLine(colors.onSurface,Offset(x(selected),0f),Offset(x(selected),bottom),1.dp.toPx())
   (0..4).forEach{i->val t=start.plusSeconds((span*i/4).toLong());paint.textAlign=when(i){0->Paint.Align.LEFT;4->Paint.Align.RIGHT;else->Paint.Align.CENTER};drawContext.canvas.nativeCanvas.drawText(t.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm")),x(t),size.height-7.dp.toPx(),paint)}
  }
  Text(L("Jupiter — solid / Sun — dashed · airless degrees","Δίας — συνεχής / Ήλιος — διακεκομμένη · χωρίς διάθλαση"),style=MaterialTheme.typography.labelSmall)
  Text(L("Cloud layers at site · warning colours use humidity, dew margin, estimated 2 m wind and jet thresholds. Missing hours remain blank.","Στρώματα νεφών στην τοποθεσία · χρώματα προειδοποίησης για υγρασία, δρόσο, εκτιμώμενο άνεμο στα 2 m και αεροχείμαρρο. Οι ώρες χωρίς δεδομένα μένουν κενές."),style=MaterialTheme.typography.labelSmall)
  val h=weather.minByOrNull{abs(Duration.between(it.time,selected).seconds)}?.takeIf{abs(Duration.between(it.time,selected).seconds)<=1800}
  if(h!=null){Text("${h.time.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm"))} · "+L("Humidity","Υγρασία")+" ${h.humidity?.f(0)?:"—"}% · "+L("Temperature","Θερμοκρασία")+" ${h.temperature?.f(1)?:"—"}°C · "+L("Dew point","Σημείο δρόσου")+" ${h.dewPoint?.f(1)?:"—"}°C")}
  else Text(L("No cached hourly forecast at this time. Refresh Weather explicitly.","Δεν υπάρχει αποθηκευμένη ωριαία πρόγνωση για αυτή την ώρα. Ανανεώστε τον Καιρό."))
 }
}

@Composable private fun NativeEventTimeline(events:List<CatalogueEvent>,start:Instant,end:Instant,time:Instant,site:Site,onSelect:(Instant)->Unit){
 val c=MaterialTheme.colorScheme;val span=Duration.between(start,end).seconds.toDouble()
 var selected by remember(start){mutableStateOf<CatalogueEvent?>(null)}
 val rows=events.groupBy{(if(it.causing==599)it.affected else it.causing) to it.type}.entries.toList()
 Panel(L("EVENTS OF THE NIGHT","ΓΕΓΟΝΟΤΑ ΤΗΣ ΝΥΧΤΑΣ")){
  Text(L("Official contacts · tap an event to inspect its time","Επίσημες επαφές · πατήστε γεγονός για την ώρα του"),style=MaterialTheme.typography.bodySmall)
  if(time<EventCatalogue.first||time>=EventCatalogue.until)Text(L("Official catalogue covers 2026–2030.","Ο επίσημος κατάλογος καλύπτει το 2026–2030."))
  else if(rows.isEmpty())Text(L("No catalogue contacts in this local night.","Δεν υπάρχουν επαφές καταλόγου αυτή την τοπική νύχτα."))
  else Canvas(Modifier.fillMaxWidth().height((rows.size*32+30).dp).semantics{contentDescription="Native event timeline"}.pointerInput(rows,start){detectTapGestures{p->val row=(p.y/32.dp.toPx()).toInt();val left=65.dp.toPx();val at=start.plusSeconds((((p.x-left)/(size.width-left)).coerceIn(0f,1f)*span).roundToLong());val e=rows.getOrNull(row)?.value?.minByOrNull{abs(Duration.between(it.maximum,at).seconds)};if(e!=null){selected=e;onSelect(e.maximum)}}}){
   val left=65.dp.toPx();val right=size.width-3.dp.toPx();fun x(t:Instant)=left+(Duration.between(start,t).seconds/span*(right-left)).toFloat()
   val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=c.onSurface.toArgb();textSize=10.dp.toPx()}
   rows.forEachIndexed{i,row->val y=(i*32+16).dp.toPx();val body=when(row.key.first){501->"I";502->"II";503->"III";504->"IV";else->"J"};val type=when(row.key.second){"Transit"->"TR";"Shadow"->"SH";"Eclipse"->"EC";else->"OC"};drawContext.canvas.nativeCanvas.drawText("$body · $type",0f,y+4.dp.toPx(),paint);drawLine(c.outlineVariant,Offset(left,y),Offset(right,y));row.value.forEach{e->val a=max(left,x(e.begin));val b=min(right,max(a+3.dp.toPx(),x(e.end)));drawLine(if(e.mutual)c.secondary else c.primary,Offset(a,y),Offset(b,y),8.dp.toPx());drawLine(c.onSurface,Offset(x(e.maximum),y-7.dp.toPx()),Offset(x(e.maximum),y+7.dp.toPx()),1.dp.toPx())}}
   drawLine(c.secondary,Offset(x(time),0f),Offset(x(time),(rows.size*32).dp.toPx()),1.dp.toPx())
   (0..4).forEach{i->val t=start.plusSeconds((span*i/4).toLong());paint.textAlign=when(i){0->Paint.Align.LEFT;4->Paint.Align.RIGHT;else->Paint.Align.CENTER};drawContext.canvas.nativeCanvas.drawText(t.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm")),x(t),size.height-5.dp.toPx(),paint)}
  }
  selected?.let{e->Text("${e.code} · ${e.begin.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm:ss"))} → ${e.end.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm:ss xxx"))}")}
  Text(L("Bars show catalogue contact phases, not whole transits. Mutual bars span first to last contact. GRS/Oval BA transits need a dated feature longitude and drift; the historical photo is not a forecast.","Οι γραμμές δείχνουν φάσεις επαφής, όχι ολόκληρες διαβάσεις. Τα αμοιβαία εκτείνονται από πρώτη έως τελευταία επαφή. Οι διελεύσεις GRS/BA χρειάζονται χρονολογημένο μήκος και ολίσθηση· η ιστορική φωτογραφία δεν είναι πρόγνωση."),style=MaterialTheme.typography.labelSmall)
 }
}
