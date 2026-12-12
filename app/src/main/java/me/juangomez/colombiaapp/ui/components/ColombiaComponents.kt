package me.juangomez.colombiaapp.ui.components

import android.graphics.BitmapFactory
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.juangomez.colombiaapp.model.ColombianDepartments
import me.juangomez.colombiaapp.model.PlaceScene
import me.juangomez.colombiaapp.ui.theme.CardBorder
import me.juangomez.colombiaapp.ui.theme.CardSurface
import me.juangomez.colombiaapp.ui.theme.ChipBackground
import me.juangomez.colombiaapp.ui.theme.ChipBorder
import me.juangomez.colombiaapp.ui.theme.ColombiaBlue
import me.juangomez.colombiaapp.ui.theme.ColombiaRed
import me.juangomez.colombiaapp.ui.theme.ColombiaYellow
import me.juangomez.colombiaapp.ui.theme.DividerGray
import me.juangomez.colombiaapp.ui.theme.InputBorder
import me.juangomez.colombiaapp.ui.theme.NavyPrimary
import me.juangomez.colombiaapp.ui.theme.StarAmber
import me.juangomez.colombiaapp.ui.theme.TextPlaceholder
import me.juangomez.colombiaapp.ui.theme.TextPrimary
import me.juangomez.colombiaapp.ui.theme.TextSecondary
import java.util.Locale

enum class MainTab {
    MY_PLACES,
    COMMUNITY
}

@Composable
fun ColombiaTopFlagBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(2f)
                .fillMaxSize()
                .background(ColombiaYellow)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(ColombiaBlue)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(ColombiaRed)
        )
    }
}

@Composable
fun CompassCircleLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(NavyPrimary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Explore,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun ParcheHeader(
    title: String,
    subtitle: String,
    badgeText: String,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompassCircleLogo(size = 40.dp, iconSize = 20.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = ChipBackground,
            border = BorderStroke(1.dp, ChipBorder)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        if (trailingAction != null) {
            Spacer(modifier = Modifier.width(4.dp))
            trailingAction()
        }
    }
}

@Composable
fun RatingPillBadge(
    rating: Double,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = ColombiaYellow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = String.format(Locale.US, "%.1f", rating),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        }
    }
}

@Composable
fun StarRatingRow(
    rating: Double,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            val icon = when {
                rating >= i - 0.15 -> Icons.Filled.Star
                rating >= i - 0.75 -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StarAmber,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 5
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                    color = TextPlaceholder
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentDropdown(
    label: String,
    selectedDepartment: String,
    onDepartmentSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedDepartment,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Seleccionar departamento",
                        tint = TextSecondary
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = NavyPrimary,
                    unfocusedBorderColor = InputBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = CardSurface
            ) {
                ColombianDepartments.forEach { department ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = department,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                                color = TextPrimary
                            )
                        },
                        onClick = {
                            onDepartmentSelected(department)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ParcheBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CardSurface
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = DividerGray)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomBarItem(
                    label = "Mis lugares",
                    selected = selectedTab == MainTab.MY_PLACES,
                    selectedIcon = Icons.Filled.Bookmark,
                    unselectedIcon = Icons.Outlined.BookmarkBorder,
                    onClick = { onSelectTab(MainTab.MY_PLACES) },
                    modifier = Modifier.weight(1f)
                )
                BottomBarItem(
                    label = "Comunidad",
                    selected = selectedTab == MainTab.COMMUNITY,
                    selectedIcon = Icons.Filled.Groups,
                    unselectedIcon = Icons.Outlined.Groups,
                    onClick = { onSelectTab(MainTab.COMMUNITY) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) NavyPrimary else TextSecondary
    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = contentColor
        )
    }
}

@Composable
fun UserAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
    }
    val gradientColors = if (name.startsWith("Camila", ignoreCase = true)) {
        listOf(Color(0xFFC59B76), Color(0xFF7D5A3C))
    } else {
        listOf(Color(0xFF4F7A94), Color(0xFF234055))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(gradientColors))
            .border(1.dp, CardBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )
    }
}

@Composable
fun PlacePhoto(
    scene: PlaceScene,
    imageUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val loadedBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = imageUri) {
        value = if (imageUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = imageUri.toUri()
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    if (loadedBitmap != null) {
        Image(
            bitmap = loadedBitmap!!,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        ScenicColombianIllustration(
            scene = scene,
            modifier = modifier
        )
    }
}

@Composable
fun ScenicColombianIllustration(
    scene: PlaceScene,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (scene) {
            PlaceScene.GUATAPE -> {
                // Sunset sky over Guatapé reservoir
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF6D29E), Color(0xFFDDA15E), Color(0xFF78866B))
                    )
                )
                // Distant hills
                val hills = Path().apply {
                    moveTo(0f, h * 0.56f)
                    cubicTo(w * 0.25f, h * 0.46f, w * 0.65f, h * 0.48f, w, h * 0.54f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hills, color = Color(0xFF4F5D3B))
                // Reservoir water
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2D5966), Color(0xFF1B3B48))
                    ),
                    topLeft = Offset(0f, h * 0.58f),
                    size = Size(w, h * 0.42f)
                )
                // Green islands
                drawOval(
                    color = Color(0xFF4E6B3A),
                    topLeft = Offset(w * 0.05f, h * 0.68f),
                    size = Size(w * 0.34f, h * 0.14f)
                )
                drawOval(
                    color = Color(0xFF3E592E),
                    topLeft = Offset(w * 0.58f, h * 0.65f),
                    size = Size(w * 0.36f, h * 0.16f)
                )
                // Piedra del Peñol monolith
                val rock = Path().apply {
                    moveTo(w * 0.36f, h * 0.69f)
                    cubicTo(w * 0.39f, h * 0.24f, w * 0.46f, h * 0.16f, w * 0.53f, h * 0.17f)
                    cubicTo(w * 0.60f, h * 0.18f, w * 0.63f, h * 0.42f, w * 0.66f, h * 0.69f)
                    close()
                }
                drawPath(
                    path = rock,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF3D352E), Color(0xFF6B5B4B), Color(0xFF8C755D))
                    )
                )
                // Tower on top
                drawRect(
                    color = Color(0xFFEDE0D4),
                    topLeft = Offset(w * 0.48f, h * 0.12f),
                    size = Size(w * 0.04f, h * 0.06f)
                )
                // Sun glow
                drawCircle(
                    color = Color(0x66FFE8A3),
                    radius = w * 0.18f,
                    center = Offset(w * 0.84f, h * 0.18f)
                )
            }

            PlaceScene.GETSEMANI -> {
                // Warm tropical sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF87CEEB), Color(0xFFF3D5A5))
                    )
                )
                // Cobblestone street perspective
                val street = Path().apply {
                    moveTo(w * 0.36f, h * 0.50f)
                    lineTo(w * 0.64f, h * 0.50f)
                    lineTo(w * 0.90f, h)
                    lineTo(w * 0.10f, h)
                    close()
                }
                drawPath(street, color = Color(0xFFB39B84))
                // Left colorful colonial facades
                drawRect(Color(0xFFE09F3E), Offset(0f, h * 0.24f), Size(w * 0.22f, h * 0.76f))
                drawRect(Color(0xFF335C67), Offset(w * 0.22f, h * 0.30f), Size(w * 0.15f, h * 0.70f))
                // Right colorful facades
                drawRect(Color(0xFF9E2A2B), Offset(w * 0.75f, h * 0.20f), Size(w * 0.25f, h * 0.80f))
                drawRect(Color(0xFFE07A5F), Offset(w * 0.62f, h * 0.30f), Size(w * 0.14f, h * 0.70f))
                // Colonial balconies & bougainvillea accents
                drawCircle(Color(0xFFD62869), radius = w * 0.06f, center = Offset(w * 0.18f, h * 0.28f))
                drawCircle(Color(0xFFD62869), radius = w * 0.05f, center = Offset(w * 0.78f, h * 0.26f))
                // Flag bunting across street
                for (i in 0..6) {
                    val x = w * (0.28f + i * 0.07f)
                    val color = listOf(ColombiaYellow, ColombiaBlue, ColombiaRed, Color.White)[i % 4]
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, h * 0.36f),
                        size = Size(w * 0.045f, h * 0.045f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }

            PlaceScene.JARDIN -> {
                // Green Andean valley sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF7FA69A), Color(0xFFCDE0D5))
                    )
                )
                // Mountain backdrop
                val mountain = Path().apply {
                    moveTo(0f, h * 0.45f)
                    lineTo(w * 0.32f, h * 0.16f)
                    lineTo(w * 0.68f, h * 0.32f)
                    lineTo(w, h * 0.14f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(mountain, color = Color(0xFF3E6346))
                // Basilica towers
                drawRect(Color(0xFFDAD2C5), Offset(w * 0.55f, h * 0.26f), Size(w * 0.22f, h * 0.46f))
                drawRect(Color(0xFFBFB5A7), Offset(w * 0.58f, h * 0.12f), Size(w * 0.055f, h * 0.18f))
                drawRect(Color(0xFFBFB5A7), Offset(w * 0.69f, h * 0.12f), Size(w * 0.055f, h * 0.18f))
                // Plaza and colorful colonial balconies
                drawRect(Color(0xFF4B644A), Offset(0f, h * 0.66f), Size(w, h * 0.34f))
                drawRect(Color(0xFF355C7D), Offset(0f, h * 0.40f), Size(w * 0.20f, h * 0.52f))
                drawRect(Color(0xFFC06C84), Offset(w * 0.82f, h * 0.42f), Size(w * 0.18f, h * 0.50f))
                drawCircle(Color(0xFF2D4F2E), radius = w * 0.09f, center = Offset(w * 0.42f, h * 0.60f))
            }

            PlaceScene.COCORA -> {
                // Misty mountain sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF9FB4C0), Color(0xFFD5E1DF), Color(0xFFEAF0ED))
                    )
                )
                // Rolling emerald hills
                val backHill = Path().apply {
                    moveTo(0f, h * 0.52f)
                    cubicTo(w * 0.3f, h * 0.36f, w * 0.7f, h * 0.42f, w, h * 0.30f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(backHill, color = Color(0xFF5D7A5B))
                val frontHill = Path().apply {
                    moveTo(0f, h * 0.75f)
                    cubicTo(w * 0.35f, h * 0.55f, w * 0.68f, h * 0.72f, w, h * 0.58f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(frontHill, color = Color(0xFF415F3F))
                // Tall wax palms
                val palmPositions = listOf(0.16f to 0.25f, 0.32f to 0.20f, 0.56f to 0.34f, 0.72f to 0.18f, 0.86f to 0.28f)
                palmPositions.forEach { (xRatio, topRatio) ->
                    val x = w * xRatio
                    val topY = h * topRatio
                    drawLine(
                        color = Color(0xFF3E3B32),
                        start = Offset(x, h * 0.88f),
                        end = Offset(x, topY),
                        strokeWidth = 5f
                    )
                    drawCircle(
                        color = Color(0xFF2E4D2D),
                        radius = w * 0.038f,
                        center = Offset(x, topY)
                    )
                }
            }

            PlaceScene.VILLA_DE_LEYVA -> {
                // Crisp Boyacá morning sky + clouds
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF5B7388), Color(0xFFA8BAC4))
                    )
                )
                // Andes mountains behind plaza
                val mountains = Path().apply {
                    moveTo(0f, h * 0.38f)
                    lineTo(w * 0.22f, h * 0.14f)
                    lineTo(w * 0.52f, h * 0.26f)
                    lineTo(w * 0.82f, h * 0.16f)
                    lineTo(w, h * 0.34f)
                    lineTo(w, h * 0.60f)
                    lineTo(0f, h * 0.60f)
                    close()
                }
                drawPath(mountains, color = Color(0xFF47575F))
                // Whitewashed colonial buildings
                drawRect(Color(0xFFF3EFEA), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                drawRect(Color(0xFF8C3B2B), Offset(0f, h * 0.39f), Size(w, h * 0.04f))
                // Vast cobblestone plaza
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFA49689), Color(0xFF7D6F63))
                    ),
                    topLeft = Offset(0f, h * 0.58f),
                    size = Size(w, h * 0.42f)
                )
                // Central fountain
                drawCircle(Color(0xFF6B5E53), radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.68f))
            }
        }
    }
}
