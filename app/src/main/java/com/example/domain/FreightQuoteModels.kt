package com.example.domain

import com.example.data.CompanySettings
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

enum class QuoteStep(val index: Int, val label: String) {
  CARGO(0, "Carga"),
  ROUTE(1, "Rota"),
  HELPER(2, "Ajuda"),
  SUMMARY(3, "Resumo"),
}

enum class DistanceSource(val label: String) {
  NONE("Não calculada"),
  GEOCODED("Estimada por endereço"),
  MANUAL("Informada manualmente"),
}

data class PriceBreakdown(
  val kmBaseToPickup: Double,
  val kmPickupToDelivery: Double,
  val totalKm: Double,
  val pricePerKm: Double,
  val rawDistanceCost: Double,
  val minimumFeeApplied: Boolean,
  val distanceSubtotal: Double,
  val driverHelperFee: Double,
  val totalPrice: Double,
)

data class FreightQuoteState(
  val currentStep: QuoteStep = QuoteStep.CARGO,
  // 1. Dados da Carga
  val cargoDescription: String = "",
  val cargoPhotoUris: List<String> = emptyList(),
  val selectedHandlingTags: Set<String> = emptySet(),
  val handlingNotes: String = "",
  // 2. Origem, Destino e Recebimento
  val pickupAddress: String = "",
  val deliveryAddress: String = "",
  val recipientName: String = "",
  val recipientPhone: String = "",
  val clientNotes: String = "",
  // 3. Serviço Adicional
  val needsDriverHelper: Boolean = false,
  // 4. Quilometragem
  val kmBaseToPickupInput: String = "",
  val kmPickupToDeliveryInput: String = "",
  val distanceSource: DistanceSource = DistanceSource.NONE,
  val isCalculatingDistance: Boolean = false,
  val distanceStatusMessage: String? = null,
  val distanceError: String? = null,
  // Validação e feedback
  val validationMessage: String? = null,
  val settings: CompanySettings = CompanySettings(),
) {
  val kmBaseToPickup: Double
    get() = parsePtBrDouble(kmBaseToPickupInput)

  val kmPickupToDelivery: Double
    get() = parsePtBrDouble(kmPickupToDeliveryInput)

  val breakdown: PriceBreakdown
    get() = FreightPricingCalculator.calculate(
      kmBaseToPickup = kmBaseToPickup,
      kmPickupToDelivery = kmPickupToDelivery,
      needsDriverHelper = needsDriverHelper,
      settings = settings,
    )

  val combinedHandlingNotes: String
    get() {
      val parts = mutableListOf<String>()
      if (selectedHandlingTags.isNotEmpty()) {
        parts.add(selectedHandlingTags.joinToString(", "))
      }
      if (handlingNotes.isNotBlank()) {
        parts.add(handlingNotes.trim())
      }
      return parts.joinToString(" • ")
    }

  val isCargoValid: Boolean
    get() = cargoDescription.isNotBlank()

  val isRouteValid: Boolean
    get() = pickupAddress.isNotBlank() &&
      deliveryAddress.isNotBlank() &&
      recipientName.isNotBlank() &&
      recipientPhone.filter { it.isDigit() }.length >= 8

  val isDistanceEntered: Boolean
    get() = kmBaseToPickup > 0.0 || kmPickupToDelivery > 0.0
}

object FreightPricingCalculator {
  private val ptBrLocale = Locale.forLanguageTag("pt-BR")

  fun calculate(
    kmBaseToPickup: Double,
    kmPickupToDelivery: Double,
    needsDriverHelper: Boolean,
    settings: CompanySettings,
  ): PriceBreakdown {
    val leg1 = kmBaseToPickup.coerceAtLeast(0.0)
    val leg2 = kmPickupToDelivery.coerceAtLeast(0.0)
    val totalKm = leg1 + leg2
    val rawDistanceCost = totalKm * settings.pricePerKm.coerceAtLeast(0.0)

    val minimumFeeApplied = totalKm > 0.0 &&
      settings.minimumFee > 0.0 &&
      rawDistanceCost < settings.minimumFee

    val distanceSubtotal = if (minimumFeeApplied) settings.minimumFee else rawDistanceCost
    val helperFee = if (needsDriverHelper) settings.driverHelperFee.coerceAtLeast(0.0) else 0.0
    val total = distanceSubtotal + helperFee

    return PriceBreakdown(
      kmBaseToPickup = leg1,
      kmPickupToDelivery = leg2,
      totalKm = totalKm,
      pricePerKm = settings.pricePerKm,
      rawDistanceCost = rawDistanceCost,
      minimumFeeApplied = minimumFeeApplied,
      distanceSubtotal = distanceSubtotal,
      driverHelperFee = helperFee,
      totalPrice = total,
    )
  }

  fun formatCurrency(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(ptBrLocale)
    return format.format(value)
  }

  fun formatKm(value: Double): String {
    val rounded = (value * 10.0).roundToLong() / 10.0
    return String.format(ptBrLocale, "%.1f km", rounded)
  }

  fun formatKmInput(value: Double): String {
    val rounded = (value * 10.0).roundToLong() / 10.0
    return String.format(ptBrLocale, "%.1f", rounded)
  }
}

fun parsePtBrDouble(raw: String): Double {
  val cleaned = raw.trim().replace(" ", "").replace(",", ".")
  return cleaned.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
}
