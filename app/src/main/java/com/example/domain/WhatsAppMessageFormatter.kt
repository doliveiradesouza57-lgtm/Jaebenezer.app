package com.example.domain

import com.example.config.JaebenezerDefaults

object WhatsAppMessageFormatter {
  fun format(state: FreightQuoteState): String {
    val breakdown = state.breakdown
    val sb = StringBuilder()

    sb.appendLine("🚚 *SOLICITAÇÃO DE FRETE — ${JaebenezerDefaults.COMPANY_NAME.uppercase()}*")
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine()

    sb.appendLine("🕒 *ATENDIMENTO*")
    sb.appendLine("• *Horário:* ${state.scheduleSummary}")
    sb.appendLine("• *Veículo:* ${state.selectedVehicle.title} (${state.selectedVehicle.maxWeight})")
    sb.appendLine("• *Pagamento:* ${state.paymentMethod.label}")
    sb.appendLine()

    sb.appendLine("📍 *ROTA E ENDEREÇOS*")
    sb.appendLine("• *Base Jaebenezer:* ${state.settings.baseAddress}")
    sb.appendLine("• *Retirada:* ${state.pickupAddress.trim().ifBlank { "Não informado" }}")
    state.nonBlankStops.forEachIndexed { idx, stop ->
      sb.appendLine("• *Parada ${idx + 1}:* $stop")
    }
    sb.appendLine("• *Entrega:* ${state.deliveryAddress.trim().ifBlank { "Não informado" }}")
    sb.appendLine()

    sb.appendLine("📦 *DADOS DA CARGA*")
    sb.appendLine("• *Itens:* ${state.cargoDescription.trim().ifBlank { "Não informado" }}")
    val photoSummary = when (state.cargoPhotoUris.size) {
      0 -> "Não anexada"
      1 -> "1 foto (anexarei na conversa)"
      else -> "${state.cargoPhotoUris.size} fotos (anexarei na conversa)"
    }
    sb.appendLine("• *Fotos da carga:* $photoSummary")
    if (state.combinedHandlingNotes.isNotBlank()) {
      sb.appendLine("• *Cuidados / Avisos:* ${state.combinedHandlingNotes}")
    }
    sb.appendLine()

    sb.appendLine("👤 *DESTINATÁRIO*")
    sb.appendLine("• *Nome:* ${state.recipientName.trim().ifBlank { "Não informado" }}")
    sb.appendLine("• *Telefone/WhatsApp:* ${state.recipientPhone.trim().ifBlank { "Não informado" }}")
    if (state.clientNotes.isNotBlank()) {
      sb.appendLine("• *Observações:* ${state.clientNotes.trim()}")
    }
    sb.appendLine()

    sb.appendLine("🤝 *AJUDA DO MOTORISTA*")
    if (state.needsDriverHelper) {
      sb.appendLine("• Sim — carregar e descarregar (+ ${FreightPricingCalculator.formatCurrency(breakdown.driverHelperFee)})")
    } else {
      sb.appendLine("• Não solicitada")
    }
    sb.appendLine()

    sb.appendLine("💰 *ORÇAMENTO ESTIMADO*")
    sb.appendLine("• Deslocamento inicial (Base → Retirada): ${FreightPricingCalculator.formatKm(breakdown.kmBaseToPickup)}")
    val leg2Label = if (state.nonBlankStops.isNotEmpty()) {
      "Percurso com ${state.nonBlankStops.size} parada(s)"
    } else {
      "Percurso do frete (Retirada → Entrega)"
    }
    sb.appendLine("• $leg2Label: ${FreightPricingCalculator.formatKm(breakdown.kmPickupToDelivery)}")
    sb.appendLine("• *Quilometragem total:* ${FreightPricingCalculator.formatKm(breakdown.totalKm)}")
    sb.appendLine("• Valor por km: ${FreightPricingCalculator.formatCurrency(breakdown.pricePerKm)}/km")
    if (breakdown.minimumFeeApplied) {
      sb.appendLine("• Valor base (mínimo de saída aplicado): ${FreightPricingCalculator.formatCurrency(breakdown.distanceSubtotal)}")
    } else {
      sb.appendLine("• Valor base da distância: ${FreightPricingCalculator.formatCurrency(breakdown.distanceSubtotal)}")
    }
    if (state.needsDriverHelper) {
      sb.appendLine("• Adicional ajuda do motorista: ${FreightPricingCalculator.formatCurrency(breakdown.driverHelperFee)}")
    }
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine("✅ *VALOR TOTAL ESTIMADO: ${FreightPricingCalculator.formatCurrency(breakdown.totalPrice)}*")
    sb.appendLine()
    sb.append("Aguardo confirmação de disponibilidade! 😊")

    return sb.toString()
  }
}
