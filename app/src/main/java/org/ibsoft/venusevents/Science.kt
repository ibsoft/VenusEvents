package org.ibsoft.venusevents

import io.github.cosinekitty.astronomy.*
import java.time.*
import kotlin.math.*

data class Site(val name:String="Athens",val lat:Double=37.9838,val lon:Double=23.7275,val height:Double=100.0)
data class VenusState(val altitude:Double,val azimuth:Double,val sunAlt:Double,val separation:Double,val fraction:Double,val mag:Double,val diameter:Double,val distance:Double,val morning:Boolean,val limbAngle:Double)
data class SkySample(val instant:Instant,val venus:Double,val sun:Double)
data class VenusEvent(val instant:Instant,val kind:Int,val value:Double=0.0)
object Science {
 fun time(i:Instant)=Time(i.toEpochMilli()/86400000.0-10957.5)
 fun instant(t:Time):Instant=Instant.ofEpochMilli(t.toMillisecondsSince1970())
 fun state(i:Instant,s:Site):VenusState {
  val t=time(i);val o=Observer(s.lat,s.lon,s.height)
  val v=equator(Body.Venus,t,o,EquatorEpoch.OfDate,Aberration.Corrected)
  val u=equator(Body.Sun,t,o,EquatorEpoch.OfDate,Aberration.Corrected)
  val h=horizon(t,o,v.ra,v.dec,Refraction.Normal);val sh=horizon(t,o,u.ra,u.dec,Refraction.Normal)
  val f=illumination(Body.Venus,t);val e=elongation(Body.Venus,t)
  val dr=Math.toRadians((u.ra-v.ra)*15);val ds=Math.toRadians(u.dec);val dv=Math.toRadians(v.dec)
  val pa=Math.toDegrees(atan2(cos(ds)*sin(dr),sin(ds)*cos(dv)-cos(ds)*sin(dv)*cos(dr)))
  return VenusState(h.altitude,h.azimuth,sh.altitude,e.elongation,f.phaseFraction,f.mag,2*atan(6051.8/(v.dist*149597870.7))*206264.806,v.dist,e.visibility==Visibility.Morning,pa)
 }
 fun samples(d:LocalDate,s:Site,z:ZoneId):List<SkySample> { val start=d.atStartOfDay(z).toInstant();val end=d.plusDays(1).atStartOfDay(z).toInstant();val count=(Duration.between(start,end).seconds/900).toInt();return (0..count).map { val t=start.plusSeconds(it*900L);val v=state(t,s);SkySample(t,v.altitude,v.sunAlt) } }
 fun events(year:Int):List<VenusEvent> {
  val begin=time(LocalDate.of(year,1,1).atStartOfDay(ZoneOffset.UTC).toInstant());val end=time(LocalDate.of(year+1,1,1).atStartOfDay(ZoneOffset.UTC).toInstant());val out=mutableListOf<VenusEvent>()
  for((angle,kind) in listOf(0.0 to 2,180.0 to 3)) { var t=begin; repeat(3) { val x=searchRelativeLongitude(Body.Venus,angle,t);if(x.ut<end.ut)out+=VenusEvent(instant(x),kind);t=x.addDays(1.0) } }
  var t=begin;repeat(4){val e=searchMaxElongation(Body.Venus,t);if(e.time.ut<end.ut)out+=VenusEvent(instant(e.time),if(e.visibility==Visibility.Morning)0 else 1,e.elongation);t=e.time.addDays(1.0)}
  t=begin;repeat(4){val e=searchPeakMagnitude(Body.Venus,t);if(e.time.ut<end.ut)out+=VenusEvent(instant(e.time),4,e.mag);t=e.time.addDays(1.0)}
  var prev=illumination(Body.Venus,begin).phaseFraction-0.5
  for(day in 1..367) { val b=begin.addDays(day.toDouble());if(b.ut>end.ut)break;val f=illumination(Body.Venus,b).phaseFraction-0.5
   if(f*prev<0){var lo=b.addDays(-1.0);var hi=b;repeat(24){val m=Time((lo.ut+hi.ut)/2);if((illumination(Body.Venus,lo).phaseFraction-.5)*(illumination(Body.Venus,m).phaseFraction-.5)<=0)hi=m else lo=m};out+=VenusEvent(instant(hi),5)};prev=f }
  return out.sortedBy{it.instant}
 }
 fun validSite(lat:Double,lon:Double,h:Double)=lat.isFinite()&&lon.isFinite()&&h.isFinite()&&lat in -90.0..90.0&&lon in -180.0..180.0&&h in -500.0..10000.0
}
