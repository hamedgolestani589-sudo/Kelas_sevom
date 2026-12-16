
package ir.kelassevom.app

import android.media.MediaPlayer
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private data class Book(val title:String,val emoji:String,val tint:Color)

private val books=listOf(
 Book("فارسی","📚",Color(0xFFFFE0D2)),
 Book("ریاضی","➗",Color(0xFFDCEBFF)),
 Book("علوم تجربی","🔬",Color(0xFFDDF3E4)),
 Book("مطالعات اجتماعی","🌍",Color(0xFFFFEBC2)),
 Book("هدیه‌های آسمانی","🌙",Color(0xFFE9DFFF)),
 Book("قرآن","📖",Color(0xFFD8F0EF))
)

private val tracks=listOf(
 "Kodak-Bikalam-10.mp3",
 "Kodak-Bikalam-06.mp3",
 "Kodak-Bikalam-18.mp3",
 "Kodak-Bikalam-25.mp3"
)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  window.statusBarColor=android.graphics.Color.rgb(255,248,239)
  window.navigationBarColor=android.graphics.Color.rgb(255,248,239)
  window.decorView.systemUiVisibility=0x2000 or 0x10

  setContent {
   MaterialTheme(
    colorScheme=lightColorScheme(
     primary=Color(0xFF547C78),
     secondary=Color(0xFFDA9B68),
     background=Color(0xFFFFF9F1),
     surface=Color(0xFFFFFEFB)
    )
   ){
    KelasApp()
   }
  }
 }
}

@Composable
fun KelasApp(){
 val context=LocalContext.current

 var selectedBook by remember { mutableStateOf<Book?>(null) }
 var section by remember { mutableStateOf("خانه") }
 var pdfFile by remember { mutableStateOf<File?>(null) }
 var player by remember { mutableStateOf<MediaPlayer?>(null) }
 var playing by remember { mutableStateOf(false) }
 var chosenTrack by remember { mutableStateOf(tracks.first()) }
 var score by remember { mutableIntStateOf(0) }
 var showMusic by remember { mutableStateOf(false) }
 var pdfPage by remember { mutableIntStateOf(0) }
 var pageCount by remember { mutableIntStateOf(0) }
 var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
 var pdfRenderer by remember { mutableStateOf<PdfRenderer?>(null) }
 var pdfDescriptor by remember { mutableStateOf<android.os.ParcelFileDescriptor?>(null) }

 val picker=rememberLauncherForActivityResult(
  ActivityResultContracts.OpenDocument()
 ){ uri:Uri? ->
  if(uri!=null){
   try {
    context.contentResolver.openInputStream(uri)?.use { input ->
     val f=File(context.filesDir,"selected_book.pdf")
     FileOutputStream(f).use { input.copyTo(it) }
     pdfFile=f
     pdfPage=0
    }
   }catch(_:Exception){}
  }
 }

 fun stopMusic(){
  player?.stop()
  player?.release()
  player=null
  playing=false
 }

 fun startMusic(name:String){
  stopMusic()
  try {
   val mp=MediaPlayer()
   context.assets.openFd("music/$name").use {
    mp.setDataSource(it.fileDescriptor,it.startOffset,it.length)
   }
   mp.isLooping=true
   mp.setOnPreparedListener {
    it.start()
    playing=true
   }
   mp.prepareAsync()
   player=mp
   chosenTrack=name
  }catch(_:Exception){
   playing=false
  }
 }

 LaunchedEffect(pdfFile,pdfPage){
  withContext(Dispatchers.IO){
   try {
    pdfDescriptor?.close()
    pdfRenderer?.close()

    if(pdfFile!=null){
     val fd=android.os.ParcelFileDescriptor.open(
      pdfFile,
      android.os.ParcelFileDescriptor.MODE_READ_ONLY
     )
     val renderer=PdfRenderer(fd)
     val idx=pdfPage.coerceIn(
      0,
      (renderer.pageCount-1).coerceAtLeast(0)
     )
     val page=renderer.openPage(idx)
     val bmp=Bitmap.createBitmap(
      (page.width*1.5f).toInt().coerceAtLeast(1),
      (page.height*1.5f).toInt().coerceAtLeast(1),
      Bitmap.Config.ARGB_8888
     )
     bmp.eraseColor(android.graphics.Color.WHITE)
     page.render(
      bmp,
      null,
      null,
      PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
     )
     page.close()
     pdfDescriptor=fd
     pdfRenderer=renderer
     pageCount=renderer.pageCount
     pageBitmap=bmp
    }
   }catch(_:Exception){
    pageBitmap=null
   }
  }
 }

 DisposableEffect(Unit){
  onDispose {
   stopMusic()
   pdfRenderer?.close()
   pdfDescriptor?.close()
  }
 }

 Box(
  Modifier.fillMaxSize().background(
   Brush.verticalGradient(
    listOf(Color(0xFFFFF8EF),Color(0xFFF1F8F2))
   )
  )
 ){
  Column(Modifier.fillMaxSize()){

   Row(
    Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=12.dp),
    horizontalArrangement=Arrangement.SpaceBetween,
    verticalAlignment=Alignment.CenterVertically
   ){
    Column {
     Text(
      "کلاس سوم",
      fontSize=27.sp,
      fontWeight=FontWeight.ExtraBold,
      color=Color(0xFF365F5B)
     )
     Text(
      "یادگیری با شادی و بازی",
      fontSize=13.sp,
      color=Color(0xFF8A7668)
     )
    }

    Row(verticalAlignment=Alignment.CenterVertically){
     IconButton(onClick={showMusic=true}){
      Icon(
       if(playing) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
       "موسیقی",
       tint=Color(0xFF547C78),
       modifier=Modifier.size(30.dp)
      )
     }
     Surface(
      color=Color(0xFFFFE8C9),
      shape=RoundedCornerShape(18.dp)
     ){
      Text(
       "⭐ $score",
       Modifier.padding(horizontal=12.dp,vertical=8.dp),
       fontWeight=FontWeight.Bold,
       color=Color(0xFF80552F)
      )
     }
    }
   }

   if(selectedBook==null && section=="خانه"){
    Column(
     Modifier.weight(1f)
      .verticalScroll(rememberScrollState())
      .padding(horizontal=16.dp)
    ){

     Surface(
      shape=RoundedCornerShape(28.dp),
      color=Color(0xFFDCEDE5),
      modifier=Modifier.fillMaxWidth()
     ){
      Column(Modifier.padding(20.dp)){
       Text(
        "سلام دانش‌آموز پرتلاش! 🌈",
        fontSize=22.sp,
        fontWeight=FontWeight.Bold,
        color=Color(0xFF365F5B)
       )
       Spacer(Modifier.height(6.dp))
       Text(
        "امروز با هم چیزهای تازه یاد می‌گیریم.",
        fontSize=14.sp,
        color=Color(0xFF55716A)
       )
       Spacer(Modifier.height(14.dp))
       Text(
        "📚 کتاب‌ها  •  ✏️ تمرین  •  🏆 امتیاز",
        fontSize=14.sp,
        color=Color(0xFF365F5B),
        fontWeight=FontWeight.SemiBold
       )
      }
     }

     Spacer(Modifier.height(18.dp))
     Text(
      "کتاب‌های درسی",
      fontSize=20.sp,
      fontWeight=FontWeight.Bold,
      color=Color(0xFF3D625D)
     )
     Spacer(Modifier.height(10.dp))

     books.chunked(2).forEach { pair ->
      Row(
       horizontalArrangement=Arrangement.spacedBy(12.dp),
       modifier=Modifier.fillMaxWidth()
      ){
       pair.forEach { b ->
        Surface(
         onClick={
          stopMusic()
          selectedBook=b
          section="کتاب"
         },
         shape=RoundedCornerShape(22.dp),
         color=b.tint,
         modifier=Modifier.weight(1f).height(116.dp),
         shadowElevation=2.dp
        ){
         Column(
          Modifier.fillMaxSize().padding(14.dp),
          verticalArrangement=Arrangement.SpaceBetween
         ){
          Text(b.emoji,fontSize=28.sp)
          Text(
           b.title,
           fontSize=16.sp,
           fontWeight=FontWeight.Bold,
           color=Color(0xFF394E4A)
          )
         }
        }
       }
      }
      Spacer(Modifier.height(12.dp))
     }

     Spacer(Modifier.height(6.dp))
     Text(
      "بخش‌های یادگیری",
      fontSize=20.sp,
      fontWeight=FontWeight.Bold,
      color=Color(0xFF3D625D)
     )
     Spacer(Modifier.height(10.dp))

     listOf(
      "جزوه‌ها و نکات مهم" to "📝",
      "کلمات مهم و املایی" to "🔤",
      "آزمون‌های پنج‌سؤالی" to "🧩",
      "موسیقی" to "🎵"
     ).forEach { (t,e) ->
      Surface(
       onClick={
        if(t=="موسیقی"){
         showMusic=true
        }else{
         section=t
         selectedBook=null
         stopMusic()
        }
       },
       color=Color.White,
       shape=RoundedCornerShape(18.dp),
       modifier=Modifier.fillMaxWidth().padding(bottom=9.dp),
       shadowElevation=1.dp
      ){
       Row(
        Modifier.padding(16.dp),
        verticalAlignment=Alignment.CenterVertically
       ){
        Text(e,fontSize=23.sp)
        Spacer(Modifier.width(12.dp))
        Text(
         t,
         fontSize=16.sp,
         fontWeight=FontWeight.SemiBold,
         color=Color(0xFF4A625D)
        )
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronLeft,null,tint=Color.Gray)
       }
      }
     }
    }

   }else if(selectedBook!=null){

    Column(
     Modifier.weight(1f).fillMaxWidth().padding(16.dp)
    ){
     Row(verticalAlignment=Alignment.CenterVertically){
      IconButton(
       onClick={
        selectedBook=null
        section="خانه"
        pdfFile=null
       }
      ){
       Icon(Icons.Default.ArrowBack,null)
      }
      Text(
       selectedBook!!.title,
       fontSize=22.sp,
       fontWeight=FontWeight.Bold,
       color=Color(0xFF365F5B)
      )
     }

     Spacer(Modifier.height(8.dp))
     Text(
      "برای مشاهده صفحات کتاب، فایل PDF همین کتاب را از گوشی انتخاب کن.",
      fontSize=14.sp,
      color=Color(0xFF786B60)
     )

     Button(
      onClick={picker.launch(arrayOf("application/pdf"))},
      colors=ButtonDefaults.buttonColors(
       containerColor=Color(0xFF547C78)
      )
     ){
      Icon(Icons.Default.FolderOpen,null)
      Spacer(Modifier.width(8.dp))
      Text("انتخاب فایل PDF")
     }

     if(pdfFile!=null){
      Text(
       "صفحه ${pdfPage+1} از $pageCount",
       modifier=Modifier.align(Alignment.CenterHorizontally),
       fontWeight=FontWeight.Bold
      )

      Box(
       Modifier.weight(1f)
        .fillMaxWidth()
        .pointerInput(pdfPage){
         var dx=0f
         detectHorizontalDragGestures(
          onHorizontalDrag={_,d->dx+=d},
          onDragEnd={
           if(dx < -50){
            pdfPage=(pdfPage+1).coerceAtMost(pageCount-1)
           }else if(dx>50){
            pdfPage=(pdfPage-1).coerceAtLeast(0)
           }
           dx=0f
          }
         )
        },
       contentAlignment=Alignment.Center
      ){
       pageBitmap?.let {
        androidx.compose.foundation.Image(
         it.asImageBitmap(),
         null,
         modifier=Modifier.fillMaxWidth()
          .fillMaxHeight()
          .padding(4.dp),
         contentScale=androidx.compose.ui.layout.ContentScale.Fit
        )
       }
      }

      Row(
       Modifier.fillMaxWidth(),
       horizontalArrangement=Arrangement.SpaceBetween
      ){
       OutlinedButton(
        onClick={pdfPage=(pdfPage-1).coerceAtLeast(0)}
       ){
        Text("صفحه قبل")
       }
       OutlinedButton(
        onClick={pdfPage=(pdfPage+1).coerceAtMost(pageCount-1)}
       ){
        Text("صفحه بعد")
       }
      }

     }else{
      Spacer(Modifier.weight(1f))
      Text(
       "هنوز فایلی برای این کتاب انتخاب نشده است.",
       modifier=Modifier.align(Alignment.CenterHorizontally),
       color=Color.Gray
      )
      Spacer(Modifier.weight(1f))
     }
    }

   }else{

    Column(Modifier.weight(1f).padding(20.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){
      IconButton(onClick={section="خانه"}){
       Icon(Icons.Default.ArrowBack,null)
      }
      Text(
       section,
       fontSize=21.sp,
       fontWeight=FontWeight.Bold
      )
     }

     Spacer(Modifier.height(16.dp))
     Text(
      "برای دیدن محتوای هر درس، ابتدا یکی از شش کتاب را انتخاب کن. محتوای آموزشی درس‌ها را بر اساس متن کتاب‌ها به‌تدریج اضافه می‌کنیم.",
      fontSize=16.sp,
      lineHeight=26.sp,
      color=Color(0xFF5C6C66)
     )
     Spacer(Modifier.height(20.dp))
     Button(onClick={section="خانه"}){
      Text("بازگشت به خانه")
     }
    }
   }

   if(selectedBook==null){
    Row(
     Modifier.fillMaxWidth()
      .background(Color(0xFFFFFEFB))
      .padding(vertical=10.dp),
     horizontalArrangement=Arrangement.SpaceEvenly
    ){
     TextButton(onClick={section="خانه"}){
      Text("خانه",color=Color(0xFF547C78))
     }
     TextButton(onClick={section="آزمون‌های پنج‌سؤالی"}){
      Text("آزمون‌ها",color=Color(0xFF547C78))
     }
     TextButton(onClick={showMusic=true}){
      Text("موسیقی",color=Color(0xFF547C78))
     }
    }
   }
  }
 }

 if(showMusic){
  AlertDialog(
   onDismissRequest={showMusic=false},
   title={Text("موسیقی کودکانه 🎵")},
   text={
    Column {
     tracks.forEach { name ->
      Row(
       Modifier.fillMaxWidth(),
       verticalAlignment=Alignment.CenterVertically
      ){
       RadioButton(
        selected=chosenTrack==name,
        onClick={
         chosenTrack=name
         startMusic(name)
        }
       )
       Text(name.removeSuffix(".mp3"),fontSize=13.sp)
      }
     }

     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
      Button(onClick={startMusic(chosenTrack)}){
       Icon(Icons.Default.PlayArrow,null)
       Text("پخش")
      }

      OutlinedButton(onClick={stopMusic()}){
       Icon(Icons.Default.Pause,null)
       Text("توقف")
      }
     }
    }
   },
   confirmButton={
    TextButton(onClick={showMusic=false}){
     Text("بستن")
    }
   }
  )
 }
}
