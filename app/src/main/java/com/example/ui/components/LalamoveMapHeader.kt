package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.FreightPricingCalculator
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LalaOrange

@Composable
fun LalamoveMapHeader(
  totalKm: Double,
  pricePerKm: Double,
  stopCount: Int,
  hasRouteEntered: Boolean,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_city_map_bg)
  } else {
    null
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(178.dp),
  ) {
    // Minimalist crisp city map backdrop
    AsyncImage(
      model = R.drawable.img_city_map_bg,
      contentDescription = "Mapa ilustrativo da rota Jaebenezer",
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Subtle soft bottom fade so the floating white route sheet pops seamlessly
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.25f),
            0.65f to Color.Transparent,
            1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
          )
        ),
    )

    // Drawn stylized route curve linking Base -> Pickup -> Stops -> Delivery
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val basePt = Offset(w * 0.14f, h * 0.72f)
      val pickupPt = Offset(w * 0.36f, h * 0.48f)
      val deliveryPt = Offset(w * 0.82f, h * 0.56f)

      // Base -> Pickup subtle dashed leg
      val leg1Path = Path().apply {
        moveTo(basePt.x, basePt.y)
        quadraticTo(w * 0.22f, h * 0.42f, pickupPt.x, pickupPt.y)
      }
      drawPath(
        path = leg1Path,
        color = InkPrimary.copy(alpha = 0.45f),
        style = Stroke(
          width = 5f,
          cap = StrokeCap.Round,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
        ),
      )

      // Pickup -> Delivery vibrant Lalamove orange arc
      val leg2Path = Path().apply {
        moveTo(pickupPt.x, pickupPt.y)
        cubicTo(
          w * 0.52f, h * 0.24f,
          w * 0.68f, h * 0.78f,
          deliveryPt.x, deliveryPt.y,
        )
      }
      drawPath(
        path = leg2Path,
        color = LalaOrange.copy(alpha = if (hasRouteEntered) 0.95f else 0.75f),
        style = Stroke(
          width = 8f,
          cap = StrokeCap.Round,
        ),
      )

      // Base node
      drawCircle(color = Color.White, radius = 10f, center = basePt)
      drawCircle(color = InkPrimary, radius = 6f, center = basePt)

      // Pickup glowing orange node
      drawCircle(color = LalaOrange.copy(alpha = 0.22f), radius = 24f, center = pickupPt)
      drawCircle(color = Color.White, radius = 14f, center = pickupPt)
      drawCircle(color = LalaOrange, radius = 9f, center = pickupPt)

      // Intermediate stops along the curve (if any)
      if (stopCount > 0) {
        val stopPositions = when (stopCount) {
          1 -> listOf(Offset(w * 0.59f, h * 0.50f))
          2 -> listOf(Offset(w * 0.51f, h * 0.44f), Offset(w * 0.66f, h * 0.58f))
          else -> listOf(
            Offset(w * 0.48f, h * 0.42f),
            Offset(w * 0.59f, h * 0.51f),
            Offset(w * 0.70f, h * 0.59f),
          )
        }
        stopPositions.forEach { pt ->
          drawCircle(color = Color.White, radius = 10f, center = pt)
          drawCircle(color = LalaOrange, radius = 6f, center = pt)
        }
      }

      // Delivery crisp dark node
      drawCircle(color = InkPrimary.copy(alpha = 0.16f), radius = 22f, center = deliveryPt)
      drawCircle(color = Color.White, radius = 13f, center = deliveryPt)
      drawCircle(color = InkPrimary, radius = 8f, center = deliveryPt)
    }

    // Top Floating Brand Pill & Rate Badge (Zero settings gear icon!)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.05f)),
      ) {
        Row(
          modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(LalaOrange),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.LocalShipping,
              contentDescription = stringResource(R.string.cd_brand_logo),
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
          Column {
            Text(
              text = "Jaebenezer",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = InkPrimary,
            )
            Text(
              text = "Belford Roxo • RJ",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF6B7280),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = InkPrimary,
        shadowElevation = 4.dp,
      ) {
        Text(
          text = "${FreightPricingCalculator.formatCurrency(pricePerKm)}/km",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
      }
    }

    // Floating distance chip on map bottom-right
    if (totalKm > 0.0) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, LalaOrange.copy(alpha = 0.35f)),
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(end = 16.dp, bottom = 22.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.NearMe,
            contentDescription = null,
            tint = LalaOrange,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = FreightPricingCalculator.formatKm(totalKm),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = InkPrimary,
          )
        }
      }
    }
  }
}
