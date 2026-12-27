package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AddressSuggestion
import com.example.data.SuggestionSource
import com.example.domain.DistanceSource
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.ui.AddressAutocompleteState
import com.example.ui.FreightQuoteViewModel
import com.example.ui.theme.LalaOrange
import com.example.ui.theme.LalaOrangeSoft
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun LalamoveRouteCard(
  state: FreightQuoteState,
  onPickupChange: (String) -> Unit,
  onDeliveryChange: (String) -> Unit,
  onAddStop: () -> Unit,
  onUpdateStop: (Int, String) -> Unit,
  onRemoveStop: (Int) -> Unit,
  onSwapAddresses: () -> Unit,
  onCalculateRoute: () -> Unit,
  onKmBaseToPickupChange: (String) -> Unit,
  onKmPickupToDeliveryChange: (String) -> Unit,
  onSetImmediate: () -> Unit,
  onSetScheduled: (String, String) -> Unit,
  autocompleteState: AddressAutocompleteState = AddressAutocompleteState(),
  onSuggestionSelected: (AddressSuggestion) -> Unit = {},
  onDismissSuggestions: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var showKmEditor by remember { mutableStateOf(false) }
  var showScheduleDialog by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 3.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Agora / Agendar Segmented Control (Lalamove Signature)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ScheduleSegmentPill(
          label = "Agora",
          selected = !state.isScheduled,
          onClick = onSetImmediate,
          modifier = Modifier
            .weight(1f)
            .testTag("schedule_now_pill"),
        )
        ScheduleSegmentPill(
          label = if (state.isScheduled && state.scheduledDateLabel.isNotBlank()) {
            state.scheduleSummary
          } else {
            "Agendar"
          },
          selected = state.isScheduled,
          onClick = { showScheduleDialog = true },
          showIcon = true,
          modifier = Modifier
            .weight(1f)
            .testTag("schedule_later_pill"),
        )
      }

      // Main Route Timeline Box
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          // Retirada row
          RouteStopInputRow(
            dotType = StopDotType.PICKUP,
            value = state.pickupAddress,
            onValueChange = onPickupChange,
            placeholder = "Local de retirada (rua, nº, bairro)",
            testTag = "pickup_address_input",
          )

          // Intermediate Stops
          state.additionalStops.forEachIndexed { idx, stopValue ->
            HorizontalDivider(
              modifier = Modifier.padding(start = 34.dp),
              color = MaterialTheme.colorScheme.outlineVariant,
            )
            RouteStopInputRow(
              dotType = StopDotType.STOP,
              stopNumber = idx + 1,
              value = stopValue,
              onValueChange = { onUpdateStop(idx, it) },
              placeholder = "Parada ${idx + 1} (opcional)",
              onRemove = { onRemoveStop(idx) },
              testTag = "stop_address_input_$idx",
            )
          }

          HorizontalDivider(
            modifier = Modifier.padding(start = 34.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
          )

          // Entrega row
          RouteStopInputRow(
            dotType = StopDotType.DELIVERY,
            value = state.deliveryAddress,
            onValueChange = onDeliveryChange,
            placeholder = "Local de entrega (rua, nº, bairro)",
            testTag = "delivery_address_input",
          )
        }

        // Swap Pickup <-> Delivery button (48dp target)
        IconButton(
          onClick = onSwapAddresses,
          modifier = Modifier.testTag("swap_addresses_button"),
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.SwapVert,
              contentDescription = "Inverter retirada e entrega",
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // Live Address & CEP Autocomplete Suggestions Panel
      val showSuggestionsPanel = autocompleteState.activeField != null &&
        (autocompleteState.isLoading ||
          autocompleteState.suggestions.isNotEmpty() ||
          autocompleteState.notice != null)

      AnimatedVisibility(visible = showSuggestionsPanel) {
        AddressSuggestionsPanel(
          state = autocompleteState,
          onSelect = onSuggestionSelected,
          onDismiss = onDismissSuggestions,
        )
      }

      // "+ Adicionar parada" + "Calcular rota" action strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (state.additionalStops.size < FreightQuoteViewModel.MAX_ADDITIONAL_STOPS) {
          OutlinedButton(
            onClick = onAddStop,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .height(48.dp)
              .testTag("add_stop_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.AddCircleOutline,
              contentDescription = null,
              tint = LalaOrange,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Parada",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }

        Button(
          onClick = onCalculateRoute,
          enabled = !state.isCalculatingDistance &&
            state.pickupAddress.isNotBlank() &&
            state.deliveryAddress.isNotBlank(),
          shape = RoundedCornerShape(999.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = LalaOrangeSoft,
            contentColor = LalaOrange,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("calculate_route_button"),
        ) {
          if (state.isCalculatingDistance) {
            CircularProgressIndicator(
              color = LalaOrange,
              strokeWidth = 2.dp,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Calculando...",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
            )
          } else {
            Icon(
              imageVector = Icons.Filled.Route,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Calcular rota",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
            )
          }
        }
      }

      // Status / Error Banner
      state.distanceStatusMessage?.let { msg ->
        RouteFeedbackBanner(text = msg, isError = false)
      }
      state.distanceError?.let { err ->
        RouteFeedbackBanner(text = err, isError = true)
      }

      // Compact expandable KM manual adjustment toggle
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .clickable { showKmEditor = !showKmEditor }
          .padding(horizontal = 4.dp, vertical = 6.dp)
          .testTag("toggle_km_editor_row"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Tune,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (state.breakdown.totalKm > 0.0) {
              "Distância: ${FreightPricingCalculator.formatKm(state.breakdown.totalKm)}"
            } else {
              "Ajustar KM manualmente"
            },
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (state.distanceSource != DistanceSource.NONE) {
            Text(
              text = "• ${state.distanceSource.label}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Icon(
          imageVector = if (showKmEditor) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }

      AnimatedVisibility(visible = showKmEditor) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Base Jaebenezer: ${state.settings.baseAddress}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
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
              shape = RoundedCornerShape(12.dp),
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
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("km_pickup_delivery_input"),
            )
          }
        }
      }
    }
  }

  if (showScheduleDialog) {
    SchedulePickerDialog(
      initialDate = state.scheduledDateLabel,
      initialTime = state.scheduledTimeLabel,
      onDismiss = { showScheduleDialog = false },
      onConfirm = { date, time ->
        onSetScheduled(date, time)
        showScheduleDialog = false
      },
      onSwitchToNow = {
        onSetImmediate()
        showScheduleDialog = false
      },
    )
  }
}

private enum class StopDotType { PICKUP, STOP, DELIVERY }

@Composable
private fun RouteStopInputRow(
  dotType: StopDotType,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  testTag: String,
  stopNumber: Int = 0,
  onRemove: (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier.width(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      when (dotType) {
        StopDotType.PICKUP -> {
          Box(
            modifier = Modifier
              .size(12.dp)
              .clip(CircleShape)
              .background(LalaOrange),
          )
        }
        StopDotType.STOP -> {
          Box(
            modifier = Modifier
              .size(18.dp)
              .clip(CircleShape)
              .background(LalaOrangeSoft),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "$stopNumber",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = LalaOrange,
            )
          }
        }
        StopDotType.DELIVERY -> {
          Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    Box(
      modifier = Modifier.weight(1f),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (value.isEmpty()) {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Medium,
        ),
        cursorBrush = SolidColor(LalaOrange),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag(testTag),
      )
    }

    if (onRemove != null) {
      IconButton(
        onClick = onRemove,
        modifier = Modifier.testTag("remove_stop_button_${stopNumber - 1}"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Remover parada $stopNumber",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun ScheduleSegmentPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  showIcon: Boolean = false,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
    shadowElevation = if (selected) 2.dp else 0.dp,
    modifier = modifier.height(44.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp),
    ) {
      if (showIcon) {
        Icon(
          imageVector = Icons.Filled.Schedule,
          contentDescription = null,
          tint = if (selected) LalaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (selected) {
          MaterialTheme.colorScheme.onSurface
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RouteFeedbackBanner(text: String, isError: Boolean) {
  val bg = if (isError) {
    MaterialTheme.colorScheme.errorContainer
  } else {
    LalaOrangeSoft
  }
  val fg = if (isError) {
    MaterialTheme.colorScheme.onErrorContainer
  } else {
    Color(0xFF7A2800)
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = fg,
      )
    }
  }
}

@Composable
private fun SchedulePickerDialog(
  initialDate: String,
  initialTime: String,
  onDismiss: () -> Unit,
  onConfirm: (String, String) -> Unit,
  onSwitchToNow: () -> Unit,
) {
  val quickDates = remember {
    val fmt = SimpleDateFormat("dd/MM", Locale.forLanguageTag("pt-BR"))
    val cal = Calendar.getInstance()
    val today = "Hoje (${fmt.format(cal.time)})"
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val tomorrow = "Amanhã (${fmt.format(cal.time)})"
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val afterTomorrow = fmt.format(cal.time)
    listOf(today, tomorrow, afterTomorrow)
  }
  val quickTimes = listOf("08:00", "10:00", "13:00", "15:00", "17:00", "19:00")

  var selectedDate by remember {
    mutableStateOf(initialDate.ifBlank { quickDates.first() })
  }
  var selectedTime by remember {
    mutableStateOf(initialTime.ifBlank { "10:00" })
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Agendar retirada",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Escolha o dia",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          quickDates.forEach { date ->
            val isSelected = selectedDate == date
            Surface(
              onClick = { selectedDate = date },
              shape = RoundedCornerShape(12.dp),
              color = if (isSelected) LalaOrangeSoft else MaterialTheme.colorScheme.surfaceVariant,
              border = if (isSelected) BorderStroke(1.5.dp, LalaOrange) else null,
              modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 14.dp)) {
                Text(
                  text = date,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = if (isSelected) LalaOrange else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        Text(
          text = "Horário preferido",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          quickTimes.chunked(3).forEach { rowTimes ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              rowTimes.forEach { time ->
                val isSelected = selectedTime == time
                Surface(
                  onClick = { selectedTime = time },
                  shape = RoundedCornerShape(10.dp),
                  color = if (isSelected) LalaOrange else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.weight(1f).height(48.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = time,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(selectedDate, selectedTime) },
        colors = ButtonDefaults.buttonColors(containerColor = LalaOrange),
      ) {
        Text("Confirmar")
      }
    },
    dismissButton = {
      TextButton(onClick = onSwitchToNow) {
        Text("Quero agora")
      }
    },
  )
}

@Composable
private fun AddressSuggestionsPanel(
  state: AddressAutocompleteState,
  onSelect: (AddressSuggestion) -> Unit,
  onDismiss: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, LalaOrange.copy(alpha = 0.35f)),
    shadowElevation = 4.dp,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("address_suggestions_panel"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(LalaOrangeSoft)
          .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (state.isLoading) {
            CircularProgressIndicator(
              color = LalaOrange,
              strokeWidth = 2.dp,
              modifier = Modifier.size(14.dp),
            )
          } else {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = LalaOrange,
              modifier = Modifier.size(15.dp),
            )
          }
          Text(
            text = when {
              state.isLoading -> "Buscando endereços..."
              state.isUsingGoogleMaps -> "Sugestões Google Maps"
              state.suggestions.any { it.source == SuggestionSource.VIACEP } -> "Encontrado pelo CEP"
              else -> "Sugestões de endereço"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = LalaOrange,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("dismiss_suggestions_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Fechar sugestões",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      if (!state.isLoading && state.suggestions.isNotEmpty()) {
        state.suggestions.forEachIndexed { idx, suggestion ->
          if (idx > 0) {
            HorizontalDivider(
              modifier = Modifier.padding(start = 44.dp, end = 12.dp),
              color = MaterialTheme.colorScheme.outlineVariant,
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelect(suggestion) }
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("address_suggestion_item_$idx"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = LalaOrange,
                modifier = Modifier.size(16.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = suggestion.primaryText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (suggestion.secondaryText.isNotBlank()) {
                Text(
                  text = suggestion.secondaryText,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      } else if (!state.isLoading && state.suggestions.isEmpty() && state.notice == null) {
        Text(
          text = "Nenhum endereço encontrado. Digite rua, número ou CEP.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(12.dp),
        )
      }

      state.notice?.let { note ->
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
          text = note,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}
