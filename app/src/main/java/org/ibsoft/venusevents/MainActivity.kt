package org.ibsoft.venusevents

import android.Manifest
import android.app.DatePickerDialog
import android.content.*
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.location.*
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.*
import org.json.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*

val Gold=Color(0xFFF3CC8D);val Blue=Color(0xFF91B7ED);val Back=Color(0xFF090E1B);val Panel=Color(0xFF141E32)
val Greek=staticCompositionLocalOf{false}
fun tr(g:Boolean,en:String,el:String)=if(g)el else en
@Composable fun t(en:String,el:String)=tr(Greek.current,en,el)
fun num(v:Double,n:Int=1)=String.format(Locale.US,"%.${n}f",v)
@Composable fun stamp(i:Instant,z:ZoneId=ZoneId.systemDefault())=DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm",if(Greek.current)Locale.forLanguageTag("el")else Locale.ENGLISH).format(i.atZone(z))
fun notice(c:Context,s:String)=Toast.makeText(c,s,Toast.LENGTH_LONG).show()
fun open(c:Context,url:String){runCatching{c.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}.onFailure{notice(c,"No browser available / Δεν υπάρχει πρόγραμμα περιήγησης")}}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent { VenusApp() }
    }
}
@Composable fun VenusApp(){
 val c=LocalContext.current;val prefs=remember{c.getSharedPreferences("venus",0)}
 var greek by remember{mutableStateOf(prefs.getBoolean("greek",false))};var night by remember{mutableStateOf(prefs.getBoolean("night",false))}
 var splash by rememberSaveable{mutableStateOf(true)};var tab by rememberSaveable{mutableIntStateOf(0)}
 var site by remember{mutableStateOf(Site(prefs.getString("name","Athens")!!,prefs.getString("lat","37.9838")!!.toDouble(),prefs.getString("lon","23.7275")!!.toDouble(),prefs.getString("height","100")!!.toDouble()))}
 var whenMs by rememberSaveable{mutableLongStateOf(System.currentTimeMillis())}
 BackHandler(enabled=tab!=0&&!splash){tab=0}
 val scheme=darkColorScheme(primary=if(night)Color(0xFFEF7474)else Gold,secondary=Blue,background=Back,surface=Panel,onSurface=Color(0xFFE7EAF2))
 CompositionLocalProvider(Greek provides greek){MaterialTheme(colorScheme=scheme){
 Box(Modifier.fillMaxSize()){
 if(splash) Splash{ splash=false } else Scaffold(containerColor=Back,topBar={Column(Modifier.fillMaxWidth().background(Back).statusBarsPadding().padding(horizontal=18.dp,vertical=10.dp)){Row(verticalAlignment=Alignment.CenterVertically){Image(painterResource(R.drawable.venus_photo),null,Modifier.size(32.dp).clip(CircleShape));Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text("VenusEvents",fontWeight=FontWeight.Bold,fontSize=20.sp);Text(t("Clouds • light • discovery","Νέφη • φως • ανακάλυψη"),color=Blue,fontSize=11.sp)};TextButton(onClick={tab=5}){Text("⚙",fontSize=22.sp)}}}},bottomBar={
 NavigationBar(containerColor=Panel){val names=listOf(t("Today","Σήμερα"),t("Events","Γεγονότα"),t("Clouds","Νέφη"),t("Layers","Στρώματα"),t("Journal","Ημερολόγιο"));val icons=listOf(R.drawable.ic_moon,R.drawable.ic_star,R.drawable.ic_camera,R.drawable.ic_guide,R.drawable.ic_telescope)
 names.forEachIndexed{i,n->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(painterResource(icons[i]),null,Modifier.size(22.dp))},label={Text(n,fontSize=10.sp,maxLines=1)})}}}
 ){padding->Box(Modifier.padding(padding)){when(tab){
 0->Today(site,Instant.ofEpochMilli(whenMs),{whenMs=it.toEpochMilli()},{tab=2})
 1->Events{whenMs=it.toEpochMilli();tab=0}
 2->Clouds()
 3->Atmosphere()
 4->Journal(site,Instant.ofEpochMilli(whenMs))
 else->Settings(site,{site=it;prefs.edit().putString("name",it.name).putString("lat",it.lat.toString()).putString("lon",it.lon.toString()).putString("height",it.height.toString()).apply()},greek,{greek=it;prefs.edit().putBoolean("greek",it).apply()},night,{night=it;prefs.edit().putBoolean("night",it).apply()},{splash=true})
 }}}
 if(night)Box(Modifier.matchParentSize().background(Color.Red.copy(alpha=.20f)))
 }}}
}
@Composable fun Page(content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp),content=content)}
@Composable fun CardBlock(title:String?=null,content:@Composable ColumnScope.()->Unit){Surface(color=Panel,shape=RoundedCornerShape(22.dp),border=BorderStroke(1.dp,Color(0xFF2B3853)),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(17.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){if(title!=null)Text(title,fontSize=18.sp,fontWeight=FontWeight.SemiBold,color=Gold);content()}}}
@Composable fun Small(s:String){Text(s,fontSize=12.sp,color=Color(0xFFADBBD3),lineHeight=18.sp)}
@Composable fun Heading(a:String,b:String){Text(t(a,b),fontSize=27.sp,fontWeight=FontWeight.Bold);}
@Composable fun Asset(name:String,modifier:Modifier=Modifier){val c=LocalContext.current;val img=remember(name){c.assets.open(name).use{BitmapFactory.decodeStream(it).asImageBitmap()}};Image(img,name,modifier,contentScale=androidx.compose.ui.layout.ContentScale.Fit)}
@Composable fun Splash(done:()->Unit){
 val transition=rememberInfiniteTransition(label="halo");val pulse by transition.animateFloat(.85f,1f,infiniteRepeatable(tween(2400),RepeatMode.Reverse),label="pulse")
 LaunchedEffect(Unit){delay(5200);done()}
 BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()){
 val imageSize=minOf(maxWidth-40.dp,maxHeight*.48f)
 Canvas(Modifier.fillMaxSize()){for(i in 0..65){val x=((i*137)%997)/997f*size.width;val y=((i*73+19)%991)/991f*size.height;drawCircle(Color.White.copy(alpha=.15f+.3f*pulse),if(i%7==0)2f else 1f,Offset(x,y))}}
 Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
 Text("V E N U S E V E N T S",color=Gold,fontWeight=FontWeight.Bold,fontSize=23.sp,textAlign=TextAlign.Center)
 Text(t("BEYOND THE VISIBLE","ΠΕΡΑ ΑΠΟ ΤΟ ΟΡΑΤΟ"),color=Blue,fontSize=11.sp,letterSpacing=3.sp,modifier=Modifier.padding(top=10.dp,bottom=18.dp))
 Box(Modifier.size(imageSize),contentAlignment=Alignment.Center){Canvas(Modifier.fillMaxSize()){drawCircle(Brush.radialGradient(listOf(Gold.copy(alpha=.18f*pulse),Color.Transparent)),radius=size.minDimension/2)};Asset("venus.jpg",Modifier.fillMaxSize().graphicsLayer{scaleX=.94f+.04f*pulse;scaleY=scaleX})}
 Text(t("Explore a world hidden by clouds","Εξερευνήστε έναν κόσμο πίσω από τα νέφη"),fontSize=17.sp,color=Color.White,textAlign=TextAlign.Center,modifier=Modifier.padding(top=16.dp))
 Text(t("Cloud discontinuity • Atmospheric science","Ασυνέχεια νεφών • Ατμοσφαιρική επιστήμη"),color=Blue,fontSize=12.sp,textAlign=TextAlign.Center,modifier=Modifier.padding(top=8.dp))
 Spacer(Modifier.height(20.dp));LinearProgressIndicator(modifier=Modifier.width(120.dp),color=Gold,trackColor=Panel)
 TextButton(onClick=done){Text(t("Explore","Εξερεύνηση"),color=Gold)}
 Text("Mariner 10 · NASA/JPL-Caltech · Kevin M. Gill",fontSize=9.sp,color=Color.Gray,textAlign=TextAlign.Center)
 } }
}
@Composable fun Today(site:Site,instant:Instant,onTime:(Instant)->Unit,onClouds:()->Unit){
 val z=ZoneId.systemDefault();val date=instant.atZone(z).toLocalDate();val c=LocalContext.current;val g=Greek.current
 var state by remember{mutableStateOf<VenusState?>(null)};var samples by remember{mutableStateOf<List<SkySample>>(emptyList())}
 LaunchedEffect(instant,site){state=withContext(Dispatchers.Default){Science.state(instant,site)}}
 LaunchedEffect(date,site){samples=withContext(Dispatchers.Default){Science.samples(date,site,z)}}
 Page{
 Heading("Venus today","Η Αφροδίτη σήμερα")
 Small("${site.name} · ${num(site.lat,3)}°, ${num(site.lon,3)}° · ${z.id}")
 CardBlock{
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){TextButton(onClick={DatePickerDialog(c,{_,y,m,d->onTime(LocalDate.of(y,m+1,d).atTime(instant.atZone(z).toLocalTime()).atZone(z).toInstant())},date.year,date.monthValue-1,date.dayOfMonth).show()}){Text(date.toString())};TextButton(onClick={onTime(Instant.now())}){Text(t("Now","Τώρα"))}}
 Text(stamp(instant),fontSize=18.sp,fontWeight=FontWeight.Medium)
 state?.let{v->Phase(v);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(if(v.morning)t("Morning star","Αυγερινός")else t("Evening star","Αποσπερίτης"),color=Gold);Text("${num(v.fraction*100)}%",fontSize=24.sp,fontWeight=FontWeight.Bold)}
 Small(t("Computed phase · celestial north up, east left. No live cloud texture.","Υπολογισμένη φάση · ουράνιος βορράς πάνω, ανατολή αριστερά. Χωρίς ζωντανή εικόνα νεφών."))
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Metric(t("Diameter","Διάμετρος"),"${num(v.diameter)}″");Metric(t("Magnitude","Μέγεθος"),num(v.mag,2));Metric(t("Distance","Απόσταση"),"${num(v.distance,3)} AU")}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Metric(t("Altitude","Ύψος"),"${num(v.altitude)}°");Metric(t("Azimuth","Αζιμούθιο"),"${num(v.azimuth)}°");Metric(t("Sun distance","Απόστ. Ήλιου"),"${num(v.separation)}°")}
 }
 val minutes=instant.atZone(z).hour*60+instant.atZone(z).minute
 Slider(value=minutes.toFloat(),onValueChange={onTime(date.atTime(LocalTime.ofSecondOfDay(it.toLong()*60)).atZone(z).toInstant())},valueRange=0f..1439f)
 Playback(instant,onTime)
 Small(t("Local time slider · Play advances 10 minutes per step.","Τοπική ώρα · Η αναπαραγωγή προχωρά 10 λεπτά ανά βήμα."))
 }
 CardBlock(t("Altitude & observing window","Ύψος & παράθυρο παρατήρησης")){
 AltitudeChart(samples,instant)
 Small(t("Gold: Venus · blue: Sun · dashed: horizon. Local hours. Refraction uses a standard atmosphere; your real horizon may differ.","Χρυσό: Αφροδίτη · μπλε: Ήλιος · διακεκομμένη: ορίζοντας. Τοπικές ώρες. Τυπική ατμοσφαιρική διάθλαση· ο πραγματικός ορίζοντας διαφέρει."))
 val good=samples.filter{it.venus>=15&&it.sun<=-3}
 if(good.isEmpty())Text(t("No sampled interval with Venus ≥15° and Sun ≤−3° on this date.","Δεν βρέθηκε δείγμα με Αφροδίτη ≥15° και Ήλιο ≤−3° αυτή την ημέρα.")) else {val best=good.maxBy{it.venus};Text(t("Best sampled twilight/dark altitude: ","Καλύτερο ύψος σε λυκόφως/σκοτάδι: ")+"${num(best.venus)}° · ${stamp(best.instant)}");Small(t("15-minute samples; a planning aid, not a seeing forecast.","Δείγματα ανά 15 λεπτά· βοήθημα σχεδιασμού, όχι πρόγνωση seeing."))}
 }
 CardBlock(t("Cloud-discontinuity observing","Παρατήρηση ασυνέχειας νεφών")){Text(t("Plan the geometry here, then compare your NIR images with the scientific atlas. There is no reliable automatic cloud-front prediction without recent observations.","Σχεδιάστε τη γεωμετρία εδώ και συγκρίνετε τις εικόνες NIR με τον επιστημονικό άτλαντα. Δεν υπάρχει αξιόπιστη αυτόματη πρόβλεψη του μετώπου χωρίς πρόσφατες παρατηρήσεις."));Button(onClick=onClouds){Text(t("Open cloud atlas","Άνοιγμα άτλαντα νεφών"))}}
 CardBlock(t("Solar proximity","Εγγύτητα στον Ήλιο")){Text(t("Never point an unfiltered telescope at or near the Sun. Venus can lie close to it; an angular separation shown here is not a safety guarantee. Prefer observing with the Sun below the horizon.","Ποτέ μην στρέφετε αφιλτράριστο τηλεσκόπιο προς ή κοντά στον Ήλιο. Η Αφροδίτη μπορεί να βρίσκεται κοντά του· η εμφανιζόμενη απόσταση δεν εγγυάται ασφάλεια. Προτιμήστε παρατήρηση με τον Ήλιο κάτω από τον ορίζοντα."),color=Gold)}
 }
}
@Composable fun Playback(i:Instant,set:(Instant)->Unit){var play by remember{mutableStateOf(false)};val latest by rememberUpdatedState(i);LaunchedEffect(play){while(play){delay(500);set(latest.plusSeconds(600))}};Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){OutlinedButton(onClick={play=false;set(i.minusSeconds(86400))}){Text("−1d")};Button(onClick={play=!play}){Text(if(play)t("Pause","Παύση")else t("Play","Έναρξη"))};OutlinedButton(onClick={play=false;set(i.plusSeconds(86400))}){Text("+1d")}}}
@Composable fun Metric(name:String,value:String){Column{Text(value,color=Gold,fontSize=18.sp,fontWeight=FontWeight.Medium);Text(name,fontSize=10.sp,color=Blue)}}
@Composable fun Phase(v:VenusState){Canvas(Modifier.fillMaxWidth().height(220.dp)){
 val r=size.minDimension*.42f;val center=Offset(size.width/2,size.height/2)
 drawCircle(Brush.radialGradient(listOf(Color(0xFF293448),Color(0xFF182234)),center,r),r,center)
 val p=Path();val phase=2*v.fraction-1
 val angle=Math.toRadians(v.limbAngle);val sx=-sin(angle);val sy=-cos(angle)
 fun point(x:Double,y:Double)=Offset((center.x+x*sx-y*sy).toFloat(),(center.y+x*sy+y*sx).toFloat())
 for(k in 0..180){val yy=-r+2*r*k/180;val xx=sqrt(max(0.0,(r*r-yy*yy).toDouble()));val q=point(xx,yy.toDouble());if(k==0)p.moveTo(q.x,q.y)else p.lineTo(q.x,q.y)}
 for(k in 180 downTo 0){val yy=-r+2*r*k/180;val xx=-phase*sqrt(max(0.0,(r*r-yy*yy).toDouble()));val q=point(xx,yy.toDouble());p.lineTo(q.x,q.y)}
 p.close();drawPath(p,Brush.radialGradient(listOf(Color(0xFFFFEED1),Color(0xFFC6A56F)),center,r*1.25f))
 drawCircle(Gold.copy(alpha=.2f),r,center,style=androidx.compose.ui.graphics.drawscope.Stroke(1f))
 val paint=android.graphics.Paint().apply{color=android.graphics.Color.LTGRAY;textSize=11.sp.toPx();isAntiAlias=true};drawContext.canvas.nativeCanvas.drawText("N",center.x-5,center.y-r-8,paint);drawContext.canvas.nativeCanvas.drawText("E",center.x-r-24,center.y+4,paint)
}}
@Composable fun AltitudeChart(data:List<SkySample>,selected:Instant){Canvas(Modifier.fillMaxWidth().height(220.dp)){
 if(data.isEmpty())return@Canvas;val left=30.dp.toPx();val bottom=size.height-30f;val w=size.width-left-10f;val h=bottom-12f
 fun y(a:Double)=12f+((90-a)/180*h).toFloat()
 val paint=android.graphics.Paint().apply{color=android.graphics.Color.LTGRAY;textSize=11.sp.toPx()}
 for(a in listOf(-60,-30,0,30,60,90)){drawLine(Color(0xFF33435C),Offset(left,y(a.toDouble())),Offset(left+w,y(a.toDouble())));drawContext.canvas.nativeCanvas.drawText("$a°",0f,y(a.toDouble())+8,paint)}
 drawLine(Color.White.copy(alpha=.6f),Offset(left,y(0.0)),Offset(left+w,y(0.0)),2f,pathEffect=PathEffect.dashPathEffect(floatArrayOf(10f,6f)))
 for(k in 0..4){val x=left+k*w/4;val sample=data[k*(data.size-1)/4];val label=sample.instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"));val xx=(x-paint.measureText(label)/2).coerceIn(0f,size.width-paint.measureText(label));drawContext.canvas.nativeCanvas.drawText(label,xx,size.height-3,paint)}
 for(sun in listOf(false,true)){val p=Path();data.forEachIndexed{idx,d->val x=left+idx*w/(data.size-1);val yy=y(if(sun)d.sun else d.venus);if(idx==0)p.moveTo(x,yy)else p.lineTo(x,yy)};drawPath(p,if(sun)Blue else Gold,style=androidx.compose.ui.graphics.drawscope.Stroke(3f))}
 val x=left+((selected.toEpochMilli()-data.first().instant.toEpochMilli()).toDouble()/(data.last().instant.toEpochMilli()-data.first().instant.toEpochMilli())*w).toFloat();drawLine(Color.White,Offset(x,10f),Offset(x,bottom),2f)
}}
