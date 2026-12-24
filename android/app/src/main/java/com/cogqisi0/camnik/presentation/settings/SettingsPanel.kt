package com.cogqisi0.camnik.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.EmberRed
import com.cogqisi0.camnik.core.theme.Graphite600
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.MenuHaze
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextSecondary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet300
import com.cogqisi0.camnik.core.theme.Violet600
import com.cogqisi0.camnik.core.ui.AppTopBar
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.SecondaryButton
import com.cogqisi0.camnik.domain.model.ControlMode
import com.cogqisi0.camnik.presentation.dialog.ConfirmDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        settingsViewModel.refresh()
    }

    SettingsContent(
        state = state,
        onControlMode = { mode -> settingsViewModel.onControlMode(mode) },
        onForecast = { enabled -> settingsViewModel.onForecast(enabled) },
        onMotion = { enabled -> settingsViewModel.onReducedMotion(enabled) },
        onContrast = { enabled -> settingsViewModel.onHighContrast(enabled) },
        onAskReset = { settingsViewModel.askReset() },
        onConfirmReset = { settingsViewModel.confirmReset() },
        onDismissReset = { settingsViewModel.dismissReset() },
        onMenu = onMenu
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onControlMode: (ControlMode) -> Unit,
    onForecast: (Boolean) -> Unit,
    onMotion: (Boolean) -> Unit,
    onContrast: (Boolean) -> Unit,
    onAskReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onDismissReset: () -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackdrop(
        imageAlpha = 0.45f,
        gradient = listOf(
            Graphite900.copy(alpha = 0.94f),
            MenuHaze.copy(alpha = 0.78f),
            Graphite900
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppTopBar(title = stringResource(R.string.settings_title), onMenu = onMenu)

            ControlModeRow(
                mode = state.settings.controlMode,
                onControlMode = onControlMode
            )

            ToggleRow(
                title = stringResource(R.string.setting_forecast),
                hint = stringResource(R.string.setting_forecast_hint),
                checked = state.settings.windForecast,
                onCheckedChange = onForecast
            )

            ToggleRow(
                title = stringResource(R.string.setting_motion),
                hint = stringResource(R.string.setting_motion_hint),
                checked = state.settings.reducedMotion,
                onCheckedChange = onMotion
            )

            ToggleRow(
                title = stringResource(R.string.setting_contrast),
                hint = stringResource(R.string.setting_contrast_hint),
                checked = state.settings.highContrastLanes,
                onCheckedChange = onContrast
            )

            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                radius = 16.dp,
                accent = EmberRed
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.setting_reset),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.setting_reset_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextTertiary
                        )
                    }
                    SecondaryButton(
                        text = stringResource(R.string.action_reset),
                        onClick = onAskReset,
                        accent = EmberRed,
                        height = 48.dp,
                        modifier = Modifier.width(126.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.disclaimer_settings),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.confirmVisible) {
            ConfirmDialog(
                title = stringResource(R.string.confirm_reset_title),
                body = stringResource(R.string.confirm_reset_body),
                onConfirm = onConfirmReset,
                onCancel = onDismissReset
            )
        }
    }
}

@Composable
private fun ControlModeRow(mode: ControlMode, onControlMode: (ControlMode) -> Unit) {
    val stateText = if (mode == ControlMode.DRAG_PLATFORM) {
        stringResource(R.string.setting_control_drag)
    } else {
        stringResource(R.string.setting_control_select)
    }
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .semantics { stateDescription = stateText },
        radius = 16.dp,
        accent = Violet600
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.setting_control),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.setting_control_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.setting_control_select),
                    onClick = { onControlMode(ControlMode.LANE_SELECT) },
                    accent = if (mode == ControlMode.LANE_SELECT) CraneAmber else Violet300,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.setting_control_drag),
                    onClick = { onControlMode(ControlMode.DRAG_PLATFORM) },
                    accent = if (mode == ControlMode.DRAG_PLATFORM) CraneAmber else Violet300,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val stateText = if (checked) {
        stringResource(R.string.state_on)
    } else {
        stringResource(R.string.state_off)
    }
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .semantics { stateDescription = stateText },
        radius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Graphite900,
                    checkedTrackColor = CraneAmber,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = Graphite600
                )
            )
        }
    }
}
