package me.juangomez.colombiaapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.juangomez.colombiaapp.model.SampleData
import me.juangomez.colombiaapp.ui.components.DepartmentDropdown
import me.juangomez.colombiaapp.ui.components.LabeledTextField
import me.juangomez.colombiaapp.ui.components.PlacePhoto
import me.juangomez.colombiaapp.ui.theme.CardSurface
import me.juangomez.colombiaapp.ui.theme.ColombiaAppTheme
import me.juangomez.colombiaapp.ui.theme.ColombiaYellow
import me.juangomez.colombiaapp.ui.theme.DangerRed
import me.juangomez.colombiaapp.ui.theme.InputBorder
import me.juangomez.colombiaapp.ui.theme.NavyPrimary
import me.juangomez.colombiaapp.ui.theme.PeachContainer
import me.juangomez.colombiaapp.ui.theme.StarAmber
import me.juangomez.colombiaapp.ui.theme.TextPrimary
import me.juangomez.colombiaapp.ui.theme.TextSecondary
import me.juangomez.colombiaapp.ui.viewmodel.PlaceFormEvent
import me.juangomez.colombiaapp.ui.viewmodel.PlaceFormUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlaceBottomSheet(
    state: PlaceFormUiState,
    onEvent: (PlaceFormEvent) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onEvent(PlaceFormEvent.OnDismiss) },
        sheetState = sheetState,
        containerColor = CardSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ColombiaYellow)
            )
        }
    ) {
        EditPlaceSheetContent(
            state = state,
            onEvent = onEvent
        )
    }
}

@Composable
fun EditPlaceSheetContent(
    state: PlaceFormUiState,
    onEvent: (PlaceFormEvent) -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "imagen_galeria.jpg"
            onEvent(PlaceFormEvent.OnPhotoSelected(uri = uri.toString(), fileName = fileName))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Editar o guardar sitio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (state.isEditing) {
                        "Actualiza los datos de tu lugar favorito"
                    } else {
                        "Agrega un nuevo lugar favorito en Colombia"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { onEvent(PlaceFormEvent.OnDismiss) },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PeachContainer)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField(
            label = "Nombre del sitio",
            value = state.name,
            onValueChange = { onEvent(PlaceFormEvent.OnNameChanged(it)) },
            placeholder = "Ej. Piedra del Peñol, Guatapé"
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DepartmentDropdown(
                label = "Departamento",
                selectedDepartment = state.department,
                onDepartmentSelected = { onEvent(PlaceFormEvent.OnDepartmentChanged(it)) },
                modifier = Modifier.weight(1f)
            )

            LabeledTextField(
                label = "Ranking (1-5)",
                value = state.ratingText,
                onValueChange = { onEvent(PlaceFormEvent.OnRatingChanged(it)) },
                placeholder = "4,9",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = StarAmber,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Foto del sitio",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = PeachContainer
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlacePhoto(
                    scene = state.scene,
                    imageUri = state.imageUri,
                    contentDescription = "Vista previa",
                    modifier = Modifier
                        .size(width = 62.dp, height = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.photoFileName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Imagen cargada",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, InputBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CardSurface,
                        contentColor = TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cambiar",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LabeledTextField(
            label = "Reseña breve",
            value = state.review,
            onValueChange = { onEvent(PlaceFormEvent.OnReviewChanged(it)) },
            placeholder = "Describe qué hace especial este lugar...",
            singleLine = false,
            minLines = 3,
            maxLines = 4
        )

        if (!state.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = state.errorMessage,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = DangerRed
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onEvent(PlaceFormEvent.OnDismiss) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, InputBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = TextPrimary
                )
            ) {
                Text(
                    text = "Cancelar",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = { onEvent(PlaceFormEvent.OnSaveClicked) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                )
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Guardar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun EditPlaceSheetContentPreview() {
    ColombiaAppTheme {
        Surface(color = CardSurface) {
            EditPlaceSheetContent(
                state = PlaceFormUiState.fromPlace(SampleData.initialPlaces.first()),
                onEvent = {}
            )
        }
    }
}
