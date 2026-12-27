package com.ismartcoding.plain.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.ismartcoding.plain.i18n.Res
import com.ismartcoding.plain.i18n.clear_history
import com.ismartcoding.plain.i18n.events_load_more
import com.ismartcoding.plain.i18n.transfer_all_failed
import com.ismartcoding.plain.i18n.transfer_received_from
import com.ismartcoding.plain.i18n.transfer_sent_by_link
import com.ismartcoding.plain.i18n.transfer_sent_to
import com.ismartcoding.plain.i18n.transfer_some_failed
import com.ismartcoding.plain.i18n.transfers
import com.ismartcoding.plain.i18n.transfers_clear_confirm
import com.ismartcoding.plain.i18n.transfers_empty
import com.ismartcoding.plain.i18n.x_files
import com.ismartcoding.plain.lib.extensions.formatBytes
import com.ismartcoding.plain.models.Transfer
import com.ismartcoding.plain.models.TransferDirection
import com.ismartcoding.plain.platform.system.formatDate
import com.ismartcoding.plain.platform.system.formatTime
import com.ismartcoding.plain.ui.base.BottomSpace
import com.ismartcoding.plain.ui.base.PCard
import com.ismartcoding.plain.ui.base.PCircularProgressIndicator
import com.ismartcoding.plain.ui.base.PListItem
import com.ismartcoding.plain.ui.base.PScaffold
import com.ismartcoding.plain.ui.base.PTextButton
import com.ismartcoding.plain.ui.base.PTopAppBar
import com.ismartcoding.plain.ui.components.PIconButton
import com.ismartcoding.plain.ui.components.confirmActionAsync
import com.ismartcoding.plain.ui.resources.Res as UiRes
import com.ismartcoding.plain.ui.resources.arrow_down_to_line as ui_drawable_arrow_down_to_line
import com.ismartcoding.plain.ui.resources.arrow_up_to_line as ui_drawable_arrow_up_to_line
import com.ismartcoding.plain.ui.resources.trash_2 as ui_drawable_trash_2
import com.ismartcoding.plain.ui.theme.PlainTheme
import com.ismartcoding.plain.ui.theme.listItemSubtitle
import com.ismartcoding.plain.ui.theme.listItemTitle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersPage(navController: NavHostController, model: TransfersViewModel = viewModel { TransfersViewModel() }) {
    val scope = rememberCoroutineScope()
    LifecycleResumeEffect(model) {
        model.refresh()
        onPauseOrDispose { }
    }
    PScaffold(topBar = {
        PTopAppBar(
            title = stringResource(Res.string.transfers),
            onNavigateBack = { navController.navigateUp() },
            actions = {
                if (model.entries.isNotEmpty()) {
                    PIconButton(UiRes.drawable.ui_drawable_trash_2, contentDescription = stringResource(Res.string.clear_history)) {
                        scope.launch {
                            confirmActionAsync(Res.string.clear_history, Res.string.transfers_clear_confirm, callback = model::clear, danger = true)
                        }
                    }
                }
            },
        )
    }) { padding ->
        val days = remember(model.entries) { model.entries.groupBy { it.updatedAt.formatDate() }.toList() }
        LazyColumn(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()).padding(horizontal = PlainTheme.PAGE_HORIZONTAL_MARGIN)) {
            items(days, key = { it.first }) { (day, transfers) ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp).semantics { heading() },
                )
                PCard { transfers.forEach { TransferRow(it) } }
            }
            if (model.error.isNotEmpty()) item {
                Text(model.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 16.dp))
            }
            if (model.entries.isEmpty() && model.error.isEmpty()) item {
                Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    if (model.loading) PCircularProgressIndicator()
                    else Text(
                        text = stringResource(Res.string.transfers_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (model.hasMore) item {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                    PTextButton(text = stringResource(Res.string.events_load_more), onClick = model::loadMore, enabled = !model.loading)
                }
            }
            item { BottomSpace(padding) }
        }
    }
}

@Composable
private fun TransferRow(transfer: Transfer) {
    val sent = transfer.direction == TransferDirection.SENT
    val details = listOfNotNull(
        transfer.sizeBytes.takeIf { it > 0 }?.formatBytes(),
        transfer.updatedAt.formatTime(),
    ).joinToString(" · ")
    PListItem(
        icon = if (sent) UiRes.drawable.ui_drawable_arrow_up_to_line else UiRes.drawable.ui_drawable_arrow_down_to_line,
        title = {
            Text(
                if (transfer.fileCount == 1 && transfer.name.isNotEmpty()) transfer.name
                else pluralStringResource(Res.plurals.x_files, transfer.fileCount, transfer.fileCount),
                style = MaterialTheme.typography.listItemTitle(),
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
        },
        subtitle = {
            Column {
                val style = MaterialTheme.typography.listItemSubtitle()
                Text(
                    when {
                        transfer.deviceName.isEmpty() -> stringResource(Res.string.transfer_sent_by_link)
                        sent -> stringResource(Res.string.transfer_sent_to, transfer.deviceName)
                        else -> stringResource(Res.string.transfer_received_from, transfer.deviceName)
                    },
                    style = style,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(details, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (transfer.failedCount > 0) {
                    Text(
                        if (transfer.failedCount == transfer.fileCount) stringResource(Res.string.transfer_all_failed)
                        else stringResource(Res.string.transfer_some_failed, transfer.failedCount),
                        style = style,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )
}
