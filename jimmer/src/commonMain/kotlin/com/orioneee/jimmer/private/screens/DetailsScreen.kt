package com.orioneee.jimmer.private.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.navigation.NavHostController
import com.orioneee.jimmer.private.ScreenWithTopAppBar
import com.orioneee.jimmer.private.SubTitle
import com.orioneee.jimmer.private.SuccessColor
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import com.orioneee.jimmer.private.room.BodyType
import com.orioneee.jimmer.private.room.HttpRequest
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase

@Composable
fun DisplayBody(body: String) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            if (body.isEmpty()) {
                Text(text = "Empty Body")
            } else {
                val json = Json {
                    prettyPrint = true
                }

                val bodyFormated = remember {
                    try {
                        val bodyJson = json.parseToJsonElement(body)
                        json.encodeToString(bodyJson)
                    } catch (e: Exception) {
                        body
                    }
                }
                val split = bodyFormated.split("\n")
                split.forEach {
                    Text(text = it)
                }
            }
        }
    }
}

@Composable
fun DisplayHeaders(
    headers: List<Pair<String, String>>,
) {
    headers.forEach {
        val anotatedString = buildAnnotatedString {
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                append("${it.first}: ")
            }
            append(it.second)
        }
        Text(text = anotatedString)
    }
}

@Composable
internal fun RequestDetails(request: HttpRequest) {
    SelectionContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if (request.requestHeaders.isNotEmpty()) {
                item {
                    SubTitle("Request Headers:")
                }
            }
            item {
                DisplayHeaders(request.requestHeaders)
            }
            if (request.requestBody.isNotEmpty()) {
                item {
                    SubTitle("Request Body:")
                }
                item {
                    println("Body type: ${request.requestBody}")
                    if (
                        request.requestBodyType == BodyType.ByteArrayContent ||
                        request.requestBodyType == BodyType.NoContent ||
                        request.requestBody.isEmpty()
                    ) {
                        DisplayBody(request.requestBody)
                    } else {
                        Text(text = "Sorry, this body type is not supported yet")
                    }
                }
            }
        }
    }
}

@Composable
internal fun ResponceDetail(request: HttpRequest) {
    SelectionContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            /*item {
                val anotatedString = buildAnnotatedString {
                    append("Status: ")
                    if (request.isFailedByDevice.not()) {
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.Bold, color = if (
                                    request.isSuccess
                                ) SuccessColor else if (request.isBadRequest) MaterialTheme.colorScheme.error else Color.Unspecified
                            )
                        ) {
                            append("${request.responceStatusCode}(${request.responceStatusMessage})")
                        }
                    } else {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Failed: ${request.errorMessage ?: "Unknown error"}")
                        }

                    }
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = anotatedString)
                }
            }*/
            if (request.requestHeaders.isNotEmpty()) {
                item {
                    SubTitle("Responce Headers:")
                }
            }
            item {
                DisplayHeaders(request.requestHeaders)
            }
            if (request.responceBody != null && request.errorMessage == null) {
                item {
                    SubTitle("Responce Body:")
                }
            }
            if (request.responceBody != null && request.errorMessage == null) {
                item {
                    DisplayBody(request.responceBody)
                }
            }
        }
    }
}

interface PagerStateBridge {
    val currentPage: Int
    val currentPageOffset: Float
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.pagerTabIndicatorOffset(
    pagerState: PagerState,
    tabPositions: List<TabPosition>,
    pageIndexMapping: (Int) -> Int = { it },
): Modifier {
    val stateBridge = object : PagerStateBridge {
        override val currentPage: Int
            get() = pagerState.currentPage
        override val currentPageOffset: Float
            get() = pagerState.currentPageOffsetFraction
    }

    return pagerTabIndicatorOffset(stateBridge, tabPositions, pageIndexMapping)
}


private fun Modifier.pagerTabIndicatorOffset(
    pagerState: PagerStateBridge,
    tabPositions: List<TabPosition>,
    pageIndexMapping: (Int) -> Int = { it },
): Modifier = layout { measurable, constraints ->
    if (tabPositions.isEmpty()) {
        // If there are no pages, nothing to show
        layout(constraints.maxWidth, 0) {}
    } else {
        val currentPage =
            minOf(tabPositions.lastIndex, pageIndexMapping(pagerState.currentPage))
        val currentTab = tabPositions[currentPage]
        val previousTab = tabPositions.getOrNull(currentPage - 1)
        val nextTab = tabPositions.getOrNull(currentPage + 1)
        val fraction = pagerState.currentPageOffset
        val indicatorWidth = if (fraction > 0 && nextTab != null) {
            lerp(currentTab.width, nextTab.width, fraction).roundToPx()
        } else if (fraction < 0 && previousTab != null) {
            lerp(currentTab.width, previousTab.width, -fraction).roundToPx()
        } else {
            currentTab.width.roundToPx()
        }
        val indicatorOffset = if (fraction > 0 && nextTab != null) {
            lerp(currentTab.left, nextTab.left, fraction).roundToPx()
        } else if (fraction < 0 && previousTab != null) {
            lerp(currentTab.left, previousTab.left, -fraction).roundToPx()
        } else {
            currentTab.left.roundToPx()
        }
        val placeable = measurable.measure(
            Constraints(
                minWidth = indicatorWidth,
                maxWidth = indicatorWidth,
                minHeight = 0,
                maxHeight = constraints.maxHeight
            )
        )
        layout(constraints.maxWidth, maxOf(placeable.height, constraints.minHeight)) {
            placeable.placeRelative(
                indicatorOffset,
                maxOf(constraints.minHeight - placeable.height, 0)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailsScreen(id: Long, navHostController: NavHostController) {
    val repo = remember { HttpRequestRepo(JimmerDatabase.getDataBase()) }
    val request by repo.getRequestById(id).collectAsState(null)
    val pager = rememberPagerState(pageCount = { 2 }, initialPage = 0)
    val scope = rememberCoroutineScope()
    ScreenWithTopAppBar(
        title = request?.title ?: "",
        withBackButton = true,
        onClickBackButton = { navHostController.popBackStack() }
    ) {
        Column(
            modifier = Modifier.padding(it).fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            if (request != null) {
                TabRow(
                    selectedTabIndex = pager.currentPage,
                    modifier = Modifier,
                    indicator = {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .pagerTabIndicatorOffset(
                                    pagerState = pager,
                                    tabPositions = it,
                                )
                                .height(3.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {}
                        ButtonDefaults.buttonColors()
                    }
                ) {
                    Tab(
                        modifier = Modifier.clip(
                            RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                            )
                        ),
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                        selected = pager.currentPage == 0,
                        onClick = {
                            scope.launch {
                                pager.animateScrollToPage(0)
                            }
                        },
                        text = { Text("Request") }
                    )
                    Tab(
                        modifier = Modifier.clip(
                            RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                            )
                        ),
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                        selected = pager.currentPage == 1,
                        onClick = {
                            scope.launch {
                                pager.animateScrollToPage(1)
                            }
                        },
                        text = { Text("Responce") }
                    )
                }
                HorizontalPager(state = pager) { page ->
                    when (page) {
                        0 -> RequestDetails(request!!)
                        1 -> ResponceDetail(request!!)
                    }
                }
            } else {
                Text(text = "Request not found")
            }
        }
    }
}