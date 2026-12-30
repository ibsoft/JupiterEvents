package org.jupiterevents

import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import org.jupiterevents.core.*
import org.jupiterevents.core.Target
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*

class MainActivity:OriginalToolActivity(){override fun onCreate(savedInstanceState:Bundle?){if(getSharedPreferences("jupiter",0).getBoolean("red",false))setTheme(R.style.JupiterStartingTheme_Red);val splash=installSplashScreen();super.onCreate(savedInstanceState);org.ibsoft.updates.StoreUpdates.start(this);splash.setOnExitAnimationListener{provider->if(android.animation.ValueAnimator.areAnimatorsEnabled())provider.view.animate().alpha(0f).setDuration(220).withEndAction{provider.remove()}.start()else provider.remove()};setContent{JupiterApp()}}}
internal class LaunchState:androidx.lifecycle.ViewModel(){
 val deadline=android.os.SystemClock.elapsedRealtime()+5800L
 var showing by mutableStateOf(true)
}
internal fun Double.f(n:Int=1)=String.format(Locale.US,"%.${n}f",this)
internal val science=JupiterScience()
private val stamp=DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm")
private data class Snapshot(val position:Position,val sun:Position,val diameter:Double,val system:JovianSystem,val meridians:CentralMeridians)
@Composable fun JupiterApp(){
 val context=LocalContext.current
 val host=context as MainActivity
 val prefs=remember{context.getSharedPreferences("jupiter",0)}
 var language by rememberSaveable{mutableStateOf(prefs.getString("language","en")!!)}
 var red by rememberSaveable{mutableStateOf(prefs.getBoolean("red",false))}
 var tab by rememberSaveable{mutableIntStateOf(0)}
 var epoch by rememberSaveable{mutableLongStateOf(Instant.now().epochSecond)}
 val time=Instant.ofEpochSecond(epoch)
 var site by remember{mutableStateOf(Site("local",prefs.getString("site","Greenwich · example site")!!,prefs.getString("lat","51.4779")!!.toDouble(),prefs.getString("lon","0.0")!!.toDouble(),prefs.getString("elev","46")!!.toDouble(),prefs.getString("zone","Europe/London")!!))}
 DisposableEffect(prefs){
  val listener=android.content.SharedPreferences.OnSharedPreferenceChangeListener{_,key->
   if(key in listOf("site","lat","lon","zone"))site=Site("local",prefs.getString("site",site.name)!!,prefs.getString("lat",site.latitude.toString())!!.toDouble(),prefs.getString("lon",site.longitude.toString())!!.toDouble(),site.elevation,prefs.getString("zone",site.zoneId)!!)
  }
  prefs.registerOnSharedPreferenceChangeListener(listener)
  onDispose{prefs.unregisterOnSharedPreferenceChangeListener(listener)}
 }
 var timeEditor by remember{mutableStateOf(false)}
 var playing by rememberSaveable{mutableStateOf(false)}
 val contentScroll=rememberScrollState()
 val focus=androidx.compose.ui.platform.LocalFocusManager.current
 val keyboard=androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
 LaunchedEffect(language,red,site){host.syncToolPreferences()}
 LaunchedEffect(tab){if(tab==0||tab==2||tab==5||tab==6||tab==8)host.toolRoot.post{host.syncToolPreferences();host.showToolSection(when(tab){2->"calendar";5->"forecast";6,8->"controls";else->"tonight"})}else host.web.evaluateJavascript("if(typeof jnStopPlay==='function')jnStopPlay()",null);focus.clearFocus();keyboard?.hide();contentScroll.scrollTo(0)}
 val scheme=if(red) darkColorScheme(primary=Color(0xFFE56B61),secondary=Color(0xFFCE655C),background=Color.Black,surface=Color(0xFF190707),onSurface=Color(0xFFE58C81),onBackground=Color(0xFFE58C81),onSurfaceVariant=Color(0xFFCA766F),surfaceVariant=Color(0xFF2C1010),onPrimary=Color(0xFF190707),onSecondary=Color(0xFF190707),primaryContainer=Color(0xFF4A1714),onPrimaryContainer=Color(0xFFE58C81),secondaryContainer=Color(0xFF4A1714),onSecondaryContainer=Color(0xFFE58C81),tertiary=Color(0xFFE58C81),outline=Color(0xFF9A4A43),outlineVariant=Color(0xFF4A1714),surfaceTint=Color(0xFFE56B61),error=Color(0xFFE58C81),onError=Color(0xFF190707),errorContainer=Color(0xFF4A1714),onErrorContainer=Color(0xFFE58C81)) else darkColorScheme(primary=Color(0xFFFFD27A),secondary=Color(0xFF5AA9FF),background=Color(0xFF0B1020),surface=Color(0xFF121A31),onSurface=Color(0xFFE6EBF7),onBackground=Color(0xFFE6EBF7),onSurfaceVariant=Color(0xFF9AA7C7),surfaceVariant=Color(0xFF18223F),onPrimary=Color(0xFF0B1020),onSecondary=Color(0xFF0B1020),primaryContainer=Color(0xFF18223F),onPrimaryContainer=Color(0xFFFFD27A),secondaryContainer=Color(0xFF18223F),onSecondaryContainer=Color(0xFFE6EBF7),outline=Color(0xFF26335A),outlineVariant=Color(0xFF26335A),surfaceTint=Color.Transparent)
 LaunchedEffect(playing,tab){if(tab!=1)playing=false;while(playing&&tab==1){delay(500);if(epoch<Instant.parse("2050-12-20T00:00:00Z").epochSecond)epoch+=120 else playing=false}}
 var snap by remember{mutableStateOf<Snapshot?>(null)}
 var busy by remember{mutableStateOf(true)}
 LaunchedEffect(epoch,site){busy=true;val result=withContext(Dispatchers.Default){Snapshot(science.position(time,site),science.position(time,site,Target.SUN),science.diameter(time,site),science.system(time),science.centralMeridians(time))};snap=result;busy=false}
 CompositionLocalProvider(LocalLanguage provides language,LocalGreek provides (language=="el"),LocalRed provides red){ MaterialTheme(colorScheme=scheme,typography=JupiterTypography){
  val launchState:LaunchState=androidx.lifecycle.viewmodel.compose.viewModel()
  LaunchedEffect(launchState){delay((launchState.deadline-android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0));launchState.showing=false}
  if(launchState.showing) JupiterLaunch() else Surface(Modifier.fillMaxSize(),color=scheme.background){Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()){
   if(tab!=0&&tab!=2&&tab!=5&&tab!=8){
   Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Jupiter Events",style=MaterialTheme.typography.headlineLarge,fontSize=24.sp,fontWeight=FontWeight.Bold,letterSpacing=0.2.sp);Text("THE AMATEUR’S OBSERVATORY",fontSize=12.sp,letterSpacing=0.sp,color=scheme.onSurfaceVariant)};TextButton(onClick={tab=6}){Text("⚙")};IconButton(onClick={red=!red;prefs.edit().putBoolean("red",red).apply()},modifier=Modifier.size(48.dp)){Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_eye),contentDescription=if(red)L("Disable red observing mode","Απενεργοποίηση ερυθρής λειτουργίας")else L("Enable red observing mode","Ενεργοποίηση ερυθρής λειτουργίας"),tint=scheme.primary,modifier=Modifier.size(24.dp))}}
   Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp)){Text("⌖ ${site.name}",modifier=Modifier.padding(12.dp),color=scheme.onSurfaceVariant);TextButton(onClick={playing=false;timeEditor=true}){Text("${stamp.withLocale(Locale.forLanguageTag(language)).format(time.atZone(site.zone))} ${time.atZone(site.zone).offset}")}}
   HorizontalDivider(color=scheme.surfaceVariant)
   }
   Box(Modifier.weight(1f)){
    if(tab==0||tab==2||tab==5||tab==8)Column(Modifier.fillMaxSize()){
     if(tab==8)TextButton(onClick={tab=6}){Text(L("← Settings","← Ρυθμίσεις"))}
     if(tab==2){
      val labels=when(language){"el"->listOf("Ημερολόγιο","Λίστα γεγονότων");"fr"->listOf("Calendrier","Liste des événements");"es"->listOf("Calendario","Lista de eventos");else->listOf("Calendar","Event list")}
      Row(Modifier.fillMaxWidth().padding(horizontal=8.dp)){
       TextButton(onClick={host.showToolSection("calendar")}){Text(labels[0])}
       TextButton(onClick={host.showToolSection("list")}){Text(labels[1])}
      }
     }
     AndroidView(factory={(host.toolRoot.parent as? android.view.ViewGroup)?.removeView(host.toolRoot);host.toolRoot},modifier=Modifier.fillMaxWidth().weight(1f))
    } else {
    Column(Modifier.fillMaxSize().verticalScroll(contentScroll).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
     when(tab){
      1->{Heading("The Galilean system","Jupiter’s north up · east to the left")
       snap?.let{s->MoonSystem(s.system,red)}
       Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){OutlinedButton(shape=RoundedCornerShape(10.dp),onClick={epoch-=3600;playing=false},enabled=epoch>Instant.parse("2000-01-02T00:00:00Z").epochSecond){Text("−1 h")};Button(onClick={playing=!playing}){Text(if(playing)"Pause" else "Play")};OutlinedButton(shape=RoundedCornerShape(10.dp),onClick={epoch+=3600;playing=false},enabled=epoch<Instant.parse("2050-12-20T00:00:00Z").epochSecond){Text("+1 h")}}
       TextButton(onClick={epoch=Instant.now().epochSecond;playing=false}){Text("Return to now")}
       Text("Playback: 4 simulated minutes per second. Positions share one linear scale; moon symbols are enlarged. North/east refer to Jupiter’s projected equator, not the celestial pole.",style=MaterialTheme.typography.bodySmall)
       snap?.system?.moons?.forEach{m->Panel(m.name.uppercase()){Text(m.state,color=scheme.secondary);Text("East ${m.east.f(2)} Rⱼ · North ${m.north.f(2)} Rⱼ");Text("${if(m.depth<0)"Near" else "Far"} side of Jupiter · depth ${abs(m.depth).f(2)} Rⱼ",style=MaterialTheme.typography.bodySmall)}}
       Panel("MODEL NOTES"){Text("Light-time corrected Astronomy Engine moon vectors. Geocentric orthographic projection and conventional oblate Jupiter. ‘Behind disk’ describes geometry; eclipses and mutual phenomena are not evaluated. Sky-plane rendering and centre crossings remain experimental.")}
      }
      7->EventsScreen(time,site,onSelect={epoch=it.epochSecond;tab=1},onStatus={AppFeedback.status(context,it)})
      3->Observatory(snap?.diameter?:0.0,time,site,onStatus={AppFeedback.status(context,it)})
      4->ObservingAtlas()
      6->{
       Heading(L("Observing settings","Ρυθμίσεις παρατήρησης"),L("Observing location, event filters & feature longitudes","Τοποθεσία, φίλτρα και μήκη χαρακτηριστικών"))
       AndroidView(factory={(host.toolRoot.parent as? android.view.ViewGroup)?.removeView(host.toolRoot);host.toolRoot},modifier=Modifier.fillMaxWidth().height(host.controlsHeight.dp))
       SettingsScreen(language,red,onLanguage={language=it;prefs.edit().putString("language",it).apply()},onRed={red=it;prefs.edit().putBoolean("red",it).apply()},onEquipment={tab=3})
      }
     }
     Text("JupiterEvents 0.6.1 · IBSoft\nOffline astronomy • optional online weather",style=MaterialTheme.typography.labelSmall,color=scheme.onSurfaceVariant)
    }
    if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
    }
   }
   NavigationBar(containerColor=scheme.surface){listOf(0 to "Tonight",2 to "Events",5 to "Weather",4 to "Atlas",6 to "Settings").forEach{(i,label)->NavigationBarItem(selected=tab==i||(i==6&&(tab==7||tab==8)),onClick={tab=i},icon={Text(when(i){0->"◉";2->"≡";5->"☁";4->"◎";else->"⚙"},fontSize=22.sp)},label={Text(label,fontSize=10.sp)})}}
  }}
  if(timeEditor)TimeDialog(time,onDismiss={timeEditor=false}){epoch=it.epochSecond;timeEditor=false}
 }
}}
@Composable internal fun Heading(title:String,subtitle:String){Column(verticalArrangement=Arrangement.spacedBy(4.dp)){Text(title,style=MaterialTheme.typography.headlineLarge,fontSize=24.sp,fontWeight=FontWeight.Bold,letterSpacing=0.2.sp);Text(subtitle,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)}}
@Composable internal fun Panel(title:String,body:@Composable ColumnScope.()->Unit){Surface(shape=RoundedCornerShape(12.dp),border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant),color=MaterialTheme.colorScheme.surface,modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){Text(title,style=MaterialTheme.typography.titleLarge,fontSize=17.sp,fontWeight=FontWeight.Bold,letterSpacing=0.sp,color=MaterialTheme.colorScheme.onSurface);body()}}}
@Composable private fun Metric(label:String,value:String,modifier:Modifier){Surface(modifier,shape=RoundedCornerShape(16.dp),color=MaterialTheme.colorScheme.surface){Column(Modifier.padding(16.dp)){Text(label,fontSize=10.sp,letterSpacing=1.sp,color=MaterialTheme.colorScheme.onSurfaceVariant);Text(value,fontSize=25.sp,fontWeight=FontWeight.Medium)}}}
@Composable private fun JupiterPortrait(red:Boolean){RealPhoto("jupiter-cassini.jpg","Cassini Jupiter photograph",220)}
@Composable internal fun MoonSystem(system:JovianSystem,red:Boolean){
 var mirror by rememberSaveable{mutableStateOf(false)}
 val color=MaterialTheme.colorScheme.secondary
 Panel("SKY-PLANE POSITIONS"){
  Canvas(Modifier.fillMaxWidth().height(190.dp).semantics{contentDescription="Galilean moon positions; numeric positions and disk status are listed below."}){
   val range=max(8.0,system.moons.maxOf{abs(it.east)}+2).toFloat();val scale=size.width/(range*2);val cx=size.width/2;val cy=size.height/2
   drawLine(color.copy(alpha=.3f),Offset(0f,cy),Offset(size.width,cy))
   drawOval(if(red)Color(0xFFA34B42) else Color(0xFFD8B587),Offset(cx-scale,cy-scale*system.projectedPolarRatio.toFloat()),Size(2*scale,2*scale*system.projectedPolarRatio.toFloat()))
   system.moons.forEachIndexed{i,m->val xx=cx+(if(mirror)1 else -1)*m.east.toFloat()*scale;val yy=cy-m.north.toFloat()*scale;drawCircle(color.copy(alpha=if(m.state=="Behind disk") .25f else 1f),4.dp.toPx(),Offset(xx,yy));drawLine(color.copy(alpha=.4f),Offset(xx,yy+6.dp.toPx()),Offset(xx,yy+12.dp.toPx()+i*14.dp.toPx()));drawContext.canvas.nativeCanvas.drawText(m.name,xx.coerceIn(28.dp.toPx(),size.width-28.dp.toPx()),yy+24.dp.toPx()+i*14.dp.toPx(),android.graphics.Paint().apply{this.color=color.toArgb();textSize=11.sp.toPx();textAlign=android.graphics.Paint.Align.CENTER;isAntiAlias=true})}
  }
  Text(if(mirror)"West ←    Jupiter north ↑    → East" else "East ←    Jupiter north ↑    → West",style=MaterialTheme.typography.bodySmall)
  Row(verticalAlignment=Alignment.CenterVertically){Switch(mirror,{mirror=it});Text("Mirror telescope view",Modifier.padding(start=8.dp))}
  Text("Rⱼ = 71,492 km · moon symbols enlarged",style=MaterialTheme.typography.bodySmall)
 }
}
@Composable private fun VisibilityChart(time:Instant,site:Site){
 var data by remember{mutableStateOf<List<SkySample>>(emptyList())}
 LaunchedEffect(time,site){data=withContext(Dispatchers.Default){science.samples(time,site)}}
 val primary=MaterialTheme.colorScheme.secondary;val secondary=MaterialTheme.colorScheme.primary
 Panel("24-HOUR ALTITUDE PROFILE"){
  Text("Jupiter — solid / Sun — dashed · airless degrees",style=MaterialTheme.typography.bodySmall)
  Canvas(Modifier.fillMaxWidth().height(190.dp).semantics{contentDescription="Altitude chart, minus 90 to plus 90 degrees; sample values follow."}){
   val left=32.dp.toPx();val top=10.dp.toPx();val bottom=size.height-25.dp.toPx();val width=size.width-left
   fun y(a:Double)=top+((90-a)/180*(bottom-top)).toFloat()
   val paint=android.graphics.Paint().apply{color=primary.toArgb();textSize=10.sp.toPx();isAntiAlias=true}
   for(a in listOf(-90.0,-60.0,-30.0,0.0,30.0,60.0,90.0)){drawLine(primary.copy(alpha=if(a==0.0).6f else .15f),Offset(left,y(a)),Offset(size.width,y(a)));drawContext.canvas.nativeCanvas.drawText("${a.toInt()}°",0f,y(a)+4.dp.toPx(),paint)}
   if(data.size>1){
    data.dropLast(1).forEachIndexed{i,d->if(d.sunAltitude<=-12)drawRect(primary.copy(alpha=.055f),Offset(left+i*width/(data.size-1),top),Size(width/(data.size-1),bottom-top))}
    for(sun in listOf(false,true)){val p=Path();data.forEachIndexed{i,d->val x=left+i*width/(data.size-1);val yy=y(if(sun)d.sunAltitude else d.altitude);if(i==0)p.moveTo(x,yy)else p.lineTo(x,yy)};drawPath(p,if(sun)secondary else primary,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx(),pathEffect=if(sun)PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(),5.dp.toPx()))else null))}
    listOf(0,12,24,36,48).filter{it<data.size}.forEach{i->paint.textAlign=if(i==48)android.graphics.Paint.Align.RIGHT else android.graphics.Paint.Align.LEFT;drawContext.canvas.nativeCanvas.drawText(data[i].instant.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm")),left+i*width/(data.size-1),size.height-4.dp.toPx(),paint)}
   }
  }
  Text("Altitude in degrees · times at observing site · shading: Sun ≤−12°",style=MaterialTheme.typography.labelSmall)
  data.filterIndexed{i,_->i%8==0}.forEach{s->Text("${s.instant.atZone(site.zone).format(DateTimeFormatter.ofPattern("dd HH:mm"))}   Jupiter ${s.altitude.f()}°   Sun ${s.sunAltitude.f()}°",style=MaterialTheme.typography.bodySmall)}
  data.maxByOrNull{it.altitude}?.let{Text("Highest sampled altitude: ${it.altitude.f()}° at ${it.instant.atZone(site.zone).format(DateTimeFormatter.ofPattern("HH:mm"))}. 30-minute samples; not exact transit.",color=primary,style=MaterialTheme.typography.bodySmall)}
 }
}
@Composable private fun EventsScreen(time:Instant,site:Site,onSelect:(Instant)->Unit,onStatus:(String)->Unit){
 val context=LocalContext.current
 var events by remember{mutableStateOf<List<JovianEvent>>(emptyList())};var loading by remember{mutableStateOf(true)}
 var observable by rememberSaveable{mutableStateOf(false)};var moonOnly by rememberSaveable{mutableStateOf(false)}
 var eligible by remember{mutableStateOf<Set<Instant>>(emptySet())}
 LaunchedEffect(time,site){loading=true;events=emptyList();val result=withContext(Dispatchers.Default){val all=science.events(time,site);val good=all.filter{science.position(it.instant,site).altitude>=25&&science.position(it.instant,site,Target.SUN).altitude<=-6}.map{it.instant}.toSet();all to good};events=result.first;eligible=result.second;loading=false}
 val selected=events.filter{(!observable||it.instant in eligible)&&(if(moonOnly)it.experimental else !it.experimental)}
 val saver=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/calendar")){uri->if(uri!=null)runCatching{context.contentResolver.openOutputStream(uri)!!.bufferedWriter().use{it.write(CalendarExport.ics(selected,Instant.now()))}}.onSuccess{onStatus("Calendar saved.")}.onFailure{onStatus("Could not save calendar.")}}
 Heading("A window onto Jupiter","Next 48 hours · ${site.zoneId}")
 Button(onClick={onSelect(time)}){Text("Explore the moons")}
 CatalogueScreen(time,site,onSelect)
 Panel("READ THE EVENT DEFINITIONS"){Text("Local horizon and twilight events follow. The optional experimental moon-geometry filter shows centre-limb crossings, not first/last contacts. Use the official catalogue above for physical phenomena.",style=MaterialTheme.typography.bodySmall)}
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(observable,{observable=!observable},label={Text("Altitude ≥25° / Sun ≤−6°")});FilterChip(moonOnly,{moonOnly=!moonOnly},label={Text("Experimental moon geometry")})}
 if(loading){LinearProgressIndicator(Modifier.fillMaxWidth());Text("Calculating offline events…")}
 else {OutlinedButton(shape=RoundedCornerShape(10.dp),onClick={saver.launch("JupiterEvents.ics")},enabled=selected.isNotEmpty()){Text("Export displayed events (.ics)")};if(selected.isEmpty())Text("No events match these filters in this 48-hour interval.")}
 selected.forEach{e->Panel(e.title){Text(stamp.withLocale(if(LocalGreek.current)Locale.forLanguageTag("el")else Locale.ENGLISH).format(e.instant.atZone(site.zone)),fontSize=21.sp);Text(if(e.instant in eligible)"Meets altitude / twilight thresholds" else "Outside altitude / twilight thresholds",color=MaterialTheme.colorScheme.secondary,style=MaterialTheme.typography.bodySmall);Text(e.detail,style=MaterialTheme.typography.bodySmall);TextButton(onClick={onSelect(e.instant)}){Text("Inspect this instant →")}}}
}
@Composable private fun Observatory(diameter:Double,time:Instant,site:Site,onStatus:(String)->Unit){
 val context=LocalContext.current;val prefs=remember{context.getSharedPreferences("jupiter",0)}
 var aperture by rememberSaveable{mutableStateOf(prefs.getString("aperture","200")!!)};var focal by rememberSaveable{mutableStateOf(prefs.getString("focal","2000")!!)};var barlow by rememberSaveable{mutableStateOf(prefs.getString("barlow","2")!!)};var pixel by rememberSaveable{mutableStateOf(prefs.getString("pixel","2.9")!!)};var eyepiece by rememberSaveable{mutableStateOf(prefs.getString("eyepiece","10")!!)}
 var note by rememberSaveable{mutableStateOf("")};var journal by remember{mutableStateOf(prefs.getString("journal","")!!)}
 val saver=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")){uri->if(uri!=null)runCatching{context.contentResolver.openOutputStream(uri)!!.bufferedWriter().use{it.write(journal)}}.onSuccess{onStatus("Journal exported.")}.onFailure{onStatus("Journal export failed.")}}
 Heading("At the eyepiece","Your equipment and private observing journal")
 Panel("OPTICAL WORKBENCH"){
  Text("Example values until you save your own equipment.",style=MaterialTheme.typography.bodySmall)
  Field("Aperture (mm)",aperture){aperture=it};Field("Telescope focal length (mm)",focal){focal=it};Field("Barlow / reducer factor",barlow){barlow=it};Field("Camera pixel size (µm)",pixel){pixel=it};Field("Eyepiece focal length (mm)",eyepiece){eyepiece=it}
  val a=aperture.toDoubleOrNull();val f=focal.toDoubleOrNull();val b=barlow.toDoubleOrNull();val p=pixel.toDoubleOrNull();val e=eyepiece.toDoubleOrNull()
  val valid=a!=null&&a in 1.0..10000.0&&f!=null&&f in 1.0..100000.0&&b!=null&&b in .05..20.0&&p!=null&&p in .1..100.0&&e!=null&&e in .1..200.0
  if(valid){val scale=Optics.sampling(f!!,p!!,b!!);val mag=Optics.magnification(f,e!!,b)
   Text("f/${(f*b/a!!).f()} · ${mag.f(0)}× · exit pupil ${(a/mag).f(2)} mm",color=MaterialTheme.colorScheme.secondary)
   Text("${scale.f(3)} arcsec/pixel · Jupiter ${(diameter/scale).f(0)} pixels across")
   Text("Geometric estimates, not guaranteed resolving power. Seeing, focus, collimation and dispersion limit recorded detail.",style=MaterialTheme.typography.bodySmall)
  }else Text("Enter finite positive values within normal instrument ranges.")
  Button(enabled=valid,onClick={prefs.edit().putString("aperture",aperture).putString("focal",focal).putString("barlow",barlow).putString("pixel",pixel).putString("eyepiece",eyepiece).apply();onStatus("Equipment saved on this device.")}){Text("Save equipment")}
 }
 Panel("OBSERVATION JOURNAL"){
  Text("Record seeing, transparency, belts, festoons, moon identification and capture settings. Export includes your site name; coordinates are omitted.",style=MaterialTheme.typography.bodySmall)
  OutlinedTextField(note,{if(it.length<=10000)note=it},label={Text("Observation notes")},modifier=Modifier.fillMaxWidth(),minLines=4)
  Button(enabled=note.isNotBlank(),onClick={if(journal.length+note.length>200000){onStatus("Journal is full. Export it before adding more observations.")}else{journal="${time} | ${site.name}\n${note.trim()}\n\n"+journal;prefs.edit().putString("journal",journal).apply();note="";onStatus("Observation saved.")}}){Text("Save observation")}
  OutlinedButton(enabled=journal.isNotBlank(),onClick={saver.launch("JupiterEvents-observations.txt")}){Text("Export journal")}
  if(journal.isBlank())Text("Your journal is empty.")else androidx.compose.material3.Text(journal)
 }
}
@Composable internal fun Field(label:String,value:String,changed:(String)->Unit){OutlinedTextField(value,changed,label={Text(label)},singleLine=true,modifier=Modifier.fillMaxWidth())}
@Composable private fun SiteDialog(site:Site,onDismiss:()->Unit,onSave:(Site)->Unit){
 var name by remember{mutableStateOf(site.name)};var lat by remember{mutableStateOf(site.latitude.toString())};var lon by remember{mutableStateOf(site.longitude.toString())};var elev by remember{mutableStateOf(site.elevation.toString())};var zone by remember{mutableStateOf(site.zoneId)}
 val parsed=runCatching{Site("local",name,lat.toDouble(),lon.toDouble(),elev.toDouble(),zone)}.getOrNull()
 AlertDialog(onDismissRequest=onDismiss,title={Text("Observing site")},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Coordinates are stored on this device; Weather shares them only on Refresh. East longitude is positive.");Field("Site name",name){name=it};Field("Latitude −90…90°",lat){lat=it};Field("Longitude −180…180°",lon){lon=it};Field("Elevation (metres)",elev){elev=it};Field("IANA zone, e.g. Europe/Athens",zone){zone=it};if(parsed==null)Text("Check coordinates, elevation, name and time zone.")}},confirmButton={TextButton(enabled=parsed!=null,onClick={onSave(parsed!!)}){Text("Save site")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})
}
@Composable private fun TimeDialog(time:Instant,onDismiss:()->Unit,onSave:(Instant)->Unit){
 var value by remember{mutableStateOf(time.toString())}
 val parsed=runCatching{Instant.parse(value)}.getOrNull()?.takeIf{it>=Instant.parse("2000-01-02T00:00:00Z")&&it<Instant.parse("2050-12-20T00:00:00Z")}
 AlertDialog(onDismissRequest=onDismiss,title={Text("Observation time")},text={Column{Text("Enter UTC as YYYY-MM-DDTHH:MM:SSZ. Engineering range: 2000–2050; not an accuracy guarantee.");Field("UTC instant",value){value=it};if(parsed==null)Text("Invalid UTC instant or outside supported range.")}},confirmButton={TextButton(enabled=parsed!=null,onClick={onSave(parsed!!)}){Text("Set time")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})
}
