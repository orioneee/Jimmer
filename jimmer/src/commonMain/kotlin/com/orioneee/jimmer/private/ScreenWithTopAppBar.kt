package com.orioneee.jimmer.private

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenWithTopAppBar(
    modifier: Modifier = Modifier,
    title: String,
    withBackButton: Boolean,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    turnOffscrollBehavior: Boolean = false,
    floatingActionButton: @Composable (() -> Unit)? = null,
    bottombar: @Composable (() -> Unit)? = null,
    fullPaddding: Boolean = false,
    onClickBackButton: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            if (snackbarHostState != null) {
                SnackbarHost(snackbarHostState)
            }
        },
        modifier = (if (turnOffscrollBehavior) {
            modifier
        } else {
            modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        }
                ),
        floatingActionButton = floatingActionButton ?: {},
        topBar = {
            CenterAlignedTopAppBar(
                scrollBehavior = scrollBehavior,
                title = {
                    Column(
                        modifier = Modifier
                            .wrapContentHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = title,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                },
                actions = {
                    Row {
                        actions?.invoke(this)
                    }
                },
                navigationIcon = {
                    if (withBackButton) {
                        IconButton(
                            onClick = {
                                onClickBackButton?.invoke()
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        }
                    } else navigationIcon?.invoke()
                },
            )
        },
        bottomBar = {
            bottombar?.invoke()
        }
    ) {
        content(
            PaddingValues(
                top = it.calculateTopPadding(),
                bottom = if (fullPaddding) it.calculateBottomPadding() else 0.dp
            )
        )
    }
}