package org.jupiterevents
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import java.io.File
class JupiterDeviceTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 private fun ready(){
  ui.waitUntil(20000){ui.onAllNodesWithText("Tonight",useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()||ui.onAllNodesWithText("Απόψε",useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
  if(ui.onAllNodesWithText("Απόψε",useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()){ui.onAllNodesWithText("Ρυθμίσεις",useUnmergedTree=true).onLast().performClick();ui.onNodeWithText("English").performScrollTo().performClick();ui.onNodeWithText("Tonight",useUnmergedTree=true).performClick()}
 }
 private fun capture(name:String){ui.waitForIdle();Thread.sleep(400);val i=InstrumentationRegistry.getInstrumentation();val bitmap=i.uiAutomation.takeScreenshot();File(ui.activity.filesDir,"$name.png").outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()}
 @Test fun navigationLocationLanguageAndAtlas(){
  ready();capture("tonight")
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick();ui.onNodeWithText("Edit location / coordinates").performClick()
  ui.onNodeWithText("Latitude −90…90°").performTextReplacement("91");ui.onNodeWithText("Save site").assertIsNotEnabled()
  ui.onNodeWithText("Latitude −90…90°").performTextReplacement("37.9838");ui.onNodeWithText("Longitude −180…180°").performTextReplacement("23.7275");ui.onNodeWithText("IANA zone, e.g. Europe/Athens").performTextReplacement("Europe/Athens");ui.onNodeWithText("Site name").performTextReplacement("Test Athens");ui.onNodeWithText("Save site").performClick()
  assertEquals("Europe/Athens",ui.activity.getSharedPreferences("jupiter",0).getString("zone",""))
  ui.onNodeWithText("Ελληνικά").performScrollTo().performClick();ui.onAllNodesWithText("Ρυθμίσεις",useUnmergedTree=true).assertCountEquals(2);capture("settings-greek")
  ui.onNodeWithText("Απόψε",useUnmergedTree=true).performClick();capture("tonight-greek")
  ui.onNodeWithText("Καιρός",useUnmergedTree=true).performClick();ui.onNodeWithText("Ανανέωση πρόγνωσης").assertIsDisplayed();capture("weather-greek")
  ui.onNodeWithText("Άτλας",useUnmergedTree=true).performClick();ui.onNodeWithText("Αναζήτηση ταινιών, ζωνών, GRS ή πόλων").performTextInput("GRS");ui.onNodeWithText("GRS · Μεγάλη Ερυθρά Κηλίδα").performClick();ui.onNodeWithText("ΜΕΓΑΛΗ ΕΡΥΘΡΑ ΚΗΛΙΔΑ").performScrollTo().assertIsDisplayed();capture("atlas-grs")
  ui.onNodeWithText("Ρυθμίσεις",useUnmergedTree=true).performClick();ui.onNodeWithText("English").performScrollTo().performClick()
 }
 @Test fun officialEventsAndMoonPlayback(){
  ready();ui.onNodeWithText("Settings",useUnmergedTree=true).performClick();ui.onNodeWithText("2026–2030 catalogue").performScrollTo().performClick();ui.onNodeWithText("OFFICIAL PHENOMENA · 2026–2030").assertExists()
  ui.onNodeWithText("Export filtered catalogue (.ics)").performScrollTo();ui.waitUntil(20000){ui.onAllNodes(hasText("Export filtered catalogue (.ics)") and isEnabled()).fetchSemanticsNodes().isNotEmpty()};capture("events")
  ui.onNodeWithText("Explore the moons").performScrollTo().performClick();ui.onNodeWithText("The Galilean system").assertIsDisplayed();capture("moons");ui.onNodeWithText("+1 h").performScrollTo().performClick();ui.onNodeWithText("Play").performClick();ui.onNodeWithText("Pause").performClick()
 }
 @Test fun forecastParserKeepsMissingValuesAndUtc(){
  val s="""{"hourly":{"time":[1809043200,1809046800],"temperature_2m":[null,10],"cloud_cover":[20,70]}}"""
  val a=WeatherData.parse(s);assertNull(a[0].temperature);assertEquals(10.0,a[1].temperature!!,0.0);assertEquals(3600,a[1].time.epochSecond-a[0].time.epochSecond);assertNull(a[1].rain)
 }
 // First-page offline/playback/language regressions live in BundledHomeTest.
 @Test fun translationPreservesIdentifiers(){
  for(language in listOf("fr","es")){
   assertTrue(Languages.text(ui.activity,"Local time · Europe/Athens",language).endsWith("Europe/Athens"))
   assertEquals("https://example.test/Weather/Athens",Languages.text(ui.activity,"https://example.test/Weather/Athens",language))
  }
 }
 @Test fun hourlyObservingThresholdsAndUnits(){
  val raw="""{"hourly":{"time":[1809043200],"temperature_2m":[10],"dew_point_2m":[8.5],"wind_speed_250hPa":[72],"wind_gusts_10m":[20]}}"""
  val row=WeatherData.parse(raw).single()
  assertEquals(20.0,row.jet250!!,0.000001);assertNull(row.jet300)
  assertEquals(2,dewRisk(row.temperature,row.dewPoint))
  assertEquals(1,humidityRisk(85.0));assertEquals(2,humidityRisk(95.0));assertEquals(-1,humidityRisk(null))
  assertEquals(0,jetRisk(19.9));assertEquals(1,jetRisk(20.0));assertEquals(1,jetRisk(35.0));assertEquals(2,jetRisk(35.1))
  assertEquals(0,windRisk(7.9,15.0));assertEquals(1,windRisk(8.0,15.0));assertEquals(2,windRisk(8.0,25.1));assertEquals(-1,windRisk(null,3.0))
 }
 @Test fun liveWeatherRefreshAndCache(){
  ready();val before=ui.activity.getSharedPreferences("weather",0).getLong("fetched",0);ui.onNodeWithText("Weather",useUnmergedTree=true).performClick();ui.onNodeWithText("Refresh forecast").performClick()
  ui.waitUntil(40000){ui.activity.getSharedPreferences("weather",0).getLong("fetched",0)>before}
  val raw=ui.activity.getSharedPreferences("weather",0).getString("json","")!!;assertEquals(168,WeatherData.parse(raw).size);capture("weather-live")
 }

 @Test fun localOriginalToolCalculationsAndExports(){
  ready()
  val instrumentation=InstrumentationRegistry.getInstrumentation()
  val monitor=instrumentation.addMonitor(OriginalToolActivity::class.java.name,null,false)
  ui.runOnIdle{ui.activity.startActivity(android.content.Intent(ui.activity,OriginalToolActivity::class.java))}
  val activity=instrumentation.waitForMonitorWithTimeout(monitor,10000) as OriginalToolActivity
  activity.exportPickerEnabled=false
  fun js(script:String):String{
   val latch=java.util.concurrent.CountDownLatch(1);var answer=""
   instrumentation.runOnMainSync{activity.web.evaluateJavascript(script){answer=it;latch.countDown()}}
   assertTrue(latch.await(20,java.util.concurrent.TimeUnit.SECONDS));return answer
  }
  // The complete original page is bundled in APK assets, including a fresh install.
  ui.waitUntil(45000){js("typeof EV !== 'undefined' && EV.length > 100 && document.readyState === 'complete'")=="true"}
  assertEquals("true",js("location.hostname === 'jupiterevents.local'"))
  assertEquals("true",js("['EC','OC','DT','TR','JE','GTR'].every(k => EV.some(e => e.k === k))"))
  assertEquals("true",js("['grsL','grsD','baL','obName','csvBtn','icsAllBtn','recBtn'].every(id => !!document.getElementById(id))"))
  assertEquals("true",js("Number.isFinite(tzOff(Date.UTC(2027,2,28,2))) && !!SITE.tz"))
  js("window.offlineBlocked=false;fetch('https://planetary-events.github.io/').then(r=>window.offlineBlocked=!r.ok).catch(()=>window.offlineBlocked=true)")
  ui.waitUntil(5000){js("window.offlineBlocked")=="true"}
  // GRS edits regenerate local events and persist, without touching the model code.
  assertEquals("true",js("(()=>{let n=document.getElementById('grsD');n.value='1.25';n.dispatchEvent(new Event('change'));return !!localStorage.getItem('phemuGRS2')})()"))
  assertEquals("true",js("(()=>{openDetail(EV.find(e=>e.k==='EC'),'evt');drawDetail();return cur.k==='EC' && cv1.width>0 && cv3.width>0})()"))
  Thread.sleep(800)
  val bitmap=instrumentation.uiAutomation.takeScreenshot();File(ui.activity.filesDir,"local-event.png").outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()
  fun export(script:String,name:String,check:(ByteArray)->Boolean){
   activity.lastExport=null;js(script)
   ui.waitUntil(90000){activity.lastExport?.exists()==true}
   val bytes=activity.lastExport!!.readBytes();assertTrue("Invalid $name export",check(bytes))
   File(ui.activity.filesDir,name).writeBytes(bytes);js("LocalExport.cancel()")
  }
  export("document.getElementById('icsBtn').click()","local-event.ics"){String(it).contains("BEGIN:VEVENT")}
  export("document.getElementById('csvBtn').click()","local-events.csv"){String(it).contains(";")&&it.size>100}
  export("SPEED=40;RECOPT={fmt:'gif',what:'close'};exportAnim()","local-event.gif"){String(it.take(6).toByteArray())=="GIF89a"}
  export("SPEED=40;RECOPT={fmt:'mp4',what:'close'};exportAnim()","local-event.mp4"){it.size>100&&String(it.copyOfRange(4,8))=="ftyp"}
  assertEquals("[]",js("window.__localErrors"))
  val before=System.currentTimeMillis()
  js("document.getElementById('wxRef').click()")
  ui.waitUntil(60000){js("wxValid() && WXM[WXMOD].ft >= $before")=="true"}
  assertEquals("true",js("!!localStorage.getItem('phemuWx2')"))
  instrumentation.runOnMainSync{activity.finish()}
 }

 @Test fun forecastAndTonightCharts(){
  ready();ui.onNodeWithText("Weather",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){ui.onAllNodesWithText("Forecast charts").fetchSemanticsNodes().isNotEmpty()}
  ui.onNodeWithText("Cloud cover · %").performScrollTo().assertIsDisplayed();ui.onNode(hasContentDescription("Cloud cover;",substring=true)).performScrollTo();capture("forecast-cloud-chart")
  ui.onNodeWithText("Temperature · °C").performScrollTo().assertIsDisplayed()
  ui.onNodeWithText("Wind speed · km/h").performScrollTo().assertIsDisplayed()
  ui.onNodeWithText("Precipitation probability · %").performScrollTo().assertIsDisplayed();ui.onNode(hasContentDescription("Precipitation probability;",substring=true)).performScrollTo();capture("forecast-rain-chart")
  ui.onNodeWithText("Tonight",useUnmergedTree=true).performClick()
  val zone=java.time.ZoneId.of("Europe/Athens")
  fun duration(value:String):Long{val(a,b)=forecastNight(java.time.Instant.parse(value),zone);return java.time.Duration.between(a,b).toHours()}
  assertEquals(23L,duration("2027-03-27T15:00:00Z"));assertEquals(25L,duration("2027-10-30T15:00:00Z"))
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick();ui.onNodeWithText("Ελληνικά").performScrollTo().performClick()
  ui.onNodeWithText("Απόψε",useUnmergedTree=true).performClick();capture("conditions-tonight-greek")
  ui.onNodeWithText("Ρυθμίσεις",useUnmergedTree=true).performClick();ui.onNodeWithText("English").performScrollTo().performClick()
 }

 @Test fun offlineToastsAndCoffeeLink(){
  ready();val instrumentation=InstrumentationRegistry.getInstrumentation()
  fun shell(command:String){instrumentation.uiAutomation.executeShellCommand(command).use{p->java.io.FileInputStream(p.fileDescriptor).use{it.readBytes()}}}
  ui.waitUntil(20000){AppFeedback.online(ui.activity)}
  val fetched=ui.activity.getSharedPreferences("weather",0).getLong("fetched",0)
  try{
   shell("svc wifi disable");shell("svc data disable")
   ui.waitUntil(15000){!AppFeedback.online(ui.activity)&&AppFeedback.lastMessage.contains("offline")}
   capture("offline-toast")
   ui.onNodeWithText("Weather",useUnmergedTree=true).performClick();ui.onNodeWithText("Refresh forecast").performClick()
   assertEquals(fetched,ui.activity.getSharedPreferences("weather",0).getLong("fetched",0))
   ui.onNodeWithText("Settings",useUnmergedTree=true).performClick()
   ui.onNodeWithText("☕ Buy me a coffee · €4").performScrollTo().performClick()
   assertTrue(AppFeedback.lastMessage.contains("offline"))
  }finally{shell("svc wifi enable");shell("svc data enable")}
  ui.waitUntil(30000){AppFeedback.online(ui.activity)&&AppFeedback.lastMessage=="Connection restored."}
  var opened:String?=null
  val monitor=object:android.app.Instrumentation.ActivityMonitor(){
   override fun onStartActivity(intent:android.content.Intent):android.app.Instrumentation.ActivityResult?{
    if(intent.action==android.content.Intent.ACTION_VIEW){opened=intent.dataString;return android.app.Instrumentation.ActivityResult(android.app.Activity.RESULT_CANCELED,null)}
    return null
   }
  }
  instrumentation.addMonitor(monitor)
  try{ui.onNodeWithText("☕ Buy me a coffee · €4").performClick();ui.waitUntil(5000){opened!=null};assertEquals("https://www.paypal.com/paypalme/insbhrs/4EUR",opened)}finally{instrumentation.removeMonitor(monitor)}
  capture("coffee-settings")
  ui.onNodeWithText("Ελληνικά").performScrollTo().performClick()
  ui.onNodeWithText("☕ Κεράστε με έναν καφέ · 4 €").performScrollTo().assertIsDisplayed()
  instrumentation.runOnMainSync{AppFeedback.offline(ui.activity)}
  ui.waitUntil(5000){AppFeedback.lastMessage.contains("εκτός σύνδεσης")}
  capture("coffee-settings-greek")
  ui.onNodeWithText("English").performScrollTo().performClick()
 }

 @Test fun filledRoundIconAndUnclippedSplash(){
  ready();ui.onNodeWithText("Settings",useUnmergedTree=true).performClick();ui.onNodeWithContentDescription("Enable red observing mode").performClick()
  assertTrue(ui.activity.getSharedPreferences("jupiter",0).getBoolean("red",false));capture("red-eye")
  ui.onNodeWithContentDescription("Disable red observing mode").performClick()
  assertFalse(ui.activity.getSharedPreferences("jupiter",0).getBoolean("red",true))
  val icon=ui.activity.getDrawable(R.mipmap.ic_jupiter_launcher)!!
  assertTrue(icon is android.graphics.drawable.AdaptiveIconDrawable)
  for((name,d) in listOf("launcher-icon" to icon,"system-splash-icon" to ui.activity.getDrawable(R.drawable.jupiter_splash)!!)){
   val bitmap=Bitmap.createBitmap(432,432,Bitmap.Config.ARGB_8888);val canvas=android.graphics.Canvas(bitmap);canvas.drawColor(android.graphics.Color.BLACK);d.setBounds(0,0,432,432);d.draw(canvas)
   var bright=0;var edge=0
   for(y in 0 until 432)for(x in 0 until 432){val c=bitmap.getPixel(x,y);if(android.graphics.Color.red(c)>50||android.graphics.Color.green(c)>50||android.graphics.Color.blue(c)>50){bright++;if((x-216)*(x-216)+(y-216)*(y-216)>199*199)edge++}}
   assertTrue("Photo must be visible",bright>10000)
   if(name=="system-splash-icon")assertEquals("Splash planet stays inside safe area",0,edge)
   else{
    var ring=0;var dark=0
    for(y in 0 until 432)for(x in 0 until 432){val r=(x-216)*(x-216)+(y-216)*(y-216);if(r in 185*185..198*198){ring++;val c=bitmap.getPixel(x,y);if(maxOf(android.graphics.Color.red(c),android.graphics.Color.green(c),android.graphics.Color.blue(c))<25)dark++}}
    assertTrue("Jupiter must fill the round icon without a black padding ring: $dark / $ring",dark<ring/10)
   }
   File(ui.activity.filesDir,"$name.png").outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()
  }
 }

}
