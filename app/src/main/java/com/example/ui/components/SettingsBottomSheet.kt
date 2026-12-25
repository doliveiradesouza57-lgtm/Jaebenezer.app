package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.config.JaebenezerDefaults
import com.example.data.CompanySettings
import com.example.domain.parsePtBrDouble
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
  currentSettings: CompanySettings,
  onDismiss: () -> Unit,
  onSave: (CompanySettings) -> Unit,
  onRestoreDefaults: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val locale = Locale.forLanguageTag("pt-BR")

  var baseAddress by remember(currentSettings) { mutableStateOf(currentSettings.baseAddress) }
  var pricePerKm by remember(currentSettings) {
    mutableStateOf(String.format(locale, "%.2f", currentSettings.pricePerKm))
  }
  var minimumFee by remember(currentSettings) {
    mutableStateOf(String.format(locale, "%.2f", currentSettings.minimumFee))
  }
  var helperFee by remember(currentSettings) {
    mutableStateOf(String.format(locale, "%.2f", currentSettings.driverHelperFee))
  }
  var whatsappNumber by remember(currentSettings) { mutableStateOf(currentSettings.whatsappNumber) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Configurações da Jaebenezer",
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Ajuste o endereço base da garagem, tarifas de frete e o WhatsApp que receberá os pedidos.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = baseAddress,
        onValueChange = { baseAddress = it },
        label = { Text("Endereço Base da Empresa") },
        maxLines = 3,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("settings_base_address_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = pricePerKm,
          onValueChange = { pricePerKm = it },
          label = { Text("Valor por KM (R$)") },
          prefix = { Text("R$ ") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("settings_price_km_input"),
        )
        OutlinedTextField(
          value = helperFee,
          onValueChange = { helperFee = it },
          label = { Text("Ajuda Motorista") },
          prefix = { Text("R$ ") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("settings_helper_fee_input"),
        )
      }

      OutlinedTextField(
        value = minimumFee,
        onValueChange = { minimumFee = it },
        label = { Text("Valor mínimo de saída (opcional)") },
        supportingText = { Text("Deixe 0,00 para não aplicar tarifa mínima.") },
        prefix = { Text("R$ ") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("settings_min_fee_input"),
      )

      OutlinedTextField(
        value = whatsappNumber,
        onValueChange = { whatsappNumber = it.filter { ch -> ch.isDigit() } },
        label = { Text("WhatsApp da Empresa (com DDI e DDD)") },
        supportingText = { Text("Exemplo: 5511999999999") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("settings_whatsapp_input"),
      )

      Spacer(modifier = Modifier.height(6.dp))

      Button(
        onClick = {
          onSave(
            CompanySettings(
              baseAddress = baseAddress.ifBlank { JaebenezerDefaults.DEFAULT_BASE_ADDRESS },
              pricePerKm = parsePtBrDouble(pricePerKm).takeIf { it > 0.0 }
                ?: JaebenezerDefaults.DEFAULT_PRICE_PER_KM,
              minimumFee = parsePtBrDouble(minimumFee),
              driverHelperFee = parsePtBrDouble(helperFee),
              whatsappNumber = whatsappNumber.ifBlank { JaebenezerDefaults.DEFAULT_WHATSAPP_NUMBER },
            )
          )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("save_settings_button"),
      ) {
        Text(
          text = stringResource(R.string.action_save_settings),
          fontWeight = FontWeight.Bold,
        )
      }

      OutlinedButton(
        onClick = onRestoreDefaults,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("restore_defaults_button"),
      ) {
        Text(stringResource(R.string.action_restore_defaults))
      }
    }
  }
}
