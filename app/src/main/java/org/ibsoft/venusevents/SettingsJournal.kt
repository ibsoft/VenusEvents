package org.ibsoft.venusevents

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.location.*
import android.net.Uri
import android.os.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import org.json.*
import java.io.File
import java.time.*

@Composable fun Field(value:String,set:(String)->Unit,label:String,numeric:Boolean=false){OutlinedTextField(value,set,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=if(numeric)KeyboardType.Ascii else KeyboardType.Text))}
@Composable fun Settings(site:Site,save:(Site)->Unit,g:Boolean,setG:(Boolean)->Unit,night:Boolean,setNight:(Boolean)->Unit,replay:()->Unit){
 val c=LocalContext.current;val prefs=remember{c.getSharedPreferences("venus",0)}
 var name by remember(site){mutableStateOf(site.name)};var lat by remember(site){mutableStateOf(site.lat.toString())};var lon by remember(site){mutableStateOf(site.lon.toString())};var height by remember(site){mutableStateOf(site.height.toString())}
 var saved by remember{mutableStateOf(prefs.getString("sites","[]")!!)}
 val lm=remember{c.getSystemService(Context.LOCATION_SERVICE)as LocationManager};var listener by remember{mutableStateOf<LocationListener?>(null)};var locating by remember{mutableStateOf(false)};val scope=rememberCoroutineScope()
 fun locate(){
  val fine=c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
  val coarse=c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
  if(!fine&&!coarse)return
  val provider=if(fine&&lm.isProviderEnabled(LocationManager.GPS_PROVIDER))LocationManager.GPS_PROVIDER else if(lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER))LocationManager.NETWORK_PROVIDER else null
  if(provider==null){notice(c,tr(g,"Enable device location, or enter coordinates manually.","Ενεργοποιήστε την τοποθεσία ή εισαγάγετε συντεταγμένες."));return}
  val l=object:LocationListener{override fun onLocationChanged(p:Location){lat=p.latitude.toString();lon=p.longitude.toString();if(p.hasAltitude())height=p.altitude.toString();name=tr(g,"GPS observing site","Θέση παρατήρησης GPS");locating=false;lm.removeUpdates(this);listener=null;notice(c,tr(g,"Coordinates received. Save to apply.","Λήφθηκαν συντεταγμένες. Αποθηκεύστε για εφαρμογή."))}}
  try{listener=l;locating=true;lm.requestLocationUpdates(provider,0L,0f,l,Looper.getMainLooper());scope.launch{delay(30000);if(listener===l){lm.removeUpdates(l);listener=null;locating=false;notice(c,tr(g,"No position yet. Try outdoors or enter coordinates.","Δεν βρέθηκε θέση. Δοκιμάστε σε εξωτερικό χώρο ή εισαγάγετε συντεταγμένες."))}}}catch(e:SecurityException){locating=false;notice(c,tr(g,"Location permission is needed.","Απαιτείται άδεια τοποθεσίας."))}
 }
 DisposableEffect(Unit){onDispose{listener?.let{lm.removeUpdates(it)}}}
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){if(it.values.any{v->v})locate()else notice(c,tr(g,"You can enter a location manually.","Μπορείτε να εισαγάγετε τοποθεσία χειροκίνητα."))}
 Page{
 Heading("Settings","Ρυθμίσεις")
 CardBlock(t("Language & appearance","Γλώσσα & εμφάνιση")){
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){FilterChip(!g,{setG(false)},label={Text("English")});FilterChip(g,{setG(true)},label={Text("Ελληνικά")})}
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(t("Red night tint","Κόκκινη νυχτερινή απόχρωση"),Modifier.weight(1f));Switch(night,setNight)}
 TextButton(onClick=replay){Text(t("Replay splash screen","Επανάληψη αρχικής οθόνης"))}
 }
 CardBlock(t("Observing location","Τοποθεσία παρατήρησης")){
 Small(t("Default: Athens. Set your actual site; all altitude calculations use this location. Times use the device time zone.","Προεπιλογή: Αθήνα. Ορίστε την πραγματική θέση σας· όλοι οι υπολογισμοί ύψους τη χρησιμοποιούν. Οι ώρες ακολουθούν τη ζώνη ώρας της συσκευής."))
 Field(name,{name=it},t("Location name","Όνομα θέσης"));Field(lat,{lat=it},t("Latitude (north +), degrees","Γεωγραφικό πλάτος (βορράς +), μοίρες"),true);Field(lon,{lon=it},t("Longitude (east +), degrees","Γεωγραφικό μήκος (ανατολή +), μοίρες"),true);Field(height,{height=it},t("Elevation, metres","Υψόμετρο, μέτρα"),true)
 OutlinedButton(onClick={permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))},enabled=!locating){Text(if(locating)t("Locating…","Εντοπισμός…")else t("Use GPS","Χρήση GPS"))}
 Button(onClick={val a=lat.replace(',','.').toDoubleOrNull();val b=lon.replace(',','.').toDoubleOrNull();val h=height.replace(',','.').toDoubleOrNull();if(a==null||b==null||h==null||!Science.validSite(a,b,h)||name.isBlank())notice(c,tr(g,"Enter a name, latitude −90…90, longitude −180…180 and valid elevation.","Δώστε όνομα, πλάτος −90…90, μήκος −180…180 και έγκυρο υψόμετρο."))else{val s=Site(name.trim(),a,b,h);save(s);val arr=JSONArray(saved);val out=JSONArray();for(i in 0 until arr.length())if(arr.getJSONObject(i).getString("name")!=s.name)out.put(arr.getJSONObject(i));out.put(JSONObject().put("name",s.name).put("lat",a).put("lon",b).put("height",h));saved=out.toString();prefs.edit().putString("sites",saved).apply();notice(c,tr(g,"Location saved","Η θέση αποθηκεύτηκε"))}}){Text(t("Save location","Αποθήκευση θέσης"))}
 val arr=JSONArray(saved);for(i in 0 until arr.length()){val obj=arr.getJSONObject(i);Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick={save(Site(obj.getString("name"),obj.getDouble("lat"),obj.getDouble("lon"),obj.getDouble("height")))},modifier=Modifier.weight(1f)){Text(obj.getString("name"))};TextButton(onClick={arr.remove(i);saved=arr.toString();prefs.edit().putString("sites",saved).apply()}){Text(t("Remove","Αφαίρεση"))}}}
 }
 CardBlock(t("Credits","Συντελεστές")){
 Text("Ioannis (Yannis) A. Bouhras · IBSoft")
 Text("VenusEvents 1.0.0")
 Small(t("Native offline ephemerides: Astronomy Engine by Don Cross (MIT). Scientific atlas: Kardasis et al. (2022), Peralta et al. (2023); NASA and ESA references. Images are historical observations, not live forecasts.","Τοπικές εφημερίδες: Astronomy Engine του Don Cross (MIT). Επιστημονικός άτλαντας: Kardasis κ.ά. (2022), Peralta κ.ά. (2023), πηγές NASA και ESA. Οι εικόνες είναι ιστορικές παρατηρήσεις, όχι ζωντανές προγνώσεις."))
 Source(t("Image credits & research","Πηγές εικόνων & έρευνα"),"https://doi.org/10.3390/atmos13020348")
 Button(onClick={open(c,"https://www.paypal.com/paypalme/insbhrs/4EUR")}){Text(t("Buy me a coffee · €4","Κεράστε με έναν καφέ · 4 €"))}
 Small(t("Optional support opens PayPal in your browser. The app contains no ads, trackers or network permission. GPS is used only when requested.","Η προαιρετική υποστήριξη ανοίγει το PayPal στον περιηγητή. Χωρίς διαφημίσεις, ιχνηλάτες ή άδεια διαδικτύου. Το GPS χρησιμοποιείται μόνο όταν ζητηθεί."))
 }
 }
}
@Composable fun Journal(site:Site,instant:Instant){
 val c=LocalContext.current;val g=Greek.current;val prefs=remember{c.getSharedPreferences("venus",0)}
 var records by remember{mutableStateOf(prefs.getString("journal","[]")!!)}
 var utc by remember{mutableStateOf(instant.toString().take(19)+"Z")};var filter by remember{mutableStateOf("")};var equipment by remember{mutableStateOf("")};var notes by remember{mutableStateOf("")};var status by remember{mutableIntStateOf(0)};var photo by remember{mutableStateOf<String?>(null)};var deleteId by remember{mutableStateOf<String?>(null)}
 val photoPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->if(uri!=null){try{c.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);photo=uri.toString()}catch(e:Exception){notice(c,tr(g,"Cannot read this image","Δεν είναι δυνατή η ανάγνωση της εικόνας"))}}}
 val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->if(uri!=null)runCatching{c.contentResolver.openOutputStream(uri)!!.use{it.write(JSONObject().put("app","VenusEvents").put("schema",1).put("observations",JSONArray(records)).toString(2).toByteArray())}}.onSuccess{notice(c,tr(g,"Journal exported (image references only)","Το ημερολόγιο εξήχθη (μόνο αναφορές εικόνων)"))}.onFailure{notice(c,tr(g,"Export failed","Η εξαγωγή απέτυχε"))}}
 val statuses=listOf(t("Candidate","Υποψήφια"),t("Non-detection","Μη ανίχνευση"),t("Confirmed externally","Εξωτερική επιβεβαίωση"))
 Page{
 Heading("Observation journal","Ημερολόγιο παρατηρήσεων")
 Small(t("Private, on this device. Record the UTC midpoint of your observation.","Ιδιωτικό, σε αυτή τη συσκευή. Καταγράψτε τον μέσο χρόνο UTC της παρατήρησης."))
 CardBlock(t("New observation","Νέα παρατήρηση")){
 Field(utc,{utc=it},t("UTC · YYYY-MM-DDTHH:MM:SSZ","UTC · ΕΕΕΕ-MM-ΗΗTΩΩ:ΛΛ:ΔΔZ"));TextButton(onClick={utc=Instant.now().toString().take(19)+"Z"}){Text(t("Use current UTC","Τρέχουσα UTC"))}
 Field(filter,{filter=it},t("Filter / passband (nm)","Φίλτρο / ζώνη (nm)"));Field(equipment,{equipment=it},t("Telescope, aperture & camera","Τηλεσκόπιο, άνοιγμα & κάμερα"))
 Column{statuses.forEachIndexed{i,s->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(status==i,{status=i});Text(s)}}}
 OutlinedTextField(notes,{notes=it},label={Text(t("Duration, seeing, orientation, processing & notes","Διάρκεια, seeing, προσανατολισμός, επεξεργασία & σημειώσεις"))},minLines=3,modifier=Modifier.fillMaxWidth())
 OutlinedButton(onClick={photoPicker.launch(arrayOf("image/*"))}){Text(if(photo==null)t("Attach image","Επισύναψη εικόνας")else t("Change image","Αλλαγή εικόνας"))}
 photo?.let{Small(t("Image selected; copied into the journal when saved.","Επιλέχθηκε εικόνα· αντιγράφεται στο ημερολόγιο κατά την αποθήκευση."))}
 Button(onClick={try{val date=Instant.parse(utc.trim());if(filter.isBlank()||notes.isBlank())throw IllegalArgumentException();val id=System.currentTimeMillis().toString();var path="";photo?.let{u->val f=File(c.filesDir,"obs-$id.img");c.contentResolver.openInputStream(Uri.parse(u))!!.use{input->f.outputStream().use{output->input.copyTo(output)}};path=f.name};val arr=JSONArray(records);arr.put(JSONObject().put("id",id).put("utc",date.toString()).put("filter",filter).put("equipment",equipment).put("status",status).put("notes",notes).put("site",site.name).put("latitude",site.lat).put("longitude",site.lon).put("image",path));records=arr.toString();prefs.edit().putString("journal",records).apply();notes="";photo=null;notice(c,tr(g,"Observation saved offline","Η παρατήρηση αποθηκεύτηκε τοπικά"))}catch(e:Exception){notice(c,tr(g,"Check UTC format; filter and notes are required. The selected image must be readable.","Ελέγξτε τη μορφή UTC· απαιτούνται φίλτρο και σημειώσεις. Η εικόνα πρέπει να είναι αναγνώσιμη."))}}){Text(t("Save observation","Αποθήκευση παρατήρησης"))}
 }
 val arr=JSONArray(records)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(t("Saved: ","Αποθηκευμένες: ")+arr.length());TextButton(onClick={export.launch("VenusEvents-journal.json")},enabled=arr.length()>0){Text(t("Export JSON","Εξαγωγή JSON"))}}
 Small(t("Export contains text and image filenames; copy original images separately before uninstalling. No observations are uploaded.","Η εξαγωγή περιέχει κείμενο και ονόματα εικόνων· αντιγράψτε τις αρχικές εικόνες χωριστά πριν την απεγκατάσταση. Δεν μεταφορτώνονται παρατηρήσεις."))
 for(i in arr.length()-1 downTo 0){val o=arr.getJSONObject(i);CardBlock(o.getString("utc")){Text(statuses[o.getInt("status")],color=Gold);Small(o.getString("site")+" · "+o.getString("filter"));Text(o.getString("equipment"));Text(o.getString("notes"));val path=o.optString("image");if(path.isNotBlank()){val img=remember(path){BitmapFactory.decodeFile(File(c.filesDir,path).absolutePath)?.asImageBitmap()};img?.let{Image(it,t("Observation image","Εικόνα παρατήρησης"),Modifier.fillMaxWidth().height(220.dp))}};TextButton(onClick={deleteId=o.getString("id")}){Text(t("Delete","Διαγραφή"))}}}
 }
 deleteId?.let{id->AlertDialog(onDismissRequest={deleteId=null},title={Text(t("Delete observation?","Διαγραφή παρατήρησης;"))},text={Text(t("This removes the saved note and its private image copy.","Διαγράφει τη σημείωση και το ιδιωτικό αντίγραφο εικόνας."))},confirmButton={TextButton(onClick={val arr=JSONArray(records);val out=JSONArray();for(i in 0 until arr.length()){val o=arr.getJSONObject(i);if(o.getString("id")!=id)out.put(o)else if(o.optString("image").isNotBlank())File(c.filesDir,o.getString("image")).delete()};records=out.toString();prefs.edit().putString("journal",records).apply();deleteId=null}){Text(t("Delete","Διαγραφή"))}},dismissButton={TextButton(onClick={deleteId=null}){Text(t("Cancel","Ακύρωση"))}})}
}
