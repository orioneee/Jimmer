package com.orioneee.jimmer.private.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.orioneee.jimmer.private.ScreenWithTopAppBar
import com.orioneee.jimmer.private.navigation.Routes
import com.orioneee.jimmer.private.room.HttpRequest
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

@Composable
internal fun DisplayTookTime(request: HttpRequest) {
    if (request.errorMessage != null) {
        return
    }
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
    val database = remember { JimmerDatabase.getDataBase() }
    val repo = HttpRequestRepo(database)
    val state by repo.getAllRequests().collectAsState(emptyList())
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            state.forEach {
                val isError = it.errorMessage != null
                val color by animateColorAsState(if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.background)
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navHostController.navigate(Routes.DeatilScreen.route + "/${it.id}")
                        },
                    colors = ListItemDefaults.colors(color),
                    headlineContent = {
                        Text(it.requestMethod.uppercase() + " " + it.path)
                    },
                    leadingContent = {
                        Text(it.responceStatusCode?.toString() ?: "...")
                    },
                    supportingContent = {
                        Column {
                            Text(it.host)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(it.sendedAt)
                                DisplayTookTime(it)
                                if (it.isFinnished) {
                                    Text(it.getSize())
                                    if (it.isSuccess) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = "Success"
                                        )
                                    } else {
                                        Icon(
                                            Icons.Outlined.Warning,
                                            contentDescription = "Error"
                                        )
                                    }
                                }
                            }
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }
}