package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SignCatalog
import com.example.model.SignLesson
import com.example.model.SignProgressDoc
import com.example.ui.components.LessonRowCard
import com.example.ui.components.PackCard

@Composable
fun PacksScreen(
    selectedPackFilter: String?,
    searchQuery: String,
    activePackDetailId: String?,
    progressMap: Map<String, SignProgressDoc>,
    onSelectFilter: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenPack: (String) -> Unit,
    onClosePackDetail: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (SignLesson) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activePackDetailId != null) {
        val pack = SignCatalog.packById(activePackDetailId)
        if (pack != null) {
            BackHandler(onBack = onClosePackDetail)
            val packLessons = SignCatalog.lessonsForPack(pack.id)
            val learnedCount = packLessons.count { progressMap[it.id]?.mastered == true }
            val accent = Color(pack.accentHex)

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier.fillMaxSize()
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    ) {
                        if (pack.imageRes != null) {
                            Image(
                                painter = painterResource(id = pack.imageRes),
                                contentDescription = "${pack.title} pack header",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.75f)))
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WavingHand,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Black.copy(alpha = 0.65f)
                                        )
                                    )
                                )
                        )
                        IconButton(
                            onClick = onClosePackDetail,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .testTag("pack_detail_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to packs",
                                tint = Color.White
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Text(
                                text = pack.hindiLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${pack.title} Pack",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$learnedCount of ${packLessons.size} signs learned · ${pack.estimatedMinutes} min total",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = pack.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (packLessons.isNotEmpty()) learnedCount.toFloat() / packLessons.size.toFloat()
                                else 0f
                            },
                            color = accent,
                            trackColor = accent.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Short Video Lessons",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                items(packLessons, key = { it.id }) { lesson ->
                    LessonRowCard(
                        lesson = lesson,
                        progress = progressMap[lesson.id],
                        onOpen = { onOpenLesson(lesson.id) },
                        onToggleBookmark = { onToggleBookmark(lesson) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            return
        }
    }

    val filteredLessons = remember(selectedPackFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        SignCatalog.lessons.filter { lesson ->
            val matchesPack = selectedPackFilter == null || lesson.packId == selectedPackFilter
            val matchesQuery = q.isEmpty() ||
                lesson.title.lowercase().contains(q) ||
                lesson.hindiWord.lowercase().contains(q) ||
                lesson.exampleSentence.lowercase().contains(q)
            matchesPack && matchesQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "Vocabulary Packs",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Browse themed ISL lessons for home, school & meals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search signs like Water, Teacher, Maa…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_signs_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedPackFilter == null,
                        onClick = { onSelectFilter(null) },
                        label = { Text("All (${SignCatalog.lessons.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_chip_all")
                    )
                }
                items(SignCatalog.packs, key = { it.id }) { pack ->
                    val count = SignCatalog.lessonsForPack(pack.id).size
                    FilterChip(
                        selected = selectedPackFilter == pack.id,
                        onClick = { onSelectFilter(pack.id) },
                        label = { Text("${pack.title} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(pack.accentHex),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_chip_${pack.id}")
                    )
                }
            }
        }

        if (searchQuery.isBlank() && selectedPackFilter == null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SignCatalog.packs.chunked(2).forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { pack ->
                                val packLessons = SignCatalog.lessonsForPack(pack.id)
                                val learned = packLessons.count { progressMap[it.id]?.mastered == true }
                                PackCard(
                                    pack = pack,
                                    masteredCount = learned,
                                    totalCount = packLessons.size,
                                    onClick = { onOpenPack(pack.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (searchQuery.isBlank() && selectedPackFilter == null) {
                    "All ${filteredLessons.size} ISL Signs"
                } else {
                    "${filteredLessons.size} matching sign${if (filteredLessons.size == 1) "" else "s"}"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (filteredLessons.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "No signs match \"$searchQuery\"",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try searching for Water, School, Mother, or Thank You.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredLessons, key = { it.id }) { lesson ->
                LessonRowCard(
                    lesson = lesson,
                    progress = progressMap[lesson.id],
                    onOpen = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { onToggleBookmark(lesson) }
                )
            }
        }
    }
}
