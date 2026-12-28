package org.jupiterevents.core
import org.junit.Test
import org.junit.Assert.*
import java.time.Instant
import java.time.Duration
class FeaturesTest {
 @Test fun datedFeatureWrapAndTransit(){
  val start=Instant.parse("2026-12-28T12:00:00Z")
  assertEquals(1.0,FeatureReference("test",359.0,start,2.0).longitudeAt(start.plusSeconds(86400)),1e-9)
  val science=JupiterScience();val expected=start.plusSeconds(12345)
  val ref=FeatureReference("test",science.centralMeridians(expected).systemII,expected,0.0)
  val transits=science.featureTransits(ref,start,start.plusSeconds(86400))
  assertTrue(transits.any{kotlin.math.abs(Duration.between(expected,it).toMillis())<100})
  assertTrue(transits.size in 2..3)
 }
}
