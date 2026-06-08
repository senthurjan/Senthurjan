package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Student
import com.example.ui.AppLanguage
import com.example.ui.LanguageHelper
import com.example.ui.MainViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) { innerPadding ->
                    MainScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isStudentTab by viewModel.isStudentTab.collectAsStateWithLifecycle()

    var showPinChangeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderBlock(
            language = language,
            onToggleLanguage = { viewModel.toggleLanguage() },
            isStudentTab = isStudentTab,
            onTabSelected = { viewModel.selectTab(it) }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                if (isStudentTab) {
                    StudentPortalScreen(viewModel = viewModel)
                } else {
                    TeacherPortalScreen(
                        viewModel = viewModel,
                        onChangePinRequested = { showPinChangeDialog = true }
                    )
                }
            }
        }

        if (showPinChangeDialog) {
            PinChangeDialog(
                language = language,
                onDismiss = { showPinChangeDialog = false },
                onSave = { newPin ->
                    viewModel.updatePin(newPin)
                    showPinChangeDialog = false
                    Toast.makeText(
                        context,
                        LanguageHelper.getString("pin_update_success", language),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

@Composable
fun HeaderBlock(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    isStudentTab: Boolean,
    onTabSelected: (Boolean) -> Unit
) {
    Surface(
        tonalElevation = 0.dp,
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)
        ) {
            // Elegant top bar from the Natural Tones design with menu and profile settings representation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Admin Panel Settings",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = LanguageHelper.getString("app_title", language),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (-0.5).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = LanguageHelper.getString("app_sub", language),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .clickable { onToggleLanguage() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("language_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "தமிழ்" else "ENG",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Premium Rounded Tabs Row using Natural beige background, subtle border, and pill selection shapes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val activeTabColor = MaterialTheme.colorScheme.primary
                val inactiveTabColor = Color.Transparent

                Button(
                    onClick = { onTabSelected(true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isStudentTab) activeTabColor else inactiveTabColor,
                        contentColor = if (isStudentTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("student_tab_button"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LanguageHelper.getString("student_portal", language),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { onTabSelected(false) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isStudentTab) activeTabColor else inactiveTabColor,
                        contentColor = if (!isStudentTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("teacher_tab_button"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LanguageHelper.getString("teacher_portal", language),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==================== STUDENT PORTAL SECTION ====================

@Composable
fun StudentPortalScreen(viewModel: MainViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val query by viewModel.studentSearchQuery.collectAsStateWithLifecycle()
    val searchResult by viewModel.searchedStudentResult.collectAsStateWithLifecycle()
    val hasSearched by viewModel.hasSearched.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // High-end search card styling matching Natural Tones bg-[#F3EFE9] container/organic curves
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Text(
                    text = LanguageHelper.getString("enter_reg_num", language),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = {
                        Text(
                            text = LanguageHelper.getString("reg_num_placeholder", language),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_search_input"),
                    shape = RoundedCornerShape(24.dp),
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearStudentSearch() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.searchStudent() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("student_search_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = LanguageHelper.getString("search", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when {
            searchResult != null -> {
                StudentReportCardView(
                    student = searchResult!!,
                    language = language,
                    onDownloadPdf = { viewModel.generateAndSharePdf(context, searchResult!!) }
                )
            }
            hasSearched -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("not_found_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Not Found",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = LanguageHelper.getString("student_not_found", language),
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "Provide your School ID/Index Number above to view secure academic score sheets and export reports as PDF." else "மதிப்பெண் தாள்களைப் பார்க்கவும், அறிக்கைகளை PDF ஆக பதிவிறக்கம் செய்ய மேலே உள்ள உங்கள் பதிவிலக்கத்தை வழங்குக.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentReportCardView(
    student: Student,
    language: AppLanguage,
    onDownloadPdf: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_report_card"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Premium row with Name, Class and a modern colored badge indicating academic status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = student.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${LanguageHelper.getString("student_grade", language)}: ${student.gradeClass}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Beautifully designed high-contrast, rounded status badge
                val isPassed = student.getFinalAvg() >= 40.0
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPassed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPassed) {
                            if (language == AppLanguage.ENGLISH) "PASSED" else "தேர்ச்சி"
                        } else {
                            if (language == AppLanguage.ENGLISH) "FAILED" else "தோல்வி"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPassed) Color(0xFF2E7D32) else Color(0xFFC62828),
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(14.dp))

            // Professional, well-spaced metric overview block on light sand background
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Public Avg",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format("%.1f%%", student.getFinalAvg()),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "T3 Avg",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format("%.1f%%", student.getTerm3Avg()),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Subjects",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "6 / 6",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Marks Report Card Details Table
            MarksReportTable(student = student, language = language)

            Spacer(modifier = Modifier.height(18.dp))

            // Dual Button Action Layout - Beautifully aligned for downloading and sharing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDownloadPdf,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("download_pdf_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftSecondaryBg,
                        contentColor = SoftSecondaryText
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Download Report Card as PDF",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = LanguageHelper.getString("save_pdf", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SoftSecondaryBg)
                        .clickable { onDownloadPdf() }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Share Report Card",
                        tint = SoftSecondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MarksReportTable(student: Student, language: AppLanguage) {
    val tableHeaders = listOf(
        LanguageHelper.getString("subject", language),
        LanguageHelper.getString("term1", language),
        LanguageHelper.getString("term2", language),
        LanguageHelper.getString("term3", language),
        LanguageHelper.getString("public_exam", language)
    )

    val subjectsData = listOf(
        Pair("lang_tamil", listOf(student.t1Language, student.t2Language, student.t3Language, student.finalLanguage)),
        Pair("lang_english", listOf(student.t1English, student.t2English, student.t3English, student.finalEnglish)),
        Pair("lang_math", listOf(student.t1Math, student.t2Math, student.t3Math, student.finalMath)),
        Pair("lang_science", listOf(student.t1Science, student.t2Science, student.t3Science, student.finalScience)),
        Pair("lang_history", listOf(student.t1History, student.t2History, student.t3History, student.finalHistory)),
        Pair("lang_ict", listOf(student.t1Ict, student.t2Ict, student.t3Ict, student.finalIct))
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tableHeaders[0],
                    modifier = Modifier.weight(1.5f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                for (i in 1..4) {
                    Text(
                        text = tableHeaders[i],
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            subjectsData.forEach { (subKey, marksList) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LanguageHelper.getString(subKey, language),
                        modifier = Modifier.weight(1.5f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )

                    marksList.forEach { mark ->
                        val isFailedMark = mark < 40
                        Text(
                            text = mark.toString(),
                            modifier = Modifier.weight(1f),
                            fontSize = 12.sp,
                            fontWeight = if (isFailedMark) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = if (isFailedMark) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }

            // Total footer row styled on beautiful sand background representation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageHelper.getString("total", language),
                    modifier = Modifier.weight(1.5f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = student.getTerm1Total().toString(),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = student.getTerm2Total().toString(),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = student.getTerm3Total().toString(),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = student.getFinalTotal().toString(),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ==================== TEACHER / ADMIN PANEL SECTION ====================

@Composable
fun TeacherPortalScreen(
    viewModel: MainViewModel,
    onChangePinRequested: () -> Unit
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isAuth by viewModel.isTeacherAuth.collectAsStateWithLifecycle()
    val hasError by viewModel.authError.collectAsStateWithLifecycle()
    val pinInput by viewModel.teacherPinInput.collectAsStateWithLifecycle()
    val showForm by viewModel.showStudentForm.collectAsStateWithLifecycle()

    if (!isAuth) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = LanguageHelper.getString("teacher_auth", language),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = LanguageHelper.getString("enter_pin", language),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) viewModel.updatePinInput(it) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = {
                            Text(
                                text = LanguageHelper.getString("pin_placeholder", language),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        },
                        singleLine = true,
                        isError = hasError,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("teacher_pin_input"),
                        shape = RoundedCornerShape(24.dp)
                    )

                    if (hasError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = LanguageHelper.getString("pin_error", language),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = LanguageHelper.getString("current_pin_hint", language),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.authenticateTeacher() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("teacher_submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(
                            text = LanguageHelper.getString("submit", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    } else {
        if (showForm) {
            TeacherEditFormView(viewModel = viewModel, language = language)
        } else {
            TeacherDirectoryView(
                viewModel = viewModel,
                language = language,
                onChangePinRequested = onChangePinRequested
            )
        }
    }
}

@Composable
fun TeacherDirectoryView(
    viewModel: MainViewModel,
    language: AppLanguage,
    onChangePinRequested: () -> Unit
) {
    val students by viewModel.allStudents.collectAsStateWithLifecycle()
    var deleteConfirmStudentIdx by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { viewModel.logoutTeacher() },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(LanguageHelper.getString("back_to_login", language))
            }

            TextButton(onClick = onChangePinRequested) {
                Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(LanguageHelper.getString("change_pin", language), fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.openAddStudentForm() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("add_student_fab"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(25.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = LanguageHelper.getString("add_new_student", language),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = LanguageHelper.getString("all_students", language),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (students.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Student Records Registered Yet. Tap Register New Student to build database.",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(students, key = { it.indexNumber }) { student ->
                    StudentDirectoryItemCard(
                        student = student,
                        language = language,
                        onEdit = { viewModel.openEditStudentForm(student) },
                        onDelete = { deleteConfirmStudentIdx = student.indexNumber }
                    )
                }
            }
        }
    }

    if (deleteConfirmStudentIdx != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmStudentIdx = null },
            title = { Text(LanguageHelper.getString("delete_student", language)) },
            text = { Text(LanguageHelper.getString("confirm_delete", language)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteStudent(deleteConfirmStudentIdx!!)
                        deleteConfirmStudentIdx = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(LanguageHelper.getString("delete", language))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmStudentIdx = null }) {
                    Text(LanguageHelper.getString("cancel", language))
                }
            }
        )
    }
}

@Composable
fun StudentDirectoryItemCard(
    student: Student,
    language: AppLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("directory_item_${student.indexNumber}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${student.indexNumber} • ${student.gradeClass}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${String.format("%.1f", student.getFinalAvg())}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_student_${student.indexNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit student records",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_student_${student.indexNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete student records",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TeacherEditFormView(viewModel: MainViewModel, language: AppLanguage) {
    val isEditMode = viewModel.editingStudent.collectAsStateWithLifecycle().value != null

    val indexNum by viewModel.formIndexNumber.collectAsStateWithLifecycle()
    val name by viewModel.formName.collectAsStateWithLifecycle()
    val gradeClass by viewModel.formGradeClass.collectAsStateWithLifecycle()

    val t1Lang by viewModel.formT1Language.collectAsStateWithLifecycle()
    val t1Eng by viewModel.formT1English.collectAsStateWithLifecycle()
    val t1Math by viewModel.formT1Math.collectAsStateWithLifecycle()
    val t1Sci by viewModel.formT1Science.collectAsStateWithLifecycle()
    val t1Hist by viewModel.formT1History.collectAsStateWithLifecycle()
    val t1Ict by viewModel.formT1Ict.collectAsStateWithLifecycle()

    val t2Lang by viewModel.formT2Language.collectAsStateWithLifecycle()
    val t2Eng by viewModel.formT2English.collectAsStateWithLifecycle()
    val t2Math by viewModel.formT2Math.collectAsStateWithLifecycle()
    val t2Sci by viewModel.formT2Science.collectAsStateWithLifecycle()
    val t2Hist by viewModel.formT2History.collectAsStateWithLifecycle()
    val t2Ict by viewModel.formT2Ict.collectAsStateWithLifecycle()

    val t3Lang by viewModel.formT3Language.collectAsStateWithLifecycle()
    val t3Eng by viewModel.formT3English.collectAsStateWithLifecycle()
    val t3Math by viewModel.formT3Math.collectAsStateWithLifecycle()
    val t3Sci by viewModel.formT3Science.collectAsStateWithLifecycle()
    val t3Hist by viewModel.formT3History.collectAsStateWithLifecycle()
    val t3Ict by viewModel.formT3Ict.collectAsStateWithLifecycle()

    val finalLang by viewModel.formFinalLanguage.collectAsStateWithLifecycle()
    val finalEng by viewModel.formFinalEnglish.collectAsStateWithLifecycle()
    val finalMath by viewModel.formFinalMath.collectAsStateWithLifecycle()
    val finalSci by viewModel.formFinalScience.collectAsStateWithLifecycle()
    val finalHist by viewModel.formFinalHistory.collectAsStateWithLifecycle()
    val finalIct by viewModel.formFinalIct.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.hideStudentForm() }) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Return")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEditMode) LanguageHelper.getString("edit_student_marks", language) else LanguageHelper.getString("add_new_student", language),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Student Profile Data",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = indexNum,
                        onValueChange = { viewModel.formIndexNumber.value = it },
                        label = { Text(LanguageHelper.getString("index_label", language)) },
                        singleLine = true,
                        enabled = !isEditMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_index_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { viewModel.formName.value = it },
                        label = { Text(LanguageHelper.getString("name_label", language)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = gradeClass,
                        onValueChange = { viewModel.formGradeClass.value = it },
                        label = { Text(LanguageHelper.getString("class_label", language)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_class_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Text(
                text = "2. Academic Marks (0 - 100)",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            TermMarksFormBlock(
                titleKey = "term1",
                language = language,
                tVal = t1Lang,
                eVal = t1Eng,
                mVal = t1Math,
                sVal = t1Sci,
                hVal = t1Hist,
                iVal = t1Ict,
                onTChange = { viewModel.formT1Language.value = it },
                onEChange = { viewModel.formT1English.value = it },
                onMChange = { viewModel.formT1Math.value = it },
                onSChange = { viewModel.formT1Science.value = it },
                onHChange = { viewModel.formT1History.value = it },
                onIChange = { viewModel.formT1Ict.value = it }
            )

            TermMarksFormBlock(
                titleKey = "term2",
                language = language,
                tVal = t2Lang,
                eVal = t2Eng,
                mVal = t2Math,
                sVal = t2Sci,
                hVal = t2Hist,
                iVal = t2Ict,
                onTChange = { viewModel.formT2Language.value = it },
                onEChange = { viewModel.formT2English.value = it },
                onMChange = { viewModel.formT2Math.value = it },
                onSChange = { viewModel.formT2Science.value = it },
                onHChange = { viewModel.formT2History.value = it },
                onIChange = { viewModel.formT2Ict.value = it }
            )

            TermMarksFormBlock(
                titleKey = "term3",
                language = language,
                tVal = t3Lang,
                eVal = t3Eng,
                mVal = t3Math,
                sVal = t3Sci,
                hVal = t3Hist,
                iVal = t3Ict,
                onTChange = { viewModel.formT3Language.value = it },
                onEChange = { viewModel.formT3English.value = it },
                onMChange = { viewModel.formT3Math.value = it },
                onSChange = { viewModel.formT3Science.value = it },
                onHChange = { viewModel.formT3History.value = it },
                onIChange = { viewModel.formT3Ict.value = it }
            )

            TermMarksFormBlock(
                titleKey = "public_exam",
                language = language,
                tVal = finalLang,
                eVal = finalEng,
                mVal = finalMath,
                sVal = finalSci,
                hVal = finalHist,
                iVal = finalIct,
                onTChange = { viewModel.formFinalLanguage.value = it },
                onEChange = { viewModel.formFinalEnglish.value = it },
                onMChange = { viewModel.formFinalMath.value = it },
                onSChange = { viewModel.formFinalScience.value = it },
                onHChange = { viewModel.formFinalHistory.value = it },
                onIChange = { viewModel.formFinalIct.value = it }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.hideStudentForm() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("form_cancel_button"),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(LanguageHelper.getString("cancel", language))
            }

            Button(
                onClick = { viewModel.saveStudent() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("form_save_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(25.dp),
                enabled = indexNum.isNotEmpty() && name.isNotEmpty() && gradeClass.isNotEmpty()
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(LanguageHelper.getString("save", language), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TermMarksFormBlock(
    titleKey: String,
    language: AppLanguage,
    tVal: String,
    eVal: String,
    mVal: String,
    sVal: String,
    hVal: String,
    iVal: String,
    onTChange: (String) -> Unit,
    onEChange: (String) -> Unit,
    onMChange: (String) -> Unit,
    onSChange: (String) -> Unit,
    onHChange: (String) -> Unit,
    onIChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = LanguageHelper.getString(titleKey, language),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniMarksInputField(
                        label = LanguageHelper.getString("lang_tamil", language),
                        value = tVal,
                        onValueChange = onTChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${titleKey}_tamil")
                    )
                    MiniMarksInputField(
                        label = LanguageHelper.getString("lang_english", language),
                        value = eVal,
                        onValueChange = onEChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${titleKey}_english")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniMarksInputField(
                        label = LanguageHelper.getString("lang_math", language),
                        value = mVal,
                        onValueChange = onMChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${titleKey}_math")
                    )
                    MiniMarksInputField(
                        label = LanguageHelper.getString("lang_science", language),
                        value = sVal,
                        onValueChange = onSChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${titleKey}_science")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniMarksInputField(
                        label = LanguageHelper.getString("lang_history", language),
                        value = hVal,
                        onValueChange = onHChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${titleKey}_history")
                    )
                    MiniMarksInputField(
                        label = LanguageHelper.getString("lang_ict", language),
                        value = iVal,
                        onValueChange = onIChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${titleKey}_ict")
                    )
                }
            }
        }
    }
}

@Composable
fun MiniMarksInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 9.sp, maxLines = 1) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier,
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        shape = RoundedCornerShape(12.dp)
    )
}

private fun cleanMarkInput(input: String): String {
    val filtered = input.filter { it.isDigit() }
    if (filtered.isEmpty()) return ""
    val intVal = filtered.toIntOrNull() ?: 0
    return if (intVal > 100) "100" else intVal.toString()
}

@Composable
fun PinChangeDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var pinValue by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = LanguageHelper.getString("change_pin", language),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = pinValue,
                    onValueChange = {
                        if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                            pinValue = it
                            inputError = false
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text(LanguageHelper.getString("new_pin", language)) },
                    singleLine = true,
                    isError = inputError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_new_pin_input"),
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("e.g. 9988") }
                )

                if (inputError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Must be a 4-digit numeric code",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = LanguageHelper.getString("cancel", language),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (pinValue.length == 4) {
                                onSave(pinValue)
                            } else {
                                inputError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("dialog_pin_save")
                    ) {
                        Text(
                            text = LanguageHelper.getString("save", language),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
