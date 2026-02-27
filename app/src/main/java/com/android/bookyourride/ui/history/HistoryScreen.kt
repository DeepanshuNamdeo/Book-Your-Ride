package com.android.bookyourride.ui.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.android.bookyourride.R
import com.android.bookyourride.ui.theme.AppTheme
import com.android.bookyourride.ui.theme.BookYourRideTheme
import com.android.bookyourride.ui.theme.pretendard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navigateToHomeAndReset: () -> Unit = {
        navController.getBackStackEntry("home").savedStateHandle["reset_home_screen"] = true
        navController.popBackStack("home", inclusive = false)
    }

    BackHandler {
        navigateToHomeAndReset()
    }

    HistoryScreenContent(
        uiState = uiState,
        onHomeClick = navigateToHomeAndReset
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreenContent(
    uiState: HistoryUiState,
    onHomeClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onHomeClick) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppTheme.dimens.spacingMedium, vertical = AppTheme.dimens.spacingSmall),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(
                    modifier = Modifier.weight(0.5f).padding(bottom = AppTheme.dimens.spacingMedium),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.history_total_count),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = AppTheme.dimens.fontSizeHeader,
                        fontFamily = pretendard,
                        fontWeight = FontWeight.Bold,
                        lineHeight = AppTheme.dimens.lineHeightHeader,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
                    Text(
                        text = uiState.totalCount.toString(),
                        fontSize = AppTheme.dimens.fontSizeTitleLarge,
                        fontWeight = FontWeight.Bold,
                        fontFamily = pretendard,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = AppTheme.dimens.lineHeightTitleLarge,
                        textAlign = TextAlign.Center
                    )
                }
                Column(
                    modifier = Modifier.weight(0.5f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.history_total_price),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = AppTheme.dimens.fontSizeHeader,
                        fontFamily = pretendard,
                        fontWeight = FontWeight.Bold,
                        lineHeight = AppTheme.dimens.lineHeightHeader,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
                    Text(
                        text = uiState.totalPrice.toString(),
                        fontSize = AppTheme.dimens.fontSizeTitleLarge,
                        fontWeight = FontWeight.Bold,
                        fontFamily = pretendard,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = AppTheme.dimens.lineHeightTitleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
            HorizontalDivider(
                thickness = AppTheme.dimens.dividerThicknessLarge,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
            LazyColumn {
                itemsIndexed(uiState.bookings) { index, booking ->
                    HistoryListItem(booking = booking)
                    if (index < uiState.bookings.size - 1) {
                        HorizontalDivider(
                            thickness = AppTheme.dimens.dividerThicknessSmall,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryListItem(booking: HistoryItemUiModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AppTheme.dimens.spacingMedium)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.history_label_a),
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.dimens.fontSizeHeader,
                fontFamily = pretendard,
                modifier = Modifier.padding(end = AppTheme.dimens.spacingMedium),
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = AppTheme.dimens.lineHeightHeader
            )
            Text(
                text = booking.locationAName,
                fontSize = AppTheme.dimens.fontSizeHeader,
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = AppTheme.dimens.lineHeightHeader
            )
        }
        Spacer(modifier = Modifier.height(AppTheme.dimens.spacingMedium))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.history_label_b),
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.dimens.fontSizeHeader,
                fontFamily = pretendard,
                modifier = Modifier.padding(end = AppTheme.dimens.spacingMedium),
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = AppTheme.dimens.lineHeightHeader
            )
            Text(
                text = booking.locationBName,
                fontSize = AppTheme.dimens.fontSizeHeader,
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = AppTheme.dimens.lineHeightHeader
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    val mockBookings = listOf(
        HistoryItemUiModel(
            locationAName = "Seoul City Hall",
            locationBName = "Namsan Tower",
            price = 12000,
            timestamp = 0L
        ),
        HistoryItemUiModel(
            locationAName = "Gyeongbokgung Palace",
            locationBName = "Changdeokgung Palace",
            price = 8000,
            timestamp = 0L
        )
    )
    BookYourRideTheme {
        HistoryScreenContent(
            uiState = HistoryUiState(
                bookings = mockBookings,
                totalCount = mockBookings.size,
                totalPrice = mockBookings.sumOf { it.price }
            ),
            onHomeClick = {}
        )
    }
}
