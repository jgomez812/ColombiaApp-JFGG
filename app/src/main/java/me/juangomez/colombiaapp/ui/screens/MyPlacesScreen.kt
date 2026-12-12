package me.juangomez.colombiaapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.juangomez.colombiaapp.model.Place
import me.juangomez.colombiaapp.model.SampleData
import me.juangomez.colombiaapp.ui.components.ColombiaTopFlagBar
import me.juangomez.colombiaapp.ui.components.MainTab
import me.juangomez.colombiaapp.ui.components.ParcheBottomBar
import me.juangomez.colombiaapp.ui.components.ParcheHeader
import me.juangomez.colombiaapp.ui.components.PlacePhoto
import me.juangomez.colombiaapp.ui.components.RatingPillBadge
import me.juangomez.colombiaapp.ui.theme.CardBorder
import me.juangomez.colombiaapp.ui.theme.CardSurface
import me.juangomez.colombiaapp.ui.theme.ColombiaAppTheme
import me.juangomez.colombiaapp.ui.theme.ColombiaYellow
import me.juangomez.colombiaapp.ui.theme.CreamBackground
import me.juangomez.colombiaapp.ui.theme.NavyPrimary
import me.juangomez.colombiaapp.ui.theme.TextPrimary
import me.juangomez.colombiaapp.ui.theme.TextSecondary
import me.juangomez.colombiaapp.ui.viewmodel.MyPlacesEvent
import me.juangomez.colombiaapp.ui.viewmodel.MyPlacesUiState

@Composable
fun MyPlacesScreen(
    state: MyPlacesUiState,
    onEvent: (MyPlacesEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedbackMessage) {
        val message = state.feedbackMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onEvent(MyPlacesEvent.OnClearFeedback)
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
                ParcheHeader(
                    title = "Mis lugares",
                    subtitle = "Tu bitácora por Colombia",
                    badgeText = "${state.places.size} ${if (state.places.size == 1) "sitio" else "sitios"}",
                    trailingAction = {
                        IconButton(
                            onClick = { onEvent(MyPlacesEvent.OnAuthActionClicked) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isUserAuthenticated) {
                                    Icons.AutoMirrored.Outlined.Logout
                                } else {
                                    Icons.AutoMirrored.Outlined.Login
                                },
                                contentDescription = if (state.isUserAuthenticated) {
                                    "Cerrar sesión"
                                } else {
                                    "Iniciar sesión"
                                },
                                tint = NavyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            ParcheBottomBar(
                selectedTab = MainTab.MY_PLACES,
                onSelectTab = { tab -> onEvent(MyPlacesEvent.OnTabSelected(tab)) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(MyPlacesEvent.OnAddPlaceClicked) },
                shape = CircleShape,
                containerColor = ColombiaYellow,
                contentColor = TextPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar lugar",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) { innerPadding ->
        if (state.places.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aún no tienes sitios guardados. Toca + para agregar tu primer lugar en Colombia.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(state.places, key = { it.id }) { place ->
                    MyPlaceCard(
                        place = place,
                        onClick = { onEvent(MyPlacesEvent.OnPlaceClicked(place.id)) }
                    )
                }
            }
        }
    }

    if (state.isSheetOpen) {
        EditPlaceBottomSheet(
            state = state.formState,
            onEvent = { formEvent -> onEvent(MyPlacesEvent.OnFormEvent(formEvent)) }
        )
    }
}

@Composable
private fun MyPlaceCard(
    place: Place,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 1.dp
    ) {
        Column {
            PlacePhoto(
                scene = place.scene,
                imageUri = place.imageUri,
                contentDescription = place.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    RatingPillBadge(rating = place.rating)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = place.department,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyPlacesScreenPreview() {
    ColombiaAppTheme {
        MyPlacesScreen(
            state = MyPlacesUiState(places = SampleData.initialPlaces),
            onEvent = {}
        )
    }
}
