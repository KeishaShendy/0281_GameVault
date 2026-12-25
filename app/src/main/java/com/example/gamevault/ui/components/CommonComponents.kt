package com.example.gamevault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.gamevault.R

@Composable
fun LoadingStateView(
    message: String = stringResource(R.string.state_loading_default),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_state)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            CircularProgressIndicator(
                color = colorResource(R.color.gv_primary),
                strokeWidth = dimensionResource(R.dimen.gv_loading_stroke)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.gv_text_secondary),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_state)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.gv_icon_circle_lg))
                    .clip(CircleShape)
                    .background(colorResource(R.color.gv_primary_container_soft)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Inbox,
                    contentDescription = null,
                    tint = colorResource(R.color.gv_primary),
                    modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_lg))
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.gv_text_primary),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.gv_text_secondary),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_state)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_lg)),
            colors = CardDefaults.cardColors(containerColor = colorResource(R.color.gv_surface)),
            border = BorderStroke(
                width = dimensionResource(R.dimen.gv_border_thin),
                color = colorResource(R.color.gv_error_border)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_state)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.gv_icon_circle_md))
                        .clip(CircleShape)
                        .background(colorResource(R.color.gv_error_bg)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = colorResource(R.color.gv_error),
                        modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_error))
                    )
                }
                Text(
                    text = stringResource(R.string.state_error_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.gv_error),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.gv_text_secondary),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.gv_primary),
                        contentColor = colorResource(R.color.gv_white)
                    ),
                    modifier = Modifier.heightIn(min = dimensionResource(R.dimen.min_touch_target))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_sm))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                    Text(stringResource(R.string.btn_retry))
                }
                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    OutlinedButton(
                        onClick = onSecondaryAction,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                        border = BorderStroke(
                            width = dimensionResource(R.dimen.gv_border_thin),
                            color = colorResource(R.color.gv_outline)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colorResource(R.color.gv_primary)
                        ),
                        modifier = Modifier.heightIn(min = dimensionResource(R.dimen.min_touch_target))
                    ) {
                        Text(secondaryActionLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun AppSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.gv_text_secondary)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search_icon),
                tint = colorResource(R.color.gv_primary)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = colorResource(R.color.gv_text_secondary)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_md)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colorResource(R.color.gv_surface),
            unfocusedContainerColor = colorResource(R.color.gv_surface),
            focusedBorderColor = colorResource(R.color.gv_primary),
            unfocusedBorderColor = colorResource(R.color.gv_outline),
            focusedTextColor = colorResource(R.color.gv_text_primary),
            unfocusedTextColor = colorResource(R.color.gv_text_primary)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String = stringResource(R.string.btn_cancel),
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val iconContainer = if (isDestructive) {
        colorResource(R.color.gv_error_bg)
    } else {
        colorResource(R.color.gv_primary_container)
    }
    val iconTint = if (isDestructive) {
        colorResource(R.color.gv_error)
    } else {
        colorResource(R.color.gv_primary)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.gv_surface),
        shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_xl)),
        icon = {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.min_touch_target))
                    .clip(CircleShape)
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = iconTint
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.gv_text_primary),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.gv_text_secondary)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) {
                        colorResource(R.color.gv_error)
                    } else {
                        colorResource(R.color.gv_primary)
                    },
                    contentColor = colorResource(R.color.gv_white)
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissText,
                    color = colorResource(R.color.gv_text_secondary)
                )
            }
        }
    )
}

@Composable
fun StatusPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.gv_badge_pad_h),
                vertical = dimensionResource(R.dimen.gv_badge_pad_v)
            )
        )
    }
}

@Composable
fun PlayStatusBadge(status: String, modifier: Modifier = Modifier) {
    val label: String
    val bg: Color
    val fg: Color
    when (status.uppercase()) {
        "PLAYING" -> {
            label = stringResource(R.string.status_playing)
            bg = colorResource(R.color.gv_status_playing_bg)
            fg = colorResource(R.color.gv_status_playing_fg)
        }
        "COMPLETED" -> {
            label = stringResource(R.string.status_completed)
            bg = colorResource(R.color.gv_status_completed_bg)
            fg = colorResource(R.color.gv_status_completed_fg)
        }
        "ON_HOLD" -> {
            label = stringResource(R.string.status_on_hold)
            bg = colorResource(R.color.gv_status_on_hold_bg)
            fg = colorResource(R.color.gv_status_on_hold_fg)
        }
        "DROPPED" -> {
            label = stringResource(R.string.status_dropped)
            bg = colorResource(R.color.gv_status_dropped_bg)
            fg = colorResource(R.color.gv_status_dropped_fg)
        }
        else -> {
            label = status
            bg = colorResource(R.color.gv_surface_variant)
            fg = colorResource(R.color.gv_text_secondary)
        }
    }
    StatusPillBadge(text = label, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun RatingStarsRow(rating: Int, modifier: Modifier = Modifier) {
    val starColor = colorResource(R.color.gv_star_gold)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.gv_spacing_micro))
    ) {
        (1..5).forEach { star ->
            Icon(
                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = starColor,
                modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_xs))
            )
        }
    }
}

@Composable
fun MenuIconBox(
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(dimensionResource(R.dimen.min_touch_target))
            .clip(RoundedCornerShape(dimensionResource(R.dimen.gv_radius_md)))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_md))
        )
    }
}