package com.example.data

import android.content.Context
import android.location.Geocoder
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class AddressSuggestion(
  val id: String,
  val primaryText: String,
  val secondaryText: String,
  val fullText: String,
  val placeId: String? = null,
  val source: SuggestionSource = SuggestionSource.GOOGLE_MAPS,
)

enum class SuggestionSource {
  GOOGLE_MAPS,
  VIACEP,
  GEOCODER,
}

data class AddressSuggestionsResult(
  val suggestions: List<AddressSuggestion>,
  val isUsingGoogleMaps: Boolean,
  val notice: String? = null,
)

object GoogleMapsKeyProvider {
  val apiKey: String
    get() = BuildConfig.GOOGLE_MAPS_API_KEY.trim()

  val isConfigured: Boolean
    get() {
      val key = apiKey
      return key.isNotEmpty() &&
        key != "MY_GOOGLE_MAPS_API_KEY" &&
        !key.startsWith("YOUR_")
    }
}

/**
 * Busca sugestões de endereços completos e CEPs em tempo real utilizando:
 * 1. Google Maps Places API (New) quando `GOOGLE_MAPS_API_KEY` está configurada no Secrets panel;
 * 2. ViaCEP gratuito quando o usuário digita um CEP brasileiro de 8 dígitos;
 * 3. Geocoder nativo do Android como alternativa quando a chave do Google Maps não está configurada.
 */
class GooglePlacesRepository(context: Context) {

  private val appContext = context.applicationContext
  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(8, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .build()

  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
  private var sessionToken: String = UUID.randomUUID().toString()

  fun resetSessionToken() {
    sessionToken = UUID.randomUUID().toString()
  }

  suspend fun fetchSuggestions(rawQuery: String): AddressSuggestionsResult =
    withContext(Dispatchers.IO) {
      val query = rawQuery.trim()
      if (query.length < 3) {
        return@withContext AddressSuggestionsResult(
          suggestions = emptyList(),
          isUsingGoogleMaps = GoogleMapsKeyProvider.isConfigured,
        )
      }

      val digitsOnly = query.filter { it.isDigit() }
      val looksLikeFullCep = digitsOnly.length == 8 && query.all { it.isDigit() || it == '-' || it == ' ' }

      // 1. If Google Maps API key is configured, query Places API (New) Autocomplete
      if (GoogleMapsKeyProvider.isConfigured) {
        val googleResults = queryGooglePlacesAutocomplete(query)
        if (googleResults.isNotEmpty()) {
          return@withContext AddressSuggestionsResult(
            suggestions = googleResults,
            isUsingGoogleMaps = true,
          )
        }
      }

      // 2. If user typed an 8-digit Brazilian CEP, resolve instantaneously via ViaCEP
      if (looksLikeFullCep) {
        val cepSuggestion = queryViaCep(digitsOnly)
        if (cepSuggestion != null) {
          return@withContext AddressSuggestionsResult(
            suggestions = listOf(cepSuggestion),
            isUsingGoogleMaps = GoogleMapsKeyProvider.isConfigured,
            notice = if (!GoogleMapsKeyProvider.isConfigured) {
              "Endereço encontrado pelo CEP! Adicione GOOGLE_MAPS_API_KEY para sugestões em tempo real."
            } else null,
          )
        }
      }

      // 3. Fallback to Android Geocoder suggestions when key isn't configured or returned empty
      val fallback = queryGeocoderSuggestions(query)
      AddressSuggestionsResult(
        suggestions = fallback,
        isUsingGoogleMaps = false,
        notice = if (!GoogleMapsKeyProvider.isConfigured) {
          "Sugestões básicas ativas. Configure GOOGLE_MAPS_API_KEY no painel Secrets para o Google Maps completo."
        } else null,
      )
    }

  suspend fun resolvePlaceAddress(suggestion: AddressSuggestion): String =
    withContext(Dispatchers.IO) {
      val placeId = suggestion.placeId
      if (placeId.isNullOrBlank() || !GoogleMapsKeyProvider.isConfigured) {
        return@withContext suggestion.fullText
      }
      try {
        val request = Request.Builder()
          .url("https://places.googleapis.com/v1/places/$placeId?languageCode=pt-BR")
          .addHeader("X-Goog-Api-Key", GoogleMapsKeyProvider.apiKey)
          .addHeader("X-Goog-FieldMask", "formattedAddress,location")
          .get()
          .build()

        httpClient.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            return@withContext suggestion.fullText
          }
          val body = response.body?.string().orEmpty()
          val json = JSONObject(body)
          resetSessionToken()
          json.optString("formattedAddress").takeIf { it.isNotBlank() } ?: suggestion.fullText
        }
      } catch (e: Exception) {
        Log.w("GooglePlaces", "Failed to fetch place details: ${e.message}")
        suggestion.fullText
      }
    }

  private fun queryGooglePlacesAutocomplete(query: String): List<AddressSuggestion> {
    return try {
      val payload = JSONObject().apply {
        put("input", query)
        put("languageCode", "pt-BR")
        put("regionCode", "BR")
        put("includedRegionCodes", org.json.JSONArray().put("br"))
        put("sessionToken", sessionToken)
        // Bias results around Belford Roxo / Rio de Janeiro metropolitan area
        put(
          "locationBias",
          JSONObject().put(
            "circle",
            JSONObject()
              .put(
                "center",
                JSONObject()
                  .put("latitude", -22.7641)
                  .put("longitude", -43.3995),
              )
              .put("radius", 50000.0),
          ),
        )
      }

      val request = Request.Builder()
        .url("https://places.googleapis.com/v1/places:autocomplete")
        .addHeader("X-Goog-Api-Key", GoogleMapsKeyProvider.apiKey)
        .addHeader("Content-Type", "application/json")
        .post(payload.toString().toRequestBody(jsonMediaType))
        .build()

      httpClient.newCall(request).execute().use { response ->
        val body = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
          Log.w("GooglePlaces", "Autocomplete HTTP ${response.code}: $body")
          return emptyList()
        }
        val json = JSONObject(body)
        val arr = json.optJSONArray("suggestions") ?: return emptyList()
        val list = mutableListOf<AddressSuggestion>()
        for (i in 0 until arr.length()) {
          val prediction = arr.optJSONObject(i)?.optJSONObject("placePrediction") ?: continue
          val placeId = prediction.optString("placeId").takeIf { it.isNotBlank() }
          val fullText = prediction.optJSONObject("text")?.optString("text").orEmpty()
          val structured = prediction.optJSONObject("structuredFormat")
          val mainText = structured?.optJSONObject("mainText")?.optString("text")
            ?.takeIf { it.isNotBlank() } ?: fullText
          val secondaryText = structured?.optJSONObject("secondaryText")?.optString("text").orEmpty()
          if (fullText.isNotBlank()) {
            list.add(
              AddressSuggestion(
                id = placeId ?: "gm_$i",
                primaryText = mainText,
                secondaryText = secondaryText,
                fullText = fullText,
                placeId = placeId,
                source = SuggestionSource.GOOGLE_MAPS,
              )
            )
          }
        }
        list
      }
    } catch (e: Exception) {
      Log.w("GooglePlaces", "Autocomplete error: ${e.message}")
      emptyList()
    }
  }

  private fun queryViaCep(cepDigits: String): AddressSuggestion? {
    return try {
      val request = Request.Builder()
        .url("https://viacep.com.br/ws/$cepDigits/json/")
        .get()
        .build()

      httpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return null
        val body = response.body?.string().orEmpty()
        val json = JSONObject(body)
        if (json.optBoolean("erro", false)) return null

        val logradouro = json.optString("logradouro").trim()
        val bairro = json.optString("bairro").trim()
        val localidade = json.optString("localidade").trim()
        val uf = json.optString("uf").trim()
        val cepFormatted = json.optString("cep").trim().ifBlank {
          "${cepDigits.substring(0, 5)}-${cepDigits.substring(5)}"
        }

        val primary = logradouro.ifBlank { "CEP $cepFormatted" }
        val secondary = listOfNotNull(
          bairro.takeIf { it.isNotBlank() },
          if (localidade.isNotBlank() && uf.isNotBlank()) "$localidade - $uf" else localidade.takeIf { it.isNotBlank() },
          "CEP: $cepFormatted",
        ).joinToString(", ")

        val full = listOfNotNull(
          logradouro.takeIf { it.isNotBlank() },
          bairro.takeIf { it.isNotBlank() },
          if (localidade.isNotBlank() && uf.isNotBlank()) "$localidade - $uf" else localidade.takeIf { it.isNotBlank() },
          "CEP: $cepFormatted",
        ).joinToString(", ")

        AddressSuggestion(
          id = "cep_$cepDigits",
          primaryText = primary,
          secondaryText = secondary,
          fullText = full,
          source = SuggestionSource.VIACEP,
        )
      }
    } catch (_: Exception) {
      null
    }
  }

  private suspend fun queryGeocoderSuggestions(query: String): List<AddressSuggestion> {
    if (!Geocoder.isPresent()) return emptyList()
    val geocoder = Geocoder(appContext, Locale.forLanguageTag("pt-BR"))
    val enriched = if (query.contains("brasil", ignoreCase = true)) query else "$query, Brasil"

    return try {
      val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
          geocoder.getFromLocationName(enriched, 5, object : Geocoder.GeocodeListener {
            override fun onGeocode(results: MutableList<android.location.Address>) {
              if (continuation.isActive) continuation.resume(results.toList())
            }

            override fun onError(errorMessage: String?) {
              if (continuation.isActive) continuation.resume(emptyList())
            }
          })
        }
      } else {
        @Suppress("DEPRECATION")
        geocoder.getFromLocationName(enriched, 5).orEmpty()
      }

      addresses.mapIndexedNotNull { idx, addr ->
        val fullLine = (0..addr.maxAddressLineIndex)
          .mapNotNull { addr.getAddressLine(it)?.trim() }
          .filter { it.isNotBlank() }
          .joinToString(", ")
        if (fullLine.isBlank()) return@mapIndexedNotNull null
        val primary = addr.thoroughfare?.let { street ->
          val num = addr.subThoroughfare?.takeIf { it.isNotBlank() }
          if (num != null) "$street, $num" else street
        } ?: fullLine.substringBefore(",")
        val secondary = listOfNotNull(
          addr.subLocality?.takeIf { it.isNotBlank() },
          addr.subAdminArea?.takeIf { it.isNotBlank() } ?: addr.locality?.takeIf { it.isNotBlank() },
          addr.adminArea?.takeIf { it.isNotBlank() },
          addr.postalCode?.takeIf { it.isNotBlank() }?.let { "CEP: $it" },
        ).joinToString(" • ")
        AddressSuggestion(
          id = "geo_${idx}_${fullLine.hashCode()}",
          primaryText = primary,
          secondaryText = secondary,
          fullText = fullLine,
          source = SuggestionSource.GEOCODER,
        )
      }.distinctBy { it.fullText }
    } catch (_: IOException) {
      emptyList()
    } catch (_: IllegalArgumentException) {
      emptyList()
    }
  }
}
