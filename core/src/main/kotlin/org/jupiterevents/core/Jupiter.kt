package org.jupiterevents.core

import io.github.cosinekitty.astronomy.*
import java.time.*
import java.time.format.DateTimeFormatter
import kotlin.math.*

const val AU_KM = 149597870.7
// Conventional 1-bar radii, matching the retained Horizons fixtures, not a new Juno shape fit.
const val JUPITER_RADIUS_KM = 71492.0
const val POLAR_RATIO = 66854.0 / JUPITER_RADIUS_KM
private data class V(val x:Double,val y:Double,val z:Double) {
 operator fun minus(b:V)=V(x-b.x,y-b.y,z-b.z)
 operator fun times(k:Double)=V(x*k,y*k,z*k)
 fun dot(b:V)=x*b.x+y*b.y+z*b.z
 fun cross(b:V)=V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x)
 fun unit():V=this*(1/sqrt(dot(this)))
}
data class MoonPosition(val name:String,val east:Double,val north:Double,val depth:Double,val limb:Double) {
 val state:String get()=if(limb<0) {if(depth<0) "In front of disk" else "Behind disk"} else "Off disk"
}
data class JovianSystem(val moons:List<MoonPosition>,val projectedPolarRatio:Double,val lightMinutes:Double)
data class CentralMeridians(val systemI:Double,val systemII:Double,val systemIII:Double)
data class SkySample(val instant:Instant,val altitude:Double,val sunAltitude:Double)
data class JovianEvent(val instant:Instant,val title:String,val detail:String,val experimental:Boolean=false)
class JupiterScience {
 val engine=AstronomyEngine()
 fun position(t:Instant,site:Site,target:Target=Target.JUPITER):Position =
  (engine.position(target,t,site) as Calculation.Available).value
 fun diameter(t:Instant,site:Site)=Math.toDegrees(2*atan(JUPITER_RADIUS_KM/(position(t,site).distanceAu*AU_KM)))*3600
 /** Geocentric west longitudes at retarded emission time; TT approximates TDB here. */
 fun centralMeridians(t:Instant):CentralMeridians {
  require(engine.supported(t))
  val time=t.toAstroTime()
  val g=geoVector(Body.Jupiter,time,Aberration.None)
  val vector=V(g.x,g.y,g.z)
  val emission=time.addDays(-sqrt(vector.dot(vector))/173.1446326846693)
  val pole=rotationAxis(Body.Jupiter,emission).north.let{V(it.x,it.y,it.z).unit()}
  val node=V(0.0,0.0,1.0).cross(pole).unit()
  val observer=vector * -1.0
  val angle=Math.toDegrees(atan2(observer.dot(pole.cross(node)),observer.dot(node)))
  fun longitude(w:Double)=((w-angle)%360+360)%360
  val d=emission.tt
  return CentralMeridians(longitude(67.10+877.900*d),longitude(43.30+870.270*d),longitude(284.95+870.536*d))
 }
 fun system(t:Instant):JovianSystem {
  require(engine.supported(t))
  val time=t.toAstroTime()
  val g=geoVector(Body.Jupiter,time,Aberration.None)
  val dist=sqrt(g.x*g.x+g.y*g.y+g.z*g.z)
  val emission=time.addDays(-dist/173.1446326846693)
  val line=V(g.x,g.y,g.z).unit() // away from Earth
  val pole=rotationAxis(Body.Jupiter,emission).north.let { V(it.x,it.y,it.z).unit() }
  val north=(pole-line*pole.dot(line)).unit()
  val east=north.cross(line).unit()
  val beta=asin(pole.dot(line).coerceIn(-1.0,1.0))
  val polar=sqrt(sin(beta).pow(2)+POLAR_RATIO.pow(2)*cos(beta).pow(2))
  val m=jupiterMoons(emission)
  val moons=listOf("Io" to m.io,"Europa" to m.europa,"Ganymede" to m.ganymede,"Callisto" to m.callisto).map {(name,v)->
   val p=V(v.x,v.y,v.z)*(AU_KM/JUPITER_RADIUS_KM)
   val x=p.dot(east);val y=p.dot(north)
   MoonPosition(name,x,y,p.dot(line),x*x+(y/polar).pow(2)-1)
  }
  return JovianSystem(moons,polar,dist*499.004783836/60)
 }
 fun samples(start:Instant,site:Site)= (0..48).map {i->
  val t=start.plusSeconds(i*1800L); SkySample(t,position(t,site).altitude,position(t,site,Target.SUN).altitude)
 }
 /** Experimental moon-centre crossings, NOT finite-disk contacts. A 2-minute scan can miss grazing events. */
 fun events(start:Instant,site:Site,days:Int=2):List<JovianEvent> {
  require(days in 1..7);require(engine.supported(start)&&engine.supported(start.plusSeconds(days*86400L)))
  val end=start.plusSeconds(days*86400L)
  val out= mutableListOf<JovianEvent>()
  var a=start;var previous=system(a)
  while(a<end) {
   val b=minOf(a.plusSeconds(120),end);val next=system(b)
   for(i in 0..3) if((previous.moons[i].limb<0)!=(next.moons[i].limb<0)) {
    var lo=a;var hi=b;val wasInside=previous.moons[i].limb<0
    repeat(8) {val mid=lo.plusMillis(Duration.between(lo,hi).toMillis()/2);if((system(mid).moons[i].limb<0)==wasInside)lo=mid else hi=mid}
    val moon=system(hi).moons[i]
    val kind=if(moon.depth<0) "transit" else "occultation"
    out+=JovianEvent(hi,"${moon.name} $kind · ${if(wasInside) "centre exits" else "centre enters"}","Experimental geocentric moon-centre crossing; not first/last contact. Timing uncertainty unvalidated; grazing events may be missed.",true)
   }
   a=b;previous=next
  }
  var date=start.atZone(site.zone).toLocalDate().minusDays(1)
  repeat(days+2) {
   val night=engine.night(date,Target.JUPITER,site)
   if(night is Calculation.Available)night.value.crossings.filter {it.instant>=start&&it.instant<end}.forEach {
    out+=JovianEvent(it.instant,it.kind.name.lowercase().replace('_',' ').replaceFirstChar(Char::uppercase),"Local horizon geometry. Twilight uses the Sun’s centre; Jupiter rise/set uses the configured geometric horizon.")
   }
   date=date.plusDays(1)
  }
  return out.distinctBy { it.instant to it.title }.sortedBy{it.instant}
 }
}
object Optics {
 fun sampling(focalMm:Double,pixelMicrons:Double,barlow:Double):Double {
  require(listOf(focalMm,pixelMicrons,barlow).all{it.isFinite()&&it>0});return 206.264806*pixelMicrons/(focalMm*barlow)
 }
 fun magnification(focalMm:Double,eyepieceMm:Double,barlow:Double):Double {
  require(listOf(focalMm,eyepieceMm,barlow).all{it.isFinite()&&it>0});return focalMm*barlow/eyepieceMm
 }
}
object CalendarExport {
 private fun escape(s:String)=s.replace("\\","\\\\").replace("\r","").replace("\n","\\n").replace(";","\\;").replace(",","\\,")
 private fun fold(s:String):String {val rows=mutableListOf<String>();var line="";for(c in s){if((line+c).toByteArray().size>73){rows+=line;line=" "};line+=c};rows+=line;return rows.joinToString("\r\n")}
 fun ics(events:List<JovianEvent>,created:Instant):String {
  val f=DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC)
  val lines=mutableListOf("BEGIN:VCALENDAR","VERSION:2.0","PRODID:-//IBSoft//JupiterEvents//EN","CALSCALE:GREGORIAN")
  events.forEach{e->lines+=listOf("BEGIN:VEVENT","UID:${e.instant.epochSecond}-${e.title.hashCode()}@jupiterevents","DTSTAMP:${f.format(created)}","DTSTART:${f.format(e.instant)}","SUMMARY:${escape(if(e.experimental) "[Experimental] ${e.title}" else e.title)}","DESCRIPTION:${escape(e.detail)}","END:VEVENT")}
  lines+="END:VCALENDAR";return lines.joinToString("\r\n",postfix="\r\n"){fold(it)}
 }
}
