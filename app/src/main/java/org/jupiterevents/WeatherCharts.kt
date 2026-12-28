package org.jupiterevents

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jupiterevents.core.Site
import androidx.compose.ui.platform.LocalContext
import java.time.*
import java.time.format.DateTimeFormatter
import kotlin.math.*

internal data class ForecastSeries(val name:String,val color:Color,val values:List<Double?>)
internal fun forecastNight(time:Instant,zone:ZoneId):Pair<Instant,Instant>{
 val local=time.atZone(zone);val date=if(local.hour<12)local.toLocalDate().minusDays(1)else local.toLocalDate()
 return date.atTime(12,0).atZone(zone).toInstant() to date.plusDays(1).atTime(12,0).atZone(zone).toInstant()
}
@Composable internal fun TonightConditions(time:Instant,site:Site,onWeather:()->Unit){
 val context=LocalContext.current;val prefs=context.getSharedPreferences("weather",0)
 val key="${site.latitude},${site.longitude},${site.elevation}"
 val fetched=prefs.getLong("fetched",0)
 val all=remember(key,fetched){runCatching{if(prefs.getString("key","")==key)WeatherData.parse(prefs.getString("json","")!!)else emptyList()}.getOrDefault(emptyList())}
 val base=forecastNight(time,site.zone).first.atZone(site.zone).toLocalDate()
 var day by remember(base,site.zoneId){mutableIntStateOf(0)}
 val start=base.plusDays(day.toLong()).atTime(12,0).atZone(site.zone).toInstant()
 val end=base.plusDays(day.toLong()+1).atTime(12,0).atZone(site.zone).toInstant()
 val rows=remember(all,start,end){all.filter{it.time>=start&&it.time<end}}
 Panel(L("Conditions tonight","Συνθήκες απόψε")){
  Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
   (0..6).forEach{i->FilterChip(day==i,{day=i},label={Text(base.plusDays(i.toLong()).format(DateTimeFormatter.ofPattern("dd/MM")))})}
  }
  val fmt=DateTimeFormatter.ofPattern("dd/MM HH:mm xxx")
  Text(start.atZone(site.zone).format(fmt)+" → "+end.atZone(site.zone).format(fmt),style=MaterialTheme.typography.labelMedium)
  if(rows.isEmpty())Text(L("No forecast cached for this night and location. Refresh Weather for upcoming nights.","Δεν υπάρχει αποθηκευμένη πρόγνωση για αυτή τη νύχτα και τοποθεσία. Ανανεώστε τον Καιρό για τις επόμενες νύχτες."))
  else{
   Text(L("Forecast retrieved ","Λήψη πρόγνωσης ")+Instant.ofEpochSecond(fetched).atZone(site.zone).format(fmt)+if(Instant.now().epochSecond-fetched>21600)L(" · OLD CACHE (>6h)"," · ΠΑΛΙΑ ΑΠΟΘΗΚΕΥΣΗ (>6ω)")else "")
   Text(L("Forecast conditions, not measured seeing. Blank sections have no forecast.","Προβλεπόμενες συνθήκες, όχι μετρημένο seeing. Τα κενά δεν έχουν πρόγνωση."),style=MaterialTheme.typography.bodySmall)
  }
  OutlinedButton(onClick=onWeather){Text(L("Open / refresh weather","Άνοιγμα / ανανέωση καιρού"))}
 }
 if(rows.isNotEmpty())ForecastCharts(rows,site.zone,start,end)
}
@Composable internal fun ForecastCharts(rows:List<WeatherHour>,zone:ZoneId,start:Instant=rows.first().time,end:Instant=rows.last().time){
 if(rows.isEmpty())return
 var selected by remember(rows){mutableIntStateOf(0)}
 val red=LocalRed.current
 val colors=if(red)listOf(Color(0xFFFF9A8D),Color(0xFFD66C65),Color(0xFFAD4B45),Color(0xFF80332D))else listOf(Color(0xFF84E1DB),Color(0xFF91B6FF),Color(0xFFF3C484),Color(0xFFD3A4F5))
 Text(L("Forecast charts","Διαγράμματα πρόγνωσης"),style=MaterialTheme.typography.titleLarge)
 Text(L("Local time · ","Τοπική ώρα · ")+zone.id,style=MaterialTheme.typography.labelMedium)
 if(rows.size>1)Slider(selected.toFloat(),{selected=it.roundToInt().coerceIn(rows.indices)},valueRange=0f..rows.lastIndex.toFloat(),steps=max(0,rows.size-2),modifier=Modifier.semantics{contentDescription="Forecast hour / Ώρα πρόγνωσης"})
 HourlyConditions(rows[selected.coerceAtMost(rows.lastIndex)],zone)
 ForecastPlot(L("Cloud cover","Νέφωση"),"%",rows,zone,start,end,selected,listOf(
  ForecastSeries(L("Total","Σύνολο"),colors[0],rows.map{it.clouds}),
  ForecastSeries(L("Low","Χαμηλά"),colors[1],rows.map{it.low}),
  ForecastSeries(L("Middle","Μέσα"),colors[2],rows.map{it.middle}),
  ForecastSeries(L("High","Υψηλά"),colors[3],rows.map{it.high})),0.0,100.0)
 ForecastPlot(L("Temperature","Θερμοκρασία"),"°C",rows,zone,start,end,selected,listOf(ForecastSeries(L("Air","Αέρας"),colors[2],rows.map{it.temperature}),ForecastSeries(L("Dew point","Σημείο δρόσου"),colors[1],rows.map{it.dewPoint})))
 ForecastPlot(L("Wind speed","Ταχύτητα ανέμου"),"km/h",rows,zone,start,end,selected,listOf(ForecastSeries(L("Estimated wind at 2 m","Εκτιμώμενος άνεμος στα 2 m"),colors[0],rows.map{it.wind?.times(.6)}),ForecastSeries(L("Estimated gusts at 2 m","Εκτιμώμενες ριπές στα 2 m"),colors[2],rows.map{it.gust?.times(.75)})),0.0)
 ForecastPlot(L("Humidity","Υγρασία"),"%",rows,zone,start,end,selected,listOf(ForecastSeries(L("Relative humidity","Σχετική υγρασία"),colors[1],rows.map{it.humidity})),0.0,100.0)
 ForecastPlot(L("Jet-stream wind","Άνεμος αεροχειμάρρου"),"m/s",rows,zone,start,end,selected,listOf(ForecastSeries("250 hPa",colors[3],rows.map{it.jet250}),ForecastSeries("300 hPa",colors[2],rows.map{it.jet300})),0.0)
 ForecastPlot(L("Precipitation probability","Πιθανότητα υετού"),"%",rows,zone,start,end,selected,listOf(ForecastSeries(L("Chance","Πιθανότητα"),colors[1],rows.map{it.rain})),0.0,100.0)
}
@Composable private fun ForecastPlot(title:String,unit:String,rows:List<WeatherHour>,zone:ZoneId,start:Instant,end:Instant,selected:Int,series:List<ForecastSeries>,fixedMin:Double?=null,fixedMax:Double?=null){
 val p=MaterialTheme.colorScheme;val all=series.flatMap{it.values}.filterNotNull()
 val low=fixedMin?:floor((all.minOrNull()?:0.0)-1)
 val high=max(low+1,fixedMax?:ceil((all.maxOrNull()?:1.0)+1))
 val span=max(3600.0,Duration.between(start,end).seconds.toDouble())
 Panel("$title · $unit"){
  series.forEachIndexed{i,s->Text("${i+1} · ${s.name}: ${s.values.getOrNull(selected)?.let{String.format(java.util.Locale.ROOT,"%.0f",it)}?:"—"} $unit",color=s.color,style=MaterialTheme.typography.labelMedium)}
  val description=title+"; "+series.joinToString("; "){s->s.name+": "+s.values.mapIndexed{index,v->rows[index].time.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm xxx"))+" "+(v?.toString()?:"—")+unit}.joinToString(", ")}
  Canvas(Modifier.fillMaxWidth().height(170.dp).semantics{contentDescription=description}){
   val left=43.dp.toPx();val right=size.width-12.dp.toPx();val top=12.dp.toPx();val bottom=size.height-29.dp.toPx()
   fun x(time:Instant)=left+((Duration.between(start,time).seconds/span)*(right-left)).toFloat()
   fun y(v:Double)=bottom-((v-low)/(high-low)*(bottom-top)).toFloat()
   val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=p.onSurfaceVariant.toArgb();textSize=10.dp.toPx()}
   for(i in 0..4){val value=low+(high-low)*i/4;val yy=y(value);drawLine(p.outlineVariant,Offset(left,yy),Offset(right,yy),1.dp.toPx());drawContext.canvas.nativeCanvas.drawText(String.format(java.util.Locale.ROOT,if(high-low<8)"%.1f"else"%.0f",value),2.dp.toPx(),yy+4.dp.toPx(),paint)}
   for(i in 0..4){val time=start.plusSeconds((span*i/4).toLong());val xx=x(time);paint.textAlign=when(i){0->Paint.Align.LEFT;4->Paint.Align.RIGHT;else->Paint.Align.CENTER};drawContext.canvas.nativeCanvas.drawText(time.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm")),xx,size.height-7.dp.toPx(),paint)}
   // Dashed styles keep cloud layers distinguishable in red mode as well as by colour.
   series.forEachIndexed{index,s->
    s.values.forEachIndexed{j,value->if(value!=null){
     val point=Offset(x(rows[j].time),y(value.coerceIn(low,high)))
     if(j>0&&s.values[j-1]!=null&&Duration.between(rows[j-1].time,rows[j].time).seconds<=5400){
      val dash=if(index==0)null else PathEffect.dashPathEffect(floatArrayOf((7-index).dp.toPx(),(2+index).dp.toPx()))
      drawLine(s.color,Offset(x(rows[j-1].time),y(s.values[j-1]!!.coerceIn(low,high))),point,2.dp.toPx(),pathEffect=dash)
     }
     drawCircle(s.color,1.8.dp.toPx(),point)
    }}
   }
   if(selected in rows.indices)drawLine(p.onSurface.copy(alpha=.45f),Offset(x(rows[selected].time),top),Offset(x(rows[selected].time),bottom),1.dp.toPx())
  }
  if(all.isEmpty())Text(L("No data for this metric","Δεν υπάρχουν δεδομένα για αυτή τη μεταβλητή"),style=MaterialTheme.typography.bodySmall)
 }
}

/** Unknown values are never classified as favourable. All thresholds concern observing risk, not seeing. */
internal fun humidityRisk(value:Double?)=when {value==null->-1;value>=95->2;value>=85->1;else->0}
internal fun dewRisk(air:Double?,dew:Double?)=when {air==null||dew==null->-1;air-dew<2->2;air-dew<3->1;else->0}
internal fun jetRisk(value:Double?)=when {value==null->-1;value>35->2;value<20->0;else->1}
internal fun windRisk(wind:Double?,gust:Double?)=when {wind==null||gust==null->-1;wind>18||gust>25->2;wind<8&&gust<=15->0;else->1}
@Composable internal fun HourlyConditions(h:WeatherHour,zone:ZoneId){
 val red=LocalRed.current
 val neutral=MaterialTheme.colorScheme.onSurfaceVariant
 fun tint(risk:Int)=if(red)neutral else when(risk){0->Color(0xFF84E1BD);1->Color(0xFFFFCF72);2->Color(0xFFFF8B85);else->neutral}
 fun value(v:Double?,unit:String)=v?.let{it.f(1)+unit}?:"—"
 val wind=h.wind?.times(.6);val gust=h.gust?.times(.75);val jet=h.jet250?:h.jet300
 val riskLabels=listOf(L("Favourable","Ευνοϊκό"),L("Caution","Προσοχή"),L("Unfavourable","Δυσμενές"))
 fun risk(r:Int)=if(r<0)"—" else riskLabels[r]
 Panel(h.time.atZone(zone).format(DateTimeFormatter.ofPattern("dd/MM · HH:mm xxx"))){
  Text(L("Hourly observing forecast","Ωριαία πρόγνωση παρατήρησης"),style=MaterialTheme.typography.titleMedium)
  Text(L("Cloud at observing site · low / middle / high","Νέφωση στην τοποθεσία · χαμηλά / μέσα / υψηλά"))
  Text(listOf(h.low,h.middle,h.high).joinToString(" / "){value(it,"%")})
  Text(L("Layers: low <2 km · middle 2–6 km · high >6 km. Site forecasts are not a line-of-sight cloud measurement toward Jupiter.","Στρώματα: χαμηλά <2 km · μέσα 2–6 km · υψηλά >6 km. Η τοπική πρόγνωση δεν είναι μέτρηση νεφών προς τον Δία."),style=MaterialTheme.typography.bodySmall)
  val jr=jetRisk(jet)
  Text(L("Jet stream","Αεροχείμαρρος")+" · "+value(jet," m/s")+" · "+(if(h.jet250!=null)"250 hPa" else "300 hPa")+" · "+risk(jr),color=tint(jr))
  val hr=humidityRisk(h.humidity)
  Text(L("Humidity","Υγρασία")+" · "+value(h.humidity,"%")+" · "+risk(hr),color=tint(hr))
  val dr=dewRisk(h.temperature,h.dewPoint)
  Text(L("Temperature / dew point","Θερμοκρασία / σημείο δρόσου")+" · "+value(h.temperature,"°C")+" / "+value(h.dewPoint,"°C")+" · "+risk(dr),color=tint(dr))
  val wr=windRisk(wind,gust)
  Text(L("Estimated wind / gusts at 2 m","Εκτιμώμενος άνεμος / ριπές στα 2 m")+" · "+value(wind," km/h")+" / "+value(gust," km/h")+" · "+risk(wr),color=tint(wr))
  Text(L("2 m estimate: 0.60 × model wind and 0.75 × gusts at 10 m; actual shelter and terrain may differ.","Εκτίμηση στα 2 m: 0,60 × άνεμος και 0,75 × ριπές μοντέλου στα 10 m· η πραγματική προστασία και το ανάγλυφο διαφέρουν."),style=MaterialTheme.typography.bodySmall)
  Text(L("Jet: <20 favourable, >35 unfavourable m/s. Humidity: ≥85% caution, ≥95% unfavourable. Dew margin: <3°C caution, <2°C unfavourable. Wind: <8 and gusts ≤15 favourable; >18 or gusts >25 unfavourable km/h.","Αεροχείμαρρος: <20 ευνοϊκός, >35 δυσμενής m/s. Υγρασία: ≥85% προσοχή, ≥95% δυσμενής. Περιθώριο δρόσου: <3°C προσοχή, <2°C δυσμενές. Άνεμος: <8 και ριπές ≤15 ευνοϊκός· >18 ή ριπές >25 δυσμενής km/h."),style=MaterialTheme.typography.bodySmall)
  Text(L("Automatic · Open-Meteo Best Match · model forecast, not measured seeing","Αυτόματο · Open-Meteo Best Match · πρόγνωση μοντέλου, όχι μετρημένο seeing"),style=MaterialTheme.typography.labelSmall)
 }
}
