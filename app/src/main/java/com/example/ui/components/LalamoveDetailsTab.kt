package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.FreightQuoteState
import com.example.ui.theme.LalaOrange

@Composable
fun LalamoveDetailsSection(
  state: FreightQuoteState,
  onDescriptionChange: (String) -> Unit,
  onPhotosAdded: (List<String>) -> Unit,
  onPhotoRemoved: (String) -> Unit,
  onToggleTag: (String) -> Unit,
  onHandlingNotesChange: (String) -> Unit,
  onRecipientNameChange: (String) -> Unit,
  onRecipientPhoneChange: (String) -> Unit,
  onClientNotesChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    CargoStepSection(
      state = state,
      onDescriptionChange = onDescriptionChange,
      onPhotosAdded = onPhotosAdded,
      onPhotoRemoved = onPhotoRemoved,
      onToggleTag = onToggleTag,
      onHandlingNotesChange = onHandlingNotesChange,
    )

    SectionCard(
      icon = Icons.Filled.Person,
      title = "Quem Vai Receber",
      subtitle = "Dados do destinatário e orientações para o motorista.",
      iconTint = LalaOrange,
    ) {
      OutlinedTextField(
        value = state.recipientName,
        onValueChange = onRecipientNameChange,
        label = { Text("Nome completo *") },
        placeholder = { Text("Ex: João Silva") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("recipient_name_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = state.recipientPhone,
        onValueChange = onRecipientPhoneChange,
        label = { Text("Telefone / WhatsApp *") },
        placeholder = { Text("(21) 99999-9999") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = RoundedCornerShape(14.dp),
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Phone,
            contentDescription = null,
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("recipient_phone_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = state.clientNotes,
        onValueChange = onClientNotesChange,
        label = { Text("Observações para o motorista (opcional)") },
        placeholder = { Text("Melhor horário, portaria, vaga, interfone...") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("client_notes_input"),
      )
    }
  }
}
