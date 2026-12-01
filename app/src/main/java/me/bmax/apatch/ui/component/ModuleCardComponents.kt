package me.bmax.apatch.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.bmax.apatch.R
import me.bmax.apatch.ui.theme.APatchTheme

@Composable
fun ModuleUpdateButton(
    onClick: () -> Unit
) = APButton(
    onClick = onClick,
    variant = APButtonVariant.Secondary,
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(10.dp),
) {
    APIcon(
        modifier = Modifier.size(19.dp),
        painter = painterResource(id = R.drawable.device_mobile_down),
        contentDescription = stringResource(id = R.string.apm_update)
    )
}

@Composable
fun ModuleRemoveButton(
    enabled: Boolean, onClick: () -> Unit
) = APButton(
    onClick = onClick,
    enabled = enabled,
    variant = APButtonVariant.Secondary,
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(10.dp),
) {
    APIcon(
        modifier = Modifier.size(19.dp),
        painter = painterResource(id = R.drawable.trash),
        contentDescription = stringResource(id = R.string.apm_remove),
        tint = APatchTheme.colors.danger,
    )
}

@Composable
fun ModuleUndoRemoveButton(
    enabled: Boolean, onClick: () -> Unit
) = APButton(
    onClick = onClick,
    enabled = enabled,
    variant = APButtonVariant.Tonal,
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(10.dp),
) {
    APIcon(
        modifier = Modifier.size(19.dp),
        painter = painterResource(id = R.drawable.undo),
        contentDescription = stringResource(id = R.string.apm_undo)
    )
}

@Composable
fun KPModuleRemoveButton(
    enabled: Boolean, onClick: () -> Unit
) = APButton(
    onClick = onClick,
    enabled = enabled,
    variant = APButtonVariant.Secondary,
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(10.dp),
) {
    APIcon(
        modifier = Modifier.size(19.dp),
        painter = painterResource(id = R.drawable.trash),
        contentDescription = stringResource(id = R.string.kpm_unload),
        tint = APatchTheme.colors.danger,
    )
}

@Composable
fun ModuleStateIndicator(
    @DrawableRes icon: Int, color: Color = APatchTheme.colors.textTertiary
) {
    Image(
        modifier = Modifier.requiredSize(140.dp),
        painter = painterResource(id = icon),
        contentDescription = null,
        alpha = 0.08f,
        colorFilter = ColorFilter.tint(color)
    )
}

