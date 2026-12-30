package org.jupiterevents

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.json.JSONObject
import org.jupiterevents.core.Site
import java.net.HttpURLConnection
import java.net.URL
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val LocalGreek=staticCompositionLocalOf{false}
internal val LocalRed=staticCompositionLocalOf{false}
@Composable internal fun L(en:String,el:String)=if(LocalGreek.current)el else Languages.text(LocalContext.current,en,LocalLanguage.current)
@Composable internal fun SettingsScreen(language:String,red:Boolean,onLanguage:(String)->Unit,onRed:(Boolean)->Unit,onEquipment:()->Unit){
 val context=LocalContext.current
 Button(onClick={org.ibsoft.updates.StoreUpdates.open(context)},modifier=Modifier.fillMaxWidth()){Text(org.ibsoft.updates.Words.get(context,"check"))}

 Panel(L("LANGUAGE & DISPLAY","ΓΛΩΣΣΑ ΚΑΙ ΕΜΦΑΝΙΣΗ")){
  Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){FilterChip(language=="en",{onLanguage("en")},label={Text("English")});FilterChip(language=="el",{onLanguage("el")},label={Text("Ελληνικά")})}
  Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){FilterChip(language=="fr",{onLanguage("fr")},label={Text("Français")});FilterChip(language=="es",{onLanguage("es")},label={Text("Español")})}
  Row{Switch(red,onRed);Text(L("Red observing mode","Ερυθρή λειτουργία παρατήρησης"),Modifier.padding(12.dp))}
  Text(L("Times use the site's time zone, including daylight saving. The time editor accepts UTC. Dates, units and astronomical abbreviations remain unambiguous.","Οι ώρες ακολουθούν τη ζώνη της τοποθεσίας και τη θερινή ώρα. Η εισαγωγή χρόνου γίνεται σε UTC. Οι μονάδες και οι αστρονομικές συντομογραφίες παραμένουν διεθνείς."))
 }
 Button(shape=androidx.compose.foundation.shape.RoundedCornerShape(10.dp),onClick=onEquipment,modifier=Modifier.fillMaxWidth()){Text(L("Equipment & observing journal","Εξοπλισμός και ημερολόγιο παρατήρησης"))}
 Panel(L("SUPPORT JUPITEREVENTS","ΥΠΟΣΤΗΡΙΞΗ JUPITEREVENTS")){
  Text(L("Enjoy the app? Support its development with a coffee.","Σας αρέσει η εφαρμογή; Υποστηρίξτε την ανάπτυξή της με έναν καφέ."))
  Button(shape=androidx.compose.foundation.shape.RoundedCornerShape(10.dp),onClick={SupportLink.open(context)},modifier=Modifier.fillMaxWidth()){Text(L("☕ Buy me a coffee · €4","☕ Κεράστε με έναν καφέ · 4 €"))}
  Text(L("Opens PayPal. You review and confirm the payment there.","Ανοίγει το PayPal. Ελέγχετε και επιβεβαιώνετε την πληρωμή εκεί."),style=MaterialTheme.typography.bodySmall)
 }
 Panel(when(language){"el"->"ΣΥΝΤΕΛΕΣΤΕΣ";"fr"->"CRÉDITS";"es"->"CRÉDITOS";else->"CREDITS"}){
  Text("Xavier Meex · Ioannis (Yannis) A. Bouhras")
  Text("Planetary Events · with help from Claude (Anthropic) · original version 27 December 2026",style=MaterialTheme.typography.bodySmall)
  Text("Data: IMCCE / Observatoire de Paris (MULTI-SAT, Galilean satellite phenomena ephemerides) · BAA / JUPOS (Great Red Spot) · JPL DE421 · GeoNames · OpenStreetMap (Nominatim) · E5 theory (Lieske) and methods of J. Meeus",style=MaterialTheme.typography.bodySmall)
  Text("Surface maps: Hubble OPAL (NASA/ESA/STScI, A. Simon, M. H. Wong; Jupiter) · Celestia (A. Anpilogov, CC BY 3.0; ItzImcool, CC BY 4.0; J. van Vliet, CC BY-SA; FarGetaNik, CC BY-NC-SA)",style=MaterialTheme.typography.bodySmall)
 }
 Panel(L("PRIVACY & DATA","ΙΔΙΩΤΙΚΟΤΗΤΑ ΚΑΙ ΔΕΔΟΜΕΝΑ")){
  Text(L("Astronomy works offline. Weather loads only when you tap Refresh; your site's coordinates and elevation are sent to Open-Meteo. No account, analytics or automatic GPS tracking. Notes stay on this device unless you export them.","Οι αστρονομικοί υπολογισμοί λειτουργούν χωρίς δίκτυο. Ο καιρός φορτώνεται μόνο με Ανανέωση: συντεταγμένες και υψόμετρο αποστέλλονται στο Open-Meteo. Χωρίς λογαριασμό, αναλυτικά χρήσης ή αυτόματη παρακολούθηση GPS. Οι σημειώσεις παραμένουν στη συσκευή μέχρι να τις εξαγάγετε."))
 }
}
internal data class WeatherHour(val time:Instant,val temperature:Double?,val humidity:Double?,val clouds:Double?,val low:Double?,val middle:Double?,val high:Double?,val wind:Double?,val rain:Double?,val dewPoint:Double?=null,val gust:Double?=null,val jet250:Double?=null,val jet300:Double?=null)
internal object WeatherData {
 const val fields="temperature_2m,relative_humidity_2m,cloud_cover,cloud_cover_low,cloud_cover_mid,cloud_cover_high,wind_speed_10m,precipitation_probability,dew_point_2m,wind_gusts_10m,wind_speed_250hPa,wind_speed_300hPa"
 fun url(site:Site)="https://api.open-meteo.com/v1/forecast?latitude=${site.latitude}&longitude=${site.longitude}&elevation=${site.elevation}&hourly=$fields&forecast_days=7&timezone=UTC&timeformat=unixtime&wind_speed_unit=kmh&temperature_unit=celsius"
 fun parse(raw:String):List<WeatherHour>{
  val root=JSONObject(raw);require(!root.optBoolean("error"));val h=root.getJSONObject("hourly");val t=h.getJSONArray("time")
  require(t.length() in 1..400)
  fun v(name:String,i:Int):Double? {val a=h.optJSONArray(name)?:return null;return if(a.isNull(i))null else a.optDouble(i).takeIf{it.isFinite()}}
  return (0 until t.length()).map{i->WeatherHour(Instant.ofEpochSecond(t.getLong(i)),v("temperature_2m",i),v("relative_humidity_2m",i),v("cloud_cover",i),v("cloud_cover_low",i),v("cloud_cover_mid",i),v("cloud_cover_high",i),v("wind_speed_10m",i),v("precipitation_probability",i),v("dew_point_2m",i),v("wind_gusts_10m",i),v("wind_speed_250hPa",i)?.div(3.6),v("wind_speed_300hPa",i)?.div(3.6))}.also{require(it.zipWithNext().all{(a,b)->b.time>a.time})}
 }
 fun fetch(site:Site):String {
  val c=URL(url(site)).openConnection() as HttpURLConnection
  c.connectTimeout=15000;c.readTimeout=20000;c.setRequestProperty("User-Agent","JupiterEvents/0.2 (private educational app)")
  try {check(c.responseCode==200){"HTTP ${c.responseCode}"};val raw=c.inputStream.bufferedReader().use{it.readText()};require(raw.length<1000000);parse(raw);return raw} finally{c.disconnect()}
 }
}
@Composable internal fun WeatherScreen(site:Site){
 val context=LocalContext.current;val scope=rememberCoroutineScope();val language=LocalLanguage.current
 val prefs=remember{context.getSharedPreferences("weather",0)}
 val key="${site.latitude},${site.longitude},${site.elevation}"
 var rows by remember(key){mutableStateOf(runCatching{if(prefs.getString("key","")==key)WeatherData.parse(prefs.getString("json","")!!)else emptyList()}.getOrDefault(emptyList()))}
 var fetched by remember(key){mutableStateOf(if(prefs.getString("key","")==key)prefs.getLong("fetched",0)else 0L)}
 var loading by remember(key){mutableStateOf(false)};
 var day by rememberSaveable(key){mutableIntStateOf(0)}
 Heading(L("Weather forecast","Πρόγνωση καιρού"),site.name+" · "+site.zoneId)
 Panel(L("LOCAL OBSERVING WEATHER","ΤΟΠΙΚΟΣ ΚΑΙΡΟΣ ΠΑΡΑΤΗΡΗΣΗΣ")){
  Text(L("Next 7 days from today. Refresh shares the selected coordinates and elevation with Open-Meteo.","Επόμενες 7 ημέρες από σήμερα. Η Ανανέωση στέλνει τις επιλεγμένες συντεταγμένες και το υψόμετρο στο Open-Meteo."))
  Button(enabled=!loading,onClick={if(AppFeedback.requireOnline(context))scope.launch{loading=true;AppFeedback.show(context,"Refreshing forecast…","Ανανέωση πρόγνωσης…");try{val raw=withContext(Dispatchers.IO){WeatherData.fetch(site)};rows=WeatherData.parse(raw);fetched=Instant.now().epochSecond;prefs.edit().putString("key",key).putString("json",raw).putLong("fetched",fetched).apply();AppFeedback.show(context,"Forecast updated.","Η πρόγνωση ενημερώθηκε.")}catch(e:CancellationException){throw e}catch(e:Exception){AppFeedback.show(context,"Forecast unavailable. Saved data kept.","Μη διαθέσιμη πρόγνωση. Διατηρήθηκαν τα αποθηκευμένα δεδομένα.")}finally{loading=false}}}){Text(L("Refresh forecast","Ανανέωση πρόγνωσης"))}
  if(loading)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(fetched>0){val stale=Instant.now().epochSecond-fetched>6*3600;Text(L("Retrieved: ","Λήψη: ")+Instant.ofEpochSecond(fetched).atZone(site.zone).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm xxx"))+if(stale)L(" · OLD CACHE (>6h)"," · ΠΑΛΙΑ ΑΠΟΘΗΚΕΥΣΗ (>6ω)")else "")}
  Text(L("Forecast, not measured seeing. Check local turbulence and dew at the telescope.","Πρόγνωση, όχι μέτρηση seeing. Ελέγξτε την τοπική τύρβη και τη δρόσο στο τηλεσκόπιο."))
 }
 val days=rows.groupBy{it.time.atZone(site.zone).toLocalDate()}.filterKeys{!it.isBefore(LocalDate.now(site.zone))}.entries.take(7).toList()
 if(days.isNotEmpty()){
  Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){days.forEachIndexed{i,d->FilterChip(day==i,{day=i},label={Text(d.key.format(DateTimeFormatter.ofPattern("EEE dd/MM",Locale.forLanguageTag(language))))})}}
  val selectedDay=days[day.coerceAtMost(days.lastIndex)]
  ForecastCharts(selectedDay.value,site.zone,selectedDay.key.atStartOfDay(site.zone).toInstant(),selectedDay.key.plusDays(1).atStartOfDay(site.zone).toInstant())
  var details by rememberSaveable{mutableStateOf(true)}
  TextButton(onClick={details=!details}){Text(if(details)L("Hide hourly details","Απόκρυψη ωριαίων στοιχείων")else L("Show hourly details","Εμφάνιση ωριαίων στοιχείων"))}
  if(details)selectedDay.value.forEach{h->HourlyConditions(h,site.zone)}

 }else if(!loading)Text(L("No forecast cached for this location. Tap Refresh to load.","Δεν υπάρχει αποθηκευμένη πρόγνωση για αυτή την τοποθεσία. Πατήστε Ανανέωση."))
 Text("Open-Meteo · CC BY 4.0")
 TextButton(onClick={AppFeedback.openLink(context,"https://open-meteo.com/en/docs")}){Text(L("Source & forecast documentation ↗","Πηγή και τεκμηρίωση πρόγνωσης ↗"))}
}
