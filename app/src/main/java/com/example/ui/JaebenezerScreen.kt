package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.BookingTab
import com.example.domain.FreightPricingCalculator
import com.example.domain.FreightQuoteState
import com.example.ui.components.LalamoveDetailsSection
import com.example.ui.components.LalamoveExtrasSection
import com.example.ui.components.LalamoveMapHeader
import com.example.ui.components.LalamoveOrderSummaryCard
import com.example.ui.components.LalamoveRouteCard
import com.example.ui.components.LalamoveVehicleSection
import com.example.ui.theme.LalaOrange
import com.example.ui.theme.LalaOrangeSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JaebenezerScreen(
  viewModel: FreightQuoteViewModel,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val autocompleteState by viewModel.autocompleteState.collectAsStateWithLifecycle()
  val formattedMessage = viewModel.buildWhatsAppMessage()
  var showBreakdownSheet by remember { mutableStateOf(false) }

  BackHandler(enabled = state.currentTab != BookingTab.ORDER) {
    viewModel.selectTab(BookingTab.ORDER)
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < 840.dp) {
          Column(modifier = Modifier.fillMaxWidth()) {
            if (state.currentTab != BookingTab.SUMMARY) {
              LalamoveCheckoutDock(
                state = state,
                onShowBreakdown = { showBreakdownSheet = true },
                onContinue = viewModel::continueFromCurrentTab,
              )
            }
            LalamoveBottomNav(
              currentTab = state.currentTab,
              onSelectTab = viewModel::selectTab,
            )
          }
        }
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

      LaunchedEffect(state.currentTab) {
        scrollState.animateScrollTo(0)
      }

      if (isWideScreen) {
        Row(
          modifier = Modifier.fillMaxSize(),
        ) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Spacer(modifier = Modifier.height(16.dp))
            BookingTab.entries.forEach { tab ->
              val selected = state.currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = LalaOrange,
                  selectedTextColor = LalaOrange,
                  indicatorColor = LalaOrangeSoft,
                ),
              )
            }
          }

          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
          ) {
            Column(
              modifier = Modifier
                .weight(1.25f)
                .verticalScroll(scrollState),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              state.validationMessage?.let { msg ->
                ValidationErrorBanner(msg)
              }

              when (state.currentTab) {
                BookingTab.ORDER -> {
                  LalamoveOrderContent(
                    state = state,
                    autocompleteState = autocompleteState,
                    viewModel = viewModel,
                  )
                }
                BookingTab.DETAILS -> {
                  LalamoveDetailsHeader()
                  LalamoveDetailsSection(
                    state = state,
                    onDescriptionChange = viewModel::updateCargoDescription,
                    onPhotosAdded = viewModel::addCargoPhotos,
                    onPhotoRemoved = viewModel::removeCargoPhoto,
                    onToggleTag = viewModel::toggleHandlingTag,
                    onHandlingNotesChange = viewModel::updateHandlingNotes,
                    onRecipientNameChange = viewModel::updateRecipientName,
                    onRecipientPhoneChange = viewModel::updateRecipientPhone,
                    onClientNotesChange = viewModel::updateClientNotes,
                  )
                }
                BookingTab.SUMMARY -> {
                  LalamoveOrderContent(
                    state = state,
                    autocompleteState = autocompleteState,
                    viewModel = viewModel,
                  )
                }
              }
              Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
              modifier = Modifier
                .weight(0.9f)
                .verticalScroll(rememberScrollState()),
            ) {
              LalamoveOrderSummaryCard(
                state = state,
                formattedMessage = formattedMessage,
                showActions = true,
                onResetQuote = viewModel::resetQuote,
              )
            }
          }
        }
      } else {
        // Mobile-first Lalamove single-column experience
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          AnimatedContent(
            targetState = state.currentTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "lalamove_tab_transition",
          ) { tab ->
            Column(
              modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              when (tab) {
                BookingTab.ORDER -> {
                  LalamoveOrderContent(
                    state = state,
                    autocompleteState = autocompleteState,
                    viewModel = viewModel,
                    validationMessage = state.validationMessage,
                  )
                }
                BookingTab.DETAILS -> {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                  ) {
                    LalamoveDetailsHeader()
                    state.validationMessage?.let { ValidationErrorBanner(it) }
                    LalamoveDetailsSection(
                      state = state,
                      onDescriptionChange = viewModel::updateCargoDescription,
                      onPhotosAdded = viewModel::addCargoPhotos,
                      onPhotoRemoved = viewModel::removeCargoPhoto,
                      onToggleTag = viewModel::toggleHandlingTag,
                      onHandlingNotesChange = viewModel::updateHandlingNotes,
                      onRecipientNameChange = viewModel::updateRecipientName,
                      onRecipientPhoneChange = viewModel::updateRecipientPhone,
                      onClientNotesChange = viewModel::updateClientNotes,
                    )
                  }
                }
                BookingTab.SUMMARY -> {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Text(
                      text = "Finalizar pedido",
                      style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Text(
                      text = "Confira os valores e envie direto no WhatsApp da Jaebenezer.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LalamoveOrderSummaryCard(
                      state = state,
                      formattedMessage = formattedMessage,
                      showActions = true,
                      onResetQuote = viewModel::resetQuote,
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(16.dp))
            }
          }
        }
      }
    }
  }

  if (showBreakdownSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val breakdown = state.breakdown
    ModalBottomSheet(
      onDismissRequest = { showBreakdownSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Detalhes da tarifa",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        BreakdownLine("Base → Retirada", FreightPricingCalculator.formatKm(breakdown.kmBaseToPickup))
        BreakdownLine(
          if (state.nonBlankStops.isNotEmpty()) "Retirada → Paradas → Entrega" else "Retirada → Entrega",
          FreightPricingCalculator.formatKm(breakdown.kmPickupToDelivery),
        )
        BreakdownLine(
          "Distância total × ${FreightPricingCalculator.formatCurrency(breakdown.pricePerKm)}/km",
          FreightPricingCalculator.formatCurrency(breakdown.rawDistanceCost),
        )
        if (state.needsDriverHelper) {
          BreakdownLine(
            "Ajuda do motorista",
            "+ ${FreightPricingCalculator.formatCurrency(breakdown.driverHelperFee)}",
          )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Total estimado",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = FreightPricingCalculator.formatCurrency(breakdown.totalPrice),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = LalaOrange,
          )
        }
      }
    }
  }
}

@Composable
private fun LalamoveOrderContent(
  state: FreightQuoteState,
  autocompleteState: AddressAutocompleteState,
  viewModel: FreightQuoteViewModel,
  validationMessage: String? = null,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    // Full-bleed crisp map canvas header
    LalamoveMapHeader(
      totalKm = state.breakdown.totalKm,
      pricePerKm = state.settings.pricePerKm,
      stopCount = state.nonBlankStops.size,
      hasRouteEntered = state.isRouteValid,
    )

    // Overlapping floating white booking sheet (signature Lalamove layer)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .offset(y = (-22).dp)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      validationMessage?.let { ValidationErrorBanner(it) }

      LalamoveRouteCard(
        state = state,
        onPickupChange = viewModel::updatePickupAddress,
        onDeliveryChange = viewModel::updateDeliveryAddress,
        onAddStop = viewModel::addStop,
        onUpdateStop = viewModel::updateStop,
        onRemoveStop = viewModel::removeStop,
        onSwapAddresses = viewModel::swapPickupAndDelivery,
        onCalculateRoute = viewModel::calculateRouteAutomatically,
        onKmBaseToPickupChange = viewModel::updateKmBaseToPickup,
        onKmPickupToDeliveryChange = viewModel::updateKmPickupToDelivery,
        onSetImmediate = viewModel::setImmediateSchedule,
        onSetScheduled = viewModel::setScheduledDateTime,
        autocompleteState = autocompleteState,
        onSuggestionSelected = viewModel::onSuggestionSelected,
        onDismissSuggestions = viewModel::dismissSuggestions,
      )

      LalamoveVehicleSection(
        state = state,
        onSelectVehicle = viewModel::selectVehicle,
      )

      LalamoveExtrasSection(
        state = state,
        onToggleHelper = viewModel::setNeedsDriverHelper,
        onOpenDetailsTab = { viewModel.selectTab(BookingTab.DETAILS) },
        onSelectPayment = viewModel::selectPaymentMethod,
      )
    }
  }
}

@Composable
private fun LalamoveDetailsHeader() {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = "Detalhes da carga",
      style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
    )
    Text(
      text = "Adicione descrição, fotos, cuidados e dados de quem vai receber.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun LalamoveCheckoutDock(
  state: FreightQuoteState,
  onShowBreakdown: () -> Unit,
  onContinue: () -> Unit,
) {
  val breakdown = state.breakdown

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 8.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .clickable(onClick = onShowBreakdown)
          .padding(vertical = 2.dp)
          .testTag("checkout_dock_breakdown_trigger"),
      ) {
        Text(
          text = "${FreightPricingCalculator.formatKm(breakdown.totalKm)} • Ver detalhes",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = FreightPricingCalculator.formatCurrency(breakdown.totalPrice),
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("bottom_bar_total_price"),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Button(
        onClick = onContinue,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = LalaOrange,
          contentColor = Color.White,
        ),
        modifier = Modifier
          .height(50.dp)
          .testTag("step_next_button"),
      ) {
        Text(
          text = if (state.currentTab == BookingTab.DETAILS) "Revisar" else "Continuar",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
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

@Composable
private fun LalamoveBottomNav(
  currentTab: BookingTab,
  onSelectTab: (BookingTab) -> Unit,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    windowInsets = NavigationBarDefaults.windowInsets,
  ) {
    BookingTab.entries.forEach { tab ->
      val selected = currentTab == tab
      NavigationBarItem(
        selected = selected,
        onClick = { onSelectTab(tab) },
        icon = {
          Icon(
            imageVector = tabIcon(tab, selected),
            contentDescription = tab.label,
          )
        },
        label = {
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = LalaOrange,
          selectedTextColor = LalaOrange,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          indicatorColor = LalaOrangeSoft,
        ),
        modifier = Modifier.testTag("bottom_tab_${tab.name.lowercase()}"),
      )
    }
  }
}

private fun tabIcon(tab: BookingTab, selected: Boolean) = when (tab) {
  BookingTab.ORDER -> if (selected) Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping
  BookingTab.DETAILS -> if (selected) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
  BookingTab.SUMMARY -> Icons.AutoMirrored.Filled.ReceiptLong
}

@Composable
private fun BreakdownLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
    )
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
