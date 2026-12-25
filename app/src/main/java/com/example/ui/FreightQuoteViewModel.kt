package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompanySettings
import com.example.data.CompanySettingsRepository
import com.example.data.RouteCalculationResult
import com.example.data.RouteDistanceCalculator
import com.example.domain.DistanceSource
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.domain.QuoteStep
import com.example.domain.WhatsAppMessageFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FreightQuoteViewModel(application: Application) : AndroidViewModel(application) {

  private val settingsRepository = CompanySettingsRepository(application.applicationContext)
  private val routeCalculator = RouteDistanceCalculator(application.applicationContext)

  private val _uiState = MutableStateFlow(FreightQuoteState())
  val uiState: StateFlow<FreightQuoteState> = _uiState.asStateFlow()

  private val _isSettingsOpen = MutableStateFlow(false)
  val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

  init {
    viewModelScope.launch {
      settingsRepository.settingsFlow.collect { savedSettings ->
        _uiState.update { it.copy(settings = savedSettings) }
      }
    }
  }

  fun goToStep(step: QuoteStep) {
    _uiState.update { it.copy(currentStep = step, validationMessage = null) }
  }

  fun nextStep() {
    val state = _uiState.value
    when (state.currentStep) {
      QuoteStep.CARGO -> {
        if (!state.isCargoValid) {
          _uiState.update {
            it.copy(validationMessage = "Descreva brevemente o que será transportado para continuar.")
          }
          return
        }
        _uiState.update { it.copy(currentStep = QuoteStep.ROUTE, validationMessage = null) }
      }
      QuoteStep.ROUTE -> {
        if (state.pickupAddress.isBlank() || state.deliveryAddress.isBlank()) {
          _uiState.update {
            it.copy(validationMessage = "Informe os endereços de retirada e de entrega.")
          }
          return
        }
        if (state.recipientName.isBlank() || state.recipientPhone.filter { it.isDigit() }.length < 8) {
          _uiState.update {
            it.copy(validationMessage = "Informe o nome completo e um telefone/WhatsApp válido de quem vai receber.")
          }
          return
        }
        _uiState.update { it.copy(currentStep = QuoteStep.HELPER, validationMessage = null) }
      }
      QuoteStep.HELPER -> {
        _uiState.update { it.copy(currentStep = QuoteStep.SUMMARY, validationMessage = null) }
      }
      QuoteStep.SUMMARY -> Unit
    }
  }

  fun previousStep() {
    val prevIndex = (_uiState.value.currentStep.index - 1).coerceAtLeast(0)
    val prevStep = QuoteStep.entries.first { it.index == prevIndex }
    _uiState.update { it.copy(currentStep = prevStep, validationMessage = null) }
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

  companion object {
    const val MAX_CARGO_PHOTOS = 10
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
        )
      ) {
        is RouteCalculationResult.Success -> {
          _uiState.update {
            it.copy(
              isCalculatingDistance = false,
              kmBaseToPickupInput = FreightPricingCalculator.formatKmInput(result.kmBaseToPickup),
              kmPickupToDeliveryInput = FreightPricingCalculator.formatKmInput(result.kmPickupToDelivery),
              distanceSource = DistanceSource.GEOCODED,
              distanceStatusMessage = "Distâncias estimadas automaticamente pelas coordenadas dos endereços. Você pode ajustar se necessário.",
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

  fun openSettings() {
    _isSettingsOpen.value = true
  }

  fun closeSettings() {
    _isSettingsOpen.value = false
  }

  fun saveSettings(settings: CompanySettings) {
    viewModelScope.launch {
      settingsRepository.saveSettings(settings)
      _isSettingsOpen.value = false
    }
  }

  fun restoreDefaultSettings() {
    viewModelScope.launch {
      settingsRepository.restoreDefaults()
    }
  }

  fun buildWhatsAppMessage(): String = WhatsAppMessageFormatter.format(_uiState.value)

  fun resetQuote() {
    val settings = _uiState.value.settings
    _uiState.value = FreightQuoteState(settings = settings)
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
}
