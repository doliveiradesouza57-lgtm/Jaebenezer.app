package com.example.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import com.example.config.JaebenezerDefaults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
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
    val isGoogleRoutes: Boolean = false,
  ) : RouteCalculationResult

  data class Error(val message: String) : RouteCalculationResult
}

/**
 * Calcula distâncias reais entre Base → Retirada → Paradas → Entrega:
 * 1. Usa Google Maps Routes API (`computeRoutes`) quando `GOOGLE_MAPS_API_KEY` está configurada;
 * 2. Caso contrário, usa Geocoder nativo + Haversine com fator viário urbano.
 */
class RouteDistanceCalculator(private val context: Context) {

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(8, TimeUnit.SECONDS)
    .readTimeout(12, TimeUnit.SECONDS)
    .build()

  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

  suspend fun calculate(
    baseAddress: String,
    pickupAddress: String,
    deliveryAddress: String,
    additionalStops: List<String> = emptyList(),
  ): RouteCalculationResult = withContext(Dispatchers.IO) {
    if (baseAddress.isBlank() || pickupAddress.isBlank() || deliveryAddress.isBlank()) {
      return@withContext RouteCalculationResult.Error(
        "Preencha os endereços de retirada e entrega para calcular a rota."
      )
    }

    val cleanStops = additionalStops.map { it.trim() }.filter { it.isNotEmpty() }

    // 1. Try real Google Maps Routes API driving distance when key is configured
    if (GoogleMapsKeyProvider.isConfigured) {
      val leg1 = queryGoogleRouteDistanceKm(baseAddress, pickupAddress, emptyList())
      val leg2 = queryGoogleRouteDistanceKm(pickupAddress, deliveryAddress, cleanStops)
      if (leg1 != null && leg2 != null) {
        return@withContext RouteCalculationResult.Success(
          kmBaseToPickup = leg1,
          kmPickupToDelivery = leg2,
          isGoogleRoutes = true,
        )
      }
    }

    // 2. Fallback: Android Geocoder + Haversine urban estimate
    if (!Geocoder.isPresent()) {
      return@withContext RouteCalculationResult.Error(
        "Serviço de localização indisponível neste aparelho. Informe os KM manualmente."
      )
    }

    val geocoder = Geocoder(context, Locale.forLanguageTag("pt-BR"))

    val basePoint = geocodeAddress(geocoder, baseAddress)
      ?: return@withContext RouteCalculationResult.Error(
        "Não foi possível localizar a base da Jaebenezer. Digite os KM manualmente."
      )

    val pickupPoint = geocodeAddress(geocoder, pickupAddress)
      ?: return@withContext RouteCalculationResult.Error(
        "Não foi possível localizar o endereço de retirada. Inclua rua, número e cidade."
      )

    val stopPoints = mutableListOf<LatLngPoint>()
    cleanStops.forEachIndexed { idx, stop ->
      val point = geocodeAddress(geocoder, stop)
        ?: return@withContext RouteCalculationResult.Error(
          "Não foi possível localizar a Parada ${idx + 1}. Confira o endereço ou informe os KM."
        )
      stopPoints.add(point)
    }

    val deliveryPoint = geocodeAddress(geocoder, deliveryAddress)
      ?: return@withContext RouteCalculationResult.Error(
        "Não foi possível localizar o endereço de entrega. Inclua rua, número e cidade."
      )

    val leg1 = estimateRoadDistanceKm(basePoint, pickupPoint)

    val routeChain = listOf(pickupPoint) + stopPoints + listOf(deliveryPoint)
    var leg2Raw = 0.0
    for (i in 0 until routeChain.lastIndex) {
      leg2Raw += estimateRoadDistanceKm(routeChain[i], routeChain[i + 1])
    }
    val leg2 = ((leg2Raw * 10.0).toInt()) / 10.0

    RouteCalculationResult.Success(
      kmBaseToPickup = leg1,
      kmPickupToDelivery = leg2,
      isGoogleRoutes = false,
    )
  }

  private fun queryGoogleRouteDistanceKm(
    originAddress: String,
    destinationAddress: String,
    intermediates: List<String>,
  ): Double? {
    return try {
      val payload = JSONObject().apply {
        put("origin", JSONObject().put("address", originAddress))
        put("destination", JSONObject().put("address", destinationAddress))
        if (intermediates.isNotEmpty()) {
          val arr = JSONArray()
          intermediates.forEach { stop ->
            arr.put(JSONObject().put("address", stop))
          }
          put("intermediates", arr)
        }
        put("travelMode", "DRIVE")
        put("routingPreference", "TRAFFIC_AWARE")
        put("languageCode", "pt-BR")
      }

      val request = Request.Builder()
        .url("https://routes.googleapis.com/directions/v2:computeRoutes")
        .addHeader("X-Goog-Api-Key", GoogleMapsKeyProvider.apiKey)
        .addHeader("X-Goog-FieldMask", "routes.distanceMeters")
        .addHeader("Content-Type", "application/json")
        .post(payload.toString().toRequestBody(jsonMediaType))
        .build()

      httpClient.newCall(request).execute().use { response ->
        val body = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
          Log.w("GoogleRoutes", "computeRoutes HTTP ${response.code}: $body")
          return null
        }
        val routes = JSONObject(body).optJSONArray("routes") ?: return null
        val meters = routes.optJSONObject(0)?.optLong("distanceMeters", -1L) ?: -1L
        if (meters < 0L) return null
        val km = meters / 1000.0
        ((km * 10.0).toInt()) / 10.0
      }
    } catch (e: Exception) {
      Log.w("GoogleRoutes", "computeRoutes failed: ${e.message}")
      null
    }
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
