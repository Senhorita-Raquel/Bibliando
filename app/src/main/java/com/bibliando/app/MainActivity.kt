package com.bibliando.app

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.LocalDate
import kotlin.math.abs

private val EmeraldPrimary = Color(0xFF0E9F6E)
private val EmeraldDark = Color(0xFF057A55)
private val SurfaceSoft = Color(0xFFF3F4F6)
private val BadgeNavy = Color(0xFF111827)

private enum class MainTab {
    TRAIL,
    REFLECTIONS
}

private data class SavedReflection(
    val book: BibleBook,
    val chapter: Int,
    val text: String
)

private data class SectionTheme(
    val primary: Color,
    val dark: Color,
    val badgeText: Color
)

private val SectionPalette = listOf(
    SectionTheme(Color(0xFF0E9F6E), Color(0xFF057A55), Color(0xFFD1FAE5)), // Esmeralda
    SectionTheme(Color(0xFFD97706), Color(0xFFB45309), Color(0xFFFEF3C7)), // Âmbar / Históricos
    SectionTheme(Color(0xFF2563EB), Color(0xFF1D4ED8), Color(0xFFDBEAFE)), // Azul royal
    SectionTheme(Color(0xFF7C3AED), Color(0xFF6D28D9), Color(0xFFEDE9FE)), // Roxo / Poéticos
    SectionTheme(Color(0xFFDC2626), Color(0xFFB91C1C), Color(0xFFFEE2E2)), // Carmesim / Profetas
    SectionTheme(Color(0xFF0D9488), Color(0xFF0F766E), Color(0xFFCCFBF1)), // Turquesa / Evangelhos
    SectionTheme(Color(0xFFDB2777), Color(0xFFBE185D), Color(0xFFFCE7F3)), // Rosa / Cartas
    SectionTheme(Color(0xFF4F46E5), Color(0xFF4338CA), Color(0xFFE0E7FF))  // Índigo
)

private fun sectionThemeFor(section: String, fallbackIndex: Int = 0): SectionTheme {
    val key = section.lowercase()
    return when {
        "pentateuco" in key || "lei" in key -> SectionPalette[0]
        "históric" in key || "historic" in key -> SectionPalette[1]
        "poétic" in key || "poetic" in key || "sabedoria" in key -> SectionPalette[3]
        "profet" in key -> SectionPalette[4]
        "evangelh" in key || "atos" in key -> SectionPalette[5]
        "cartas" in key || "epístol" in key || "epistol" in key -> SectionPalette[6]
        "apocalipse" in key || "revelaç" in key -> SectionPalette[7]
        else -> {
            val idx = if (fallbackIndex >= 0) {
                fallbackIndex % SectionPalette.size
            } else {
                abs(section.hashCode()) % SectionPalette.size
            }
            SectionPalette[idx]
        }
    }
}

private fun shareReflection(context: Context, bookName: String, chapter: Int, text: String) {
    val title = "$bookName $chapter"
    val fullText = "$title\n\n$text"
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, fullText)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Compartilhar reflexão"))
}

private fun loadAllReflections(storage: ReadingStorage): List<SavedReflection> {
    val result = mutableListOf<SavedReflection>()
    Testament.entries.forEach { testament ->
        BibleCatalog.sectionsFor(testament).forEach { section ->
            BibleCatalog.booksFor(testament, section).forEach { book ->
                val validatedChapters = storage.validatedChaptersForBook(book.id, book.chapters)
                for (chapter in validatedChapters.sorted()) {
                    val text = storage.getReflection(book.id, chapter).trim()
                    if (text.isNotEmpty()) {
                        result.add(SavedReflection(book = book, chapter = chapter, text = text))
                    }
                }
            }
        }
    }
    return result
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BibliandoApp()
            }
        }
    }
}

private fun registrarLeituraHojeEAtualizarWidget(context: Context) {
    val prefs = context.getSharedPreferences("bibliando_readings_prefs", Context.MODE_PRIVATE)
    val todayEpochStr = LocalDate.now().toEpochDay().toString()

    val currentDays = prefs.getStringSet("read_days", emptySet())
        ?.toMutableSet()
        ?: mutableSetOf()
    currentDays.add(todayEpochStr)

    prefs.edit()
        .putStringSet("read_days", currentDays)
        .apply()

    StreakWidgetProvider.refreshAll(context)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliandoApp() {
    val context = LocalContext.current
    val storage = remember { ReadingStorage(context) }

    var activeTab by remember { mutableStateOf(MainTab.TRAIL) }
    var selectedTestament by remember { mutableStateOf(Testament.OLD) }
    var selectedBook by remember { mutableStateOf<BibleBook?>(null) }
    var selectedReflection by remember { mutableStateOf<SavedReflection?>(null) }
    var streakDays by remember { mutableIntStateOf(storage.streakDays()) }
    var totalValidated by remember { mutableIntStateOf(storage.totalValidatedChapters()) }
    var readToday by remember { mutableStateOf(storage.readToday()) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var reminderEnabled by remember { mutableStateOf(ReminderScheduler.isEnabled(context)) }
    var reminderHour by remember { mutableIntStateOf(ReminderScheduler.getHour(context)) }
    var reminderMinute by remember { mutableIntStateOf(ReminderScheduler.getMinute(context)) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            reminderEnabled = true
            ReminderScheduler.schedule(context, reminderHour, reminderMinute, enabled = true)
        } else {
            reminderEnabled = false
            ReminderScheduler.cancel(context)
        }
    }

    val requestOrScheduleReminder: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                reminderEnabled = true
                ReminderScheduler.schedule(context, reminderHour, reminderMinute, enabled = true)
            }
        } else {
            reminderEnabled = true
            ReminderScheduler.schedule(context, reminderHour, reminderMinute, enabled = true)
        }
    }

    val activeBook = selectedBook
    if (activeBook != null) {
        ChapterStudyScreen(
            book = activeBook,
            storage = storage,
            onBack = {
                selectedBook = null
                streakDays = storage.streakDays()
                totalValidated = storage.totalValidatedChapters()
                readToday = storage.readToday()
                refreshTick++
            },
            onValidated = { newStreak, newTotal ->
                streakDays = newStreak
                totalValidated = newTotal
                readToday = true
                refreshTick++
            }
        )
        return
    }

    val sections = remember(selectedTestament) {
        BibleCatalog.sectionsFor(selectedTestament)
    }

    val allReflections = remember(refreshTick, activeTab) {
        if (activeTab == MainTab.REFLECTIONS) {
            loadAllReflections(storage)
        } else {
            emptyList()
        }
    }

    selectedReflection?.let { item ->
        val theme = sectionThemeFor(item.book.section)
        AlertDialog(
            onDismissRequest = { selectedReflection = null },
            containerColor = Color.White,
            title = {
                Column {
                    Text(
                        text = item.book.section.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.primary
                    )
                    Text(
                        text = "${item.book.name} ${item.chapter}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BadgeNavy
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = item.text,
                        fontSize = 15.sp,
                        color = Color(0xFF374151),
                        lineHeight = 22.sp
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedReflection = null }) {
                    Text("Fechar", color = Color(0xFF4B5563))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shareReflection(
                            context = context,
                            bookName = item.book.name,
                            chapter = item.chapter,
                            text = item.text
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Compartilhar")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = BadgeNavy
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFD1FAE5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = EmeraldDark
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Bibliando",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (activeTab == MainTab.TRAIL) {
                                    "Jornada Bíblica • 66 livros"
                                } else {
                                    "Minhas Reflexões"
                                },
                                fontSize = 12.sp,
                                color = Color(0xFF4B5563)
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFFEF3C7),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFEA580C),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$streakDays",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = BadgeNavy
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFE0E7FF),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = "$totalValidated",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF1E3A8A),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == MainTab.TRAIL,
                    onClick = { activeTab = MainTab.TRAIL },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Trilha") },
                    label = { Text("Trilha") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldDark,
                        selectedTextColor = EmeraldDark,
                        indicatorColor = Color(0xFFD1FAE5)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == MainTab.REFLECTIONS,
                    onClick = { activeTab = MainTab.REFLECTIONS },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = "Reflexões") },
                    label = { Text("Reflexões") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldDark,
                        selectedTextColor = EmeraldDark,
                        indicatorColor = Color(0xFFD1FAE5)
                    )
                )
            }
        }
    ) { padding ->
        if (activeTab == MainTab.REFLECTIONS) {
            if (allReflections.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(SurfaceSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Nenhuma reflexão ainda",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = BadgeNavy
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Quando você validar um capítulo na aba Trilha, suas anotações vão aparecer aqui para você reler e compartilhar.",
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "${allReflections.size} reflexão(ões) registrada(s)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6B7280),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    items(allReflections) { item ->
                        val theme = sectionThemeFor(item.book.section)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReflection = item }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(theme.primary)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${item.book.name} ${item.chapter}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = BadgeNavy
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            shareReflection(
                                                context = context,
                                                bookName = item.book.name,
                                                chapter = item.chapter,
                                                text = item.text
                                            )
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Compartilhar",
                                            tint = theme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.text,
                                    fontSize = 14.sp,
                                    color = Color(0xFF374151),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 20.sp
                                )
                                Text(
                                    text = "Toque para abrir e compartilhar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = theme.dark
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "META DE HOJE",
                                    color = Color(0xFFD1FAE5),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (readToday) "Leitura validada hoje" else "Leia 1 capítulo hoje",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Toque em um livro da trilha para escolher o capítulo e registrar o que entendeu.",
                                    color = Color(0xFFECFDF5),
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "✨", fontSize = 24.sp)
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lembrete diário",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = BadgeNavy
                                )
                                Text(
                                    text = if (reminderEnabled) {
                                        "Ativo às ${ReminderScheduler.formatTime(reminderHour, reminderMinute)}"
                                    } else {
                                        "Desativado • padrão ${ReminderScheduler.formatTime(reminderHour, reminderMinute)}"
                                    },
                                    fontSize = 13.sp,
                                    color = Color(0xFF4B5563)
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        ReminderScheduler.showNotification(context)
                                    }
                                }
                            ) {
                                Text(
                                    text = "Testar",
                                    color = BadgeNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = {
                                    TimePickerDialog(
                                        context,
                                        { _, hourOfDay, minute ->
                                            reminderHour = hourOfDay
                                            reminderMinute = minute
                                            if (reminderEnabled) {
                                                requestOrScheduleReminder()
                                            } else {
                                                ReminderScheduler.schedule(
                                                    context,
                                                    hourOfDay,
                                                    minute,
                                                    enabled = false
                                                )
                                            }
                                        },
                                        reminderHour,
                                        reminderMinute,
                                        true
                                    ).show()
                                }
                            ) {
                                Text(
                                    text = "Hora",
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        requestOrScheduleReminder()
                                    } else {
                                        reminderEnabled = false
                                        ReminderScheduler.cancel(context)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldPrimary
                                )
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceSoft)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Testament.entries.forEach { testament ->
                            val isSelected = testament == selectedTestament
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable { selectedTestament = testament }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${testament.label} (${testament.totalChapters})",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) EmeraldDark else Color(0xFF4B5563)
                                )
                            }
                        }
                    }
                }

                items(sections.mapIndexed { idx, s -> idx to s }) { (sectionIndex, section) ->
                    val sectionTheme = remember(section, sectionIndex) {
                        sectionThemeFor(section, sectionIndex)
                    }
                    val sectionBooks = remember(selectedTestament, section) {
                        BibleCatalog.booksFor(selectedTestament, section)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = sectionTheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "SEÇÃO",
                                        color = sectionTheme.badgeText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = section,
                                        color = Color.White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "${sectionBooks.size} livros",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        sectionBooks.forEachIndexed { index, book ->
                            val validatedCount = remember(book.id, refreshTick) {
                                storage.validatedChaptersForBook(book.id, book.chapters).size
                            }
                            val horizontalOffset = when (index % 3) {
                                0 -> 0.dp
                                1 -> 36.dp
                                else -> (-36).dp
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = horizontalOffset)
                                        .clickable { selectedBook = book }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(
                                                width = 3.dp,
                                                color = if (validatedCount > 0) sectionTheme.primary else Color(0xFFE5E7EB),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = book.iconEmoji, fontSize = 34.sp)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (validatedCount == book.chapters) sectionTheme.dark else BadgeNavy,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .offset(x = 8.dp, y = 2.dp)
                                    ) {
                                        Text(
                                            text = "$validatedCount/${book.chapters}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = book.name,
                                    modifier = Modifier.offset(x = horizontalOffset),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = BadgeNavy,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterStudyScreen(
    book: BibleBook,
    storage: ReadingStorage,
    onBack: () -> Unit,
    onValidated: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    var selectedChapter by remember(book.id) { mutableIntStateOf(1) }
    var reflectionText by remember(book.id, selectedChapter) {
        mutableStateOf(storage.getReflection(book.id, selectedChapter))
    }
    var statusMessage by remember(book.id, selectedChapter) {
        val alreadyDone = storage.isChapterValidated(book.id, selectedChapter)
        mutableStateOf(if (alreadyDone) "Capítulo já validado anteriormente." else "")
    }
    var validatedSet by remember(book.id) {
        mutableStateOf(storage.validatedChaptersForBook(book.id, book.chapters))
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                title = {
                    Column {
                        Text(book.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "${book.section} • ${validatedSet.size}/${book.chapters} capítulos",
                            fontSize = 12.sp,
                            color = Color(0xFFD1FAE5)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Escolha o capítulo",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = BadgeNavy
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..book.chapters).toList()) { chapter ->
                    val isSelected = chapter == selectedChapter
                    val isDone = validatedSet.contains(chapter)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedChapter = chapter
                            reflectionText = storage.getReflection(book.id, chapter)
                            statusMessage = if (storage.isChapterValidated(book.id, chapter)) {
                                "Capítulo já validado anteriormente."
                            } else {
                                ""
                            }
                        },
                        label = {
                            Text(if (isDone) "Cap. $chapter ✓" else "Cap. $chapter")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Versículos correlatos sugeridos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmeraldDark
                    )
                    book.relatedVerses.forEach { verse ->
                        Text(
                            text = "• $verse",
                            fontSize = 13.sp,
                            color = BadgeNavy
                        )
                    }
                }
            }

            Text(
                text = "O que você entendeu de ${book.name} $selectedChapter?",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = BadgeNavy
            )

            OutlinedTextField(
                value = reflectionText,
                onValueChange = { reflectionText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                placeholder = {
                    Text("Escreva aqui a ideia principal, aplicação ou resumo do capítulo...")
                },
                shape = RoundedCornerShape(14.dp)
            )

            if (statusMessage.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = statusMessage,
                        color = EmeraldDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Button(
                onClick = {
                    val trimmed = reflectionText.trim()
                    if (trimmed.isEmpty()) {
                        statusMessage = "Escreva o que você entendeu antes de validar a leitura."
                    } else {
                        val newStreak = storage.validateChapter(book.id, selectedChapter, trimmed)
                        validatedSet = storage.validatedChaptersForBook(book.id, book.chapters)
                        val newTotal = storage.totalValidatedChapters()
                        registrarLeituraHojeEAtualizarWidget(context)
                        statusMessage = "Leitura validada! Constância atual: $newStreak dia(s)."
                        onValidated(newStreak, newTotal)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text(
                    text = "Validar leitura do capítulo $selectedChapter",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
