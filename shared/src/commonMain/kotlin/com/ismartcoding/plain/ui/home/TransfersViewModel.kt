package com.ismartcoding.plain.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ismartcoding.plain.graphql.Mutation
import com.ismartcoding.plain.graphql.Query
import com.ismartcoding.plain.lib.withIO
import com.ismartcoding.plain.models.Transfer
import com.ismartcoding.plain.rust.graphql.GraphqlApi
import com.ismartcoding.plain.ui.state.launchSafe

private const val PAGE_SIZE = 50

class TransfersViewModel : ViewModel() {
    var entries by mutableStateOf(emptyList<Transfer>())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf("")
        private set
    var hasMore by mutableStateOf(false)
        private set

    fun refresh() = load(emptyList())

    fun loadMore() {
        if (!loading) load(entries)
    }

    fun clear() {
        viewModelScope.launchSafe(onError = { error = it.message ?: it.toString() }) {
            withIO { GraphqlApi.execute(Mutation.clearTransfers()) }
            refresh()
        }
    }

    private fun load(previous: List<Transfer>) = viewModelScope.launchSafe(
        onError = { error = it.message ?: it.toString() },
        onDone = { loading = false },
    ) {
        loading = true
        error = ""
        val page = withIO { GraphqlApi.execute(Query.transfers(previous.size, PAGE_SIZE)) }
        entries = (previous + page).distinctBy { it.id }
        hasMore = page.size == PAGE_SIZE
    }
}
