package az.azerbaycan.namaz

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*

private val Forest = Color(0xFF124B38)
private val Green = Color(0xFF1D7654)
private val Gold = Color(0xFFD9B76E)
private val Cream = Color(0xFFF6F5EF)
private val Ink = Color(0xFF19352B)
private val AZ = Locale("az", "AZ")
private val ZONE = ZoneId.of("Asia/Baku")

private data class Place(val name: String, val lat: Double, val lon: Double)
private val places = listOf(
    Place("Ağsu",40.5703,48.4009), Place("Bakı",40.4093,49.8671), Place("Sumqayıt",40.5897,49.6686),
    Place("Gəncə",40.6828,46.3606), Place("Mingəçevir",40.7703,47.0496), Place("Şəki",41.1919,47.1706),
    Place("Şamaxı",40.6314,48.6414), Place("İsmayıllı",40.7849,48.1514), Place("Qəbələ",40.9814,47.8458),
    Place("Qax",41.4183,46.9204), Place("Zaqatala",41.6316,46.6448), Place("Balakən",41.7258,46.4083),
    Place("Quba",41.3611,48.5134), Place("Qusar",41.4275,48.4302), Place("Xaçmaz",41.4635,48.8061),
    Place("Şabran",41.2053,48.9871), Place("Siyəzən",41.0784,49.1116), Place("Xızı",40.9058,49.0747),
    Place("Qobustan",40.5336,48.9282), Place("Abşeron",40.4500,49.7500), Place("Xırdalan",40.4481,49.7564),
    Place("Lənkəran",38.7543,48.8506), Place("Astara",38.4559,48.8750), Place("Masallı",39.0353,48.6654),
    Place("Cəlilabad",39.2096,48.4919), Place("Yardımlı",38.9200,48.2400), Place("Lerik",38.7739,48.4150),
    Place("Biləsuvar",39.4583,48.5450), Place("Neftçala",39.3768,49.2470), Place("Salyan",39.5962,48.9848),
    Place("Şirvan",39.9320,48.9200), Place("Sabirabad",40.0087,48.4770), Place("Saatlı",39.9320,48.3690),
    Place("İmişli",39.8700,48.0600), Place("Beyləqan",39.7750,47.6180), Place("Ağcabədi",40.0500,47.4600),
    Place("Bərdə",40.3758,47.1262), Place("Tərtər",40.3420,46.9310), Place("Yevlax",40.6172,47.1500),
    Place("Ağdaş",40.6469,47.4738), Place("Göyçay",40.6530,47.7406), Place("Ucar",40.5190,47.6540),
    Place("Kürdəmir",40.3420,48.1500), Place("Zərdab",40.2180,47.7080), Place("Füzuli",39.6000,47.1450),
    Place("Ağdam",39.9900,46.9270), Place("Şuşa",39.7589,46.7492), Place("Xankəndi",39.8150,46.7520),
    Place("Laçın",39.6380,46.5460), Place("Kəlbəcər",40.1050,46.0380), Place("Qubadlı",39.3440,46.5810),
    Place("Zəngilan",39.0830,46.6590), Place("Cəbrayıl",39.3990,47.0280), Place("Ağstafa",41.1189,45.4539),
    Place("Qazax",41.0925,45.3656), Place("Tovuz",40.9925,45.6284), Place("Şəmkir",40.8298,46.0178),
    Place("Gədəbəy",40.5650,45.8100), Place("Daşkəsən",40.5200,46.0770), Place("Goranboy",40.6100,46.7900),
    Place("Naftalan",40.5067,46.8250), Place("Samux",40.7640,46.4080), Place("Göygöl",40.5858,46.3189),
    Place("Oğuz",41.0700,47.4580), Place("Şərur",39.5520,44.9790), Place("Naxçıvan",39.2089,45.4122),
    Place("Ordubad",38.9050,46.0230), Place("Culfa",38.9540,45.6300), Place("Babək",39.1500,45.4480)
)

private data class Prayer(val name:String, val time:String, val millis:Long)
private enum class Tab(val title:String) { HOME("Ana səhifə"), QURAN("Quran"), FIQH("Fiqh"), DHIKR("Zikir"), QIBLA("Qiblə"), CAL("Təqvim"), SETTINGS("Ayarlar") }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AzerbaijanNamazApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AzerbaijanNamazApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("az_namaz", 0) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var cityName by remember { mutableStateOf(prefs.getString("city","Ağsu") ?: "Ağsu") }
    var madhhab by remember { mutableStateOf(prefs.getString("madhhab","Hənəfi") ?: "Hənəfi") }
    var sound by remember { mutableStateOf(prefs.getBoolean("dhikr_sound",true)) }
    val city = places.firstOrNull { it.name == cityName } ?: places.first()
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while(true) { tick = System.currentTimeMillis(); delay(1000) } }

    MaterialTheme(colorScheme = lightColorScheme(primary=Forest,secondary=Gold,background=Cream,surface=Color.White,onSurface=Ink)) {
        Scaffold(
            containerColor = Cream,
            topBar = {
                TopAppBar(
                    title = { Column { Text("Azərbaycan Namaz",fontWeight=FontWeight.Bold,color=Forest,fontSize=18.sp); Text("$cityName • $madhhab",fontSize=11.sp,color=Green) } },
                    actions = { IconButton(onClick={tab=Tab.SETTINGS}) { Icon(Icons.Default.Settings,null,tint=Forest) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor=Cream)
                )
            },
            bottomBar = {
                NavigationBar(containerColor=Color.White) {
                    listOf(Tab.HOME,Tab.QURAN,Tab.FIQH,Tab.DHIKR,Tab.QIBLA).forEach { t ->
                        NavigationBarItem(selected=tab==t,onClick={tab=t},icon={
                            Icon(when(t){Tab.HOME->Icons.Default.Home;Tab.QURAN->Icons.Default.MenuBook;Tab.FIQH->Icons.Default.LibraryBooks;Tab.DHIKR->Icons.Default.Fingerprint;else->Icons.Default.Explore},null)
                        },label={Text(t.title,fontSize=9.sp)})
                    }
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                when(tab) {
                    Tab.HOME -> HomeScreen(city,madhhab,tick)
                    Tab.QURAN -> QuranScreen()
                    Tab.FIQH -> FiqhScreen(madhhab)
                    Tab.DHIKR -> DhikrScreen(prefs,sound){sound=it}
                    Tab.QIBLA -> QiblaScreen(city)
                    Tab.CAL -> CalendarScreen()
                    Tab.SETTINGS -> SettingsScreen(cityName,madhhab,{cityName=it;prefs.edit().putString("city",it).apply();tab=Tab.HOME},{madhhab=it;prefs.edit().putString("madhhab",it).apply()},{tab=Tab.CAL})
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(place:Place,madhhab:String,now:Long) {
    val prayers = remember(place,madhhab,now/60000) { PrayerCalculator.calculate(place,LocalDate.now(ZONE),madhhab) }
    val next = prayers.firstOrNull { it.millis > now } ?: PrayerCalculator.calculate(place,LocalDate.now(ZONE).plusDays(1),madhhab).first()
    val remaining = ((next.millis-now).coerceAtLeast(0))/1000
    val bg = when {
        LocalDateTimeHour(now) < 6 -> listOf(Color(0xFF102B46),Color(0xFF315A76))
        LocalDateTimeHour(now) < 11 -> listOf(Color(0xFF9AB7C4),Color(0xFFE9D5A7))
        LocalDateTimeHour(now) < 16 -> listOf(Color(0xFF2D786D),Color(0xFFB9C98E))
        LocalDateTimeHour(now) < 19 -> listOf(Color(0xFF6D4A43),Color(0xFFE0A45D))
        else -> listOf(Color(0xFF111E3B),Color(0xFF33486C))
    }
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
        item {
            Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(bg),RoundedCornerShape(24.dp)).padding(20.dp)) {
                Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text("Əssəlamu əleykum",color=Color.White.copy(.9f))
                    Text(place.name,color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold)
                    Text(LocalDate.now(ZONE).format(DateTimeFormatter.ofPattern("d MMMM yyyy",AZ))+"  •  "+runCatching { HijrahDate.now().toString() }.getOrDefault("Hicri tarix"),color=Color.White.copy(.85f),fontSize=12.sp)
                    HorizontalDivider(color=Color.White.copy(.25f))
                    Text("Növbəti namaz: ${next.name}",color=Color.White)
                    Text("%02d:%02d:%02d".format(remaining/3600,(remaining%3600)/60,remaining%60),color=Gold,fontSize=34.sp,fontWeight=FontWeight.Bold)
                    Text("saat : dəqiqə : saniyə",color=Color.White.copy(.75f),fontSize=10.sp)
                }
            }
        }
        item { Text("Bugünkü namaz vaxtları",fontSize=19.sp,fontWeight=FontWeight.Bold,color=Forest) }
        items(prayers) { p ->
            Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(13.dp)).padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
                Text(p.name,color=Ink,fontWeight=FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text(p.time,color=Green,fontWeight=FontWeight.Bold,fontSize=17.sp)
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text("Günün ayəsi və hədisi",fontWeight=FontWeight.Bold,color=Forest)
                    Text("Bu bölməyə mənbəsi və istinadı yoxlanmış gündəlik ayə və səhih hədis bazası inteqrasiya ediləcək.",fontSize=13.sp,color=Ink)
                }
            }
        }
        item { Text("Hesablama qeydi: ilkin astronomik hesablamadır; Diyanətin təsdiqli API məlumatı ilə əvəz edilməlidir.",fontSize=10.sp,color=Color.Gray) }
    }
}

private fun LocalDateTimeHour(ms:Long):Int = java.time.Instant.ofEpochMilli(ms).atZone(ZONE).hour

private object PrayerCalculator {
    private fun norm(x:Double)=((x%360)+360)%360
    private fun d2r(x:Double)=x*Math.PI/180.0
    private fun r2d(x:Double)=x*180.0/Math.PI
    private fun jd(date:LocalDate):Double {
        val y=date.year; val m=date.monthValue
        val a=(14-m)/12; val yy=y+4800-a; val mm=m+12*a-3
        val j=date.dayOfMonth+(153*mm+2)/5+365*yy+yy/4-yy/100+yy/400-32045
        return j-0.5
    }
    private fun solar(julian:Double):Pair<Double,Double> {
        val t=(julian-2451545.0)/36525.0
        val l0=norm(280.46646+t*(36000.76983+t*0.0003032))
        val m=357.52911+t*(35999.05029-0.0001537*t)
        val e=0.016708634-t*(0.000042037+0.0000001267*t)
        val c=sin(d2r(m))*(1.914602-t*(0.004817+0.000014*t))+sin(d2r(2*m))*(0.019993-0.000101*t)+sin(d2r(3*m))*0.000289
        val trueLong=l0+c
        val omega=125.04-1934.136*t
        val lambda=trueLong-0.00569-0.00478*sin(d2r(omega))
        val eps0=23.0+(26.0+(21.448-t*(46.815+t*(0.00059-t*0.001813)))/60.0)/60.0
        val eps=eps0+0.00256*cos(d2r(omega))
        val decl=r2d(asin(sin(d2r(eps))*sin(d2r(lambda))))
        val y=tan(d2r(eps/2)).pow(2)
        val eq=4*r2d(y*sin(2*d2r(l0))-2*e*sin(d2r(m))+4*e*y*sin(d2r(m))*cos(2*d2r(l0))-0.5*y*y*sin(4*d2r(l0))-1.25*e*e*sin(2*d2r(m)))
        return Pair(decl,eq)
    }
    private fun hourAngle(lat:Double,decl:Double,alt:Double):Double {
        val v=(sin(d2r(alt))-sin(d2r(lat))*sin(d2r(decl)))/(cos(d2r(lat))*cos(d2r(decl)))
        return if(v !in -1.0..1.0) Double.NaN else r2d(acos(v))
    }
    fun calculate(place:Place,date:LocalDate,madhhab:String):List<Prayer> {
        val jd0=jd(date)
        val (decl,eq)=solar(jd0+0.5)
        val tz=4.0
        val noon=12.0+tz-place.lon/15.0-eq/60.0
        val sunrise=noon-hourAngle(place.lat,decl,-0.833)/15.0
        val sunset=noon+hourAngle(place.lat,decl,-0.833)/15.0
        val fajr=noon-hourAngle(place.lat,decl,-18.0)/15.0
        val isha=noon+hourAngle(place.lat,decl,-17.0)/15.0
        val factor=if(madhhab=="Hənəfi") 2.0 else 1.0
        val asrAlt=r2d(atan(1.0/(factor+tan(abs(d2r(place.lat-decl))))))
        val asr=noon+hourAngle(place.lat,decl,asrAlt)/15.0
        fun millis(hour:Double):Long {
            val minutes=(hour*60).roundToInt()
            return date.atStartOfDay(ZONE).toInstant().toEpochMilli()+minutes*60_000L
        }
        fun fmt(h:Double):String {
            if(h.isNaN()) return "--:--"
            val mins=((h*60).roundToInt()+1440)%1440
            return "%02d:%02d".format(mins/60,mins%60)
        }
        return listOf(
            Prayer("Sübh",fmt(fajr),millis(fajr)),
            Prayer("Günəş",fmt(sunrise),millis(sunrise)),
            Prayer("Zöhr",fmt(noon),millis(noon)),
            Prayer("Əsr",fmt(asr),millis(asr)),
            Prayer("Məğrib",fmt(sunset),millis(sunset)),
            Prayer("İşa",fmt(isha),millis(isha))
        )
    }
}

@Composable
private fun QuranScreen() {
    var sura by remember { mutableIntStateOf(1) }
    var verses by remember { mutableStateOf<List<Triple<String,String,String>>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope= rememberCoroutineScope()
    fun load() {
        loading=true; error=""
        scope.launch {
            try {
                val result=withContext(Dispatchers.IO) {
                    val url=URL("https://quranenc.com/api/v1/translation/sura/azeri_musayev/$sura")
                    val c=url.openConnection() as HttpURLConnection
                    c.connectTimeout=12000; c.readTimeout=15000
                    val text=c.inputStream.bufferedReader().use { it.readText() }; c.disconnect()
                    val arr=JSONObject(text).getJSONArray("result")
                    (0 until arr.length()).map { i ->
                        val o=arr.getJSONObject(i)
                        Triple(o.optString("aya"),o.optString("arabic_text"),o.optString("translation"))
                    }
                }
                verses=result
            } catch(e:Exception) { error="Məlumat yüklənmədi. İnternet bağlantısını yoxlayın. ${e.message ?: ""}" }
            loading=false
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("Qurani-Kərim",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Forest)
        Text("Əlixan Musayev tərcüməsi • QuranEnc.com",fontSize=11.sp,color=Color.Gray)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={sura=(sura-1).coerceAtLeast(1);load()},enabled=sura>1){Text("Əvvəlki")}
            Text("Surə: $sura / 114",Modifier.weight(1f),textAlign=TextAlign.Center,fontWeight=FontWeight.Bold)
            OutlinedButton(onClick={sura=(sura+1).coerceAtMost(114);load()},enabled=sura<114){Text("Sonrakı")}
        }
        Button(onClick={load()},modifier=Modifier.fillMaxWidth()) { Text(if(loading)"Yüklənir..." else "Surəni yüklə") }
        if(error.isNotBlank()) Text(error,color=Color.Red,fontSize=12.sp)
        if(verses.isEmpty()) Text("Surəni yükləmək üçün düyməyə toxunun. Tərcümə mənbəyi QuranEnc.com-dur.",color=Ink)
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(verses) { v ->
                Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
                    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(v.second,Modifier.fillMaxWidth(),textAlign=TextAlign.End,fontSize=23.sp,color=Forest,lineHeight=38.sp)
                        Text("Ayə ${v.first}",fontSize=11.sp,color=Green,fontWeight=FontWeight.Bold)
                        Text(v.third,color=Ink,fontSize=14.sp,lineHeight=21.sp)
                    }
                }
            }
        }
    }
}

private val fiqhTopics = listOf(
    "Dəstəmaz" to "Dəstəmaz namaz kimi ibadətlər üçün tələb olunan təharət formasıdır. Hənəfi və Şafii məzhəblərində fərzlərin sayı və bəzi pozucu hallar fərqlənir. Bu bölmədə hər iki məzhəbin hökmləri ayrıca, dəlil və mənbə ilə təqdim olunmalıdır.",
    "Qüsl və təyəmmüm" to "Qüsl böyük təharət, təyəmmüm isə su olmadıqda və ya istifadəsi zərərli olduqda şəri qaydada təmizlənmə əvəzidir. Tətbiq hər məzhəbin şərtlərini ayrıca göstərəcək.",
    "Namaz" to "Namazın şərtləri, rükunları, vacibləri, sünnələri, namazı pozan hallar və səfər namazı bu mövzuda izah edilir. Məzhəblərarası fərqlər ayrıca göstərilməlidir.",
    "Oruc" to "Orucun niyyəti, imsak və iftar, orucu pozan hallar, qəza və fidyə məsələləri məzhəb seçiminə uyğun ayrıca izah olunmalıdır.",
    "Zəkat" to "Zəkatın vacibliyi, nisab, zəkat verilən mallar və zəkat alanlar mövzuları dəlillərlə izah edilməlidir.",
    "Həcc və ümrə" to "İhram, təvaf, səy, Ərəfat və digər mənasik mərhələləri ardıcıllıqla öyrənmək üçün bölmə. Təfərrüatlı hökmlər məzhəbə görə ayrılacaq.",
    "Ailə və gündəlik fiqh" to "Gündəlik ibadət, alış-veriş, ailə münasibətləri və əxlaq mövzuları. Şəxsi hallara aid fətva üçün alimə müraciət edilməlidir."
)

@Composable
private fun FiqhScreen(madhhab:String) {
    var expanded by remember { mutableStateOf(-1) }
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item {
            Text("Fiqh kitabxanası",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Forest)
            Text("Seçilmiş məzhəb: $madhhab",color=Green,fontWeight=FontWeight.SemiBold)
            Text("Aşağıdakı mətnlər mövzu girişidir, tam fətva deyil. Yayımdan əvvəl Hənəfi və Şafii alimləri tərəfindən mənbələrlə yoxlanmalıdır.",fontSize=11.sp,color=Color.Gray)
        }
        items(fiqhTopics.size) { i ->
            Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Column(Modifier.fillMaxWidth().clickable { expanded=if(expanded==i)-1 else i }.padding(16.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(fiqhTopics[i].first,Modifier.weight(1f),fontWeight=FontWeight.Bold,color=Forest)
                        Icon(if(expanded==i)Icons.Default.ExpandLess else Icons.Default.ExpandMore,null,tint=Green)
                    }
                    if(expanded==i) {
                        Spacer(Modifier.height(9.dp))
                        Text(fiqhTopics[i].second,color=Ink,fontSize=13.sp,lineHeight=20.sp)
                        Text("Məzhəb: $madhhab • Mənbə yoxlaması tələb olunur",fontSize=10.sp,color=Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun DhikrScreen(prefs:android.content.SharedPreferences,sound:Boolean,onSound:(Boolean)->Unit) {
    var count by remember { mutableIntStateOf(prefs.getInt("dhikr_count",0)) }
    var target by remember { mutableIntStateOf(prefs.getInt("dhikr_target",99)) }
    var name by remember { mutableStateOf(prefs.getString("dhikr_name","Subhanallah") ?: "Subhanallah") }
    var custom by remember { mutableStateOf("") }
    val ctx=LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("Virtual təsbeh",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Forest)
        Text(name,color=Green,fontSize=19.sp,fontWeight=FontWeight.Bold)
        Box(Modifier.size(240.dp).background(Brush.radialGradient(listOf(Color(0xFFE9D8A8),Color(0xFFB18C4D))),CircleShape).padding(12.dp),contentAlignment=Alignment.Center) {
            Box(Modifier.fillMaxSize().background(Forest,CircleShape),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("$count",fontSize=48.sp,fontWeight=FontWeight.Bold,color=Gold)
                    Text("/ $target",color=Color.White)
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf(33,99,100,0).forEach { t -> FilterChip(selected=target==t,onClick={target=if(t==0)9999 else t;count=0;prefs.edit().putInt("dhikr_target",target).putInt("dhikr_count",0).apply()},label={Text(if(t==0)"Sərbəst" else "$t")}) }
        }
        Button(onClick={
            count++;prefs.edit().putInt("dhikr_count",count).apply()
            if(sound) runCatching { ToneGenerator(AudioManager.STREAM_MUSIC,45).startTone(ToneGenerator.TONE_PROP_BEEP,55) }
        },modifier=Modifier.fillMaxWidth().height(56.dp),colors=ButtonDefaults.buttonColors(containerColor=Forest)) { Text("ZİKR ET  •  +1",fontSize=17.sp,fontWeight=FontWeight.Bold) }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("Klik səsi",Modifier.weight(1f))
            Switch(checked=sound,onCheckedChange={onSound(it);prefs.edit().putBoolean("dhikr_sound",it).apply()})
            TextButton(onClick={count=0;prefs.edit().putInt("dhikr_count",0).apply()}) { Text("Sıfırla") }
        }
        OutlinedTextField(value=custom,onValueChange={custom=it},label={Text("Yeni zikr adı")},singleLine=true,modifier=Modifier.fillMaxWidth())
        Button(onClick={if(custom.isNotBlank()){name=custom;count=0;prefs.edit().putString("dhikr_name",name).putInt("dhikr_count",0).apply();custom=""}},modifier=Modifier.fillMaxWidth()) { Text("Zikri yadda saxla") }
        Text("Sayğac və seçilmiş zikr cihazda saxlanılır. İp üzərində muncuq animasiyası və çoxsaylı zikr tarixçəsi növbəti texniki mərhələdə əlavə olunacaq.",fontSize=11.sp,color=Color.Gray,textAlign=TextAlign.Center)
    }
}

@Composable
private fun QiblaScreen(place:Place) {
    val context=LocalContext.current
    var heading by remember { mutableFloatStateOf(0f) }
    val bearing=remember(place){qiblaBearing(place.lat,place.lon)}
    DisposableEffect(place) {
        val manager=context.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager
        val sensor=manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener=object:SensorEventListener {
            override fun onSensorChanged(e:SensorEvent) {
                val r=FloatArray(9);SensorManager.getRotationMatrixFromVector(r,e.values)
                val o=FloatArray(3);SensorManager.getOrientation(r,o)
                heading=Math.toDegrees(o[0].toDouble()).toFloat()
            }
            override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int) {}
        }
        if(sensor!=null) manager.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }
    val relative=((bearing-heading+360)%360)
    Column(Modifier.fillMaxSize().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("Qiblə kompası",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Forest)
        Box(Modifier.size(260.dp).background(Color.White,CircleShape),contentAlignment=Alignment.Center) {
            Icon(Icons.Default.Explore,null,tint=Green,modifier=Modifier.size(180.dp))
            Text("🕋",fontSize=32.sp,modifier=Modifier.align(Alignment.TopCenter).padding(top=35.dp))
            Text("${relative.roundToInt()}°",fontSize=24.sp,fontWeight=FontWeight.Bold,color=Forest)
        }
        Text("Qiblə istiqaməti: ${bearing.roundToInt()}° şimaldan",fontWeight=FontWeight.SemiBold,color=Green)
        Text("Telefonun kompası: ${heading.roundToInt()}°",color=Ink)
        Text("Maqnit təsirindən uzaqda saxlayın. Sensor dəqiqliyi cihazdan asılıdır.",fontSize=11.sp,color=Color.Gray,textAlign=TextAlign.Center)
    }
}
private fun qiblaBearing(lat:Double,lon:Double):Double {
    val kaabaLat=Math.toRadians(21.4225);val kaabaLon=Math.toRadians(39.8262)
    val p=Math.toRadians(lat);val dl=kaabaLon-Math.toRadians(lon)
    val y=sin(dl);val x=cos(p)*tan(kaabaLat)-sin(p)*cos(dl)
    return (Math.toDegrees(atan2(y,x))+360)%360
}

@Composable
private fun CalendarScreen() {
    val today=LocalDate.now(ZONE)
    Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("Hicri və miladi təqvim",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Forest)
        Text(today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",AZ)),fontSize=17.sp,color=Ink)
        Text("Hicri tarix: ${runCatching { HijrahDate.now().toString() }.getOrDefault("mövcud deyil")}",fontSize=16.sp,color=Green,fontWeight=FontWeight.Bold)
        Text("Hicri tarix Android sisteminin təqvim hesablamasıdır; dini günlərin rəsmi təsdiqi ayrıca təqvimlə yoxlanmalıdır.",fontSize=11.sp,color=Color.Gray)
        Text("Bu gün və yaxın tarixlər",fontWeight=FontWeight.Bold,color=Forest)
        (0..14).forEach { offset ->
            val d=today.plusDays(offset.toLong())
            Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(12.dp)).padding(13.dp)) {
                Text(d.format(DateTimeFormatter.ofPattern("EEE, d MMM",AZ)),Modifier.weight(1f),color=Ink)
                Text(runCatching { HijrahDate.from(d).toString() }.getOrDefault(""),color=Green)
            }
        }
    }
}

@Composable
private fun SettingsScreen(city:String,madhhab:String,onCity:(String)->Unit,onMadhhab:(String)->Unit,onCalendar:()->Unit) {
    var selectedCity by remember(city){mutableStateOf(city)}
    var selectedMadhhab by remember(madhhab){mutableStateOf(madhhab)}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("Ayarlar",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Forest)
        Text("Şəhər və rayon",fontWeight=FontWeight.Bold)
        places.forEach { p ->
            Row(Modifier.fillMaxWidth().clickable { selectedCity=p.name;onCity(p.name) }.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                RadioButton(selected=selectedCity==p.name,onClick={selectedCity=p.name;onCity(p.name)})
                Text(p.name)
            }
        }
        Text("Məzhəb",fontWeight=FontWeight.Bold)
        listOf("Hənəfi","Şafii").forEach { m ->
            Row(verticalAlignment=Alignment.CenterVertically) {
                RadioButton(selected=selectedMadhhab==m,onClick={selectedMadhhab=m;onMadhhab(m)})
                Text(m)
            }
        }
        Button(onClick=onCalendar,modifier=Modifier.fillMaxWidth()) { Text("Hicri və miladi təqvim") }
        Text("Namaz vaxtı hesablanması: ilkin astronomik model (Sübh 18°, İşa 17°). Diyanətin rəsmi API icazəsi alınan kimi rəsmi cədvəl inteqrasiya olunacaq.",fontSize=11.sp,color=Color.Gray)
    }
}
