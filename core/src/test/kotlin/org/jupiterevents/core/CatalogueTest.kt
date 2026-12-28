package org.jupiterevents.core
import org.junit.Test
import org.junit.Assert.*
import java.io.File
import java.time.Instant
class CatalogueTest{
 private fun catalogue()=File("../app/src/main/assets/events-2026-2030.tsv").bufferedReader().use{EventCatalogue.parse(it.lineSequence())}
 @Test fun coverageAndContacts(){
  val a=catalogue();assertEquals(11818,a.size);assertEquals(282,a.count{it.mutual})
  assertEquals(setOf("2026","2027","2028","2029","2030"),a.map{it.begin.toString().take(4)}.toSet())
  assertTrue(a.any{it.begin.toString().startsWith("2028-12-31")});assertTrue(a.any{it.begin.toString().startsWith("2028-02-29")});assertTrue(a.any{it.begin.toString().startsWith("2030-12-31")})
  assertEquals(setOf("TR.I","TR.E","SH.I","SH.E","OC.D","OC.R","EC.D","EC.R"),a.filter{!it.mutual}.map{it.code}.toSet())
  assertTrue(a.all{it.begin<=it.maximum&&it.maximum<=it.end});assertEquals(a.size,a.distinct().size)
 }
 @Test fun officialMutualRecordPreservesUtcAndBodies(){
  val a=catalogue().first{it.mutual};assertEquals(Instant.parse("2026-05-11T02:36:32.092Z"),a.begin);assertEquals(501,a.causing);assertEquals(502,a.affected);assertEquals("EC(P)",a.code);assertEquals(Instant.parse("2026-05-11T03:48:45.896Z"),a.end)
 }
}
