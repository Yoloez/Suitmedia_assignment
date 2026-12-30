package com.example.suitmedia_assignment.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.suitmedia_assignment.data.model.User
import com.example.suitmedia_assignment.ui.components.SuitmediaPrimaryButton
import com.example.suitmedia_assignment.ui.components.SuitmediaTopBar
import com.example.suitmedia_assignment.ui.theme.AvatarPlaceholderBg
import com.example.suitmedia_assignment.ui.theme.DividerColor
import com.example.suitmedia_assignment.ui.theme.PoppinsFontFamily
import com.example.suitmedia_assignment.ui.theme.PrimaryTeal
import com.example.suitmedia_assignment.ui.theme.PrimaryText
import com.example.suitmedia_assignment.ui.theme.SecondaryText
import com.example.suitmedia_assignment.ui.theme.Suitmedia_assignmentTheme
import com.example.suitmedia_assignment.ui.theme.White
import com.example.suitmedia_assignment.ui.viewmodel.UsersUiState
import com.example.suitmedia_assignment.ui.viewmodel.UsersViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@Composable
fun ThirdScreen(
    viewModel: UsersViewModel,
    onBackClick: () -> Unit,
    onUserSelected: (User) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    ThirdScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onLoadMore = viewModel::loadNextPage,
        onUserSelected = onUserSelected
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThirdScreenContent(
    uiState: UsersUiState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onUserSelected: (User) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(
        listState,
        uiState.users.size,
        uiState.hasMorePages,
        uiState.isLoadingMore,
        uiState.paginationErrorMessage
    ) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            totalItems > 0 && lastVisibleIndex >= totalItems - 2
        }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                if (
                    uiState.hasMorePages &&
                    !uiState.isLoadingMore &&
                    !uiState.isRefreshing &&
                    uiState.paginationErrorMessage == null
                ) {
                    onLoadMore()
                }
            }
    }

    Scaffold(
        containerColor = White,
        topBar = {
            SuitmediaTopBar(
                title = "Third Screen",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isInitialLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryTeal)
                    }
                }

                uiState.errorMessage != null && uiState.users.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Failed to load users",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = PrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.errorMessage,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = SecondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        SuitmediaPrimaryButton(
                            text = "Try Again",
                            onClick = onRetry
                        )
                    }
                }

                uiState.isEmpty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No Users Found",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = PrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pull down to refresh the list.",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = SecondaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        items(
                            items = uiState.users,
                            key = { it.id }
                        ) { user ->
                            UserListItem(
                                user = user,
                                onClick = { onUserSelected(user) }
                            )
                        }

                        if (uiState.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        color = PrimaryTeal,
                                        strokeWidth = 2.5.dp
                                    )
                                }
                            }
                        } else if (uiState.paginationErrorMessage != null) {
                            item(key = "pagination_error") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.paginationErrorMessage,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = SecondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                    TextButton(onClick = onLoadMore) {
                                        Text(
                                            text = "Retry",
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = PrimaryTeal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserListItem(
    user: User,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = user.avatar,
                contentDescription = user.fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(49.dp)
                    .clip(CircleShape)
                    .background(AvatarPlaceholderBg)
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.fullName,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = user.email.uppercase(),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = DividerColor
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ThirdScreenPreview() {
    Suitmedia_assignmentTheme {
        ThirdScreenContent(
            uiState = UsersUiState(
                users = listOf(
                    User(1, "george.bluth@reqres.in", "George", "Bluth", ""),
                    User(2, "janet.weaver@reqres.in", "Janet", "Weaver", ""),
                    User(3, "emma.wong@reqres.in", "Emma", "Wong", "")
                ),
                currentPage = 1,
                totalPages = 2
            ),
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onLoadMore = {},
            onUserSelected = {}
        )
    }
}
