package org.ibsoft.venusevents
import org.junit.Test
import org.junit.Assert.*
import java.time.*
import io.github.cosinekitty.astronomy.*

class ScienceTest {
 @Test fun daylightSavingDays(){val z=ZoneId.of("Europe/Athens");assertEquals(93,Science.samples(LocalDate.of(2027,3,28),Site(),z).size);assertEquals(101,Science.samples(LocalDate.of(2027,10,31),Site(),z).size)}
 @Test fun epochRoundTrip(){val i=Instant.parse("2027-01-03T12:34:56Z");assertEquals(i,Science.instant(Science.time(i)))}
 @Test fun elongationReferenceIMCCE(){val e=Science.events(2027).first{it.kind==0};assertTrue(e.instant>=Instant.parse("2027-01-02T00:00:00Z")&&e.instant<Instant.parse("2027-01-05T00:00:00Z"));assertEquals(47.0,e.value,0.3)}
 @Test fun yearsThrough2030(){for(y in 2026..2030){val events=Science.events(y);assertTrue(events.isNotEmpty());assertEquals(events.sortedBy{it.instant},events);assertTrue(events.all{it.instant.atZone(ZoneOffset.UTC).year==y});assertTrue(events.map{it.instant}.distinct().size==events.size);for(e in events.filter{it.kind==5})assertEquals(.5,illumination(Body.Venus,Science.time(e.instant)).phaseFraction,1e-6)}}
 @Test fun locationAffectsAltitudeNotPhase(){val i=Instant.parse("2027-01-03T04:00:00Z");val a=Science.state(i,Site());val b=Science.state(i,Site("Sydney",-33.86,151.2,0.0));assertTrue("Athens=${a.altitude}; Sydney=${b.altitude}",kotlin.math.abs(a.altitude-b.altitude)>0.1);assertEquals(a.fraction,b.fraction,1e-12);assertTrue(a.diameter in 9.0..70.0);assertTrue(a.separation in 0.0..49.0)}
 @Test fun samplesAndValidation(){val x=Science.samples(LocalDate.of(2027,1,3),Site(),ZoneId.of("Europe/Athens"));assertEquals(97,x.size);assertEquals(86400,Duration.between(x.first().instant,x.last().instant).seconds);assertTrue(x.all{it.venus in -90.0..90.0&&it.sun in -90.0..90.0});assertFalse(Science.validSite(Double.NaN,0.0,0.0));assertFalse(Science.validSite(91.0,0.0,0.0));assertTrue(Science.validSite(-90.0,180.0,-100.0))}
}
