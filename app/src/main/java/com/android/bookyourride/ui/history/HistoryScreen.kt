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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.android.bookyourride.R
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
                        Icon(imageVector = Icons.Default.Home, contentDescription = "Home")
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.5f)
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.history_total_count),
                        color = Color(0xFF7C7E80),
                        fontSize = 18.sp,
                        fontFamily = pretendard,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.totalCount.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = pretendard,
                        color = Color.Black,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.Center
                    )
                }
                Column(
                    modifier = Modifier.weight(0.5f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.history_total_price),
                        color = Color(0xFF7C7E80),
                        fontSize = 18.sp,
                        fontFamily = pretendard,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.totalPrice.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = pretendard,
                        color = Color.Black,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            HorizontalDivider(thickness = 8.dp, color = Color(0xFFD9DDE0))
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn {
                itemsIndexed(
                    items = uiState.bookings,
                    itemContent = { index: Int, item: HistoryItemUiModel ->
                        HistoryListItem(booking = item)
                        if (index < uiState.bookings.size - 1) {
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFFD9DDE0))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HistoryListItem(booking: HistoryItemUiModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.history_label_a),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                fontFamily = pretendard,
                modifier = Modifier.padding(end = 16.dp),
                color = Color.Black,
                lineHeight = 24.sp
            )
            Text(
                text = booking.locationAName,
                fontSize = 18.sp,
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                lineHeight = 24.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.history_label_b),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                fontFamily = pretendard,
                modifier = Modifier.padding(end = 16.dp),
                color = Color.Black,
                lineHeight = 24.sp
            )
            Text(
                text = booking.locationBName,
                fontSize = 18.sp,
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                lineHeight = 24.sp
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
