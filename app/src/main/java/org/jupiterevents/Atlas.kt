package org.jupiterevents

import android.graphics.BitmapFactory
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import kotlin.math.*
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun RealPhoto(asset:String,description:String,height:Int=280,band:Pair<Float,Float>?=null){
 val context=LocalContext.current;val bitmap=remember(asset){context.assets.open(asset).use{BitmapFactory.decodeStream(it)}.asImageBitmap()}
 val red=LocalRed.current
 Box(Modifier.fillMaxWidth().height(height.dp).background(Color.Black),contentAlignment=Alignment.Center){
  Image(bitmap,description,Modifier.fillMaxSize(),contentScale=ContentScale.Fit,colorFilter=if(red)ColorFilter.tint(Color.Red,BlendMode.Modulate)else null)
  if(band!=null)Canvas(Modifier.fillMaxSize()){
   val scale=minOf(size.width/bitmap.width,size.height/bitmap.height);val w=bitmap.width*scale;val h=bitmap.height*scale;val x=(size.width-w)/2;val y=(size.height-h)/2
   drawRect(if(red)Color.Red.copy(alpha=.2f)else Color.Cyan.copy(alpha=.18f),Offset(x,y+h*band.first),Size(w,h*(band.second-band.first)))
   for(v in listOf(band.first,band.second))drawLine(if(red)Color.Red else Color.Cyan,Offset(x,y+h*v),Offset(x+w,y+h*v),1.dp.toPx())
  }
 }
}
@Composable internal fun JupiterLaunch(){
 val reveal=remember{Animatable(0f)};val journey=remember{Animatable(0f)}
 LaunchedEffect(Unit){
  if(android.animation.ValueAnimator.areAnimatorsEnabled()){
   launch{reveal.animateTo(1f,tween(1200,easing=FastOutSlowInEasing))}
   launch{journey.animateTo(1f,tween(5800,easing=LinearEasing))}
  }else{reveal.snapTo(1f);journey.snapTo(1f)}
 }
 Box(Modifier.fillMaxSize().background(Color.Black)){
  Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal=24.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){
   Box(Modifier.size(180.dp),contentAlignment=Alignment.Center){
    Canvas(Modifier.fillMaxSize()){
     val phase=journey.value*2*Math.PI
     drawOval(Color.White.copy(alpha=.18f*reveal.value),topLeft=Offset(0f,size.height*.36f),size=Size(size.width,size.height*.28f),style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
     repeat(3){i->val angle=phase+i*2*Math.PI/3;drawCircle(Color.White.copy(alpha=.7f*reveal.value),2.dp.toPx(),Offset(size.width/2+cos(angle).toFloat()*size.width*.49f,size.height/2+sin(angle).toFloat()*size.height*.14f))}
    }
   Image(androidx.compose.ui.res.painterResource(R.drawable.jupiter_full_disk),L("Full Jupiter disk · Hubble 2019","Πλήρης δίσκος Δία · Hubble 2019"),Modifier.size(164.dp).graphicsLayer{alpha=reveal.value;scaleX=.9f+.1f*reveal.value;scaleY=scaleX;translationY=(1-reveal.value)*18.dp.toPx()}.clip(CircleShape),contentScale=ContentScale.Fit,colorFilter=if(LocalRed.current)ColorFilter.tint(Color.Red,BlendMode.Modulate)else null)
   }
   Text("Hubble · 27 Jun 2019 · NASA/ESA/A. Simon/M.H. Wong",style=MaterialTheme.typography.labelSmall,color=Color.White)
   Text("JupiterEvents",modifier=Modifier.graphicsLayer{alpha=reveal.value;translationY=(1-reveal.value)*12.dp.toPx()},fontSize=32.sp,color=Color.White);Text(L("Your amateur observatory","Το ερασιτεχνικό σας αστεροσκοπείο"),color=Color.White)
   Row(Modifier.height(IntrinsicSize.Max),horizontalArrangement=Arrangement.spacedBy(12.dp)){LaunchCard("Cassini","jupiter-cassini.jpg",Modifier.weight(1f));LaunchCard(L("Juno · North","Juno · Βορράς"),"jupiter-north.jpg",Modifier.weight(1f))}
   Row(Modifier.height(IntrinsicSize.Max),horizontalArrangement=Arrangement.spacedBy(12.dp)){LaunchCard(L("Juno · South","Juno · Νότος"),"jupiter-south.jpg",Modifier.weight(1f));LaunchCard("Juno · GRS","jupiter-grs.jpg",Modifier.weight(1f))}
   LinearProgressIndicator(progress={journey.value},modifier=Modifier.width(180.dp).height(2.dp),color=Color.White,trackColor=Color.White.copy(alpha=.12f))
   Text(L("Real NASA spacecraft images · IBSoft","Πραγματικές εικόνες διαστημοσυσκευών NASA · IBSoft"),style=MaterialTheme.typography.labelSmall,color=Color.White)
  }
 }
}
@Composable private fun LaunchCard(name:String,asset:String,modifier:Modifier){Surface(modifier.fillMaxHeight(),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,if(LocalRed.current)Color(0xFF9A4A43)else Color(0xFF64718C)),color=Color.Black,contentColor=Color.White){Column(Modifier.padding(6.dp)){Box(Modifier.clip(RoundedCornerShape(10.dp)).border(1.dp,if(LocalRed.current)Color(0xFF4A1714)else Color(0xFF26335A),RoundedCornerShape(10.dp))){RealPhoto(asset,name,80)};Text(name,Modifier.padding(8.dp),color=Color.White);Text(if(asset=="jupiter-grs.jpg")"NASA/JPL/SwRI/MSSS · Björn Jónsson"else if(asset=="jupiter-cassini.jpg")"NASA/JPL/Space Science Institute"else"NASA/JPL/SwRI/MSSS",Modifier.padding(8.dp).heightIn(min=32.dp),style=MaterialTheme.typography.labelSmall,color=Color.White)}}}
private data class Band(val code:String,val en:String,val el:String,val y1:Float,val y2:Float,val scienceEn:String,val scienceEl:String,val seeEn:String,val seeEl:String)
private val belts=listOf(
 Band("NPR","North Polar Region","Βόρεια πολική περιοχή",.05f,.19f,"High-latitude clouds become a complex field of vortices. The planet has no solid surface or polar ice cap.","Στα υψηλά πλάτη τα νέφη σχηματίζουν περίπλοκα πεδία στροβίλων. Δεν υπάρχει στερεή επιφάνεια ή πολικό κάλυμμα πάγου.","Look for grey shading near the northern limb. Earth sees this region strongly foreshortened; individual polar cyclones are spacecraft targets.","Αναζητήστε γκρίζα σκίαση κοντά στο βόρειο χείλος. Η περιοχή φαίνεται έντονα συμπιεσμένη από τη Γη· οι μεμονωμένοι πολικοί κυκλώνες απαιτούν διαστημοσυσκευή."),
 Band("NNTZ","North North Temperate Zone","Βόρεια βόρεια εύκρατη ζώνη",.19f,.22f,"A pale interval in the northern temperate system; its boundaries and contrast vary.","Φωτεινό διάστημα στο βόρειο εύκρατο σύστημα· όρια και αντίθεση μεταβάλλονται.","A narrow pale separation in steady air. Often merges into polar shading in small apertures.","Λεπτή φωτεινή λωρίδα με σταθερό είδωλο. Σε μικρά ανοίγματα συχνά συγχωνεύεται με την πολική σκίαση."),
 Band("NNTB","North North Temperate Belt","Βόρεια βόρεια εύκρατη ταινία",.22f,.25f,"A higher-latitude dark band with moving small-scale features, sometimes discontinuous.","Σκοτεινή ταινία υψηλότερου πλάτους με κινούμενα μικρά χαρακτηριστικά, μερικές φορές ασυνεχής.","Try to separate it from NTB. Fine spots need very good seeing and often stacked images.","Προσπαθήστε να τη διαχωρίσετε από την NTB. Οι μικρές κηλίδες χρειάζονται πολύ καλό seeing και συχνά στοίβαξη εικόνων."),
 Band("NTZ","North Temperate Zone","Βόρεια εύκρατη ζώνη",.25f,.28f,"Bright cloud region between the northern temperate belts, disturbed by evolving jets and outbreaks.","Φωτεινή περιοχή ανάμεσα στις βόρειες εύκρατες ταινίες, επηρεαζόμενη από ρεύματα και εξάρσεις.","A pale gap; record whether it is continuous and how its brightness compares with NTropZ.","Φωτεινό διάκενο· καταγράψτε τη συνέχειά του και τη φωτεινότητά του σε σύγκριση με την NTropZ."),
 Band("NTB","North Temperate Belt","Βόρεια εύκρατη ταινία",.28f,.31f,"A variable belt associated with a fast eastward jet; bright plume outbreaks can transform it.","Μεταβλητή ταινία με ταχύ ανατολικό αεροχείμαρρο· φωτεινές εξάρσεις μπορούν να αλλάξουν την όψη της.","A thinner dark stripe north of NEB. It may weaken or vanish; absence is a useful observation.","Λεπτότερη σκοτεινή λωρίδα βόρεια της NEB. Μπορεί να εξασθενήσει ή να χαθεί· η απουσία της είναι χρήσιμη παρατήρηση."),
 Band("NTropZ","North Tropical Zone","Βόρεια τροπική ζώνη",.31f,.37f,"The bright region between NEB and NTB changes width as the belts expand or contract.","Η φωτεινή περιοχή μεταξύ NEB και NTB αλλάζει πλάτος καθώς οι ταινίες διαστέλλονται ή συστέλλονται.","Usually an accessible bright band. Compare its width along the disk and look for intrusive dark projections.","Συνήθως διακρίνεται εύκολα. Συγκρίνετε το πλάτος της και αναζητήστε σκοτεινές προεξοχές."),
 Band("NEB","North Equatorial Belt","Βόρεια ισημερινή ταινία",.37f,.44f,"A prominent brown belt with rifts, dark barges and an active equatorward edge. Its colour and width change.","Έντονη καστανή ταινία με φωτεινά ρήγματα, σκοτεινές φορτηγίδες και ενεργό ισημερινό όριο. Χρώμα και πλάτος μεταβάλλονται.","One of the first features in a small telescope. In steady air look for irregular edges and blue-grey festoons extending into EZ.","Από τα πρώτα χαρακτηριστικά σε μικρό τηλεσκόπιο. Με σταθερό είδωλο αναζητήστε ανώμαλα όρια και κυανόγκριζες γιρλάντες προς την EZ."),
 Band("EZ","Equatorial Zone","Ισημερινή ζώνη",.44f,.56f,"The central bright region can become yellowish or ochre. Festoons trace equatorial cloud structure; a narrow equatorial band may appear.","Η κεντρική φωτεινή περιοχή μπορεί να γίνει κιτρινωπή ή ώχρα. Οι γιρλάντες αποκαλύπτουν δομές νεφών· ενίοτε εμφανίζεται στενή ισημερινή ταινία.","Start with overall colour. Seek festoons from the NEB, bright plumes and a possible central EB. Fine tendrils are harder than the two main belts.","Ξεκινήστε με το συνολικό χρώμα. Αναζητήστε γιρλάντες της NEB, φωτεινά λοφία και πιθανή κεντρική EB. Οι λεπτές δομές είναι δυσκολότερες από τις δύο κύριες ταινίες."),
 Band("EB","Equatorial Band (when present)","Ισημερινή ταινία (όταν υπάρχει)",.49f,.51f,"An intermittent narrow dark band within EZ, not a permanent line dividing the planet.","Διαλείπουσα στενή σκοτεινή ταινία μέσα στην EZ, όχι μόνιμη γραμμή που χωρίζει τον πλανήτη.","A subtle thread or diffuse tint. Do not mistake camera sharpening rings or poor focus for a real band.","Αμυδρό νήμα ή διάχυτη απόχρωση. Μην συγχέετε τεχνουργήματα όξυνσης ή κακής εστίασης με πραγματική ταινία."),
 Band("SEB","South Equatorial Belt","Νότια ισημερινή ταινία",.56f,.65f,"The southern major belt can fade under bright clouds and later revive. The wake west of the GRS is often turbulent.","Η μεγάλη νότια ταινία μπορεί να καλυφθεί από φωτεινά νέφη και αργότερα να αναβιώσει. Η περιοχή δυτικά της GRS είναι συχνά ταραγμένη.","Normally easy in a small telescope. Compare the northern and southern components, bright rifts and the hollow around the GRS.","Συνήθως εύκολη σε μικρό τηλεσκόπιο. Συγκρίνετε βόρειο και νότιο σκέλος, φωτεινά ρήγματα και την κοιλότητα γύρω από τη GRS."),
 Band("STropZ","South Tropical Zone","Νότια τροπική ζώνη",.65f,.70f,"The bright tropical region contains the latitude of the GRS and can show dark disturbances.","Η φωτεινή τροπική περιοχή περιλαμβάνει το πλάτος της GRS και μπορεί να εμφανίσει σκοτεινές διαταραχές.","Look for the pale strip below SEB and its interruption by the GRS. Follow changes on successive nights.","Αναζητήστε τη φωτεινή λωρίδα κάτω από τη SEB και τη διακοπή της από τη GRS. Συγκρίνετε διαδοχικές νύχτες."),
 Band("STB","South Temperate Belt","Νότια εύκρατη ταινία",.70f,.74f,"Often fragmented into dark segments. Long-lived anticyclonic ovals, including Oval BA, inhabit this domain.","Συχνά χωρίζεται σε σκοτεινά τμήματα. Μακρόβιοι αντικυκλωνικοί στρόβιλοι, όπως η Οβάλ BA, ανήκουν σε αυτή την περιοχή.","Look for discontinuous dark streaks. Oval BA is much harder than GRS; confirm its identity using dated reports.","Αναζητήστε ασυνεχείς σκοτεινές λωρίδες. Η Οβάλ BA είναι δυσκολότερη από τη GRS· επιβεβαιώστε την ταυτότητά της με χρονολογημένες αναφορές."),
 Band("STZ","South Temperate Zone","Νότια εύκρατη ζώνη",.74f,.77f,"A lighter interval in the southern temperate system, with contrast affected by adjacent belt activity.","Φωτεινότερο διάστημα του νότιου εύκρατου συστήματος, επηρεαζόμενο από τη δράση των γειτονικών ταινιών.","Try to trace a thin pale separation. It may be indistinct, especially near the limb.","Προσπαθήστε να ακολουθήσετε λεπτό φωτεινό διάκενο. Μπορεί να είναι ασαφές, ιδιαίτερα κοντά στο χείλος."),
 Band("SSTB","South South Temperate Belt","Νότια νότια εύκρατη ταινία",.77f,.80f,"A higher-latitude belt associated with a chain of small white anticyclonic ovals.","Ταινία υψηλότερου πλάτους που συνδέεται με αλυσίδα μικρών λευκών αντικυκλωνικών οβάλ." ,"The belt is easier than its ovals. Larger amateur apertures and good imaging may separate the white spots.","Η ταινία είναι ευκολότερη από τα οβάλ της. Μεγαλύτερα ανοίγματα και καλή απεικόνιση μπορούν να διαχωρίσουν τις λευκές κηλίδες."),
 Band("SSTZ","South South Temperate Zone","Νότια νότια εύκρατη ζώνη",.80f,.83f,"A narrow bright region toward the high southern latitudes; visible structure changes with longitude.","Στενή φωτεινή περιοχή προς τα υψηλά νότια πλάτη· η ορατή δομή αλλάζει με το μήκος.","A difficult pale strip blending with southern shading. Compare several independent captures before recording fine detail.","Δύσκολη φωτεινή λωρίδα που συγχωνεύεται με τη νότια σκίαση. Συγκρίνετε ανεξάρτητες λήψεις πριν καταγράψετε λεπτομέρειες."),
 Band("SPR","South Polar Region","Νότια πολική περιοχή",.83f,.96f,"Beyond the temperate jets, polar circulation is dominated by vortices rather than uninterrupted bands.","Πέρα από τους εύκρατους αεροχειμάρρους, κυριαρχούν στρόβιλοι αντί για συνεχείς ταινίες.","Expect a grey polar hood and compressed banding, not a white ice cap. Polar cyclone patterns cannot be seen face-on from Earth.","Αναμένετε γκρίζα πολική σκίαση και συμπιεσμένες ταινίες, όχι λευκό πάγο. Τα πολικά συστήματα κυκλώνων δεν φαίνονται κατά μέτωπο από τη Γη.")
)
@Composable internal fun ObservingAtlas(){
 val greek=LocalGreek.current;val context=LocalContext.current;val focus=androidx.compose.ui.platform.LocalFocusManager.current;val keyboard=androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
 var query by rememberSaveable{mutableStateOf("")};var selected by rememberSaveable{mutableStateOf("NEB")}
 Heading(L("Jupiter observing atlas","Άτλας παρατήρησης του Δία"),L("Real photographs • what to expect at the eyepiece","Πραγματικές φωτογραφίες • τι θα δείτε στο προσοφθάλμιο"))
 Field(L("Search belts, zones, GRS or poles","Αναζήτηση ταινιών, ζωνών, GRS ή πόλων"),query){query=it}
 val options=belts.map{it.code to if(greek)it.el else it.en}+listOf("GRS" to L("Great Red Spot","Μεγάλη Ερυθρά Κηλίδα"),"NORTH" to L("North pole · Juno","Βόρειος πόλος · Juno"),"SOUTH" to L("South pole · Juno","Νότιος πόλος · Juno"),"HIGH" to L("Higher temperate domains","Υψηλότερες εύκρατες περιοχές"))
 Column(verticalArrangement=Arrangement.spacedBy(4.dp)){options.filter{(it.first+it.second+Languages.text(context,it.second,LocalLanguage.current)).contains(query,true)}.chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{(code,name)->FilterChip(selected==code,{selected=code;focus.clearFocus();keyboard?.hide()},label={Text("$code · $name",fontSize=13.sp,modifier=Modifier.padding(vertical=8.dp))},modifier=Modifier.weight(1f).heightIn(min=72.dp))};if(row.size==1)Spacer(Modifier.weight(1f))}}}
 val band=belts.find{it.code==selected}
 if(band!=null){
  Heading(band.code+" · "+if(greek)band.el else band.en,L("Locate • understand • observe","Εντοπισμός • κατανόηση • παρατήρηση"))
  RealPhoto("jupiter-cassini.jpg",if(greek)band.el else band.en,360,band.y1 to band.y2)
  Text(L("Cassini · 29 Dec 2000 · approximate identification strip; boundaries vary and this is not a measured latitude map. North is up. NASA/JPL/Space Science Institute.","Cassini · 29 Δεκ 2000 · ενδεικτική λωρίδα εντοπισμού· τα όρια μεταβάλλονται, δεν είναι μετρημένος χάρτης πλάτους. Βορράς επάνω. NASA/JPL/Space Science Institute."),style=MaterialTheme.typography.labelSmall)
  Panel(L("ATMOSPHERIC STRUCTURE","ΑΤΜΟΣΦΑΙΡΙΚΗ ΔΟΜΗ")){Text(if(greek)band.scienceEl else band.scienceEn)}
  Panel(L("WHAT YOU CAN SEE","ΤΙ ΜΠΟΡΕΙΤΕ ΝΑ ΔΕΙΤΕ")){Text(if(greek)band.seeEl else band.seeEn)}
 }
 if(selected=="GRS"){
  RealPhoto("jupiter-grs.jpg",L("Great Red Spot in Juno photograph","Μεγάλη Ερυθρά Κηλίδα σε φωτογραφία Juno"),350)
  Text("JunoCam · 11 Jul 2017 UTC · PIA21775\nNASA/JPL-Caltech/SwRI/MSSS/Björn Jónsson",style=MaterialTheme.typography.labelSmall)
  Panel(L("GREAT RED SPOT","ΜΕΓΑΛΗ ΕΡΥΘΡΑ ΚΗΛΙΔΑ")){Text(L("A long-lived anticyclonic vortex in the southern tropics. Its size, colour and drift change. The historical photograph is a location guide, not today's appearance or longitude.","Μακρόβιος αντικυκλωνικός στρόβιλος στη νότια τροπική περιοχή. Μέγεθος, χρώμα και ολίσθηση μεταβάλλονται. Η ιστορική φωτογραφία βοηθά στον εντοπισμό, δεν δείχνει τη σημερινή όψη ή το μήκος."))}
  Panel(L("AT THE EYEPIECE","ΣΤΟ ΠΡΟΣΟΦΘΑΛΜΙΟ")){Text(L("Expect a small pale salmon, orange or sometimes nearly colourless oval, not the saturated red of processed photographs. Its surrounding hollow may be easier than the spot. Observe close to the central meridian, in steady air; 100–150 mm can reveal it under favourable conditions, with more structure in larger apertures. These are practical guides, not guaranteed thresholds.","Αναμένετε μικρό απαλό σομόν, πορτοκαλί ή σχεδόν άχρωμο οβάλ, όχι το κορεσμένο κόκκινο επεξεργασμένων εικόνων. Η κοιλότητα γύρω του μπορεί να είναι ευκολότερη. Παρατηρήστε κοντά στον κεντρικό μεσημβρινό με σταθερή ατμόσφαιρα. Τα 100–150 mm μπορούν να το δείξουν σε καλές συνθήκες· μεγαλύτερα ανοίγματα δίνουν περισσότερη δομή. Πρόκειται για οδηγό, όχι εγγυημένο όριο."))}
  Text(L("Record UTC, colour, outline, central-meridian passage and the adjacent SEB wake. GRS transit predictions require a dated System II longitude and drift; the photograph cannot supply them.","Καταγράψτε UTC, χρώμα, περίγραμμα, πέρασμα από τον κεντρικό μεσημβρινό και τη γειτονική SEB. Η πρόβλεψη διάβασης απαιτεί χρονολογημένο μήκος Συστήματος II και ολίσθηση· η φωτογραφία δεν τα παρέχει."))
 }
 if(selected=="NORTH"||selected=="SOUTH"){
  val north=selected=="NORTH";RealPhoto(if(north)"jupiter-north.jpg" else "jupiter-south.jpg",L("Juno polar photograph","Πολική φωτογραφία Juno"),380)
  Text("JunoCam · 27 Aug 2016 · ${if(north)"PIA21031"else "PIA21032"}\nNASA/JPL-Caltech/SwRI/MSSS",style=MaterialTheme.typography.labelSmall)
  Panel(L("SPACECRAFT VIEW","ΟΨΗ ΑΠΟ ΔΙΑΣΤΗΜΟΣΥΣΚΕΥΗ")){Text(if(north)L("Contrast-enhanced visible-light observations reveal oval and spiral cloud systems and waves near the northern polar region. The processing brings out faint structure; it is not an eyepiece colour standard.","Παρατηρήσεις ορατού φωτός με ενισχυμένη αντίθεση αποκαλύπτουν οβάλ και σπειροειδή συστήματα νεφών και κύματα κοντά στη βόρεια πολική περιοχή. Η επεξεργασία αναδεικνύει αμυδρές δομές· δεν αποτελεί πρότυπο χρώματος στο προσοφθάλμιο.")else L("Juno sees southern polar clouds from above, revealing storms that do not resemble the familiar equatorial belts. The dark half is night, not a dark surface marking.","Το Juno βλέπει τα νότια πολικά νέφη από ψηλά και αποκαλύπτει καταιγίδες διαφορετικές από τις γνώριμες ισημερινές ταινίες. Το σκοτεινό μισό είναι νύχτα, όχι σημάδι επιφάνειας."))}
  Panel(L("FROM EARTH","ΑΠΟ ΤΗ ΓΗ")){Text(L("Jupiter's small axial tilt keeps our view near its equator. Expect foreshortened grey polar shading near the limb. Do not expect this overhead view, resolved polar cyclones, ice caps or visible auroral curtains. Infrared and ultraviolet auroral imagery is not ordinary visual light.","Η μικρή κλίση του άξονα του Δία κρατά τη θέα μας κοντά στον ισημερινό. Αναμένετε συμπιεσμένη γκρίζα πολική σκίαση κοντά στο χείλος. Όχι αυτή την κατακόρυφη θέα, διακριτούς πολικούς κυκλώνες, πάγους ή ορατές κουρτίνες σέλαος. Οι υπέρυθρες και υπεριώδεις εικόνες σέλαος δεν αντιστοιχούν στο κοινό ορατό φως."))}
 }
 if(selected=="HIGH"){
  RealPhoto("jupiter-cassini.jpg",L("Higher-latitude cloud bands","Νεφικές ταινίες υψηλών πλατών"),340)
  Panel(L("N3–N7 AND S3–S6","N3–N7 ΚΑΙ S3–S6")){Text(L("Specialist reports use numbered jet domains beyond N2 and S2. N3 includes the North North North Temperate region (NNNTB/NNNTZ), and S3 the South South South Temperate region (SSSTB/SSSTZ). Farther-poleward domains are normally reported by number rather than an ever-longer name. They are dynamical regions, not a promise of separately visible permanent stripes.","Οι ειδικές αναφορές χρησιμοποιούν αριθμημένες περιοχές αεροχειμάρρων πέρα από N2 και S2. Η N3 περιλαμβάνει την τριπλή βόρεια εύκρατη περιοχή (NNNTB/NNNTZ) και η S3 την τριπλή νότια (SSSTB/SSSTZ). Προς τους πόλους συνήθως χρησιμοποιούνται αριθμοί. Πρόκειται για δυναμικές περιοχές, όχι εγγύηση ξεχωριστών μόνιμων λωρίδων."))
   Text(L("At the eyepiece these merge into polar shading. In high-resolution images, track persistent small spots with consistent processing and dated latitude measurements; avoid assigning a named belt from a single blurred frame.","Στο προσοφθάλμιο συγχωνεύονται με την πολική σκίαση. Σε εικόνες υψηλής ανάλυσης παρακολουθήστε επίμονες μικρές κηλίδες με σταθερή επεξεργασία και χρονολογημένες μετρήσεις πλάτους· μην ονομάζετε ταινία από ένα θολό καρέ."))}
 }
 Panel(L("OBSERVING METHOD","ΜΕΘΟΔΟΣ ΠΑΡΑΤΗΡΗΣΗΣ")){Text(L("Begin near Jupiter's highest altitude. Cool and collimate the telescope, use moderate magnification and wait for steady moments. Sketch large structures first. Note UTC, aperture, magnification, seeing, transparency and image orientation. A diagonal may mirror the view; compare north-up images only after correcting orientation. Belts can fade; zones are not always white. Spacecraft images show much more detail than any amateur eyepiece.","Ξεκινήστε κοντά στο μέγιστο ύψος του Δία. Αφήστε το τηλεσκόπιο να θερμοσταθεροποιηθεί, ελέγξτε την ευθυγράμμιση, χρησιμοποιήστε μέτρια μεγέθυνση και περιμένετε ήρεμες στιγμές. Σχεδιάστε πρώτα τις μεγάλες δομές. Σημειώστε UTC, άνοιγμα, μεγέθυνση, seeing, διαύγεια και προσανατολισμό. Το διαγώνιο μπορεί να κατοπτρίζει την εικόνα. Οι ταινίες εξασθενούν και οι ζώνες δεν είναι πάντα λευκές. Οι διαστημικές εικόνες δείχνουν πολύ περισσότερα από ένα ερασιτεχνικό προσοφθάλμιο."))}
 Panel(L("SOURCES & FULL WEB TOOL","ΠΗΓΕΣ ΚΑΙ ΠΛΗΡΕΣ ΔΙΑΔΙΚΤΥΑΚΟ ΕΡΓΑΛΕΙΟ")){
  listOf("BAA Jupiter observing guide" to "https://britastro.org/section_information_/jupiter-section-overview/b-a-a-guide-to-observing-jupiter","NASA Jupiter facts" to "https://science.nasa.gov/jupiter/jupiter-facts/","Cassini PIA04866" to "https://science.nasa.gov/photojournal/cassini-jupiter-portrait/","Juno PIA21031" to "https://science.nasa.gov/photojournal/close-up-views-of-jupiters-north-pole/","Juno PIA21032" to "https://science.nasa.gov/photojournal/jupiter-down-under/","Juno GRS · PIA21775" to "https://science.nasa.gov/photojournal/jupiters-great-red-spot-in-true-color/","JUPOS" to "https://jupos.org/").forEach{(name,url)->TextButton(onClick={AppFeedback.openLink(context,url)}){Text("$name ↗")}}
 }
}
