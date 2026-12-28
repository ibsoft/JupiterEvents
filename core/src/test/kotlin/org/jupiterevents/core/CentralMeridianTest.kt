package org.jupiterevents.core
import org.junit.Test
import org.junit.Assert.*
import java.time.Instant
import kotlin.math.abs
class CentralMeridianTest {
 @Test fun geocentricSystemIIIComparedWithHorizons(){
  val science=JupiterScience()
  val expected=listOf(282.852536,140.513967,358.175536,215.837241,73.499080)
  expected.forEachIndexed{i,reference->
   val cm=science.centralMeridians(Instant.parse("2026-12-28T00:00:00Z").plusSeconds(i*21600L))
   val error=abs((cm.systemIII-reference+540)%360-180)
   println("CM III benchmark $i: ${cm.systemIII}, reference $reference, error $error deg")
   assertTrue("System III differs from Horizons by $error degrees",error<0.1)
   assertTrue(listOf(cm.systemI,cm.systemII,cm.systemIII).all{it>=0&&it<360})
  }
 }
}
