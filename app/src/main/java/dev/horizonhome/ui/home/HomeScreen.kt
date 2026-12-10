package dev.horizonhome.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.horizonhome.data.model.LibraryEntry
import dev.horizonhome.ui.theme.HomePalette

/** Placeholder library for Phase 2. Replaced by the JSON repository in Phase 4. */
val PlaceholderLibrary = listOf(
    LibraryEntry("p1", "Sample App 1"),
    LibraryEntry("p2", "Sample App 2"),
    LibraryEntry("p3", "Sample App 3"),
    LibraryEntry("p4", "Sample App 4"),
    LibraryEntry("p5", "Sample App 5"),
    LibraryEntry("p6", "Sample App 6"),
    LibraryEntry("p7", "Sample App 7"),
)

private data class DockItem(val label: String, val icon: ImageVector)

private val dock = listOf(
    DockItem("Profile", Icons.Filled.Person),
    DockItem("Album", Icons.Filled.Image),
    DockItem("Controllers", Icons.Filled.SportsEsports),
    DockItem("Settings", Icons.Filled.Settings),
)

/** Original generated tile art: a gradient derived from the entry id (no third-party artwork). */
private fun tileBrush(entry: LibraryEntry, accent: Color): Brush {
    val hue = (entry.id.hashCode().let { if (it < 0) -it else it } % 360).toFloat()
    val a = Color.hsv(hue, 0.55f, 0.85f)
    val b = Color.hsv((hue + 40f) % 360f, 0.7f, 0.55f)
    return Brush.linearGradient(listOf(a, b, accent.copy(alpha = 0.6f)))
}

@Composable
fun HomeScreen(
    palette: HomePalette,
    entries: List<LibraryEntry> = PlaceholderLibrary,
    onLaunch: (LibraryEntry) -> Unit = {},
) {
    var selected by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) { focus.requestFocus() }
    // Keep the selected tile at the start of the row, smoothly.
    LaunchedEffect(selected) { listState.animateScrollToItem(selected) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (ev.key) {
                    Key.DirectionRight -> { selected = (selected + 1).coerceAtMost(entries.lastIndex); true }
                    Key.DirectionLeft -> { selected = (selected - 1).coerceAtLeast(0); true }
                    Key.ButtonA, Key.Enter, Key.NumPadEnter -> { entries.getOrNull(selected)?.let(onLaunch); true }
                    else -> false
                }
            }
            .padding(horizontal = 32.dp, vertical = 16.dp),
    ) {
        StatusBar(palette)
        Spacer(Modifier.height(24.dp))

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            itemsIndexed(entries, key = { _, e -> e.id }) { index, entry ->
                GameTile(
                    entry = entry,
                    palette = palette,
                    isSelected = index == selected,
                    onClick = {
                        if (index == selected) onLaunch(entry) else selected = index
                    },
                )
            }
        }

        Text(
            text = entries.getOrNull(selected)?.title.orEmpty(),
            color = palette.onBackground,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
        )
        DockBar(palette)
    }
}

@Composable
private fun StatusBar(palette: HomePalette) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Horizon Home", color = palette.onBackground, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text("Library", color = palette.onBackground.copy(alpha = 0.6f), fontSize = 14.sp)
    }
}

@Composable
private fun GameTile(
    entry: LibraryEntry,
    palette: HomePalette,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(if (isSelected) 1.12f else 1f, spring(stiffness = 400f), label = "tileScale")
    val size by animateDpAsState(if (isSelected) 220.dp else 180.dp, spring(stiffness = 400f), label = "tileSize")
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .clip(shape)
            .background(tileBrush(entry, palette.accent))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomStart,
    ) {
        if (isSelected) {
            // Selection frame in the accent colour.
            Box(
                Modifier
                    .fillMaxSize()
                    .border(BorderStroke(3.dp, palette.accent), shape),
            )
        }
        Text(
            entry.title,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Composable
private fun DockBar(palette: HomePalette) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        dock.forEach { item ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(palette.surface)
                    .clickable { /* system screens arrive in later phases */ },
                contentAlignment = Alignment.Center,
            ) {
                Icon(item.icon, contentDescription = item.label, tint = palette.onBackground)
            }
        }
    }
}
