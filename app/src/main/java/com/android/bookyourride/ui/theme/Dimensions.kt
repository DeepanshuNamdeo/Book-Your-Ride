package com.android.bookyourride.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.bookyourride.R

@Immutable
data class AppDimensions(
    val spacingNone: Dp = 0.dp,
    val spacingExtraSmall: Dp = 4.dp,
    val spacingSmall: Dp = 8.dp,
    val spacingMedium: Dp = 16.dp,
    val spacingLarge: Dp = 24.dp,
    val spacingExtraLarge: Dp = 32.dp,

    val fontSizeLabel: TextUnit = 11.sp,
    val fontSizeCaption: TextUnit = 12.sp,
    val fontSizeBody: TextUnit = 14.sp,
    val fontSizeBodyLarge: TextUnit = 16.sp,
    val fontSizeHeader: TextUnit = 18.sp,
    val fontSizeTitle: TextUnit = 20.sp,
    val fontSizeTitleLarge: TextUnit = 24.sp,

    val lineHeightLabel: TextUnit = 16.sp,
    val lineHeightCaption: TextUnit = 16.sp,
    val lineHeightBody: TextUnit = 20.sp,
    val lineHeightBodyLarge: TextUnit = 24.sp,
    val lineHeightHeader: TextUnit = 24.sp,
    val lineHeightTitle: TextUnit = 28.sp,
    val lineHeightTitleLarge: TextUnit = 32.sp,

    val buttonHeightDefault: Dp = 56.dp,
    val buttonHeightLarge: Dp = 136.dp,
    val buttonWidthSmall: Dp = 96.dp,
    val locationLabelHeight: Dp = 64.dp,
    val dividerThicknessSmall: Dp = 1.dp,
    val dividerThicknessLarge: Dp = 8.dp,
    val cornerRadiusDefault: Dp = 8.dp
)

val LocalAppDimensions = staticCompositionLocalOf { AppDimensions() }

/**
 * A helper composable to read all dimensions from XML resources.
 */
@Composable
@ReadOnlyComposable
fun rememberAppDimensions(): AppDimensions {
    return AppDimensions(
        spacingNone = dimensionResource(R.dimen.spacing_none),
        spacingExtraSmall = dimensionResource(R.dimen.spacing_extra_small),
        spacingSmall = dimensionResource(R.dimen.spacing_small),
        spacingMedium = dimensionResource(R.dimen.spacing_medium),
        spacingLarge = dimensionResource(R.dimen.spacing_large),
        spacingExtraLarge = dimensionResource(R.dimen.spacing_extra_large),

        fontSizeLabel = dimensionResource(R.dimen.font_size_label).toSp(),
        fontSizeCaption = dimensionResource(R.dimen.font_size_caption).toSp(),
        fontSizeBody = dimensionResource(R.dimen.font_size_body).toSp(),
        fontSizeBodyLarge = dimensionResource(R.dimen.font_size_body_large).toSp(),
        fontSizeHeader = dimensionResource(R.dimen.font_size_header).toSp(),
        fontSizeTitle = dimensionResource(R.dimen.font_size_title).toSp(),
        fontSizeTitleLarge = dimensionResource(R.dimen.font_size_title_large).toSp(),

        // Note: Line heights are typically scaled similarly to font sizes
        lineHeightLabel = dimensionResource(R.dimen.font_size_label).toSp() * 1.45f,
        lineHeightCaption = dimensionResource(R.dimen.font_size_caption).toSp() * 1.45f,
        lineHeightBody = dimensionResource(R.dimen.font_size_body).toSp() * 1.45f,
        lineHeightBodyLarge = dimensionResource(R.dimen.font_size_body_large).toSp() * 1.45f,
        lineHeightHeader = dimensionResource(R.dimen.font_size_header).toSp() * 1.45f,
        lineHeightTitle = dimensionResource(R.dimen.font_size_title).toSp() * 1.45f,
        lineHeightTitleLarge = dimensionResource(R.dimen.font_size_title_large).toSp() * 1.45f,

        buttonHeightDefault = dimensionResource(R.dimen.button_height_default),
        buttonHeightLarge = dimensionResource(R.dimen.button_height_large),
        locationLabelHeight = dimensionResource(R.dimen.location_label_height),
        dividerThicknessSmall = dimensionResource(R.dimen.divider_thickness_small),
        dividerThicknessLarge = dimensionResource(R.dimen.divider_thickness_large),
        cornerRadiusDefault = dimensionResource(R.dimen.corner_radius_default)
    )
}

/**
 * Extension function to convert Dp from resources to Sp for typography.
 */
@Composable
@ReadOnlyComposable
private fun Dp.toSp(): TextUnit = with(androidx.compose.ui.platform.LocalDensity.current) { this@toSp.toSp() }
