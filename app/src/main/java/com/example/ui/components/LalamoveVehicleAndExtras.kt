package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.domain.PaymentMethod
import com.example.domain.VehicleOption
import com.example.ui.theme.LalaOrange
import com.example.ui.theme.LalaOrangeSoft

@Composable
fun LalamoveVehicleSection(
  state: FreightQuoteState,
  onSelectVehicle: (VehicleOption) -> Unit,
  modifier: Modifier = Modifier,
) {
  val breakdown = state.breakdown

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Escolha o veículo",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "${FreightPricingCalculator.formatCurrency(state.settings.pricePerKm)}/km",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = LalaOrange,
      )
    }

    VehicleOption.entries.forEach { vehicle ->
      val isSelected = state.selectedVehicle == vehicle
      val drawableRes = when (vehicle) {
        VehicleOption.PICKUP -> R.drawable.img_vehicle_utilitario
      }
      val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
      } else {
        null
      }

      Surface(
        onClick = { onSelectVehicle(vehicle) },
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) LalaOrangeSoft else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
          width = if (isSelected) 2.dp else 1.dp,
          color = if (isSelected) LalaOrange else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = if (isSelected) 2.dp else 0.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("vehicle_card_${vehicle.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(width = 86.dp, height = 62.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = drawableRes,
              contentDescription = vehicle.title,
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(width = 82.dp, height = 58.dp),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = vehicle.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (isSelected) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = LalaOrange,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = "${vehicle.subtitle} • ${vehicle.maxWeight}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = vehicle.dimensions,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = if (breakdown.totalKm > 0.0) {
                FreightPricingCalculator.formatCurrency(breakdown.totalPrice)
              } else {
                "${FreightPricingCalculator.formatCurrency(state.settings.pricePerKm)}/km"
              },
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = if (isSelected) LalaOrange else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (breakdown.totalKm > 0.0) "estimado" else "por km",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun LalamoveExtrasSection(
  state: FreightQuoteState,
  onToggleHelper: (Boolean) -> Unit,
  onOpenDetailsTab: () -> Unit,
  onSelectPayment: (PaymentMethod) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Serviços adicionais",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Ajuda do Motorista Switch Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleHelper(!state.needsDriverHelper) }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("helper_switch_row"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ExtraIconBadge(icon = Icons.Filled.SupportAgent)
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Ajuda do motorista",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = LalaOrangeSoft,
              ) {
                Text(
                  text = "+${FreightPricingCalculator.formatCurrency(state.settings.driverHelperFee)}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = LalaOrange,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "Carregar e descarregar no local",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = state.needsDriverHelper,
            onCheckedChange = onToggleHelper,
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = LalaOrange,
            ),
            modifier = Modifier.testTag("helper_switch"),
          )
        }

        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 14.dp),
          color = MaterialTheme.colorScheme.outlineVariant,
        )

        // Carga e Fotos shortcut row
        val cargoSubtitle = when {
          state.cargoDescription.isBlank() && state.cargoPhotoUris.isEmpty() ->
            "Descreva os itens e adicione até 10 fotos"
          state.cargoPhotoUris.isEmpty() ->
            state.cargoDescription
          else ->
            "${state.cargoPhotoUris.size} foto(s) • ${state.cargoDescription.ifBlank { "Sem descrição" }}"
        }
        ExtraNavRow(
          icon = Icons.Filled.Inventory2,
          title = "Carga e fotos",
          subtitle = cargoSubtitle,
          completed = state.isCargoValid,
          onClick = onOpenDetailsTab,
          testTag = "row_open_cargo_details",
        )

        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 14.dp),
          color = MaterialTheme.colorScheme.outlineVariant,
        )

        // Recebedor shortcut row
        val recipientSubtitle = if (state.isRecipientValid) {
          "${state.recipientName} • ${state.recipientPhone}"
        } else {
          "Nome e WhatsApp de quem vai receber"
        }
        ExtraNavRow(
          icon = Icons.Filled.Person,
          title = "Quem vai receber",
          subtitle = recipientSubtitle,
          completed = state.isRecipientValid,
          onClick = onOpenDetailsTab,
          testTag = "row_open_recipient_details",
        )
      }
    }

    // Payment Method quick selector (Lalamove-style chips)
    Text(
      text = "Forma de pagamento",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(start = 4.dp, top = 4.dp),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PaymentMethod.entries.forEach { method ->
        val isSelected = state.paymentMethod == method
        val icon = when (method) {
          PaymentMethod.PIX -> Icons.Filled.QrCode2
          PaymentMethod.DINHEIRO -> Icons.Filled.Payments
        }
        Surface(
          onClick = { onSelectPayment(method) },
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) LalaOrangeSoft else MaterialTheme.colorScheme.surface,
          border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) LalaOrange else MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier
            .weight(1f)
            .height(54.dp)
            .testTag("payment_chip_${method.name.lowercase()}"),
        ) {
          Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp),
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (isSelected) LalaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = method.label,
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (isSelected) LalaOrange else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExtraIconBadge(icon: ImageVector) {
  Box(
    modifier = Modifier
      .size(38.dp)
      .clip(RoundedCornerShape(11.dp))
      .background(LalaOrangeSoft),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = LalaOrange,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
private fun ExtraNavRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  completed: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    ExtraIconBadge(icon = icon)
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
        if (completed) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = LalaOrange,
            modifier = Modifier.size(15.dp),
          )
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
