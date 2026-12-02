package com.example.quizora.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizora.R
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraTextDark
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DISPLAY_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

/**
 * Formats an ISO-8601 date prefix ("2026-12-01...") into "Dec 1, 2026".
 */
fun formatIsoDate(rawDate: String?, fallback: String = "Recent"): String {
    if (rawDate.isNullOrBlank() || rawDate.length < 10) return fallback
    return try {
        LocalDate.parse(rawDate.substring(0, 10)).format(DISPLAY_DATE_FORMATTER)
    } catch (_: Exception) {
        fallback
    }
}

/**
 * Picks a subject icon drawable matching the category name, category ID, or quiz title.
 */
fun subjectIconForQuiz(
    title: String,
    categoryName: String? = null,
    categoryId: Int? = null
): Int {
    fun matchText(text: String): Int? = when {
        text.contains("Python", ignoreCase = true) -> R.drawable.python_language_category_icon
        text.contains("Java", ignoreCase = true) -> R.drawable.java_langauge_category_icon
        text.contains("Kotlin", ignoreCase = true) -> R.drawable.kotlin_langauge_category_icon
        text.contains("English", ignoreCase = true) ||
            text.contains("Grammar", ignoreCase = true) ||
            text.contains("Literature", ignoreCase = true) -> R.drawable.english_category_icon
        text.contains("Ethics", ignoreCase = true) ||
            text.contains("Moral", ignoreCase = true) -> R.drawable.ethics_category_icon
        text.contains("Math", ignoreCase = true) ||
            text.contains("Algebra", ignoreCase = true) ||
            text.contains("Calc", ignoreCase = true) ||
            text.contains("Geom", ignoreCase = true) -> R.drawable.math_icon
        text.contains("Science", ignoreCase = true) ||
            text.contains("Bio", ignoreCase = true) ||
            text.contains("Chem", ignoreCase = true) ||
            text.contains("Physics", ignoreCase = true) -> R.drawable.science_icon
        text.contains("General", ignoreCase = true) ||
            text.contains("History", ignoreCase = true) ||
            text.contains("Geo", ignoreCase = true) -> R.drawable.general_knowledge_icon
        else -> null
    }

    if (!categoryName.isNullOrBlank()) {
        matchText(categoryName)?.let { return it }
    }
    when (categoryId) {
        9 -> return R.drawable.math_icon
        10 -> return R.drawable.science_icon
        11 -> return R.drawable.general_knowledge_icon
        12 -> return R.drawable.english_category_icon
        13 -> return R.drawable.python_language_category_icon
        14 -> return R.drawable.java_langauge_category_icon
        15 -> return R.drawable.kotlin_langauge_category_icon
        16 -> return R.drawable.ethics_category_icon
    }
    return matchText(title) ?: R.drawable.general_knowledge_icon
}

/**
 * Top curved warm-orange header used across Teacher Portal sub-screens (Screens 2-11).
 */
@Composable
fun TeacherTopHeader(
    onBack: (() -> Unit)? = null,
    trailingAction: @Composable (() -> Unit)? = null
) {
    val wavePath = remember { Path() }
    val blobPath = remember { Path() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFF9F1C))
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            blobPath.reset()
            blobPath.apply {
                moveTo(size.width * 0.72f, 0f)
                cubicTo(
                    size.width * 0.68f, size.height * 0.45f,
                    size.width * 0.88f, size.height * 0.72f,
                    size.width, size.height * 0.55f
                )
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = blobPath, color = QuizoraOrangeDark.copy(alpha = 0.25f))

            wavePath.reset()
            wavePath.apply {
                moveTo(0f, size.height * 0.84f)
                cubicTo(
                    size.width * 0.30f, size.height * 0.96f,
                    size.width * 0.70f, size.height * 0.72f,
                    size.width, size.height * 0.86f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = wavePath, color = Color(0xFFFFFDF9))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .padding(bottom = 10.dp)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = QuizoraTextDark
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.quizora_with_name_logo),
                contentDescription = "Quizora Logo",
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(32.dp),
                contentScale = ContentScale.Fit
            )

            if (trailingAction != null) {
                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    trailingAction()
                }
            }
        }
    }
}

/**
 * Green "Published" or Soft Coral "Draft" status pill badge.
 */
@Composable
fun QuizStatusBadge(
    isPublished: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isPublished) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val textColor = if (isPublished) Color(0xFF2E7D32) else Color(0xFFC62828)
    val borderColor = if (isPublished) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = if (isPublished) "Published" else "Draft",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
