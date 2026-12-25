package com.example.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.config.JaebenezerDefaults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LatLngPoint(val latitude: Double, val longitude: Double)

sealed interface RouteCalculationResult {
  data class Success(
    val kmBaseToPickup: Double,
    val kmPickupToDelivery: Double,
  ) : RouteCalculationResult

  data class Error(val message: String) : RouteCalculationResult
}

/**
 * Calcula distâncias reais aproximadas entre Base → Retirada e Retirada → Entrega
 * utilizando o Geocoder nativo do Android + fórmula de Haversine com fator viário urbano.
 * Caso o serviço de geocodificação não esteja disponível offline, retorna erro claro
 * para o usuário ajustar manualmente os quilômetros.
 */
class RouteDistanceCalculator(private val context: Context) {

  suspend fun calculate(
    baseAddress: String,
    pickupAddress: String,
    deliveryAddress: String,
  ): RouteCalculationResult = withContext(Dispatchers.IO) {
    if (baseAddress.isBlank() || pickupAddress.isBlank() || deliveryAddress.isBlank()) {
      return@withContext RouteCalculationResult.Error(
        "Preencha os endereços de base, retirada e entrega para calcular a rota."
      )
    }

    if (!Geocoder.isPresent()) {
      return@withContext RouteCalculationResult.Error(
        "Serviço de localização de endereços indisponível neste aparelho. Informe os KM manualmente abaixo."
      )
    }

    val geocoder = Geocoder(context, Locale.forLanguageTag("pt-BR"))

    val basePoint = geocodeAddress(geocoder, baseAddress)
      ?: return@withContext RouteCalculationResult.Error(
        "Não foi possível localizar o Endereço Base. Confira o texto ou digite os KM manualmente."
      )

    val pickupPoint = geocodeAddress(geocoder, pickupAddress)
      ?: return@withContext RouteCalculationResult.Error(
        "Não foi possível localizar o endereço de Retirada. Inclua rua, número e cidade ou informe os KM."
      )

    val deliveryPoint = geocodeAddress(geocoder, deliveryAddress)
      ?: return@withContext RouteCalculationResult.Error(
        "Não foi possível localizar o endereço de Entrega. Inclua rua, número e cidade ou informe os KM."
      )

    val leg1 = estimateRoadDistanceKm(basePoint, pickupPoint)
    val leg2 = estimateRoadDistanceKm(pickupPoint, deliveryPoint)

    RouteCalculationResult.Success(
      kmBaseToPickup = leg1,
      kmPickupToDelivery = leg2,
    )
  }

  private suspend fun geocodeAddress(geocoder: Geocoder, query: String): LatLngPoint? {
    val enrichedQuery = if (query.contains("brasil", ignoreCase = true)) {
      query.trim()
    } else {
      "${query.trim()}, Brasil"
    }

    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
          geocoder.getFromLocationName(enrichedQuery, 1, object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: MutableList<Address>) {
              val first = addresses.firstOrNull()
              val point = if (first != null) {
                LatLngPoint(first.latitude, first.longitude)
              } else {
                null
              }
              if (continuation.isActive) continuation.resume(point)
            }

            override fun onError(errorMessage: String?) {
              if (continuation.isActive) continuation.resume(null)
            }
          })
        }
      } else {
        @Suppress("DEPRECATION")
        val first = geocoder.getFromLocationName(enrichedQuery, 1)?.firstOrNull()
        first?.let { LatLngPoint(it.latitude, it.longitude) }
      }
    } catch (_: IOException) {
      null
    } catch (_: IllegalArgumentException) {
      null
    }
  }

  private fun estimateRoadDistanceKm(from: LatLngPoint, to: LatLngPoint): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(to.latitude - from.latitude)
    val dLon = Math.toRadians(to.longitude - from.longitude)
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)

    val a = sin(dLat / 2) * sin(dLat / 2) +
      sin(dLon / 2) * sin(dLon / 2) * cos(lat1) * cos(lat2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val straightLineKm = earthRadiusKm * c

    val roadEstimate = straightLineKm * JaebenezerDefaults.URBAN_ROUTE_FACTOR
    return (roadEstimate * 10.0).toInt() / 10.0
  }
}
