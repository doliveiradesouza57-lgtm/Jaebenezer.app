package com.example

import com.example.data.CompanySettings
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.domain.WhatsAppMessageFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreightPricingCalculatorTest {

  private val defaultSettings = CompanySettings(
    baseAddress = "Av. Paulista, 1000 - São Paulo - SP",
    pricePerKm = 3.50,
    minimumFee = 0.0,
    driverHelperFee = 30.00,
    whatsappNumber = "5511999999999",
  )

  @Test
  fun calculatesTotalWithoutDriverHelper() {
    val result = FreightPricingCalculator.calculate(
      kmBaseToPickup = 4.0,
      kmPickupToDelivery = 10.0,
      needsDriverHelper = false,
      settings = defaultSettings,
    )

    assertEquals(14.0, result.totalKm, 0.001)
    assertEquals(49.0, result.rawDistanceCost, 0.001)
    assertEquals(0.0, result.driverHelperFee, 0.001)
    assertEquals(49.0, result.totalPrice, 0.001)
    assertFalse(result.minimumFeeApplied)
  }

  @Test
  fun calculatesTotalWithDriverHelper() {
    val result = FreightPricingCalculator.calculate(
      kmBaseToPickup = 5.0,
      kmPickupToDelivery = 15.0,
      needsDriverHelper = true,
      settings = defaultSettings,
    )

    assertEquals(20.0, result.totalKm, 0.001)
    assertEquals(70.0, result.rawDistanceCost, 0.001)
    assertEquals(30.0, result.driverHelperFee, 0.001)
    assertEquals(100.0, result.totalPrice, 0.001)
  }

  @Test
  fun appliesMinimumFeeWhenDistanceCostIsLower() {
    val settingsWithMin = defaultSettings.copy(minimumFee = 50.0)
    val result = FreightPricingCalculator.calculate(
      kmBaseToPickup = 2.0,
      kmPickupToDelivery = 3.0,
      needsDriverHelper = true,
      settings = settingsWithMin,
    )

    assertEquals(5.0, result.totalKm, 0.001)
    assertEquals(17.5, result.rawDistanceCost, 0.001)
    assertTrue(result.minimumFeeApplied)
    assertEquals(50.0, result.distanceSubtotal, 0.001)
    assertEquals(80.0, result.totalPrice, 0.001)
  }

  @Test
  fun whatsappMessageIncludesAllKeyFields() {
    val state = FreightQuoteState(
      cargoDescription = "Geladeira e 4 caixas",
      cargoPhotoUris = listOf("content://photo/1", "content://photo/2", "content://photo/3"),
      selectedHandlingTags = setOf("Item frágil", "Não virar"),
      pickupAddress = "Rua A, 10 - São Paulo",
      deliveryAddress = "Rua B, 200 - São Paulo",
      recipientName = "Maria Souza",
      recipientPhone = "11988887777",
      needsDriverHelper = true,
      kmBaseToPickupInput = "4,0",
      kmPickupToDeliveryInput = "6,0",
      settings = defaultSettings,
    )

    val message = WhatsAppMessageFormatter.format(state)
    assertTrue(message.contains("Geladeira e 4 caixas"))
    assertTrue(message.contains("3 fotos"))
    assertTrue(message.contains("Item frágil"))
    assertTrue(message.contains("Rua A, 10"))
    assertTrue(message.contains("Maria Souza"))
    assertTrue(message.contains("10,0 km"))
    assertTrue(message.contains("65,00"))
  }
}
