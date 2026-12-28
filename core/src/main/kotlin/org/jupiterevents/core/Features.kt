package org.jupiterevents.core

import java.time.Instant
import java.time.Duration
import kotlin.math.abs

data class FeatureReference(val name:String,val longitudeII:Double,val epoch:Instant,val driftDegreesPerDay:Double){
 init{require(longitudeII.isFinite()&&longitudeII>=0&&longitudeII<360);require(driftDegreesPerDay.isFinite()&&abs(driftDegreesPerDay)<=20)}
 fun longitudeAt(time:Instant):Double=wrap(longitudeII+Duration.between(epoch,time).seconds/86400.0*driftDegreesPerDay)
 private fun wrap(value:Double)=((value%360)+360)%360
}
/** Local central-meridian crossings for an explicitly supplied dated feature reference. */
fun JupiterScience.featureTransits(reference:FeatureReference,start:Instant,end:Instant):List<Instant>{
 require(end>start&&Duration.between(start,end).seconds<=172800)
 fun difference(t:Instant)=((centralMeridians(t).systemII-reference.longitudeAt(t)+540)%360)-180
 val result=mutableListOf<Instant>()
 var a=start;var previous=difference(a)
 if(abs(previous)<1e-8)result+=a
 while(a<end){
  val b=minOf(a.plusSeconds(600),end);val next=difference(b)
  if(previous<0&&next>=0&&next-previous<180){
   var lo=a;var hi=b
   repeat(18){val mid=lo.plusMillis(Duration.between(lo,hi).toMillis()/2);if(difference(mid)<0)lo=mid else hi=mid}
   if(hi<end)result+=hi
  }
  a=b;previous=next
 }
 return result
}
