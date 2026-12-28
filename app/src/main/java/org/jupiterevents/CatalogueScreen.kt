package org.jupiterevents

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.jupiterevents.core.*
import org.jupiterevents.core.Target
import java.time.*
import java.time.format.DateTimeFormatter

@Composable internal fun CatalogueScreen(time:Instant,site:Site,onSelect:(Instant)->Unit){
 val context=LocalContext.current;val greek=LocalGreek.current
 var all by remember{mutableStateOf<List<CatalogueEvent>>(emptyList())};var failed by remember{mutableStateOf(false)}
 LaunchedEffect(Unit){try{all=withContext(Dispatchers.IO){context.assets.open("events-2026-2030.tsv").bufferedReader().use{EventCatalogue.parse(it.lineSequence())}}}catch(e:Exception){failed=true;AppFeedback.show(context,"Could not load the event catalogue.","Αδυναμία φόρτωσης καταλόγου γεγονότων.")}}
 var start by rememberSaveable(time){mutableLongStateOf(time.coerceIn(EventCatalogue.first,EventCatalogue.until.minusSeconds(86400)).epochSecond)}
 var days by rememberSaveable{mutableIntStateOf(7)};var mutual by rememberSaveable{mutableStateOf(false)};var observable by rememberSaveable{mutableStateOf(false)};var type by rememberSaveable{mutableStateOf("All")};var moon by rememberSaveable{mutableIntStateOf(0)};var page by rememberSaveable{mutableIntStateOf(0)}
 val from=Instant.ofEpochSecond(start);val end=minOf(from.plusSeconds(days*86400L),EventCatalogue.until)
 var chosen by remember{mutableStateOf<List<CatalogueEvent>>(emptyList())};var busy by remember{mutableStateOf(false)}
 LaunchedEffect(all,from,days,mutual,type,moon,observable,site){page=0;busy=true;chosen=withContext(Dispatchers.Default){all.filter{e->e.begin>=from&&e.begin<end&&(!mutual||e.mutual)&&(type=="All"||e.type==type)&&(moon==0||e.causing==moon||e.affected==moon)&&(!observable||(science.position(e.begin,site).altitude>=25&&science.position(e.begin,site,Target.SUN).altitude<=-6))}};busy=false}
 fun body(id:Int)=when(id){501->if(greek)"I · Ιώ" else "I · Io";502->if(greek)"II · Ευρώπη"else"II · Europa";503->if(greek)"III · Γανυμήδης"else"III · Ganymede";504->if(greek)"IV · Καλλιστώ"else"IV · Callisto";else->if(greek)"Δίας"else"Jupiter"}
 fun title(e:CatalogueEvent)="${e.code} · ${body(e.causing)} → ${body(e.affected)}"
 fun definition(e:CatalogueEvent)=if(greek)"SE-OP/LTE · γεωκεντρική πρόβλεψη UTC. ${if(e.mutual)"Αμοιβαίο φαινόμενο, πρώτη έως τελευταία επαφή."else"Διάρκεια φάσης εισόδου/εξόδου, όχι συνολική διάρκεια φαινομένου."}"else "SE-OP/LTE · geocentric UTC prediction. ${if(e.mutual)"Mutual event, first to last contact."else"Duration of ingress/egress phase, not the whole phenomenon."}"
 val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/calendar")){uri->if(uri!=null)runCatching{context.contentResolver.openOutputStream(uri)!!.bufferedWriter().use{it.write(CalendarExport.ics(chosen.map{JovianEvent(it.begin,title(it),definition(it)+" End UTC: ${it.end}; maximum UTC: ${it.maximum}")},Instant.now()))}}.onSuccess{AppFeedback.show(context,"Calendar saved.","Το ημερολόγιο αποθηκεύτηκε.")}.onFailure{AppFeedback.show(context,"Could not save calendar.","Αποτυχία αποθήκευσης ημερολογίου.")}}
 Panel(L("OFFICIAL PHENOMENA · 2026–2030","ΕΠΙΣΗΜΑ ΦΑΙΝΟΜΕΝΑ · 2026–2030")){
  Text(L("Offline geocentric UTC catalogue: Io, Europa, Ganymede and Callisto. Includes planet–moon events and genuine mutual occultations/eclipses. Local visibility is evaluated at the start; it does not guarantee visibility throughout.","Γεωκεντρικός κατάλογος UTC χωρίς δίκτυο: Ιώ, Ευρώπη, Γανυμήδης, Καλλιστώ. Περιλαμβάνει φαινόμενα πλανήτη–δορυφόρου και αμοιβαίες αποκρύψεις/εκλείψεις. Η τοπική ορατότητα ελέγχεται στην αρχή, όχι σε όλη τη διάρκεια."))
  Text(L("Coverage: 1 Jan 2026 through 31 Dec 2030. SE-OP/LTE–SAI · INPOP19a / NOE-5-2021. Private educational edition.","Κάλυψη: 1 Ιαν 2026 έως 31 Δεκ 2030. SE-OP/LTE–SAI · INPOP19a / NOE-5-2021. Έκδοση ιδιωτικής εκπαιδευτικής χρήσης."))
  Row(Modifier.horizontalScroll(rememberScrollState())){(2026..2030).forEach{y->TextButton(onClick={start=LocalDate.of(y,1,1).atStartOfDay(ZoneOffset.UTC).toEpochSecond()}){Text(y.toString())}}}
  Text("${from.atZone(site.zone).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))} → ${end.atZone(site.zone).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))}")
  Row{OutlinedButton(enabled=from>EventCatalogue.first,onClick={start=maxOf(EventCatalogue.first.epochSecond,start-days*86400L)}){Text("←")};TextButton(onClick={start=time.coerceIn(EventCatalogue.first,EventCatalogue.until.minusSeconds(86400)).epochSecond}){Text(L("Selected date","Επιλεγμένη ημερομηνία"))};OutlinedButton(enabled=end<EventCatalogue.until,onClick={start=minOf(EventCatalogue.until.epochSecond-86400,start+days*86400L)}){Text("→")}}
  Row{listOf(1,7,30).forEach{d->FilterChip(days==d,{days=d},label={Text("$d "+L("days","ημέρες"))},modifier=Modifier.padding(end=8.dp))}}
  Row(Modifier.horizontalScroll(rememberScrollState())){FilterChip(mutual,{mutual=!mutual},label={Text(L("Mutual only","Μόνο αμοιβαία"))});FilterChip(observable,{observable=!observable},label={Text(L("Altitude ≥25° / Sun ≤−6°","Ύψος ≥25° / Ήλιος ≤−6°"))})}
  Row(Modifier.horizontalScroll(rememberScrollState())){listOf("All" to L("All types","Όλοι οι τύποι"),"Transit" to "TR","Shadow" to "SH","Occultation" to "OC","Eclipse" to "EC").forEach{(v,n)->FilterChip(type==v,{type=v},label={Text(n)},modifier=Modifier.padding(end=6.dp))}}
  Row(Modifier.horizontalScroll(rememberScrollState())){listOf(0,501,502,503,504).forEach{id->FilterChip(moon==id,{moon=id},label={Text(if(id==0)L("All moons","Όλοι οι δορυφόροι")else body(id))},modifier=Modifier.padding(end=6.dp))}}
  Text(L("TR transit · SH shadow · OC occultation · EC eclipse. I/E ingress/egress; D/R disappearance/reappearance. Mutual: T total, P partial, A annular, p penumbral. Arrow means causing body → affected body.","TR διάβαση · SH σκιά · OC απόκρυψη · EC έκλειψη. I/E είσοδος/έξοδος· D/R εξαφάνιση/επανεμφάνιση. Αμοιβαία: T ολική, P μερική, A δακτυλιοειδής, p παρασκιάς. Βέλος: σώμα που προκαλεί → σώμα που υφίσταται."))
  if(!failed&&(all.isEmpty()||busy))LinearProgressIndicator(Modifier.fillMaxWidth())else Text("${chosen.size} "+L("events in this interval","γεγονότα σε αυτό το διάστημα"))
  OutlinedButton(enabled=chosen.isNotEmpty(),onClick={export.launch("JupiterEvents-official.ics")}){Text(L("Export filtered catalogue (.ics)","Εξαγωγή φιλτραρισμένου καταλόγου (.ics)"))}
 }
 chosen.drop(page*20).take(20).forEach{e->Panel(title(e)){
  val fmt=DateTimeFormatter.ofPattern("dd/MM HH:mm:ss xxx");Text(e.begin.atZone(site.zone).format(fmt));Text(L("End ","Τέλος ")+e.end.atZone(site.zone).format(fmt))
  if(e.mutual)Text(L("Maximum ","Μέγιστο ")+e.maximum.atZone(site.zone).format(fmt))
  Text(definition(e));Text(L("Phase duration: ","Διάρκεια φάσης: ")+(Duration.between(e.begin,e.end).toMillis()/60000.0).f(2)+" min")
  val position=remember(e.begin,site){science.position(e.begin,site)}
  Text(L("Jupiter altitude at start: ","Ύψος Δία στην αρχή: ")+position.altitude.f()+"°")
  if(e.mutual&&e.impact!=null)Text(L("Impact parameter: ","Παράμετρος κρούσης: ")+e.impact!!.f(3))
  TextButton(onClick={onSelect(e.begin)}){Text(L("Inspect this instant →","Προβολή αυτής της στιγμής →"))}
 }}
 if(chosen.size>20)Row{TextButton(enabled=page>0,onClick={page--}){Text(L("Previous 20","Προηγούμενα 20"))};Text("${page+1}/${(chosen.size+19)/20}",Modifier.padding(12.dp));TextButton(enabled=(page+1)*20<chosen.size,onClick={page++}){Text(L("Next 20","Επόμενα 20"))}}
 Text(L("The predictions of natural satellite phenomena were carried out by the Space Service (SE-OP) of Laboratoire Temps Espace at Paris Observatory through its Solar System portal (https://ssp.imcce.fr).", "Οι προβλέψεις φαινομένων φυσικών δορυφόρων πραγματοποιήθηκαν από το Space Service (SE-OP) του Laboratoire Temps Espace στο Αστεροσκοπείο Παρισιού μέσω της πύλης Solar System (https://ssp.imcce.fr)."),style=MaterialTheme.typography.labelSmall)
}
