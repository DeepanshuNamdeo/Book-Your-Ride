package com.android.bookyourride.ui.home

import android.Manifest
import android.util.Log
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.android.bookyourride.R
import com.android.bookyourride.data.models.LocationData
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

    // Handle nickname result
    val nicknameResult by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getLiveData<String>("nickname_result")
        ?.observeAsState() ?: remember { mutableStateOf(null) }

    LaunchedEffect(nicknameResult) {
        nicknameResult?.let {
            viewModel.onNicknameResult(it)
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("nickname_result", null)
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
                    val label = event.labelType
                    val location = if (label == LabelType.A) uiState.locationA else uiState.locationB
                    if (location != null) {
                        navController.navigate("nickname/${label.name}/${location.displayName}/${uiState.aqi ?: 0}")
                    }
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
    uiState: MapUiState,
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
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 16.dp)) {
                        Text(
                            text = "aqi ",
                            color = Color(0xFF67696A),
                            fontFamily = pretendard,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = uiState.aqi?.toString() ?: "--",
                            color = Color.Black,
                            fontFamily = pretendard,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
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
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(0.67f)) {
                        LocationLabel(
                            label = "A",
                            text = uiState.nicknameA ?: uiState.locationA?.displayName ?: "Starting Point"
                        ) {
                            onLabelClicked(LabelType.A)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LocationLabel(
                            label = "B",
                            text = uiState.nicknameB ?: uiState.locationB?.displayName ?: "Destination"
                        ) {
                            onLabelClicked(LabelType.B)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = { onButtonClicked() },
                        modifier = Modifier
                            .width(96.dp)
                            .height(136.dp), // Match the height of two labels + spacer
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC400))
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(color = Color.Black)
                        } else {
                            Text(
                                text = when (uiState.stage) {
                                    SelectionStage.SelectingA -> "Set A"
                                    SelectionStage.SelectingB -> "Set B"
                                    SelectionStage.ReadyToBook -> "Book"
                                },
                                color = Color.Black,
                                fontFamily = pretendard,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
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
            .height(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF2F5F7))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            fontFamily = pretendard,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = text,
            fontFamily = pretendard,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            textAlign = TextAlign.Start
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    BookYourRideTheme {
        HomeScreenContent(
            uiState = MapUiState(
                stage = SelectionStage.ReadyToBook,
                locationA = LocationData(LatLng(1.35, 103.87), "Starting Point"),
                locationB = LocationData(LatLng(1.36, 103.88), "Destination"),
                aqi = 25
            ),
            onLabelClicked = {},
            onButtonClicked = {},
            onCameraIdle = {}
        )
    }
}
