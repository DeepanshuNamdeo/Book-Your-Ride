package com.android.bookyourride.ui.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.android.bookyourride.R
import com.android.bookyourride.navigation.NavigationEvent
import com.android.bookyourride.ui.theme.AppTheme
import com.android.bookyourride.ui.theme.BookYourRideTheme
import com.android.bookyourride.ui.theme.pretendard
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val shouldReset by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getLiveData<Boolean>("reset_home_screen")
        ?.observeAsState(initial = false) ?: remember { mutableStateOf(false) }

    LaunchedEffect(shouldReset) {
        if (shouldReset) {
            viewModel.resetState()
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("reset_home_screen", false)
        }
    }


    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            viewModel.onPermissionResult(isGranted)
        }
    )

    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is NavigationEvent.ToNicknameScreen -> {
                    navController.navigate("nickname/${event.labelType}/${event.locationId}")
                }

                is NavigationEvent.ToBookingSummaryScreen -> {
                    navController.navigate("bookingSummary/${event.bookingId}")
                }
            }
        }
    }

    HomeScreenContent(
        uiState = uiState,
        onLabelClicked = { viewModel.onLabelClicked(it) },
        onButtonClicked = { viewModel.onButtonClicked() },
        onCameraIdle = { viewModel.onCameraIdle(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onLabelClicked: (LabelType) -> Unit,
    onButtonClicked: () -> Unit,
    onCameraIdle: (LatLng) -> Unit
) {
    val mapUiSettings = remember { MapUiSettings(zoomControlsEnabled = false) }
    val mapProperties = MapProperties(isMyLocationEnabled = uiState.isMyLocationEnabled)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(uiState.currentLatLng, 15f)
    }

    var initialAnimationDone by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.startPosition) {
        if (uiState.startPosition != null && !initialAnimationDone) {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(uiState.startPosition, 15f),
                durationMs = 1000
            )
            initialAnimationDone = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = AppTheme.dimens.spacingMedium)
                    ) {
                        Text(
                            text = stringResource(R.string.home_aqi_label),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = pretendard,
                            fontWeight = FontWeight.Bold,
                            fontSize = AppTheme.dimens.fontSizeTitle,
                            lineHeight = AppTheme.dimens.lineHeightTitle,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.width(AppTheme.dimens.spacingMedium))
                        Text(
                            text = uiState.aqi?.toString() ?: stringResource(R.string.home_aqi_placeholder),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = pretendard,
                            fontWeight = FontWeight.Bold,
                            fontSize = AppTheme.dimens.fontSizeTitle,
                            lineHeight = AppTheme.dimens.lineHeightTitle,
                            textAlign = TextAlign.Center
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
            Box(modifier = Modifier.weight(1f)) {
                LaunchedEffect(cameraPositionState.isMoving) {
                    if (!cameraPositionState.isMoving) {
                        onCameraIdle(cameraPositionState.position.target)
                    }
                }

                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    uiSettings = mapUiSettings,
                    properties = mapProperties
                )

                Image(
                    modifier = Modifier.align(Alignment.Center),
                    painter = painterResource(id = R.drawable.ic_marker_pin),
                    contentDescription = "Marker",
                )
            }


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(AppTheme.dimens.spacingMedium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(0.67f)) {
                        LocationLabel(
                            label = stringResource(R.string.home_label_a),
                            text = uiState.locationA?.displayName ?: stringResource(R.string.home_starting_point_placeholder)
                        ) {
                            onLabelClicked(LabelType.A)
                        }
                        Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
                        LocationLabel(
                            label = stringResource(R.string.home_label_b),
                            text = uiState.locationB?.displayName ?: stringResource(R.string.home_destination_placeholder)
                        ) {
                            onLabelClicked(LabelType.B)
                        }
                    }

                    Spacer(modifier = Modifier.width(AppTheme.dimens.spacingMedium))

                    Button(
                        onClick = { onButtonClicked() },
                        modifier = Modifier
                            .width(AppTheme.dimens.buttonWidthSmall)
                            .height(AppTheme.dimens.buttonHeightLarge),
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(AppTheme.dimens.cornerRadiusDefault),
                        colors = ButtonDefaults.buttonColors() // Uses primary (Yellow) and onPrimary (Black) automatically
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text(
                                text = when (uiState.stage) {
                                    SelectionStage.SelectingA -> stringResource(R.string.home_set_a)
                                    SelectionStage.SelectingB -> stringResource(R.string.home_set_b)
                                    SelectionStage.ReadyToBook -> stringResource(R.string.home_book)
                                },
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontFamily = pretendard,
                                fontWeight = FontWeight.Bold,
                                fontSize = AppTheme.dimens.fontSizeTitle,
                                lineHeight = AppTheme.dimens.lineHeightTitle,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationLabel(label: String, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppTheme.dimens.locationLabelHeight)
            .clip(RoundedCornerShape(AppTheme.dimens.cornerRadiusDefault))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = AppTheme.dimens.spacingSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_label_format, label),
            fontFamily = pretendard,
            fontWeight = FontWeight.Bold,
            fontSize = AppTheme.dimens.fontSizeTitle,
            lineHeight = AppTheme.dimens.lineHeightTitle,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = text,
            fontFamily = pretendard,
            fontWeight = FontWeight.Bold,
            fontSize = AppTheme.dimens.fontSizeTitle,
            lineHeight = AppTheme.dimens.lineHeightTitle,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    BookYourRideTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                stage = SelectionStage.ReadyToBook,
                locationA = HomeUiModel(1, "Starting Point", 25, false),
                locationB = HomeUiModel(2, "Destination", 30, false),
                aqi = 25
            ),
            onLabelClicked = {},
            onButtonClicked = {},
            onCameraIdle = {}
        )
    }
}
