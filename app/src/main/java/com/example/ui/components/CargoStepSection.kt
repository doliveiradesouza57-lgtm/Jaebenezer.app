package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.config.JaebenezerDefaults
import com.example.domain.FreightQuoteState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.NavyDeep
import com.example.util.MediaAndShareHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CargoStepSection(
  state: FreightQuoteState,
  onDescriptionChange: (String) -> Unit,
  onPhotoSelected: (String?) -> Unit,
  onToggleTag: (String) -> Unit,
  onHandlingNotesChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

  val galleryLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onPhotoSelected(uri.toString())
    }
  }

  val cameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    if (success && pendingCameraUri != null) {
      onPhotoSelected(pendingCameraUri.toString())
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      val uri = MediaAndShareHelper.createTempCargoPhotoUri(context)
      pendingCameraUri = uri
      cameraLauncher.launch(uri)
    } else {
      Toast.makeText(
        context,
        "Permissão de câmera negada. Você ainda pode escolher uma foto pela Galeria.",
        Toast.LENGTH_LONG,
      ).show()
    }
  }

  fun launchCamera() {
    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
      val uri = MediaAndShareHelper.createTempCargoPhotoUri(context)
      pendingCameraUri = uri
      cameraLauncher.launch(uri)
    } else {
      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Card 1: Descrição do que será transportado
    SectionCard(
      icon = Icons.Filled.Inventory2,
      title = "1. Dados da Carga",
      subtitle = "Descreva os itens para avaliarmos o espaço ideal no veículo.",
    ) {
      OutlinedTextField(
        value = state.cargoDescription,
        onValueChange = onDescriptionChange,
        label = { Text("O que será transportado? *") },
        placeholder = { Text("Ex: Geladeira duplex, sofá 3 lugares, 8 caixas de mudança...") },
        minLines = 3,
        maxLines = 5,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cargo_description_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Photo Preview / Upload Block
      Text(
        text = "Foto da carga (opcional)",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))

      val cargoPlaceholder = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cargo_boxes)
      } else {
        null
      }

      if (state.cargoPhotoUri != null) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
          AsyncImage(
            model = state.cargoPhotoUri,
            contentDescription = stringResource(R.string.cd_cargo_preview),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(210.dp),
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = NavyDeep.copy(alpha = 0.82f),
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = AmberAccent,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Foto anexada ao pedido",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
              )
            }
          }
          IconButton(
            onClick = { onPhotoSelected(null) },
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(8.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.6f))
              .testTag("remove_photo_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = stringResource(R.string.action_remove_photo),
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      } else {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AsyncImage(
              model = R.drawable.img_cargo_boxes,
              contentDescription = stringResource(R.string.cd_cargo_illustration),
              placeholder = cargoPlaceholder,
              error = cargoPlaceholder,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Adicione uma foto dos itens",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Facilita confirmar o tamanho ideal do veículo e agiliza seu orçamento.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            galleryLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("pick_gallery_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.action_pick_gallery))
        }

        Button(
          onClick = { launchCamera() },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
          ),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("take_photo_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.AddAPhoto,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.action_take_photo))
        }
      }
    }

    // Card 2: Avisos e cuidados no manuseio
    SectionCard(
      icon = Icons.Filled.WarningAmber,
      title = "Avisos e Cuidados",
      subtitle = "Selecione etiquetas rápidas ou escreva orientações importantes.",
      iconTint = MaterialTheme.colorScheme.secondary,
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        JaebenezerDefaults.HANDLING_QUICK_TAGS.forEach { tag ->
          val selected = state.selectedHandlingTags.contains(tag)
          FilterChip(
            selected = selected,
            onClick = { onToggleTag(tag) },
            label = {
              Text(
                text = tag,
                style = MaterialTheme.typography.labelMedium,
              )
            },
            leadingIcon = if (selected) {
              {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
            } else {
              null
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
              selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.testTag("handling_chip_${tag.lowercase().replace(' ', '_')}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = state.handlingNotes,
        onValueChange = onHandlingNotesChange,
        label = { Text("Outros cuidados no manuseio") },
        placeholder = { Text("Ex: Não virar a geladeira, cuidado com o vidro da mesa...") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("handling_notes_input"),
      )
    }
  }
}

@Composable
fun SectionCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(iconTint.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
      content()
    }
  }
}
