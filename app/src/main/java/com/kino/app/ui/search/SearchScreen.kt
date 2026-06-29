package com.kino.app.ui.search

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kino.app.R
import com.kino.app.domain.model.MediaItem
import com.kino.app.ui.components.FocusableMediaCard
import com.kino.app.ui.components.LoadingState
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoDimens
import com.kino.app.ui.theme.KinoSurface
import com.kino.app.ui.theme.KinoTextPrimary
import com.kino.app.ui.theme.KinoTextSecondary

@Composable
fun SearchScreen(
    onMediaClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = KinoTextSecondary)
            },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChange("") }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.clear),
                            tint = KinoTextSecondary
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KinoAccent,
                unfocusedBorderColor = KinoSurface,
                focusedTextColor = KinoTextPrimary,
                unfocusedTextColor = KinoTextPrimary,
                cursorColor = KinoAccent
            )
        )

        Crossfade(
            targetState = uiState,
            animationSpec = tween(500),
            label = "searchScreenStateTransition",
            modifier = Modifier.weight(1f)
        ) { state ->
            when {
                state.isLoading -> LoadingState(Modifier.fillMaxSize())
                state.query.isBlank() -> {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = KinoTextSecondary,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
                state.results.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.no_results),
                        color = KinoTextSecondary,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = KinoDimens.posterWidthPhone),
                        contentPadding = PaddingValues(vertical = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.results, key = { "${it.mediaType}-${it.id}" }) { item ->
                            FocusableMediaCard(
                                item = item,
                                onClick = { onMediaClick(item) },
                                fillWidth = true
                            )
                        }
                    }
                }
            }
        }
    }
}
