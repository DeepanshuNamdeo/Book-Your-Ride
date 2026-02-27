package com.android.bookyourride.ui.nickname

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.android.bookyourride.R
import com.android.bookyourride.ui.home.LabelType
import com.android.bookyourride.ui.theme.AppTheme
import com.android.bookyourride.ui.theme.BookYourRideTheme
import com.android.bookyourride.ui.theme.pretendard

@Composable
fun NicknameScreen(
    navController: NavController,
    viewModel: NicknameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        uiState.location?.let { location ->
            NicknameScreenContent(
                labelType = viewModel.getLabelType(),
                locationData = location,
                onConfirm = {
                    viewModel.onConfirmClicked(it)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NicknameScreenContent(
    labelType: LabelType,
    locationData: NicknameScreenUiModel,
    onConfirm: (String) -> Unit,
    onBack: () -> Unit
) {
    var nickname by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(AppTheme.dimens.spacingMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = stringResource(if (labelType == LabelType.A) R.string.nickname_label_a else R.string.nickname_label_b),
                    fontFamily = pretendard,
                    fontWeight = FontWeight.Bold,
                    lineHeight = AppTheme.dimens.lineHeightTitleLarge,
                    fontSize = AppTheme.dimens.fontSizeTitleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(AppTheme.dimens.spacingMedium))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = locationData.displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = AppTheme.dimens.fontSizeTitleLarge,
                        lineHeight = AppTheme.dimens.lineHeightTitleLarge,
                        fontFamily = pretendard,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(AppTheme.dimens.spacingSmall))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            modifier = Modifier.weight(0.5f),
                            text = stringResource(R.string.nickname_aqi_label),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = AppTheme.dimens.fontSizeHeader,
                            lineHeight = AppTheme.dimens.lineHeightHeader,
                            fontFamily = pretendard
                        )
                        Text(
                            modifier = Modifier.weight(0.5f),
                            text = locationData.aqi?.toString() ?: stringResource(R.string.nickname_aqi_placeholder),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = AppTheme.dimens.fontSizeHeader,
                            lineHeight = AppTheme.dimens.lineHeightHeader,
                            fontFamily = pretendard
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppTheme.dimens.locationLabelHeight),
                textStyle = TextStyle(
                    fontFamily = pretendard,
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.dimens.fontSizeTitle,
                    lineHeight = AppTheme.dimens.lineHeightTitle
                ),
                placeholder = {
                    Text(
                        text = stringResource(R.string.nickname_text_field_placeholder),
                        fontWeight = FontWeight.Bold,
                        fontSize = AppTheme.dimens.fontSizeTitle,
                        lineHeight = AppTheme.dimens.lineHeightTitle,
                        fontFamily = pretendard,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                shape = RoundedCornerShape(AppTheme.dimens.cornerRadiusDefault),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(AppTheme.dimens.spacingMedium))

            Button(
                onClick = { onConfirm(nickname) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppTheme.dimens.buttonHeightDefault),
                shape = RoundedCornerShape(AppTheme.dimens.cornerRadiusDefault),
                colors = ButtonDefaults.buttonColors() // Uses primary (Yellow)
            ) {
                Text(
                    text = stringResource(R.string.nickname_confirm_button),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontFamily = pretendard,
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.dimens.fontSizeTitle
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NicknameScreenPreview() {
    BookYourRideTheme {
        NicknameScreenContent(
            labelType = LabelType.A,
            locationData = NicknameScreenUiModel("Seoul Station", 35),
            onConfirm = {},
            onBack = {}
        )
    }
}
