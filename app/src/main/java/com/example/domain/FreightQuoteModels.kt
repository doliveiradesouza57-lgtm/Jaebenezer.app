package com.example.domain

import com.example.data.CompanySettings
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

enum class BookingTab(val index: Int, val label: String) {
  ORDER(0, "Pedir"),
  DETAILS(1, "Carga"),
  SUMMARY(2, "Resumo"),
}

enum class QuoteStep(val index: Int, val label: String) {
  CARGO(0, "Carga"),
  ROUTE(1, "Rota"),
  HELPER(2, "Ajuda"),
  SUMMARY(3, "Resumo"),
}

enum class VehicleOption(
  val title: String,
  val subtitle: String,
  val dimensions: String,
  val maxWeight: String,
  val isBaseRate: Boolean,
) {
  PICKUP(
    title = "Pick-up",
    subtitle = "Caçamba aberta • Fretes e cargas",
    dimensions = "2,2 × 1,5 × 0,5 m",
    maxWeight = "Até 750 kg",
    isBaseRate = true,
  ),
}

enum class PaymentMethod(val label: String, val subtitle: String) {
  PIX("Pix", "Pagamento rápido na retirada ou entrega"),
  DINHEIRO("Dinheiro", "Acerto direto com o motorista"),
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
  val currentTab: BookingTab = BookingTab.ORDER,
  val currentStep: QuoteStep = QuoteStep.ROUTE,
  // 1. Rota, Paradas e Agendamento (estilo Lalamove)
  val pickupAddress: String = "",
  val additionalStops: List<String> = emptyList(),
  val deliveryAddress: String = "",
  val isScheduled: Boolean = false,
  val scheduledDateLabel: String = "",
  val scheduledTimeLabel: String = "",
  // 2. Veículo e Pagamento
  val selectedVehicle: VehicleOption = VehicleOption.PICKUP,
  val paymentMethod: PaymentMethod = PaymentMethod.PIX,
  // 3. Dados da Carga e Fotos
  val cargoDescription: String = "",
  val cargoPhotoUris: List<String> = emptyList(),
  val selectedHandlingTags: Set<String> = emptySet(),
  val handlingNotes: String = "",
  // 4. Recebedor e Observações
  val recipientName: String = "",
  val recipientPhone: String = "",
  val clientNotes: String = "",
  // 5. Serviço Adicional
  val needsDriverHelper: Boolean = false,
  // 6. Quilometragem
  val kmBaseToPickupInput: String = "",
  val kmPickupToDeliveryInput: String = "",
  val distanceSource: DistanceSource = DistanceSource.NONE,
  val isCalculatingDistance: Boolean = false,
  val distanceStatusMessage: String? = null,
  val distanceError: String? = null,
  // Validação e configurações somente-leitura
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

  val nonBlankStops: List<String>
    get() = additionalStops.map { it.trim() }.filter { it.isNotEmpty() }

  val isCargoValid: Boolean
    get() = cargoDescription.isNotBlank()

  val isRouteValid: Boolean
    get() = pickupAddress.isNotBlank() && deliveryAddress.isNotBlank()

  val isRecipientValid: Boolean
    get() = recipientName.isNotBlank() && recipientPhone.filter { it.isDigit() }.length >= 8

  val isDistanceEntered: Boolean
    get() = kmBaseToPickup > 0.0 || kmPickupToDelivery > 0.0

  val scheduleSummary: String
    get() = if (isScheduled && (scheduledDateLabel.isNotBlank() || scheduledTimeLabel.isNotBlank())) {
      listOf(scheduledDateLabel, scheduledTimeLabel).filter { it.isNotBlank() }.joinToString(" às ")
    } else {
      "Imediato (Agora)"
    }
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
