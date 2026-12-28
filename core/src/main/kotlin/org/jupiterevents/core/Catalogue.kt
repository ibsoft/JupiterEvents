package org.jupiterevents.core

import java.time.Instant

data class CatalogueEvent(val begin:Instant,val end:Instant,val maximum:Instant,val causing:Int,val affected:Int,val type:String,val phase:String,val mutual:Boolean,val impact:Double?,val fluxDrop:Double?) {
 val code:String get()=when(type){"Transit"->"TR";"Shadow"->"SH";"Occultation"->"OC";"Eclipse"->"EC";else->type}+if(mutual)"(${when(phase){"Total"->"T";"Partial"->"P";"Annular"->"A";"Penumbral"->"p";else->"?"}})" else ".${phase.first()}"
}
object EventCatalogue {
 val first:Instant=Instant.parse("2026-01-01T00:00:00Z")
 val until:Instant=Instant.parse("2031-01-01T00:00:00Z")
 fun parse(lines:Sequence<String>):List<CatalogueEvent> = lines.filter{it.isNotBlank()&&!it.startsWith("#")}.map {line->
  val p=line.split('\t');require(p.size==10)
  CatalogueEvent(Instant.parse(p[0]),Instant.parse(p[1]),Instant.parse(p[2]),p[3].toInt(),p[4].toInt(),p[5],p[6],p[7]=="1",p[8].toDoubleOrNull(),p[9].toDoubleOrNull()).also{
   require(it.begin>=first&&it.begin<until&&it.end>=it.begin&&it.maximum>=it.begin&&it.maximum<=it.end)
   require(it.causing in setOf(501,502,503,504,599)&&it.affected in setOf(501,502,503,504,599))
  }
 }.toList().also{require(it.zipWithNext().all{(a,b)->a.begin<=b.begin})}
}
