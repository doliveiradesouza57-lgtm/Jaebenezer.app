package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.FreightPricingCalculator
import com.example.domain.QuoteStep
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary

@Composable
fun JaebenezerHeroHeader(
  pricePerKm: Double,
  driverHelperFee: Double,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_hero_banner)
  } else {
    null
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = NavyDeep,
    shadowElevation = 4.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(174.dp),
    ) {
      AsyncImage(
        model = R.drawable.img_hero_banner,
        contentDescription = stringResource(R.string.cd_hero_banner),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // Smooth navy scrim from left to right so brand & headline stay ultra-crisp
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              0.0f to NavyDeep.copy(alpha = 0.96f),
              0.55f to NavyPrimary.copy(alpha = 0.88f),
              1.0f to NavyPrimary.copy(alpha = 0.35f),
            )
          ),
      )

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(AmberAccent),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.LocalShipping,
                contentDescription = stringResource(R.string.cd_brand_logo),
                tint = NavyDeep,
                modifier = Modifier.size(22.dp),
              )
            }
            Column {
              Text(
                text = "Jaebenezer",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
              )
              Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = AmberAccent,
              )
            }
          }

          IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.14f))
              .testTag("open_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = stringResource(R.string.cd_settings),
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.hero_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            HeaderRatePill(
              text = "${FreightPricingCalculator.formatCurrency(pricePerKm)}/km",
              highlighted = true,
            )
            HeaderRatePill(
              text = "Ajuda: +${FreightPricingCalculator.formatCurrency(driverHelperFee)}",
              highlighted = false,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeaderRatePill(text: String, highlighted: Boolean) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = if (highlighted) AmberAccent else Color.White.copy(alpha = 0.16f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = if (highlighted) NavyDeep else Color.White,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun QuoteStepIndicator(
  currentStep: QuoteStep,
  isCargoComplete: Boolean,
  isRouteComplete: Boolean,
  onStepSelected: (QuoteStep) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      QuoteStep.entries.forEach { step ->
        val isActive = step == currentStep
        val isCompleted = when (step) {
          QuoteStep.CARGO -> isCargoComplete && step.index < currentStep.index
          QuoteStep.ROUTE -> isRouteComplete && step.index < currentStep.index
          QuoteStep.HELPER -> step.index < currentStep.index
          QuoteStep.SUMMARY -> false
        }

        val bgColor by animateColorAsState(
          targetValue = when {
            isActive -> MaterialTheme.colorScheme.primary
            isCompleted -> AmberAccent.copy(alpha = 0.22f)
            else -> Color.Transparent
          },
          label = "step_bg",
        )
        val badgeColor by animateColorAsState(
          targetValue = when {
            isActive -> AmberAccent
            isCompleted -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.surfaceVariant
          },
          label = "step_badge",
        )

        Row(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable { onStepSelected(step) }
            .padding(horizontal = 4.dp, vertical = 13.dp)
            .testTag("step_tab_${step.name.lowercase()}"),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(badgeColor)
              .then(
                if (!isActive && !isCompleted) {
                  Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                } else {
                  Modifier
                }
              ),
            contentAlignment = Alignment.Center,
          ) {
            if (isCompleted) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(13.dp),
              )
            } else {
              Text(
                text = "${step.index + 1}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isActive) NavyDeep else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = step.label,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            ),
            color = when {
              isActive -> MaterialTheme.colorScheme.onPrimary
              isCompleted -> MaterialTheme.colorScheme.onSurface
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
