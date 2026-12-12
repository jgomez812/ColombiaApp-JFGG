package me.juangomez.colombiaapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.juangomez.colombiaapp.model.SampleData
import me.juangomez.colombiaapp.ui.components.ColombiaTopFlagBar
import me.juangomez.colombiaapp.ui.components.MainTab
import me.juangomez.colombiaapp.ui.components.ParcheBottomBar
import me.juangomez.colombiaapp.ui.components.PlacePhoto
import me.juangomez.colombiaapp.ui.components.RatingPillBadge
import me.juangomez.colombiaapp.ui.components.StarRatingRow
import me.juangomez.colombiaapp.ui.theme.CardBorder
import me.juangomez.colombiaapp.ui.theme.CardSurface
import me.juangomez.colombiaapp.ui.theme.ColombiaAppTheme
import me.juangomez.colombiaapp.ui.theme.CreamBackground
import me.juangomez.colombiaapp.ui.theme.DangerRed
import me.juangomez.colombiaapp.ui.theme.DividerGray
import me.juangomez.colombiaapp.ui.theme.InputBorder
import me.juangomez.colombiaapp.ui.theme.NavyPrimary
import me.juangomez.colombiaapp.ui.theme.PeachContainer
import me.juangomez.colombiaapp.ui.theme.TextPrimary
import me.juangomez.colombiaapp.ui.theme.TextSecondary
import me.juangomez.colombiaapp.ui.viewmodel.PlaceDetailEvent
import me.juangomez.colombiaapp.ui.viewmodel.PlaceDetailUiState

@Composable
fun PlaceDetailScreen(
    state: PlaceDetailUiState,
    onEvent: (PlaceDetailEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedbackMessage) {
        val message = state.feedbackMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onEvent(PlaceDetailEvent.OnClearFeedback)
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CreamBackground)
                    .statusBarsPadding()
            ) {
                ColombiaTopFlagBar()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onEvent(PlaceDetailEvent.OnBackClicked) },
                        shape = CircleShape,
                        color = CardSurface,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Detalle del lugar",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }
        },
        bottomBar = {
            ParcheBottomBar(
                selectedTab = MainTab.MY_PLACES,
                onSelectTab = { tab -> onEvent(PlaceDetailEvent.OnTabSelected(tab)) }
            )
        }
    ) { innerPadding ->
        val place = state.place
        if (place == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = NavyPrimary)
                } else {
                    Text(
                        text = "No se encontró el lugar.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        PlacePhoto(
                            scene = place.scene,
                            imageUri = place.imageUri,
                            contentDescription = place.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = place.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            RatingPillBadge(rating = place.rating)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = place.department,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = PeachContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StarRatingRow(rating = place.rating)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (place.rating >= 4.5) {
                                        "Ranking personal destacado"
                                    } else {
                                        "Ranking personal"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = place.review,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        HorizontalDivider(thickness = 1.dp, color = DividerGray)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { onEvent(PlaceDetailEvent.OnShareClicked) },
                            enabled = !state.isSharing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            if (state.isSharing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Compartiendo...",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (place.isSharedWithCommunity) {
                                        "Compartido con la comunidad"
                                    } else {
                                        "Compartir con la comunidad"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onEvent(PlaceDetailEvent.OnEditClicked) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, InputBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = CardSurface,
                                    contentColor = TextPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Editar",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Button(
                                onClick = { onEvent(PlaceDetailEvent.OnDeleteClicked) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DangerRed,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Eliminar",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (state.isSheetOpen) {
        EditPlaceBottomSheet(
            state = state.formState,
            onEvent = { formEvent -> onEvent(PlaceDetailEvent.OnFormEvent(formEvent)) }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PlaceDetailScreenPreview() {
    ColombiaAppTheme {
        PlaceDetailScreen(
            state = PlaceDetailUiState(
                place = SampleData.initialPlaces.first(),
                isLoading = false
            ),
            onEvent = {}
        )
    }
}
