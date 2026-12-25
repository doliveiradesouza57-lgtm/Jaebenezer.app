package com.example.config

/**
 * CONFIGURAÇÕES PADRÃO EDITÁVEIS DA EMPRESA (JAEBENEZER)
 *
 * Altere os valores abaixo para ajustar rapidamente o endereço base da garagem,
 * o valor cobrado por quilômetro rodado, o valor mínimo de saída, a taxa de
 * ajuda do motorista e o número oficial de WhatsApp que receberá os pedidos.
 */
object JaebenezerDefaults {
  /** Nome da empresa exibido nos resumos e mensagens */
  const val COMPANY_NAME = "Jaebenezer Fretes e Cargas"

  /** Endereço Base padrão da Jaebenezer (alterável apenas aqui no código) */
  const val DEFAULT_BASE_ADDRESS = "Rua Amizade, Jardim Ideal, Belford Roxo - RJ, CEP: 26195-230"

  /** Valor cobrado por quilômetro rodado (R$/km) */
  const val DEFAULT_PRICE_PER_KM = 3.50

  /** Valor mínimo de saída (R$). Use 0.0 para desativar valor mínimo */
  const val DEFAULT_MINIMUM_FEE = 0.0

  /** Taxa fixa adicional quando o cliente solicita ajuda do motorista (R$) */
  const val DEFAULT_DRIVER_HELPER_FEE = 30.00

  /**
   * Número de WhatsApp da Jaebenezer no formato internacional (somente dígitos):
   * Código do País (55) + DDD (21) + Número (989715144)
   */
  const val DEFAULT_WHATSAPP_NUMBER = "5521989715144"

  /**
   * Fator multiplicador para aproximar a distância rodoviária urbana a partir
   * da distância em linha reta (Haversine) calculada pelas coordenadas.
   */
  const val URBAN_ROUTE_FACTOR = 1.28

  /** Chips rápidos sugeridos para avisos e cuidados no manuseio */
  val HANDLING_QUICK_TAGS = listOf(
    "Item frágil",
    "Não virar",
    "Subir escadas",
    "Cuidado com vidro",
    "Peso elevado",
    "Proteger da chuva",
    "Elevador disponível",
    "Acesso restrito",
  )
}
