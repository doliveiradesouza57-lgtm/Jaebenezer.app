package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DistanceSource
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealRoute

@Composable
fun RouteStepSection(
  state: FreightQuoteState,
  onPickupChange: (String) -> Unit,
  onDeliveryChange: (String) -> Unit,
  onRecipientNameChange: (String) -> Unit,
  onRecipientPhoneChange: (String) -> Unit,
  onClientNotesChange: (String) -> Unit,
  onKmBaseToPickupChange: (String) -> Unit,
  onKmPickupToDeliveryChange: (String) -> Unit,
  onCalculateRoute: () -> Unit,
  onEditBaseAddress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Card 1: Origem, Destino e Endereço Base
    SectionCard(
      icon = Icons.Filled.Route,
      title = "2. Origem e Destino",
      subtitle = "Informe os endereços completos para calcularmos as duas etapas do percurso.",
    ) {
      // Base da Empresa (editável nas configurações)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(NavyPrimary),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.HomeWork,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Base da Jaebenezer",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = state.settings.baseAddress,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          TextButton(
            onClick = onEditBaseAddress,
            modifier = Modifier.testTag("edit_base_address_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Editar")
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Retirada com indicador visual
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 18.dp),
        ) {
          Box(
            modifier = Modifier
              .size(12.dp)
              .clip(CircleShape)
              .background(AmberAccent),
          )
          Box(
            modifier = Modifier
              .width(2.dp)
              .height(62.dp)
              .background(MaterialTheme.colorScheme.outline),
          )
          Box(
            modifier = Modifier
              .size(12.dp)
              .clip(CircleShape)
              .background(TealRoute),
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = state.pickupAddress,
            onValueChange = onPickupChange,
            label = { Text("Endereço de Retirada *") },
            placeholder = { Text("Rua, número, bairro, cidade - UF") },
            singleLine = false,
            maxLines = 2,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = AmberAccent,
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("pickup_address_input"),
          )

          OutlinedTextField(
            value = state.deliveryAddress,
            onValueChange = onDeliveryChange,
            label = { Text("Endereço de Entrega *") },
            placeholder = { Text("Rua, número, bairro, cidade - UF") },
            singleLine = false,
            maxLines = 2,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = TealRoute,
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("delivery_address_input"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Botão calcular rota automaticamente
      Button(
        onClick = onCalculateRoute,
        enabled = !state.isCalculatingDistance &&
          state.pickupAddress.isNotBlank() &&
          state.deliveryAddress.isNotBlank(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.secondary,
          contentColor = Color.White,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("calculate_route_button"),
      ) {
        if (state.isCalculatingDistance) {
          CircularProgressIndicator(
            color = Color.White,
            strokeWidth = 2.dp,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.action_calculating_route))
        } else {
          Icon(
            imageVector = Icons.Filled.Calculate,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.action_calculate_route))
        }
      }

      state.distanceStatusMessage?.let { msg ->
        Spacer(modifier = Modifier.height(10.dp))
        StatusBanner(
          text = msg,
          isError = false,
        )
      }

      state.distanceError?.let { err ->
        Spacer(modifier = Modifier.height(10.dp))
        StatusBanner(
          text = err,
          isError = true,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Cálculo de Quilometragem (2 etapas)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.AltRoute,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Distâncias do percurso",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
        }
        if (state.distanceSource != DistanceSource.NONE) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = state.distanceSource.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = state.kmBaseToPickupInput,
          onValueChange = onKmBaseToPickupChange,
          label = { Text("Base → Retirada") },
          suffix = { Text("km") },
          placeholder = { Text("0,0") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("km_base_pickup_input"),
        )
        OutlinedTextField(
          value = state.kmPickupToDeliveryInput,
          onValueChange = onKmPickupToDeliveryChange,
          label = { Text("Retirada → Entrega") },
          suffix = { Text("km") },
          placeholder = { Text("0,0") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("km_pickup_delivery_input"),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Total: ${FreightPricingCalculator.formatKm(state.breakdown.totalKm)}",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Tarifa: ${FreightPricingCalculator.formatCurrency(state.settings.pricePerKm)}/km",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Card 2: Quem vai receber + observações
    SectionCard(
      icon = Icons.Filled.Person,
      title = "Quem Vai Receber",
      subtitle = "Dados do destinatário no local de entrega.",
    ) {
      OutlinedTextField(
        value = state.recipientName,
        onValueChange = onRecipientNameChange,
        label = { Text("Nome completo *") },
        placeholder = { Text("Ex: João Silva") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("recipient_name_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = state.recipientPhone,
        onValueChange = onRecipientPhoneChange,
        label = { Text("Telefone / WhatsApp *") },
        placeholder = { Text("(11) 99999-9999") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = RoundedCornerShape(14.dp),
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Phone,
            contentDescription = null,
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("recipient_phone_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = state.clientNotes,
        onValueChange = onClientNotesChange,
        label = { Text("Observações do cliente (opcional)") },
        placeholder = { Text("Melhor horário, portaria, vaga para estacionar, referência...") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("client_notes_input"),
      )
    }
  }
}

@Composable
private fun StatusBanner(text: String, isError: Boolean) {
  val bg = if (isError) {
    MaterialTheme.colorScheme.errorContainer
  } else {
    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
  }
  val fg = if (isError) {
    MaterialTheme.colorScheme.onErrorContainer
  } else {
    MaterialTheme.colorScheme.onSecondaryContainer
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = null,
        tint = fg,
        modifier = Modifier
          .size(18.dp)
          .padding(top = 1.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = fg,
      )
    }
  }
}
