package com.android.bookyourride.ui.bookingsummary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
fun BookingSummaryScreen(
    navController: NavController,
    viewModel: BookingSummaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val handleBack = {
        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.set("reset_home_screen", true)
        navController.popBackStack()
    }

    BackHandler {
        handleBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { handleBack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            uiState.bookingSummary?.let {
                BookingSummaryScreenContent(
                    booking = uiState,
                    onHistoryClick = { navController.navigate("history") },
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
fun BookingSummaryScreenContent(
    booking: BookingSummaryUiState,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        LocationDetail(
            label = stringResource(R.string.summary_label_a),
            location = booking.bookingSummary?.locationA,
            modifier = Modifier.padding(
                top = AppTheme.dimens.spacingMedium,
                start = AppTheme.dimens.spacingMedium,
                end = AppTheme.dimens.spacingMedium
            )
        )
        Spacer(modifier = Modifier.height(AppTheme.dimens.spacingMedium))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(AppTheme.dimens.spacingMedium))
        LocationDetail(
            label = stringResource(R.string.summary_label_b),
            location = booking.bookingSummary?.locationB,
            modifier = Modifier.padding(horizontal = AppTheme.dimens.spacingMedium)
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppTheme.dimens.spacingMedium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.summary_price),
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.dimens.fontSizeTitle,
                lineHeight = AppTheme.dimens.lineHeightTitle
            )
            Text(
                text = booking.bookingSummary?.price?.toString() ?: "0",
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.dimens.fontSizeTitle,
                lineHeight = AppTheme.dimens.lineHeightTitle
            )
        }
        Spacer(modifier = Modifier.height(AppTheme.dimens.spacingMedium))
        Button(
            onClick = onHistoryClick,
            modifier = Modifier
                .padding(
                    start = AppTheme.dimens.spacingMedium,
                    end = AppTheme.dimens.spacingMedium,
                    bottom = AppTheme.dimens.spacingLarge
                )
                .fillMaxWidth()
                .height(AppTheme.dimens.buttonHeightDefault),
            shape = RoundedCornerShape(AppTheme.dimens.cornerRadiusDefault),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC400))
        ) {
            Text(
                text = stringResource(R.string.summary_history),
                color = Color.Black,
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.dimens.fontSizeTitle,
                lineHeight = AppTheme.dimens.lineHeightTitle
            )
        }
    }
}

@Composable
fun LocationDetail(
    label: String,
    location: BookingSummaryLocationUiModel?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontFamily = pretendard,
            fontWeight = FontWeight.Bold,
            fontSize = AppTheme.dimens.fontSizeTitleLarge,
            lineHeight = AppTheme.dimens.lineHeightTitleLarge
        )
        Spacer(modifier = Modifier.width(AppTheme.dimens.spacingMedium))
        Column {
            Text(
                text = location?.displayName ?: stringResource(R.string.summary_na),
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.dimens.fontSizeTitleLarge,
                lineHeight = AppTheme.dimens.lineHeightTitleLarge
            )
            Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.summary_aqi),
                    color = Color(0xFF67696A),
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.dimens.fontSizeHeader,
                    lineHeight = AppTheme.dimens.lineHeightHeader
                )
                Spacer(modifier = Modifier.width(AppTheme.dimens.spacingMedium))
                Text(
                    text = location?.aqi?.toString()
                        ?: stringResource(R.string.summary_aqi_placeholder),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.dimens.fontSizeHeader,
                    lineHeight = AppTheme.dimens.lineHeightHeader
                )
            }
            Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.summary_nickname),
                    color = Color(0xFF67696A),
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.dimens.fontSizeHeader,
                    lineHeight = AppTheme.dimens.lineHeightHeader
                )
                Spacer(modifier = Modifier.width(AppTheme.dimens.spacingMedium))
                Text(
                    text = location?.nickname ?: stringResource(R.string.summary_na),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.dimens.fontSizeHeader,
                    lineHeight = AppTheme.dimens.lineHeightHeader
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookingSummaryScreenPreview() {
    BookYourRideTheme {
        val locationA = BookingSummaryLocationUiModel(
            displayName = "Seoul A Location",
            aqi = 30,
            nickname = null
        )
        val locationB = BookingSummaryLocationUiModel(
            displayName = "Seoul B Location",
            aqi = 40,
            nickname = "Home"
        )
        val summary =
            BookingSummaryUiModel(locationA = locationA, locationB = locationB, price = 10000)
        val uiState = BookingSummaryUiState(bookingSummary = summary, isLoading = false)

        BookingSummaryScreenContent(
            booking = uiState,
            onHistoryClick = {}
        )
    }
}
