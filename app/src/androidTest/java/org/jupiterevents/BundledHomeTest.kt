package org.jupiterevents

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class BundledHomeTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 private val activity:MainActivity get(){var current:MainActivity?=null;ui.activityRule.scenario.onActivity{current=it};return checkNotNull(current)}
 private fun js(code:String):String {
  var result="";val latch=CountDownLatch(1)
  InstrumentationRegistry.getInstrumentation().runOnMainSync{activity.web.evaluateJavascript(code){result=it;latch.countDown()}}
  assertTrue(latch.await(20,TimeUnit.SECONDS));return result
 }
 private fun ready(){ui.waitUntil(120000){activity.toolReady};ui.waitUntil(60000){js("typeof JN!=='undefined' && !!JN.ctl && document.readyState==='complete'")=="true"};Thread.sleep(6500)}
 private fun shell(command:String){InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command).use{p->java.io.FileInputStream(p.fileDescriptor).use{it.readBytes()}}}
 @Test fun catalogueThrough2030AndWeatherPixels(){
  ready()
  assertEquals("11818",js("jupiterOfficialEvents.length"))
  assertEquals("true",js("NDAYS===1827 && T0===Date.UTC(2026,0,1) && new Set(jupiterOfficialEvents.map(e=>new Date(e.t1).getUTCFullYear())).size===5"))
  ui.onNodeWithText("Events",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='calendar'")=="true"}
  js("F.vis='all';F.types=new Set(['OC','EC','JE','TR','GTR','DT']);document.querySelector('.jupiterYears button:last-child').click()")
  assertEquals("true",js("shown.filter(e=>e.official && new Date(e.t1).getUTCFullYear()===2030).length===2236 && hits.some(h=>h.e===jupiterOfficialEvents[jupiterOfficialEvents.length-1])"))
  js("window.testContact=jupiterOfficialEvents.find(e=>e.official.begin.startsWith('2030-12-31'));openDetail(testContact)")
  assertEquals("true",js("document.querySelector('.jupiterContactDialog').textContent.includes(testContact.official.begin)"))
  js("document.querySelector('.jupiterContactDialog').close()")
  ui.onNodeWithText("Tonight",useUnmergedTree=true).performClick()
  js("JN.range='24';jnSet(nightStartOf(testContact.tm));jnDraw()")
  assertEquals("true",js("JN.rows.some(e=>e===testContact) && JN.rows.filter(e=>e.official).every(e=>e.t1===Date.parse(e.official.begin)&&e.t2===Date.parse(e.official.end))"))
  ui.onNodeWithText("Weather",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='forecast'")=="true"}
  js("window.savedWx=WXM;WXM={};WXM[WXMOD]={k:wxKey(),ft:Date.now(),id:'ecmwf_ifs025',h:Array.from({length:48},(_,i)=>[Math.floor(Date.now()/3600000)*3600000+i*3600000,40,20,30,40,25,10,0,85,3,5,12+i/10,10])};renderWx()")
  ui.waitUntil(15000){js("document.querySelectorAll('#jupiterForecastDashboard canvas').length===5")=="true"}
  assertEquals("true",js("Array.from(document.querySelectorAll('#jupiterForecastDashboard canvas')).every(c=>+c.dataset.points>0 && c.width>0 && Array.from(c.getContext('2d').getImageData(0,0,c.width,c.height).data).some((v,i,a)=>i%4===0&&v>200&&a[i+1]>100&&a[i+2]<150))"))
  js("document.querySelectorAll('#jupiterForecastDashboard .jd-days button')[1].click()")
  assertEquals("true",js("document.querySelectorAll('#jupiterForecastDashboard .jd-days button')[1].getAttribute('aria-pressed')==='true'"))
  js("WXM=window.savedWx;renderWx()")
  assertEquals("[]",js("window.__localErrors"))
 }
 @Test fun originalControlsLiveInSettings(){
  ready()
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='controls'")=="true"}
  assertEquals("true",js("['sitePanel','fltPanel','spotPanel'].every(id=>document.getElementById(id).parentElement===document.querySelector('#sec-reglages>.pevSecB'))"))
  assertEquals("true",js("document.getElementById('mLat').getBoundingClientRect().width>0"))
  ui.onAllNodesWithText("Edit location / coordinates").assertCountEquals(0)
  js("window.originalTestSite=SITE;SITE={...SITE,name:'Test observing site',lat:38.1,lon:23.8,tz:'Europe/Athens'};saveSite()")
  ui.waitUntil(10000){activity.getSharedPreferences("jupiter",0).getString("site","")=="Test observing site"}
  assertEquals("38.1",activity.getSharedPreferences("jupiter",0).getString("lat",""))
  js("SITE=window.originalTestSite;saveSite()")
  ui.onNodeWithText("Weather",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='forecast'")=="true"}
  assertEquals("true",js("document.getElementById('jupiterForecastSite').textContent.includes(SITE.name)"))
  assertEquals("[]",js("window.__localErrors"))
 }
 @Test fun allFourLanguagesReachLocalScreens(){
  ready()
  val settings=when(activity.getSharedPreferences("jupiter",0).getString("language","en")){"el"->"Ρυθμίσεις";"fr"->"Réglages";"es"->"Ajustes";else->"Settings"}
  ui.onNodeWithText(settings,useUnmergedTree=true).performClick()
  val cases=listOf(
   listOf("el","Ελληνικά","Ρυθμίσεις","Καιρός","Αναλυτική πρόγνωση","Ιώ","Τοποθεσία"),
   listOf("fr","Français","Réglages","Météo","Météo détaillée","Io","Lieu"),
   listOf("es","Español","Ajustes","Tiempo","Pronóstico detallado","Ío","Lugar"),
   listOf("en","English","Settings","Weather","Forecast explorer","Io","Location")
  )
  for(c in cases){
   ui.waitUntil(30000){ui.onAllNodesWithText(c[1]).fetchSemanticsNodes().size==1}
   ui.onNodeWithText(c[1]).performScrollTo().performClick()
   ui.waitUntil(180000){runCatching{js("typeof LANG!=='undefined' && LANG==='${c[0]}' && document.readyState==='complete' && window.jupiterSection==='controls'")}.getOrDefault("loading")=="true"}
   assertEquals("true",js("document.documentElement.lang==='${c[0]}' && NAMES[1]==='${c[5]}' && t('Lieu')==='${c[6]}'"))
   ui.onNodeWithText(c[3],useUnmergedTree=true).performClick()
   ui.waitUntil(30000){js("window.jupiterSection==='forecast' && document.querySelector('#jupiterForecastDashboard h2')?.textContent==='${c[4]}'")=="true"}
   assertEquals("true",js("window.jupiterSection==='forecast'"))
   assertEquals("[]",js("window.__localErrors"))
   ui.onNodeWithText(c[2],useUnmergedTree=true).performClick()
  }
 }
 @Test fun firstPageScrollStaysStable(){
  ready()
  js("jnStopPlay();scrollTo({top:500,behavior:'instant'})")
  Thread.sleep(1000)
  val before=js("Math.round(scrollY)").toInt()
  assertTrue(before>350)
  assertEquals("true",js("getComputedStyle(document.getElementById('pevNav')).transform==='none' && parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--navH'))>0"))
  InstrumentationRegistry.getInstrumentation().runOnMainSync{activity.showToolSection("tonight")}
  Thread.sleep(3000)
  assertTrue(kotlin.math.abs(js("Math.round(scrollY)").toInt()-before)<5)
  js("scrollTo({top:250,behavior:'instant'})")
  Thread.sleep(1000)
  assertTrue(kotlin.math.abs(js("Math.round(scrollY)").toInt()-250)<5)
  assertEquals("[]",js("window.__localErrors"))
 }
 @Test fun bundledHomeControlsOffline(){
  shell("svc wifi disable");shell("svc data disable")
  try {
   ui.activityRule.scenario.recreate();ready()
   assertFalse(AppFeedback.online(activity))
   assertEquals("true",js("['.pvL','.pvR'].every(s=>getComputedStyle(document.querySelector('#pevNav '+s)).display==='none')"))
   assertEquals("true",js("location.hostname==='jupiterevents.local'"))
   assertEquals("true",js("['jnCv','jnAlt','jnEv','jnCfg'].every(id=>{const c=document.getElementById(id);return c.width>0&&c.height>0})"))
   assertEquals("true",js("['jnSl','jnSpd','jnPlay','jnStop','jnLive','jnPrev','jnNext','jnDate'].every(id=>!!document.getElementById(id))"))
   js("jnStopPlay();document.getElementById('jnSl').value=350;document.getElementById('jnSl').dispatchEvent(new Event('input'));window.beforePlay=jnTs();document.getElementById('jnPlay').click()")
   ui.waitUntil(10000){js("jnTs()!==window.beforePlay")=="true"}
   js("jnStopPlay();window.beforeDay=JN.A;document.getElementById('jnNext').click()")
   assertEquals("true",js("JN.A>window.beforeDay"))
   js("fsOpen(document.getElementById('jnAlt'))")
   assertEquals("true",js("FS.cv===document.getElementById('jnAlt')"))
   js("fsClose();openDetail(EV.find(e=>e.k==='EC'),'evt');drawDetail()")
   assertEquals("true",js("cur.k==='EC'&&cv1.width>0&&cv3.width>0"))
   assertEquals("false",js("LocalExport.allowForecast()"))
   js("window.blocked=false;fetch('https://planetary-events.github.io/').then(r=>window.blocked=!r.ok).catch(()=>window.blocked=true)")
   ui.waitUntil(5000){js("window.blocked")=="true"}
   assertEquals("[]",js("window.__localErrors"))
  }finally{shell("svc wifi enable");shell("svc data enable")}
 }
 @Test fun homeSurvivesTabsAndLanguageChange(){
  ready()
  js("jnStopPlay();document.getElementById('jnSl').value=420;document.getElementById('jnSl').dispatchEvent(new Event('input'))")
  ui.onNodeWithText("Atlas",useUnmergedTree=true).performClick()
  ui.onNodeWithText("Tonight",useUnmergedTree=true).performClick()
  assertEquals("420",js("+document.getElementById('jnSl').value"))
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick()
  ui.onNodeWithText("Français").performScrollTo().performClick()
  ui.onNodeWithText("Cette nuit",useUnmergedTree=true).performClick()
  ui.waitUntil(30000){js("location.search.includes('lang=fr') && typeof JN!=='undefined' && !!JN.ctl")=="true"}
  ui.onNodeWithText("Réglages",useUnmergedTree=true).performClick()
  ui.onNodeWithText("English").performScrollTo().performClick()
 }
 @Test fun eventsTabSharesOriginalFormat(){
  ready()
  assertEquals("true",js("document.querySelector('#sec-ce-soir>.pevSecB').lastElementChild.id==='tonPanel'"))
  assertEquals("true",js("document.querySelector('footer.foot').getBoundingClientRect().height===0 && getComputedStyle(document.querySelector('#sec-ce-soir>.pevSecH')).display==='none' && getComputedStyle(document.querySelector('#sec-ce-soir>.pevSecB')).display==='block'"))
  ui.onNodeWithText("Events",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='calendar'")=="true"}
  assertEquals("true",js("document.getElementById('jnEv').width>0 && !!JN.ctl"))
  ui.onNodeWithText("Event list").performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='list' && location.hash==='#phenomenes'")=="true"}
  assertEquals("true",js("document.querySelector('footer.foot').textContent.includes('Ioannis (Yannis) A. Bouhras')"))
  assertEquals("true",js("getComputedStyle(document.getElementById('sec-ce-soir')).display==='none' && getComputedStyle(document.querySelector('footer.foot')).display==='none' && Array.from(document.querySelectorAll('#sec-phenomenes>.pevSecB>.panel')).filter(e=>getComputedStyle(e).display!=='none').length===2"))
  ui.onNodeWithText("Tonight",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='tonight' && document.getElementById('jnCv').clientWidth>0")=="true"}
  assertEquals("true",js("['sec-phenomenes','sec-reglages','sec-prochaines-nuits'].every(id=>document.getElementById(id).getBoundingClientRect().height===0) && ['phen','regl','nuits'].every(v=>getComputedStyle(document.querySelector('#pevNav button[data-v='+v+']')).display==='none')"))
  assertEquals("[]",js("window.__localErrors"))
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick()
  ui.onNodeWithText("Weather",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='forecast' && document.getElementById('wxPanel').getBoundingClientRect().height>0")=="true"}
  assertEquals("true",js("!!document.getElementById('jupiterForecastDashboard')"))
  assertEquals("true",js("document.getElementById('wxDet').open && ['jupiterRefresh','wxMod','wxCmp'].every(id=>!!document.getElementById(id))"))
  assertEquals("true",js("document.getElementById('jupiterForecastSite').textContent.includes(SITE.name) && JSON.parse(localStorage.getItem('jupiterNativeSite')).lat===SITE.lat"))
  js("window.savedWx=WXM;WXM={};WXM[WXMOD]={k:wxKey(),ft:Date.now(),id:'ecmwf_ifs025',h:Array.from({length:48},(_,i)=>[Math.floor(Date.now()/3600000)*3600000+i*3600000,40,20,30,40,25,10,0,85,3,5,12,10])};renderWx()")
  ui.waitUntil(15000){js("document.querySelectorAll('#jupiterForecastDashboard canvas').length===5")=="true"}
  assertEquals("true",js("document.querySelectorAll('#jupiterForecastDashboard .jd-days button').length>=2 && document.querySelectorAll('#jupiterForecastDashboard tbody tr').length>0"))
  js("document.querySelectorAll('#jupiterForecastDashboard .jd-days button')[1].click()")
  assertEquals("true",js("document.querySelectorAll('#jupiterForecastDashboard .jd-days button')[1].getAttribute('aria-pressed')==='true'"))
  js("WXM=window.savedWx;renderWx()")
  assertEquals("true",js("['sec-ce-soir','sec-phenomenes','sec-reglages'].every(id=>document.getElementById(id).getBoundingClientRect().height===0)"))
  ui.onNodeWithText("Tonight",useUnmergedTree=true).performClick()
  ui.waitUntil(15000){js("document.getElementById('jnCv').clientWidth>0 && document.getElementById('sec-prochaines-nuits').getBoundingClientRect().height===0")=="true"}
  assertEquals("[]",js("window.__localErrors"))
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick()
  ui.onNodeWithText("Event filters & feature longitudes").performScrollTo().performClick()
  ui.waitUntil(15000){js("window.jupiterSection==='controls' && document.getElementById('spotPanel').getBoundingClientRect().height>0")=="true"}
  ui.onNodeWithText("Settings",useUnmergedTree=true).performClick()
  ui.onNodeWithText("2026–2030 catalogue").performScrollTo().performClick()
  ui.onNodeWithText("OFFICIAL PHENOMENA · 2026–2030").assertExists()
 }

}
