package com.orioneee.jimmer.private.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.orioneee.jimmer.Builder
import com.orioneee.jimmer.db.HttpRequests
import com.orioneee.jimmer.private.ScreenWithTopAppBar
import com.orioneee.jimmer.private.navigation.Routes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import room.*

@Composable
internal fun DisplayTookTime(request: HttpRequests) {
    if (request.tookTime != null) {
        Text("${request.tookTime} ms")
    } else {
        var took by remember { mutableStateOf(0L) }
        LaunchedEffect(request.requestDate) {
            while (true) {
                took = Clock.System.now().toEpochMilliseconds() - request.requestDate
                delay(20)
            }
        }
        Text("$took ms")
    }
}

@Composable
internal fun JimmerScreen(navHostController: NavHostController) {
    val repo = remember {  HttpRequestRepositoty(Builder.getDataBase()) }
    val state = repo.getAll().collectAsState(null).value
    val scope = CoroutineScope(Dispatchers.IO)
    ScreenWithTopAppBar(
        title = "Jimmer",
        withBackButton = false,
        actions = {
            IconButton(
                onClick = {
                    scope.launch {
                        repo.clear()
                    }
                }
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = "Clear")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            state?.forEach {
                ListItem(
                    modifier = Modifier.clickable {
                        navHostController.navigate(Routes.DeatilScreen.route + "/${it.id}")
                    },
                    headlineContent = {
                        Text(it.requestMethod.uppercase() + " " + it.path)
                    },
                    leadingContent = {
                        Text(it.responseStatusCode?.toString() ?: "...")
                    },
                    supportingContent = {
                        Column {
                            Text(it.host)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(it.sendetAt)
                                DisplayTookTime(it)
                                Text("${it.bodySizeInBytes} bytes")
                            }
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }
}