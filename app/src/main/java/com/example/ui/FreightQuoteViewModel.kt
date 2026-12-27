package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RouteCalculationResult
import com.example.data.RouteDistanceCalculator
import com.example.domain.BookingTab
import com.example.domain.DistanceSource
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.domain.PaymentMethod
import com.example.domain.QuoteStep
import com.example.domain.VehicleOption
import com.example.domain.WhatsAppMessageFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FreightQuoteViewModel(application: Application) : AndroidViewModel(application) {

  private val routeCalculator = RouteDistanceCalculator(application.applicationContext)

  private val _uiState = MutableStateFlow(FreightQuoteState())
  val uiState: StateFlow<FreightQuoteState> = _uiState.asStateFlow()

  fun selectTab(tab: BookingTab) {
    _uiState.update { it.copy(currentTab = tab, validationMessage = null) }
  }

  fun goToStep(step: QuoteStep) {
    val tab = when (step) {
      QuoteStep.CARGO -> BookingTab.DETAILS
      QuoteStep.ROUTE, QuoteStep.HELPER -> BookingTab.ORDER
      QuoteStep.SUMMARY -> BookingTab.SUMMARY
    }
    _uiState.update { it.copy(currentStep = step, currentTab = tab, validationMessage = null) }
  }

  fun continueFromCurrentTab() {
    val state = _uiState.value
    when (state.currentTab) {
      BookingTab.ORDER -> {
        if (!state.isRouteValid) {
          _uiState.update {
            it.copy(validationMessage = "Informe os endereços de retirada e de entrega para continuar.")
          }
          return
        }
        _uiState.update { it.copy(currentTab = BookingTab.DETAILS, validationMessage = null) }
      }
      BookingTab.DETAILS -> {
        if (!state.isCargoValid) {
          _uiState.update {
            it.copy(validationMessage = "Descreva brevemente o que será transportado.")
          }
          return
        }
        if (!state.isRecipientValid) {
          _uiState.update {
            it.copy(validationMessage = "Informe o nome e um telefone/WhatsApp válido de quem vai receber.")
          }
          return
        }
        _uiState.update { it.copy(currentTab = BookingTab.SUMMARY, validationMessage = null) }
      }
      BookingTab.SUMMARY -> Unit
    }
  }

  fun addStop() {
    _uiState.update { state ->
      if (state.additionalStops.size >= MAX_ADDITIONAL_STOPS) return@update state
      state.copy(additionalStops = state.additionalStops + "")
    }
  }

  fun updateStop(index: Int, value: String) {
    _uiState.update { state ->
      if (index !in state.additionalStops.indices) return@update state
      val updated = state.additionalStops.toMutableList()
      updated[index] = value
      state.copy(
        additionalStops = updated,
        distanceError = null,
        distanceStatusMessage = null,
      )
    }
  }

  fun removeStop(index: Int) {
    _uiState.update { state ->
      if (index !in state.additionalStops.indices) return@update state
      val updated = state.additionalStops.toMutableList()
      updated.removeAt(index)
      state.copy(
        additionalStops = updated,
        distanceError = null,
        distanceStatusMessage = null,
      )
    }
  }

  fun swapPickupAndDelivery() {
    _uiState.update { state ->
      state.copy(
        pickupAddress = state.deliveryAddress,
        deliveryAddress = state.pickupAddress,
        additionalStops = state.additionalStops.reversed(),
        distanceError = null,
        distanceStatusMessage = null,
      )
    }
  }

  fun selectVehicle(vehicle: VehicleOption) {
    _uiState.update { it.copy(selectedVehicle = vehicle) }
  }

  fun selectPaymentMethod(method: PaymentMethod) {
    _uiState.update { it.copy(paymentMethod = method) }
  }

  fun setImmediateSchedule() {
    _uiState.update {
      it.copy(
        isScheduled = false,
        scheduledDateLabel = "",
        scheduledTimeLabel = "",
      )
    }
  }

  fun setScheduledDateTime(dateLabel: String, timeLabel: String) {
    _uiState.update {
      it.copy(
        isScheduled = true,
        scheduledDateLabel = dateLabel.trim(),
        scheduledTimeLabel = timeLabel.trim(),
      )
    }
  }

  fun updateCargoDescription(value: String) {
    _uiState.update { it.copy(cargoDescription = value, validationMessage = null) }
  }

  fun addCargoPhotos(uris: List<String>) {
    if (uris.isEmpty()) return
    _uiState.update { state ->
      val merged = (state.cargoPhotoUris + uris).distinct().take(MAX_CARGO_PHOTOS)
      state.copy(cargoPhotoUris = merged)
    }
  }

  fun removeCargoPhoto(uri: String) {
    _uiState.update { state ->
      state.copy(cargoPhotoUris = state.cargoPhotoUris.filterNot { it == uri })
    }
  }

  fun toggleHandlingTag(tag: String) {
    _uiState.update { state ->
      val updated = state.selectedHandlingTags.toMutableSet()
      if (!updated.add(tag)) updated.remove(tag)
      state.copy(selectedHandlingTags = updated)
    }
  }

  fun updateHandlingNotes(value: String) {
    _uiState.update { it.copy(handlingNotes = value) }
  }

  fun updatePickupAddress(value: String) {
    _uiState.update {
      it.copy(
        pickupAddress = value,
        distanceError = null,
        distanceStatusMessage = null,
        validationMessage = null,
      )
    }
  }

  fun updateDeliveryAddress(value: String) {
    _uiState.update {
      it.copy(
        deliveryAddress = value,
        distanceError = null,
        distanceStatusMessage = null,
        validationMessage = null,
      )
    }
  }

  fun updateRecipientName(value: String) {
    _uiState.update { it.copy(recipientName = value, validationMessage = null) }
  }

  fun updateRecipientPhone(value: String) {
    _uiState.update { it.copy(recipientPhone = value, validationMessage = null) }
  }

  fun updateClientNotes(value: String) {
    _uiState.update { it.copy(clientNotes = value) }
  }

  fun setNeedsDriverHelper(needsHelper: Boolean) {
    _uiState.update { it.copy(needsDriverHelper = needsHelper) }
  }

  fun updateKmBaseToPickup(value: String) {
    _uiState.update {
      it.copy(
        kmBaseToPickupInput = sanitizeDecimalInput(value),
        distanceSource = DistanceSource.MANUAL,
        distanceStatusMessage = null,
        distanceError = null,
      )
    }
  }

  fun updateKmPickupToDelivery(value: String) {
    _uiState.update {
      it.copy(
        kmPickupToDeliveryInput = sanitizeDecimalInput(value),
        distanceSource = DistanceSource.MANUAL,
        distanceStatusMessage = null,
        distanceError = null,
      )
    }
  }

  fun calculateRouteAutomatically() {
    val current = _uiState.value
    if (current.isCalculatingDistance) return

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isCalculatingDistance = true,
          distanceError = null,
          distanceStatusMessage = null,
        )
      }

      when (
        val result = routeCalculator.calculate(
          baseAddress = current.settings.baseAddress,
          pickupAddress = current.pickupAddress,
          deliveryAddress = current.deliveryAddress,
          additionalStops = current.additionalStops,
        )
      ) {
        is RouteCalculationResult.Success -> {
          val stopsText = if (current.nonBlankStops.isNotEmpty()) {
            " (incluindo ${current.nonBlankStops.size} parada(s))"
          } else {
            ""
          }
          _uiState.update {
            it.copy(
              isCalculatingDistance = false,
              kmBaseToPickupInput = FreightPricingCalculator.formatKmInput(result.kmBaseToPickup),
              kmPickupToDeliveryInput = FreightPricingCalculator.formatKmInput(result.kmPickupToDelivery),
              distanceSource = DistanceSource.GEOCODED,
              distanceStatusMessage = "Rota estimada automaticamente$stopsText. Você pode ajustar os KM se quiser.",
              distanceError = null,
            )
          }
        }
        is RouteCalculationResult.Error -> {
          _uiState.update {
            it.copy(
              isCalculatingDistance = false,
              distanceError = result.message,
              distanceStatusMessage = null,
            )
          }
        }
      }
    }
  }

  fun buildWhatsAppMessage(): String = WhatsAppMessageFormatter.format(_uiState.value)

  fun resetQuote() {
    val settings = _uiState.value.settings
    _uiState.value = FreightQuoteState(settings = settings)
  }

  fun clearValidation() {
    _uiState.update { it.copy(validationMessage = null) }
  }

  private fun sanitizeDecimalInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == ',' || it == '.' }
    var hasSeparator = false
    val sb = StringBuilder()
    for (ch in filtered) {
      if (ch == ',' || ch == '.') {
        if (!hasSeparator) {
          sb.append(',')
          hasSeparator = true
        }
      } else {
        sb.append(ch)
      }
    }
    return sb.toString().take(7)
  }

  companion object {
    const val MAX_CARGO_PHOTOS = 10
    const val MAX_ADDITIONAL_STOPS = 3
  }
}
