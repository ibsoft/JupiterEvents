package org.jupiterevents.core

import io.github.cosinekitty.astronomy.*
import java.time.*
import org.junit.Test
import org.junit.Assert.*
import kotlin.math.*

class JupiterScienceTest {
 private val science=JupiterScience()
 private val site=Site("test","Synthetic Athens fixture",37.9838,23.7275,100.0,"Europe/Athens")
 @Test fun jupiterAndSunMatchIndependentHorizons(){
  val rows=checkNotNull(javaClass.getResourceAsStream("/sky.csv")).bufferedReader().readLines().drop(1)
  for(row in rows){val c=row.split(',');val s=Site(c[0],c[0],c[1].toDouble(),c[2].toDouble(),c[3].toDouble(),"UTC");val p=science.position(Instant.parse(c[4]),s,Target.valueOf(c[5]));val ref=p.copy(azimuth=c[6].toDouble(),altitude=c[7].toDouble());val arcmin=angularSeparation(p,ref)*60;println("SKY ${c[0]} ${c[5]}: $arcmin arcmin");assertTrue("Sky angular error $arcmin arcmin",arcmin<=1.0)}
  assertEquals(8,rows.size)
 }
 @Test fun allFourMoonVectorsMatchHorizons(){
  // Predeclared 0.02 equatorial Jovian radii (1429.84 km). Geometric vectors, not event contacts.
  for(moon in 0..3){val text=checkNotNull(javaClass.getResourceAsStream("/jm$moon.txt")).bufferedReader().readText();val rows=text.substringAfter("\$\$SOE").substringBefore("\$\$EOE").trim().lines();var maxError=0.0;var count=0
   for(i in rows.indices step 3){val jd=rows[i].trim().substringBefore(' ').toDouble();if(jd<2451544.5||jd>=2470172.5)continue
    val time=Time.fromTerrestrialTime(jd-2451545.0) // TDB≈TT here; periodic difference <2 ms.
    val moons=jupiterMoons(time);val v=listOf(moons.io,moons.europa,moons.ganymede,moons.callisto)[moon]
    val xyz=Regex("[+-]?\\d+\\.\\d+E[+-]\\d+").findAll(rows[i+1]).map{it.value.toDouble()}.toList();assertEquals(3,xyz.size)
    val error=sqrt((v.x-xyz[0]).pow(2)+(v.y-xyz[1]).pow(2)+(v.z-xyz[2]).pow(2))*AU_KM/JUPITER_RADIUS_KM
    maxError=max(maxError,error);count++;assertTrue("Moon $moon JD $jd error=$error Rj",error<=.02)
   };assertTrue(count>1800);println("MOON $moon: $count JPL samples, max 3D error $maxError Rj")
  }
 }
 @Test fun projectionAndLightTimeArePhysical(){val t=Instant.parse("2026-12-28T20:00:00Z");val s=science.system(t);assertTrue(s.lightMinutes in 30.0..55.0);assertTrue(s.projectedPolarRatio in POLAR_RATIO..1.0);assertEquals(4,s.moons.size);s.moons.forEach{assertTrue(it.east.isFinite()&&it.north.isFinite());assertTrue(hypot(hypot(it.east,it.north),it.depth) in 5.0..28.0)}}
 @Test fun crossingsBracketActualLimb(){val t=Instant.parse("2026-12-28T00:00:00Z");val events=science.events(t,site);val moons=events.filter{it.experimental};assertTrue(moons.isNotEmpty());for(e in moons){val name=e.title.substringBefore(' ');val a=science.system(e.instant.minusSeconds(2)).moons.first{it.name==name};val b=science.system(e.instant.plusSeconds(2)).moons.first{it.name==name};assertTrue(a.limb*b.limb<0);if("enters" in e.title)assertTrue(b.limb<0)else assertTrue(b.limb>0)};assertEquals(events.sortedBy{it.instant},events);assertEquals(events.distinctBy{it.instant to it.title},events)}
 @Test fun twilightMatchesSolarAltitude(){val n=(science.engine.night(LocalDate.parse("2025-01-15"),Target.JUPITER,site) as Calculation.Available).value;for(e in n.crossings){val angle=when(e.kind){Crossing.Kind.CIVIL_DAWN,Crossing.Kind.CIVIL_DUSK->-6.0;Crossing.Kind.NAUTICAL_DAWN,Crossing.Kind.NAUTICAL_DUSK->-12.0;Crossing.Kind.ASTRO_DAWN,Crossing.Kind.ASTRO_DUSK->-18.0;else->continue};assertEquals(angle,science.position(e.instant,site,Target.SUN).altitude,.001)}}
 @Test fun daylightSavingAndPolarNights(){val a=(science.engine.night(LocalDate.parse("2025-03-29"),Target.JUPITER,site) as Calculation.Available).value;assertEquals(23,Duration.between(a.start,a.end).toHours());val b=(science.engine.night(LocalDate.parse("2025-10-25"),Target.JUPITER,site) as Calculation.Available).value;assertEquals(25,Duration.between(b.start,b.end).toHours());val polar=site.copy(latitude=89.0);val n=(science.engine.night(LocalDate.parse("2025-06-21"),Target.JUPITER,polar) as Calculation.Available).value;assertTrue(n.crossings.none{it.kind==Crossing.Kind.SUNSET||it.kind==Crossing.Kind.SUNRISE})}
 @Test fun rejectInvalidSiteAndTimes(){assertThrows(IllegalArgumentException::class.java){site.copy(latitude=Double.NaN)};assertThrows(IllegalArgumentException::class.java){site.copy(longitude=181.0)};assertThrows(IllegalArgumentException::class.java){resolveLocal(LocalDateTime.parse("2025-03-30T03:30"),site.zone)};assertThrows(IllegalArgumentException::class.java){resolveLocal(LocalDateTime.parse("2025-10-26T03:30"),site.zone)};assertEquals(Calculation.OutOfCoverage,science.engine.position(Target.JUPITER,Instant.parse("1900-01-01T00:00:00Z"),site))}
 @Test fun opticsAndCalendarExport(){assertEquals(.14954198435,Optics.sampling(2000.0,2.9,2.0),1e-8);assertEquals(400.0,Optics.magnification(2000.0,10.0,2.0),1e-10);assertThrows(IllegalArgumentException::class.java){Optics.sampling(0.0,2.9,2.0)};val t=Instant.parse("2026-12-28T20:00:00Z");val ics=CalendarExport.ics(listOf(JovianEvent(t,"Io, centre; transit","line1\nline2",true)),t);assertTrue(ics.contains("DTSTART:20261228T200000Z"));assertTrue(ics.contains("[Experimental] Io\\, centre\\; transit"));assertTrue(ics.contains("line1\\nline2"));assertTrue(ics.endsWith("END:VCALENDAR\r\n"))}
}
