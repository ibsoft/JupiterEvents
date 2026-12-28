package org.jupiterevents

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.material3.LocalTextStyle

// Explicit bilingual catalogue for the original observing screens. New screens use L(en, el).
internal val greekText=mapOf(
"Could not save calendar." to "Αποτυχία αποθήκευσης ημερολογίου.",
"Local horizon and twilight events follow. The optional experimental moon-geometry filter shows centre-limb crossings, not first/last contacts. Use the official catalogue above for physical phenomena." to "Ακολουθούν τοπικά γεγονότα ορίζοντα και λυκόφωτος. Το προαιρετικό φίλτρο πειραματικής γεωμετρίας δείχνει διαβάσεις κέντρου, όχι πρώτες/τελευταίες επαφές. Χρησιμοποιήστε τον επίσημο κατάλογο για φυσικά φαινόμενα.",
"Experimental moon geometry" to "Πειραματική γεωμετρία δορυφόρων",
"Coordinates are stored on this device; Weather shares them only on Refresh. East longitude is positive." to "Αποθήκευση στη συσκευή· ο Καιρός στέλνει την τοποθεσία μόνο με Ανανέωση. Ανατολικό μήκος θετικό.",
"Altitude in degrees · times at observing site · shading: Sun ≤−12°" to "Ύψος σε μοίρες · τοπικές ώρες · σκίαση: Ήλιος ≤−12°",
"THE AMATEUR’S OBSERVATORY" to "ΤΟ ΕΡΑΣΙΤΕΧΝΙΚΟ ΑΣΤΕΡΟΣΚΟΠΕΙΟ",
"Day UI" to "Κανονικό", "Red UI" to "Ερυθρό",
"Your Jovian night" to "Ο Δίας απόψε", "Offline ephemeris · manual observing site" to "Εφημερίδα χωρίς δίκτυο · επιλεγμένος τόπος",
"GEOMETRY FAVOURS OBSERVING" to "ΕΥΝΟΪΚΗ ΓΕΩΜΕΤΡΙΑ ΠΑΡΑΤΗΡΗΣΗΣ",
"JUPITER IS BELOW YOUR HORIZON" to "Ο ΔΙΑΣ ΕΙΝΑΙ ΚΑΤΩ ΑΠΟ ΤΟΝ ΟΡΙΖΟΝΤΑ",
"CHECK ALTITUDE & TWILIGHT" to "ΕΛΕΓΞΤΕ ΥΨΟΣ ΚΑΙ ΛΥΚΟΦΩΣ",
"Jupiter is high enough and the Sun is below civil twilight." to "Ο Δίας βρίσκεται αρκετά ψηλά και ο Ήλιος κάτω από το πολιτικό λυκόφως.",
"Best detail usually comes at greater altitude, in steady air." to "Η καλύτερη λεπτομέρεια συνήθως εμφανίζεται σε μεγαλύτερο ύψος και σταθερό αέρα.",
"Sky geometry is not a seeing forecast. Open Weather for cloud and wind predictions." to "Η γεωμετρία του ουρανού δεν προβλέπει το seeing. Ανοίξτε τον Καιρό για νέφωση και άνεμο.",
"ALTITUDE" to "ΥΨΟΣ", "AZIMUTH" to "ΑΖΙΜΟΥΘΙΟ", "DISK DIAMETER" to "ΔΙΑΜΕΤΡΟΣ ΔΙΣΚΟΥ", "EARTH DISTANCE" to "ΑΠΟΣΤΑΣΗ ΑΠΟ ΓΗ",
"EPHEMERIS AT SELECTED TIME" to "ΕΦΗΜΕΡΙΔΑ ΣΤΟΝ ΕΠΙΛΕΓΜΕΝΟ ΧΡΟΝΟ",
"Topocentric, equator of date, airless altitude; azimuth measured eastward from north." to "Τοποκεντρικά, ισημερινός ημερομηνίας, χωρίς διάθλαση· αζιμούθιο από βορρά προς ανατολή.",
"Plan the next 48 hours" to "Σχεδιασμός επόμενων 48 ωρών", "Local weather forecast" to "Τοπική πρόγνωση καιρού",
"The Galilean system" to "Το Γαλιλαϊκό σύστημα", "Jupiter’s north up · east to the left" to "Βορράς Δία επάνω · ανατολή αριστερά",
"Pause" to "Παύση", "Play" to "Κίνηση", "Return to now" to "Επιστροφή στο τώρα",
"Playback: 4 simulated minutes per second. Positions share one linear scale; moon symbols are enlarged. North/east refer to Jupiter’s projected equator, not the celestial pole." to "Κίνηση: 4 προσομοιωμένα λεπτά ανά δευτερόλεπτο. Κοινή γραμμική κλίμακα θέσεων· σύμβολα δορυφόρων μεγεθυμένα. Βορράς/ανατολή αναφέρονται στον προβαλλόμενο ισημερινό του Δία, όχι στον ουράνιο πόλο.",
"MODEL NOTES" to "ΣΗΜΕΙΩΣΕΙΣ ΜΟΝΤΕΛΟΥ",
"Light-time corrected Astronomy Engine moon vectors. Geocentric orthographic projection and conventional oblate Jupiter. ‘Behind disk’ describes geometry; eclipses and mutual phenomena are not evaluated. Sky-plane rendering and centre crossings remain experimental." to "Διανύσματα Astronomy Engine διορθωμένα για χρόνο φωτός. Γεωκεντρική ορθογραφική προβολή και συμβατικό πεπλατυσμένο σχήμα. Το «πίσω από τον δίσκο» περιγράφει γεωμετρία· οι εκλείψεις δεν απεικονίζονται εδώ. Η προβολή και οι διαβάσεις κέντρου παραμένουν πειραματικές. Οι επίσημες προβλέψεις βρίσκονται στα Γεγονότα.",
"SKY-PLANE POSITIONS" to "ΘΕΣΕΙΣ ΣΤΟ ΕΠΙΠΕΔΟ ΤΟΥ ΟΥΡΑΝΟΥ",
"West ←    Jupiter north ↑    → East" to "Δύση ←    Βορράς Δία ↑    → Ανατολή", "East ←    Jupiter north ↑    → West" to "Ανατολή ←    Βορράς Δία ↑    → Δύση",
"Mirror telescope view" to "Κατοπτρική θέα τηλεσκοπίου", "Rⱼ = 71,492 km · moon symbols enlarged" to "Rⱼ = 71.492 km · σύμβολα δορυφόρων μεγεθυμένα",
"24-HOUR ALTITUDE PROFILE" to "ΔΙΑΓΡΑΜΜΑ ΥΨΟΥΣ 24 ΩΡΩΝ", "Jupiter — solid / Sun — dashed · airless degrees" to "Δίας — συνεχής / Ήλιος — διακεκομμένη · χωρίς διάθλαση",
"−90° to +90° · guide lines: −18°, 0°, +25°" to "−90° έως +90° · γραμμές: −18°, 0°, +25°",
"A window onto Jupiter" to "Φαινόμενα του Δία", "Explore the moons" to "Εξερευνήστε τους δορυφόρους",
"READ THE EVENT DEFINITIONS" to "ΟΡΙΣΜΟΙ ΠΕΙΡΑΜΑΤΙΚΩΝ ΓΕΓΟΝΟΤΩΝ",
"Moon events below are experimental centre-limb crossings, not timed first/last contacts. Do not use them to time eclipses or mutual phenomena. No shadows, eclipse contacts or mutual-event predictions are supplied." to "Τα παρακάτω πειραματικά γεγονότα είναι διαβάσεις κέντρου από το χείλος, όχι πρώτες/τελευταίες επαφές. Μην τα χρησιμοποιείτε για χρονισμούς εκλείψεων. Ο επίσημος κατάλογος παραπάνω περιλαμβάνει τις διαφορετικές κατηγορίες φαινομένων.",
"Altitude ≥25° / Sun ≤−6°" to "Ύψος ≥25° / Ήλιος ≤−6°", "Moon geometry" to "Γεωμετρία δορυφόρων", "Calculating offline events…" to "Υπολογισμός γεγονότων χωρίς δίκτυο…",
"Export displayed events (.ics)" to "Εξαγωγή εμφανιζόμενων γεγονότων (.ics)", "No events match these filters in this 48-hour interval." to "Δεν υπάρχουν αντίστοιχα γεγονότα σε αυτό το διάστημα 48 ωρών.",
"Meets altitude / twilight thresholds" to "Πληροί τα όρια ύψους / λυκόφωτος", "Outside altitude / twilight thresholds" to "Εκτός ορίων ύψους / λυκόφωτος", "Inspect this instant →" to "Προβολή αυτής της στιγμής →",
"At the eyepiece" to "Στο προσοφθάλμιο", "Your equipment and private observing journal" to "Εξοπλισμός και ιδιωτικό ημερολόγιο παρατήρησης",
"OPTICAL WORKBENCH" to "ΟΠΤΙΚΟΙ ΥΠΟΛΟΓΙΣΜΟΙ", "Example values until you save your own equipment." to "Ενδεικτικές τιμές μέχρι να αποθηκεύσετε τον εξοπλισμό σας.",
"Aperture (mm)" to "Άνοιγμα (mm)", "Telescope focal length (mm)" to "Εστιακή απόσταση τηλεσκοπίου (mm)", "Barlow / reducer factor" to "Συντελεστής Barlow / μειωτή", "Camera pixel size (µm)" to "Μέγεθος εικονοστοιχείου κάμερας (µm)", "Eyepiece focal length (mm)" to "Εστιακή απόσταση προσοφθαλμίου (mm)",
"Geometric estimates, not guaranteed resolving power. Seeing, focus, collimation and dispersion limit recorded detail." to "Γεωμετρικές εκτιμήσεις, όχι εγγυημένη διακριτική ικανότητα. Seeing, εστίαση, ευθυγράμμιση και διασπορά περιορίζουν τη λεπτομέρεια.",
"Enter finite positive values within normal instrument ranges." to "Εισαγάγετε πεπερασμένες θετικές τιμές εντός κανονικών ορίων οργάνων.",
"Save equipment" to "Αποθήκευση εξοπλισμού", "Equipment saved on this device." to "Ο εξοπλισμός αποθηκεύτηκε στη συσκευή.",
"OBSERVATION JOURNAL" to "ΗΜΕΡΟΛΟΓΙΟ ΠΑΡΑΤΗΡΗΣΗΣ", "Observation notes" to "Σημειώσεις παρατήρησης",
"Record seeing, transparency, belts, festoons, moon identification and capture settings. Export includes your site name; coordinates are omitted." to "Καταγράψτε seeing, διαύγεια, ταινίες, γιρλάντες, δορυφόρους και ρυθμίσεις λήψης. Η εξαγωγή περιλαμβάνει όνομα τοποθεσίας, χωρίς συντεταγμένες.",
"Save observation" to "Αποθήκευση παρατήρησης", "Export journal" to "Εξαγωγή ημερολογίου", "Your journal is empty." to "Το ημερολόγιό σας είναι κενό.", "Observation saved." to "Η παρατήρηση αποθηκεύτηκε.",
"Journal is full. Export it before adding more observations." to "Το ημερολόγιο γέμισε. Εξαγάγετέ το πριν από νέες παρατηρήσεις.",
"Journal exported." to "Το ημερολόγιο εξήχθη.", "Journal export failed." to "Η εξαγωγή απέτυχε.", "Calendar saved." to "Το ημερολόγιο γεγονότων αποθηκεύτηκε.",
"Observing site" to "Τόπος παρατήρησης", "Coordinates remain on this device. East longitude is positive." to "Αποθήκευση στη συσκευή. Ανατολικό μήκος θετικό. Ο καιρός στέλνει την τοποθεσία μόνο με Ανανέωση.",
"Site name" to "Όνομα τοποθεσίας", "Latitude −90…90°" to "Πλάτος −90…90°", "Longitude −180…180°" to "Μήκος −180…180°", "Elevation (metres)" to "Υψόμετρο (μέτρα)", "IANA zone, e.g. Europe/Athens" to "Ζώνη IANA, π.χ. Europe/Athens",
"Check coordinates, elevation, name and time zone." to "Ελέγξτε συντεταγμένες, υψόμετρο, όνομα και ζώνη ώρας.", "Save site" to "Αποθήκευση τοποθεσίας", "Cancel" to "Ακύρωση",
"Observation time" to "Χρόνος παρατήρησης", "Enter UTC as YYYY-MM-DDTHH:MM:SSZ. Engineering range: 2000–2050; not an accuracy guarantee." to "Εισαγάγετε UTC ως YYYY-MM-DDTHH:MM:SSZ. Εύρος λογισμικού: 2000–2050, όχι εγγύηση ακρίβειας.", "UTC instant" to "Χρονική στιγμή UTC", "Invalid UTC instant or outside supported range." to "Μη έγκυρη στιγμή UTC ή εκτός υποστηριζόμενου εύρους.", "Set time" to "Ορισμός χρόνου",
"Tonight" to "Απόψε", "Events" to "Γεγονότα", "Weather" to "Καιρός", "Atlas" to "Άτλας", "Settings" to "Ρυθμίσεις", "Dismiss" to "Κλείσιμο",
"Athens" to "Αθήνα", "Thessaloniki" to "Θεσσαλονίκη", "Heraklion" to "Ηράκλειο", "Nicosia" to "Λευκωσία", "Greenwich" to "Γκρίνουιτς",
"IO" to "ΙΩ", "EUROPA" to "ΕΥΡΩΠΗ", "GANYMEDE" to "ΓΑΝΥΜΗΔΗΣ", "CALLISTO" to "ΚΑΛΛΙΣΤΩ",
"In front of disk" to "Μπροστά από τον δίσκο", "Behind disk" to "Πίσω από τον δίσκο", "Off disk" to "Εκτός δίσκου",
"Experimental geocentric moon-centre crossing; not first/last contact. Timing uncertainty unvalidated; grazing events may be missed." to "Πειραματική γεωκεντρική διάβαση κέντρου, όχι πρώτη/τελευταία επαφή. Μη επικυρωμένη αβεβαιότητα χρονισμού· οριακά γεγονότα μπορεί να χαθούν.",
"Local horizon geometry. Twilight uses the Sun’s centre; Jupiter rise/set uses the configured geometric horizon." to "Τοπική γεωμετρία ορίζοντα. Λυκόφως με το κέντρο του Ήλιου· ανατολή/δύση Δία με γεωμετρικό ορίζοντα."
)
internal fun translate(text:String):String {
 greekText[text]?.let{return it}
 var s=text
 for((en,el) in listOf("Highest sampled altitude:" to "Μέγιστο δειγματοληπτημένο ύψος:",". 30-minute samples; not exact transit." to ". Δείγματα 30 λεπτών, όχι ακριβής μεσουράνηση.","Sun altitude" to "Ύψος Ήλιου","Light time" to "Χρόνος φωτός","Next 48 hours" to "Επόμενες 48 ώρες","Offline astronomy • optional online weather" to "Αστρονομία χωρίς δίκτυο • προαιρετικός διαδικτυακός καιρός","centre enters" to "είσοδος κέντρου","centre exits" to "έξοδος κέντρου","occultation" to "απόκρυψη","transit" to "διάβαση","side of Jupiter · depth" to "πλευρά Δία · βάθος","Near" to "Κοντινή","Far" to "Μακρινή","East" to "Ανατολή","North" to "Βορράς","Sun" to "Ήλιος","Jupiter " to "Δίας ","Io " to "Ιώ ","Europa " to "Ευρώπη ","Ganymede " to "Γανυμήδης ","Callisto " to "Καλλιστώ ","exit pupil" to "κόρη εξόδου","pixels across" to "εικονοστοιχεία διαμέτρου"," at " to " στις ")) s=s.replace(en,el)
 return s
}
@Composable internal fun Text(text:String,modifier:Modifier=Modifier,color:Color=Color.Unspecified,fontSize:TextUnit=TextUnit.Unspecified,fontWeight:FontWeight?=null,letterSpacing:TextUnit=TextUnit.Unspecified,style:TextStyle=LocalTextStyle.current){
 androidx.compose.material3.Text(if(LocalGreek.current)translate(Languages.text(androidx.compose.ui.platform.LocalContext.current,text,"el"))else Languages.text(androidx.compose.ui.platform.LocalContext.current,text,LocalLanguage.current),modifier,color=color,fontSize=fontSize,fontWeight=fontWeight,letterSpacing=letterSpacing,style=style)
}
