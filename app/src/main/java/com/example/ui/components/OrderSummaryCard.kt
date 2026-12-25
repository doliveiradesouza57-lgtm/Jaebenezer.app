package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.WhatsAppGreen
import com.example.util.MediaAndShareHelper

@Composable
fun OrderSummaryCard(
  state: FreightQuoteState,
  formattedMessage: String,
  showActions: Boolean,
  onResetQuote: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val breakdown = state.breakdown
  var showMessagePreview by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 3.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top Navy Price Header
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(NavyDeep)
          .padding(18.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.ReceiptLong,
                contentDescription = null,
                tint = AmberAccent,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "Resumo do Pedido",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = AmberAccent.copy(alpha = 0.2f),
            ) {
              Text(
                text = FreightPricingCalculator.formatKm(breakdown.totalKm),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = AmberAccent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Text(
            text = "Valor Total Final Estimado",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
          )
          Text(
            text = FreightPricingCalculator.formatCurrency(breakdown.totalPrice),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = AmberAccent,
            modifier = Modifier.testTag("summary_total_price"),
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Resumo rápido da carga
        if (state.cargoDescription.isNotBlank() || state.cargoPhotoUris.isNotEmpty()) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (state.cargoPhotoUris.isNotEmpty()) {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                itemsIndexed(
                  items = state.cargoPhotoUris,
                  key = { _, uri -> uri },
                ) { index, uri ->
                  AsyncImage(
                    model = uri,
                    contentDescription = "${stringResource(R.string.cd_cargo_preview)} ${index + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(56.dp)
                      .clip(RoundedCornerShape(10.dp)),
                  )
                }
              }
            }
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = state.cargoDescription.ifBlank { "Carga sem descrição" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              if (state.combinedHandlingNotes.isNotBlank()) {
                Text(
                  text = state.combinedHandlingNotes,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.secondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // Endereços & Recebedor
        if (state.pickupAddress.isNotBlank() || state.deliveryAddress.isNotBlank()) {
          SummaryMetaRow("Retirada", state.pickupAddress.ifBlank { "—" })
          SummaryMetaRow("Entrega", state.deliveryAddress.ifBlank { "—" })
        }
        if (state.recipientName.isNotBlank() || state.recipientPhone.isNotBlank()) {
          val rec = listOf(state.recipientName, state.recipientPhone)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
          SummaryMetaRow("Recebedor", rec)
        }
        if (state.pickupAddress.isNotBlank() || state.recipientName.isNotBlank()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // Detalhamento do preço
        SummaryPriceRow(
          label = "Base → Retirada",
          value = FreightPricingCalculator.formatKm(breakdown.kmBaseToPickup),
        )
        SummaryPriceRow(
          label = "Retirada → Entrega",
          value = FreightPricingCalculator.formatKm(breakdown.kmPickupToDelivery),
        )
        SummaryPriceRow(
          label = "Distância total × ${FreightPricingCalculator.formatCurrency(breakdown.pricePerKm)}/km",
          value = FreightPricingCalculator.formatCurrency(breakdown.rawDistanceCost),
        )
        if (breakdown.minimumFeeApplied) {
          SummaryPriceRow(
            label = "Ajuste mínimo de saída",
            value = FreightPricingCalculator.formatCurrency(breakdown.distanceSubtotal),
            emphasized = true,
          )
        }
        SummaryPriceRow(
          label = if (state.needsDriverHelper) {
            "Ajuda do motorista (Sim)"
          } else {
            "Ajuda do motorista (Não)"
          },
          value = if (state.needsDriverHelper) {
            "+ ${FreightPricingCalculator.formatCurrency(breakdown.driverHelperFee)}"
          } else {
            "R$ 0,00"
          },
          emphasized = state.needsDriverHelper,
        )

        if (state.cargoPhotoUris.isNotEmpty() && showActions) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
              )
              val hintText = if (state.cargoPhotoUris.size == 1) {
                "Dica: use \"Enviar Foto + Resumo\" abaixo para mandar a imagem junto com o pedido no WhatsApp."
              } else {
                "Dica: use \"Enviar Fotos + Resumo\" abaixo para mandar as ${state.cargoPhotoUris.size} imagens junto com o pedido."
              }
              Text(
                text = hintText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }

        if (showActions) {
          Spacer(modifier = Modifier.height(4.dp))

          Button(
            onClick = {
              MediaAndShareHelper.openWhatsApp(
                context = context,
                phoneDigits = state.settings.whatsappNumber,
                message = formattedMessage,
              )
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = WhatsAppGreen,
              contentColor = Color.White,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("send_whatsapp_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_send_whatsapp),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (state.cargoPhotoUris.isNotEmpty()) {
            OutlinedButton(
              onClick = {
                MediaAndShareHelper.shareOrderWithPhotos(
                  context = context,
                  photoUriStrings = state.cargoPhotoUris,
                  message = formattedMessage,
                )
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("share_with_photo_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (state.cargoPhotoUris.size == 1) {
                  stringResource(R.string.action_share_with_photo)
                } else {
                  "Enviar ${state.cargoPhotoUris.size} Fotos + Resumo"
                },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                MediaAndShareHelper.copyToClipboard(context, formattedMessage)
                Toast.makeText(context, "Resumo copiado!", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("copy_summary_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_copy_summary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            TextButton(
              onClick = onResetQuote,
              modifier = Modifier
                .height(48.dp)
                .testTag("reset_quote_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(stringResource(R.string.action_new_quote))
            }
          }

          // Expandable WhatsApp text preview
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { showMessagePreview = !showMessagePreview }
              .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Visualizar mensagem do WhatsApp",
              style = MaterialTheme.typography.labelMedium,
              color = NavyPrimary,
            )
            Icon(
              imageVector = if (showMessagePreview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
              contentDescription = null,
              tint = NavyPrimary,
              modifier = Modifier.size(20.dp),
            )
          }

          AnimatedVisibility(visible = showMessagePreview) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = formattedMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SummaryMetaRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = "$label:",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(74.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun SummaryPriceRow(
  label: String,
  value: String,
  emphasized: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = if (emphasized) {
        MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
      } else {
        MaterialTheme.typography.bodySmall
      },
      color = if (emphasized) {
        MaterialTheme.colorScheme.onSurface
      } else {
        MaterialTheme.colorScheme.onSurfaceVariant
      },
      modifier = Modifier.weight(1f),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
      ),
      color = if (emphasized) {
        MaterialTheme.colorScheme.secondary
      } else {
        MaterialTheme.colorScheme.onSurface
      },
    )
  }
}
