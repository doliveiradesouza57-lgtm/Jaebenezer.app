package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.NavyDeep

@Composable
fun HelperStepSection(
  state: FreightQuoteState,
  onSelectHelper: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val helperFeeText = FreightPricingCalculator.formatCurrency(state.settings.driverHelperFee)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    SectionCard(
      icon = Icons.Filled.Groups,
      title = "3. Serviço Adicional",
      subtitle = "Escolha se deseja contar com o apoio do motorista na carga e descarga.",
      iconTint = MaterialTheme.colorScheme.secondary,
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Você precisará da ajuda do motorista para carregar e descarregar a carga?",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(14.dp),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Opção SIM
      HelperOptionCard(
        selected = state.needsDriverHelper,
        title = "Sim, preciso da ajuda do motorista",
        description = "O motorista auxilia a carregar no endereço de retirada e descarregar no destino.",
        badgeText = "+ $helperFeeText",
        isHighlighted = true,
        icon = Icons.Filled.CheckCircle,
        onClick = { onSelectHelper(true) },
        modifier = Modifier.testTag("helper_option_yes"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Opção NÃO
      HelperOptionCard(
        selected = !state.needsDriverHelper,
        title = "Não preciso de ajuda",
        description = "O motorista apenas transporta a carga. Carregamento e descarga por conta do cliente.",
        badgeText = "Sem custo extra",
        isHighlighted = false,
        icon = Icons.Filled.DoNotDisturbOn,
        onClick = { onSelectHelper(false) },
        modifier = Modifier.testTag("helper_option_no"),
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Prévia instantânea do impacto no total
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Valor estimado atualizado",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = if (state.needsDriverHelper) {
                "Inclui taxa fixa de $helperFeeText"
              } else {
                "Apenas deslocamento (${FreightPricingCalculator.formatKm(state.breakdown.totalKm)})"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = FreightPricingCalculator.formatCurrency(state.breakdown.totalPrice),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun HelperOptionCard(
  selected: Boolean,
  title: String,
  description: String,
  badgeText: String,
  isHighlighted: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor by animateColorAsState(
    targetValue = when {
      selected && isHighlighted -> AmberAccent
      selected -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.outlineVariant
    },
    label = "helper_border",
  )

  val containerColor by animateColorAsState(
    targetValue = when {
      selected && isHighlighted -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
      selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
      else -> MaterialTheme.colorScheme.surface
    },
    label = "helper_bg",
  )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(28.dp)
          .clip(CircleShape)
          .background(
            when {
              selected && isHighlighted -> AmberAccent
              selected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.surfaceVariant
            }
          ),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = if (isHighlighted) NavyDeep else Color.White,
            modifier = Modifier.size(16.dp),
          )
        } else {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = if (isHighlighted) {
            AmberAccent
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isHighlighted) NavyDeep else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
