package com.example.data

import com.example.config.JaebenezerDefaults

/**
 * Configurações ativas da empresa Jaebenezer carregadas diretamente de [JaebenezerDefaults].
 * Para alterar endereço base, valor por KM, valor mínimo, ajuda do motorista ou WhatsApp,
 * edite o arquivo `config/JaebenezerDefaults.kt` e gere uma nova versão do app.
 */
data class CompanySettings(
  val baseAddress: String = JaebenezerDefaults.DEFAULT_BASE_ADDRESS,
  val pricePerKm: Double = JaebenezerDefaults.DEFAULT_PRICE_PER_KM,
  val minimumFee: Double = JaebenezerDefaults.DEFAULT_MINIMUM_FEE,
  val driverHelperFee: Double = JaebenezerDefaults.DEFAULT_DRIVER_HELPER_FEE,
  val whatsappNumber: String = JaebenezerDefaults.DEFAULT_WHATSAPP_NUMBER,
)
