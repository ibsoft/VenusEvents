package org.ibsoft.venusevents

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable fun Clouds(){
 var selected by remember{mutableIntStateOf(0)};var pattern by remember{mutableIntStateOf(0)};var full by remember{mutableStateOf<String?>(null)};val c=LocalContext.current;val g=Greek.current
 Page{
 Heading("Cloud observatory","Παρατηρητήριο νεφών")
 Text(t("Follow the discontinuity","Ακολουθήστε την ασυνέχεια"),color=Gold,fontSize=18.sp)
 Small(t("An offline scientific atlas, with real observations and clear wavelength context.","Επιστημονικός άτλαντας εκτός σύνδεσης, με πραγματικές παρατηρήσεις και εξηγήσεις για κάθε μήκος κύματος."))
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(t("Discontinuity","Ασυνέχεια"),t("Cloud patterns","Μοτίβα νεφών"),t("Protocol","Πρωτόκολλο")).forEachIndexed{i,n->FilterChip(selected==i,{selected=i},label={Text(n)})}}
 if(selected==1)Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(t("Y feature","Σχήμα Υ"),t("Equatorial","Ισημερινά"),t("Streaks","Λωρίδες"),t("Polar hoods","Πολικές καλύπτρες"),t("Compare","Σύγκριση")).forEachIndexed{i,n->FilterChip(pattern==i,{pattern=i},label={Text(n)})}}
 val indices=when(selected){0->listOf(0,1,3);1->listOf(listOf(4,8,9,10,6)[pattern]);else->listOf(2,7)}
 indices.forEach{idx->val a=guides[idx];CardBlock(if(g)a.el else a.en){
 a.image?.let{name->Box(Modifier.fillMaxWidth().clickable{full=name}.background(Color.Black,RoundedCornerShape(12.dp))){Asset(name,Modifier.fillMaxWidth().height(if(name.startsWith("cd"))370.dp else 290.dp))};Small(t("Tap image to zoom and pan","Πατήστε την εικόνα για μεγέθυνση και μετακίνηση"))}
 Text(if(g)a.bodyEl else a.bodyEn,lineHeight=23.sp)
 if(a.credit.isNotEmpty())Small(a.credit)
 }}
 CardBlock(t("Scientific sources","Επιστημονικές πηγές")){
 Source("Kardasis et al. · Atmosphere 2022 · CC BY 4.0","https://doi.org/10.3390/atmos13020348")
 Source("Peralta et al. · A&A 2023 · 2022 campaign","https://doi.org/10.1051/0004-6361/202244822")
 Source("NASA · Mariner 10 / PIA23791","https://science.nasa.gov/photojournal/venus-from-mariner-10/")
 Source("NASA · Galileo infrared cloud patterns","https://science.nasa.gov/photojournal/infrared-image-of-low-clouds-on-venus/")
 Source("NASA · Galileo polar hoods","https://science.nasa.gov/photojournal/four-views-of-venus-high-pass-filter/")
 Source("NASA · Hubble Venus cloud tops","https://science.nasa.gov/asset/hubble/venus-cloud-tops/")
 Small(t("Images and guide are bundled offline. Source links open your browser and require internet. Original scientific image annotations remain in their published language.","Εικόνες και οδηγός περιλαμβάνονται εκτός σύνδεσης. Οι σύνδεσμοι πηγών ανοίγουν στον περιηγητή και απαιτούν διαδίκτυο. Οι αρχικές επιγραφές των επιστημονικών εικόνων διατηρούν τη γλώσσα της δημοσίευσης."))
 }
 }
 full?.let{name->Dialog(onDismissRequest={full=null},properties=DialogProperties(usePlatformDefaultWidth=false)){Surface(Modifier.fillMaxSize(),color=Color.Black){Column{Row(Modifier.statusBarsPadding().fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){TextButton(onClick={full=null}){Text(t("Close","Κλείσιμο"))};Text(t("Pinch to zoom • drag to pan","Μεγέθυνση με δύο δάχτυλα"),color=Blue,modifier=Modifier.padding(14.dp),fontSize=12.sp)};var zoom by remember(name){mutableFloatStateOf(1f)};var offset by remember(name){mutableStateOf(Offset.Zero)};Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().pointerInput(name){detectTransformGestures{_,pan,z,_->zoom=(zoom*z).coerceIn(1f,6f);offset=if(zoom==1f)Offset.Zero else offset+pan}},contentAlignment=Alignment.Center){Asset(name,Modifier.fillMaxSize().graphicsLayer{scaleX=zoom;scaleY=zoom;translationX=offset.x;translationY=offset.y})};TextButton(onClick={zoom=1f;offset=Offset.Zero},modifier=Modifier.navigationBarsPadding()){Text(t("Reset view","Επαναφορά"))}}}}}
}
@Composable fun Source(label:String,url:String){val c=LocalContext.current;TextButton(onClick={open(c,url)}){Text(label,color=Blue)}}
@Composable fun Atmosphere(){var sel by remember{mutableIntStateOf(2)};var diagram by remember{mutableStateOf(false)};val g=Greek.current
 if(diagram)ScientificImageDialog(if(g)"atmosphere-el.png" else "atmosphere-en.png"){diagram=false}
 Page{
 Heading("Inside the atmosphere","Μέσα στην ατμόσφαιρα")
 Small(t("Select a layer to explore the science and what your camera samples.","Επιλέξτε στρώμα για την επιστήμη και την περιοχή που δειγματοληπτεί η κάμερά σας."))
 CardBlock(t("Atmosphere cross-section","Τομή της ατμόσφαιρας")){
 Box(Modifier.fillMaxWidth().clickable{diagram=true}){Asset(if(g)"atmosphere-el.png" else "atmosphere-en.png",Modifier.fillMaxWidth().aspectRatio(.8f))}
 Small(t("Original scientific diagram • tap to zoom. Approximate altitude ranges and representative values; not a photograph.","Πρωτότυπο επιστημονικό διάγραμμα • πατήστε για μεγέθυνση. Προσεγγιστικά ύψη και ενδεικτικές τιμές· δεν είναι φωτογραφία."))
 }
 CardBlock(t("Vertical structure","Κατακόρυφη δομή")){
 layers.forEachIndexed{i,l->Surface(onClick={sel=i},color=Color(l.color).copy(alpha=if(i==sel).32f else .10f),shape=RoundedCornerShape(12.dp),border=BorderStroke(if(i==sel)2.dp else 1.dp,Color(l.color).copy(alpha=.6f)),modifier=Modifier.fillMaxWidth()){
 Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.width(4.dp).height(32.dp).background(Color(l.color)));Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(if(g)l.el else l.en,fontWeight=FontWeight.Medium,fontSize=14.sp);Text(l.range,color=Color(l.color),fontSize=12.sp)};Text(if(i==sel)"●"else"○",color=Color(l.color))}
 }}
 Small(t("Schematic bands, not to vertical scale. Boundaries are approximate and vary with latitude and cloud state.","Σχηματικές ζώνες, όχι σε κατακόρυφη κλίμακα. Τα όρια είναι προσεγγιστικά και μεταβάλλονται με πλάτος και κατάσταση νεφών."))
 }
 val l=layers[sel];CardBlock(if(g)l.el else l.en){Text(l.range,color=Color(l.color),fontSize=26.sp);Text(if(g)l.elText else l.enText,lineHeight=24.sp)}
 CardBlock(t("Wavelength → atmospheric region","Μήκος κύματος → ατμοσφαιρική περιοχή")){
 Text(t("UV ~350–400 nm → upper-cloud contrast","UV ~350–400 nm → αντίθεση ανώτερων νεφών"),color=Color(0xFFADBDF0))
 Text(t("Dayside NIR ~0.8–1.0 μm → deeper cloud contrast; CD observing","Ημερήσιο NIR ~0,8–1,0 μm → βαθύτερη αντίθεση· ασυνέχεια"),color=Gold)
 Text(t("Nightside ~1.7–2.3 μm windows → thermal emission modulated by clouds","Νυχτερινά παράθυρα ~1,7–2,3 μm → θερμική εκπομπή που διαμορφώνεται από νέφη"),color=Color(0xFFD59B63))
 Small(t("These are broad sensitivity regions. A filter does not isolate a thin physical slice. Dayside reflected light and nightside thermal emission are different measurements.","Είναι ευρείες περιοχές ευαισθησίας. Ένα φίλτρο δεν απομονώνει λεπτή φυσική τομή. Το ανακλώμενο ημερήσιο φως και η νυχτερινή θερμική εκπομπή είναι διαφορετικές μετρήσεις."))
 }
 CardBlock(t("Temperature & pressure landmarks","Ενδεικτικές θερμοκρασίες & πιέσεις")){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Metric("0 km","≈465 °C");Metric("50 km","≈30–70 °C");Metric("70 km","≈−45 °C")}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Metric(t("Surface","Επιφάνεια"),"≈92 bar");Metric("50 km","≈1 bar");Metric("70 km","≈0.04 bar")}
 Small(t("Representative values from atmospheric profiles, not an instantaneous profile or weather forecast. Temperature and pressure are not linear with altitude.","Ενδεικτικές τιμές από ατμοσφαιρικά προφίλ, όχι στιγμιαίο προφίλ ή πρόγνωση καιρού. Θερμοκρασία και πίεση δεν αλλάζουν γραμμικά με το ύψος."))
 }
 CardBlock(t("Read the science","Διαβάστε την επιστήμη")){
 Source("NASA · Venus facts","https://science.nasa.gov/venus/venus-facts/")
 Source("ESA · Venus at invisible wavelengths","https://www.esa.int/Science_Exploration/Space_Science/Venus_Express/Venus_comes_to_life_at_wavelengths_invisible_to_human_eyes")
 Source("NASA · Atmospheric structure (2024)","https://ntrs.nasa.gov/citations/20240000076")
 }
 }
}
fun eventName(k:Int,g:Boolean)=tr(g,listOf("Greatest western elongation","Greatest eastern elongation","Inferior conjunction","Superior conjunction","Peak visual brightness","Geometric half phase")[k],listOf("Μέγιστη δυτική αποχή","Μέγιστη ανατολική αποχή","Κατώτερη σύνοδος","Ανώτερη σύνοδος","Μέγιστη οπτική λαμπρότητα","Γεωμετρική ημιφάση")[k])
@Composable fun Events(select:(Instant)->Unit){
 var year by remember{mutableIntStateOf(LocalDate.now().year.coerceIn(2026,2030))};var month by remember{mutableIntStateOf(LocalDate.now().monthValue)};var data by remember{mutableStateOf<List<VenusEvent>?>(null)};val g=Greek.current;val z=ZoneId.systemDefault()
 LaunchedEffect(year){data=null;data=withContext(Dispatchers.Default){Science.events(year)}}
 Page{
 Heading("Venus event calendar","Ημερολόγιο Αφροδίτης")
 Small(t("2026–2030 • calculated locally • device time zone","2026–2030 • τοπικοί υπολογισμοί • ζώνη ώρας συσκευής"))
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){(2026..2030).forEach{y->FilterChip(year==y,{year=y},label={Text("$y")})}}
 CardBlock{
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){TextButton(onClick={month=if(month==1)12 else month-1}){Text("‹",fontSize=28.sp)};Text(YearMonth.of(year,month).format(DateTimeFormatter.ofPattern("MMMM yyyy",if(g)Locale.forLanguageTag("el")else Locale.ENGLISH)),fontWeight=FontWeight.Bold);TextButton(onClick={month=if(month==12)1 else month+1}){Text("›",fontSize=28.sp)}}
 val start=LocalDate.of(year,month,1);val offset=start.dayOfWeek.value-1;val count=start.lengthOfMonth();val marked=data.orEmpty().groupBy{it.instant.atZone(z).toLocalDate()}
 Row(Modifier.fillMaxWidth()){(if(g)listOf("Δ","Τ","Τ","Π","Π","Σ","Κ")else listOf("M","T","W","T","F","S","S")).forEach{Text(it,Modifier.weight(1f),textAlign=TextAlign.Center,color=Blue,fontSize=12.sp)}}
 for(row in 0 until (offset+count+6)/7){Row(Modifier.fillMaxWidth()){for(col in 0..6){val day=row*7+col-offset+1;val valid=day in 1..count;val d=if(valid)start.withDayOfMonth(day)else null;val events=marked[d].orEmpty();Box(Modifier.weight(1f).height(42.dp).padding(2.dp).background(if(events.isNotEmpty())Gold.copy(alpha=.22f)else Color.Transparent,RoundedCornerShape(8.dp)).clickable(enabled=valid){select(events.firstOrNull()?.instant?:d!!.atTime(18,0).atZone(z).toInstant())},contentAlignment=Alignment.Center){if(valid)Text("$day"+if(events.isNotEmpty())"•"else"",color=if(events.isNotEmpty())Gold else Color.White,fontSize=13.sp)}}}}
 Small(t("Highlighted days contain events. Tap a date to open its local observing view.","Οι τονισμένες ημέρες περιέχουν γεγονότα. Πατήστε ημερομηνία για το τοπικό παράθυρο παρατήρησης."))
 }
 if(data==null)CircularProgressIndicator()else data!!.forEach{e->CardBlock(eventName(e.kind,g)){Text(stamp(e.instant),fontWeight=FontWeight.Bold);Small("UTC: ${stamp(e.instant,ZoneOffset.UTC)}")
 if(e.kind<=1)Text("${num(e.value,2)}° · "+if(e.kind==0)t("Morning apparition","Πρωινή εμφάνιση")else t("Evening apparition","Βραδινή εμφάνιση"))
 if(e.kind==4)Text(t("Visual magnitude: ","Οπτικό μέγεθος: ")+num(e.value,2))
 if(e.kind==5)Small(t("50% geometric illumination. The observed dichotomy can differ due to atmospheric scattering.","Γεωμετρικός φωτισμός 50%. Η παρατηρούμενη διχοτομία μπορεί να διαφέρει λόγω ατμοσφαιρικής σκέδασης."))
 Button(onClick={select(e.instant)}){Text(t("View & plan","Προβολή & σχεδιασμός"))}
 }}
 Small(t("Astronomy Engine • global orbital events, not cloud-discontinuity predictions. Conjunction is defined by heliocentric relative longitude; it is not the instant of minimum angular separation.","Astronomy Engine • παγκόσμια τροχιακά γεγονότα, όχι προβλέψεις ασυνέχειας νεφών. Η σύνοδος ορίζεται από σχετικό ηλιοκεντρικό μήκος· δεν είναι η στιγμή ελάχιστης γωνιακής απόστασης."))
 }
}

@Composable fun ScientificImageDialog(name:String,close:()->Unit){
 Dialog(onDismissRequest=close,properties=DialogProperties(usePlatformDefaultWidth=false)){
 Surface(Modifier.fillMaxSize(),color=Back){Column{
 TextButton(onClick=close,modifier=Modifier.statusBarsPadding()){Text(t("Close","Κλείσιμο"))}
 var zoom by remember{mutableFloatStateOf(1f)};var offset by remember{mutableStateOf(Offset.Zero)}
 Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().pointerInput(name){detectTransformGestures{_,pan,z,_->zoom=(zoom*z).coerceIn(1f,6f);offset=if(zoom==1f)Offset.Zero else offset+pan}},contentAlignment=Alignment.Center){Asset(name,Modifier.fillMaxSize().graphicsLayer{scaleX=zoom;scaleY=zoom;translationX=offset.x;translationY=offset.y})}
 TextButton(onClick={zoom=1f;offset=Offset.Zero},modifier=Modifier.navigationBarsPadding()){Text(t("Reset view","Επαναφορά"))}
 }}
 }
}
