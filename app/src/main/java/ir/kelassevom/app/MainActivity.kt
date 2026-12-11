package ir.kelassevom.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Cream = Color(0xFFFFF8E8)
private val Ink = Color(0xFF51445F)
private val Pastels = listOf(
    Color(0xFFFFE0D6), Color(0xFFE0F0D8), Color(0xFFFFEFBF),
    Color(0xFFE2E5FF), Color(0xFFFFDFF0), Color(0xFFDDF3F2)
)

private val books = listOf(
    "فارسی", "ریاضی", "علوم تجربی",
    "مطالعات اجتماعی", "هدیه‌های آسمانی", "قرآن"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KelasSevomApp() }
    }
}

@Composable
fun KelasSevomApp() {
    var selectedBook by remember { mutableStateOf<String?>(null) }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF8A78B8),
            secondary = Color(0xFFE69A86),
            background = Cream,
            surface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
            if (selectedBook == null) {
                HomeScreen(onBookClick = { selectedBook = it })
            } else {
                BookScreen(book = selectedBook!!, onBack = { selectedBook = null })
            }
        }
    }
}

@Composable
fun HomeScreen(onBookClick: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(22.dp))
        Text("🌈 کلاس سوم", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("یادگیری با شادی و بازی", fontSize = 17.sp, color = Ink)
        Spacer(Modifier.height(24.dp))
        Text("کتاب‌ها", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books) { book ->
                val color = Pastels[books.indexOf(book)]
                Card(
                    onClick = { onBookClick(book) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = color),
                    modifier = Modifier.fillMaxWidth().height(132.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = Ink, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(book, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Text("تهیه‌کننده و گردآوری: حامد گلستانی", color = Ink, fontSize = 12.sp)
    }
}

@Composable
fun BookScreen(book: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
            }
            Text(book, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "بخش‌های آموزشی",
            fontSize = 20.sp,
            color = Ink,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(12.dp))
        listOf("درس‌ها و صفحات کتاب", "نکات مهم و جزوه", "کلمات مهم و املایی", "آزمون‌های درس‌ها").forEachIndexed { index, label ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Pastels[index % Pastels.size])
            ) {
                Text(label, modifier = Modifier.fillMaxWidth().padding(18.dp), color = Ink, fontSize = 17.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            "این نسخه، اسکلت اولیه برنامه است؛ محتوای واقعی درس‌ها در مراحل بعد اضافه می‌شود.",
            color = Ink,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}
