package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.domain.QuoteStep
import com.example.ui.components.CargoStepSection
import com.example.ui.components.HelperStepSection
import com.example.ui.components.JaebenezerHeroHeader
import com.example.ui.components.OrderSummaryCard
import com.example.ui.components.QuoteStepIndicator
import com.example.ui.components.RouteStepSection
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.NavyDeep

@Composable
fun JaebenezerScreen(
  viewModel: FreightQuoteViewModel,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
  val formattedMessage = viewModel.buildWhatsAppMessage()

  // Intercept hardware Back on steps 2..4 to navigate smoothly to previous step
  BackHandler(enabled = state.currentStep != QuoteStep.CARGO) {
    viewModel.previousStep()
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      if (state.currentStep != QuoteStep.SUMMARY) {
        StickyQuoteBottomBar(
          state = state,
          onBack = viewModel::previousStep,
          onNext = viewModel::nextStep,
        )
      }
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding(),
    ) {
      val isWideScreen = maxWidth >= 840.dp
      val scrollState = rememberScrollState()

      LaunchedEffect(state.currentStep) {
        scrollState.animateScrollTo(0)
      }

      if (isWideScreen) {
        // Canonical 2-pane layout for tablets and foldables
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          Column(
            modifier = Modifier
              .weight(1.3f)
              .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            JaebenezerHeroHeader(
              pricePerKm = state.settings.pricePerKm,
              driverHelperFee = state.settings.driverHelperFee,
              onSettingsClick = viewModel::openSettings,
            )

            QuoteStepIndicator(
              currentStep = state.currentStep,
              isCargoComplete = state.isCargoValid,
              isRouteComplete = state.isRouteValid,
              onStepSelected = viewModel::goToStep,
            )

            state.validationMessage?.let { msg ->
              ValidationErrorBanner(msg)
            }

            StepContentHost(
              state = state,
              formattedMessage = formattedMessage,
              viewModel = viewModel,
              isWideLayout = true,
            )

            Spacer(modifier = Modifier.height(16.dp))
          }

          Column(
            modifier = Modifier
              .weight(0.9f)
              .verticalScroll(rememberScrollState()),
          ) {
            OrderSummaryCard(
              state = state,
              formattedMessage = formattedMessage,
              showActions = true,
              onResetQuote = viewModel::resetQuote,
            )
          }
        }
      } else {
        // Mobile-first single column centered nicely on medium screens
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(
            modifier = Modifier
              .widthIn(max = 600.dp)
              .fillMaxWidth()
              .verticalScroll(scrollState)
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            JaebenezerHeroHeader(
              pricePerKm = state.settings.pricePerKm,
              driverHelperFee = state.settings.driverHelperFee,
              onSettingsClick = viewModel::openSettings,
            )

            QuoteStepIndicator(
              currentStep = state.currentStep,
              isCargoComplete = state.isCargoValid,
              isRouteComplete = state.isRouteValid,
              onStepSelected = viewModel::goToStep,
            )

            state.validationMessage?.let { msg ->
              ValidationErrorBanner(msg)
            }

            StepContentHost(
              state = state,
              formattedMessage = formattedMessage,
              viewModel = viewModel,
              isWideLayout = false,
            )

            if (state.currentStep == QuoteStep.SUMMARY) {
              OutlinedButton(
                onClick = viewModel::previousStep,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("summary_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_back))
              }
            }

            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }
    }
  }

  if (isSettingsOpen) {
    SettingsBottomSheet(
      currentSettings = state.settings,
      onDismiss = viewModel::closeSettings,
      onSave = viewModel::saveSettings,
      onRestoreDefaults = viewModel::restoreDefaultSettings,
    )
  }
}

@Composable
private fun StepContentHost(
  state: FreightQuoteState,
  formattedMessage: String,
  viewModel: FreightQuoteViewModel,
  isWideLayout: Boolean,
) {
  AnimatedContent(
    targetState = state.currentStep,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "quote_step_transition",
  ) { step ->
    when (step) {
      QuoteStep.CARGO -> CargoStepSection(
        state = state,
        onDescriptionChange = viewModel::updateCargoDescription,
        onPhotosAdded = viewModel::addCargoPhotos,
        onPhotoRemoved = viewModel::removeCargoPhoto,
        onToggleTag = viewModel::toggleHandlingTag,
        onHandlingNotesChange = viewModel::updateHandlingNotes,
      )
      QuoteStep.ROUTE -> RouteStepSection(
        state = state,
        onPickupChange = viewModel::updatePickupAddress,
        onDeliveryChange = viewModel::updateDeliveryAddress,
        onRecipientNameChange = viewModel::updateRecipientName,
        onRecipientPhoneChange = viewModel::updateRecipientPhone,
        onClientNotesChange = viewModel::updateClientNotes,
        onKmBaseToPickupChange = viewModel::updateKmBaseToPickup,
        onKmPickupToDeliveryChange = viewModel::updateKmPickupToDelivery,
        onCalculateRoute = viewModel::calculateRouteAutomatically,
        onEditBaseAddress = viewModel::openSettings,
      )
      QuoteStep.HELPER -> HelperStepSection(
        state = state,
        onSelectHelper = viewModel::setNeedsDriverHelper,
      )
      QuoteStep.SUMMARY -> {
        if (isWideLayout) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Tudo pronto para enviar!",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              )
              Text(
                text = "Confira o resumo completo no painel ao lado e clique em \"Finalizar Pedido / Enviar pelo WhatsApp\" para falar com a equipe Jaebenezer.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          OrderSummaryCard(
            state = state,
            formattedMessage = formattedMessage,
            showActions = true,
            onResetQuote = viewModel::resetQuote,
          )
        }
      }
    }
  }
}

@Composable
private fun ValidationErrorBanner(message: String) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.ErrorOutline,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onErrorContainer,
      )
    }
  }
}

@Composable
private fun StickyQuoteBottomBar(
  state: FreightQuoteState,
  onBack: () -> Unit,
  onNext: () -> Unit,
) {
  val breakdown = state.breakdown

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 10.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Estimativa • ${FreightPricingCalculator.formatKm(breakdown.totalKm)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = FreightPricingCalculator.formatCurrency(breakdown.totalPrice),
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("bottom_bar_total_price"),
        )
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (state.currentStep != QuoteStep.CARGO) {
          OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .height(48.dp)
              .testTag("step_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.action_back),
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Button(
          onClick = onNext,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = AmberAccent,
            contentColor = NavyDeep,
          ),
          modifier = Modifier
            .height(48.dp)
            .testTag("step_next_button"),
        ) {
          Text(
            text = if (state.currentStep == QuoteStep.HELPER) {
              "Ver Resumo"
            } else {
              stringResource(R.string.action_next)
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
