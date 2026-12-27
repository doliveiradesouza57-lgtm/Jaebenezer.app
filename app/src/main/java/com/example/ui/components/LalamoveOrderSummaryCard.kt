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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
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
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LalaOrange
import com.example.ui.theme.LalaOrangeSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.util.MediaAndShareHelper

@Composable
fun LalamoveOrderSummaryCard(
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
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Bold Lalamove Header Price Block
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(InkPrimary)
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
                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                contentDescription = null,
                tint = LalaOrange,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "Revisão do Pedido",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = LalaOrange,
            ) {
              Text(
                text = FreightPricingCalculator.formatKm(breakdown.totalKm),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Column {
              Text(
                text = "Total estimado",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
              )
              Text(
                text = FreightPricingCalculator.formatCurrency(breakdown.totalPrice),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                modifier = Modifier.testTag("summary_total_price"),
              )
            }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color.White.copy(alpha = 0.14f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Schedule,
                  contentDescription = null,
                  tint = LalaOrange,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = state.scheduleSummary,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Vehicle & Payment Pills
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SummaryBadgeChip(text = state.selectedVehicle.title, highlighted = true)
          SummaryBadgeChip(text = state.paymentMethod.label, highlighted = false)
          if (state.needsDriverHelper) {
            SummaryBadgeChip(text = "Com ajuda", highlighted = true)
          }
        }

        // Lalamove-style Route Timeline
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          TimelineAddressLine(
            isStart = true,
            label = "Retirada",
            address = state.pickupAddress.ifBlank { "Não informado" },
          )
          state.nonBlankStops.forEachIndexed { idx, stop ->
            TimelineAddressLine(
              isStart = false,
              stopNumber = idx + 1,
              label = "Parada ${idx + 1}",
              address = stop,
            )
          }
          TimelineAddressLine(
            isStart = false,
            isEnd = true,
            label = "Entrega",
            address = state.deliveryAddress.ifBlank { "Não informado" },
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Cargo & Photos
        if (state.cargoDescription.isNotBlank() || state.cargoPhotoUris.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                color = LalaOrange,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // Recipient
        if (state.recipientName.isNotBlank() || state.recipientPhone.isNotBlank()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Destinatário",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = listOf(state.recipientName, state.recipientPhone)
                .filter { it.isNotBlank() }
                .joinToString(" • "),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // Price Breakdown
        CheckoutPriceRow(
          label = "Base → Retirada",
          value = FreightPricingCalculator.formatKm(breakdown.kmBaseToPickup),
        )
        CheckoutPriceRow(
          label = if (state.nonBlankStops.isNotEmpty()) {
            "Percurso (${state.nonBlankStops.size} parada(s))"
          } else {
            "Retirada → Entrega"
          },
          value = FreightPricingCalculator.formatKm(breakdown.kmPickupToDelivery),
        )
        CheckoutPriceRow(
          label = "Distância × ${FreightPricingCalculator.formatCurrency(breakdown.pricePerKm)}/km",
          value = FreightPricingCalculator.formatCurrency(breakdown.rawDistanceCost),
        )
        if (breakdown.minimumFeeApplied) {
          CheckoutPriceRow(
            label = "Ajuste mínimo de saída",
            value = FreightPricingCalculator.formatCurrency(breakdown.distanceSubtotal),
            emphasized = true,
          )
        }
        CheckoutPriceRow(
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
            color = LalaOrangeSoft,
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
                tint = LalaOrange,
                modifier = Modifier.size(18.dp),
              )
              val hintText = if (state.cargoPhotoUris.size == 1) {
                "Use \"Enviar Foto + Resumo\" abaixo para mandar a imagem junto no WhatsApp."
              } else {
                "Use \"Enviar ${state.cargoPhotoUris.size} Fotos + Resumo\" para mandar tudo junto."
              }
              Text(
                text = hintText,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7A2800),
              )
            }
          }
        }

        if (showActions) {
          Spacer(modifier = Modifier.height(2.dp))

          Button(
            onClick = {
              MediaAndShareHelper.openWhatsApp(
                context = context,
                phoneDigits = state.settings.whatsappNumber,
                message = formattedMessage,
              )
            },
            shape = RoundedCornerShape(999.dp),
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
              shape = RoundedCornerShape(999.dp),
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
              shape = RoundedCornerShape(999.dp),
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
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = LalaOrange,
            )
            Icon(
              imageVector = if (showMessagePreview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
              contentDescription = null,
              tint = LalaOrange,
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
private fun SummaryBadgeChip(text: String, highlighted: Boolean) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = if (highlighted) LalaOrangeSoft else MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = if (highlighted) LalaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun TimelineAddressLine(
  isStart: Boolean,
  label: String,
  address: String,
  isEnd: Boolean = false,
  stopNumber: Int = 0,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      modifier = Modifier
        .width(20.dp)
        .padding(top = 3.dp),
      contentAlignment = Alignment.Center,
    ) {
      when {
        isStart -> Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(LalaOrange),
        )
        isEnd -> Icon(
          imageVector = Icons.Filled.LocationOn,
          contentDescription = null,
          tint = InkPrimary,
          modifier = Modifier.size(18.dp),
        )
        else -> Box(
          modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(LalaOrangeSoft),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "$stopNumber",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = LalaOrange,
          )
        }
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = address,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CheckoutPriceRow(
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
      color = if (emphasized) LalaOrange else MaterialTheme.colorScheme.onSurface,
    )
  }
}
