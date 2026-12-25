package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.config.JaebenezerDefaults
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "jaebenezer_settings"
)

data class CompanySettings(
  val baseAddress: String = JaebenezerDefaults.DEFAULT_BASE_ADDRESS,
  val pricePerKm: Double = JaebenezerDefaults.DEFAULT_PRICE_PER_KM,
  val minimumFee: Double = JaebenezerDefaults.DEFAULT_MINIMUM_FEE,
  val driverHelperFee: Double = JaebenezerDefaults.DEFAULT_DRIVER_HELPER_FEE,
  val whatsappNumber: String = JaebenezerDefaults.DEFAULT_WHATSAPP_NUMBER,
)

class CompanySettingsRepository(private val context: Context) {

  private object Keys {
    val BASE_ADDRESS = stringPreferencesKey("base_address")
    val PRICE_PER_KM = doublePreferencesKey("price_per_km")
    val MINIMUM_FEE = doublePreferencesKey("minimum_fee")
    val DRIVER_HELPER_FEE = doublePreferencesKey("driver_helper_fee")
    val WHATSAPP_NUMBER = stringPreferencesKey("whatsapp_number")
  }

  val settingsFlow: Flow<CompanySettings> = context.settingsDataStore.data
    .catch { exception ->
      if (exception is IOException) {
        emit(androidx.datastore.preferences.core.emptyPreferences())
      } else {
        throw exception
      }
    }
    .map { prefs ->
      CompanySettings(
        baseAddress = prefs[Keys.BASE_ADDRESS]?.takeIf { it.isNotBlank() }
          ?: JaebenezerDefaults.DEFAULT_BASE_ADDRESS,
        pricePerKm = prefs[Keys.PRICE_PER_KM] ?: JaebenezerDefaults.DEFAULT_PRICE_PER_KM,
        minimumFee = prefs[Keys.MINIMUM_FEE] ?: JaebenezerDefaults.DEFAULT_MINIMUM_FEE,
        driverHelperFee = prefs[Keys.DRIVER_HELPER_FEE] ?: JaebenezerDefaults.DEFAULT_DRIVER_HELPER_FEE,
        whatsappNumber = prefs[Keys.WHATSAPP_NUMBER]?.takeIf { it.isNotBlank() }
          ?: JaebenezerDefaults.DEFAULT_WHATSAPP_NUMBER,
      )
    }

  suspend fun saveSettings(settings: CompanySettings) {
    context.settingsDataStore.edit { prefs ->
      prefs[Keys.BASE_ADDRESS] = settings.baseAddress.trim()
      prefs[Keys.PRICE_PER_KM] = settings.pricePerKm.coerceAtLeast(0.0)
      prefs[Keys.MINIMUM_FEE] = settings.minimumFee.coerceAtLeast(0.0)
      prefs[Keys.DRIVER_HELPER_FEE] = settings.driverHelperFee.coerceAtLeast(0.0)
      prefs[Keys.WHATSAPP_NUMBER] = settings.whatsappNumber.filter { it.isDigit() }
    }
  }

  suspend fun restoreDefaults() {
    saveSettings(CompanySettings())
  }
}
