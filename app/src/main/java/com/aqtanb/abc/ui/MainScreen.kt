package com.aqtanb.abc.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aqtanb.abc.model.User
import com.aqtanb.abc.ui.theme.ListItemBackground
import com.aqtanb.abc.ui.theme.MainTheme
import com.aqtanb.abc.ui.theme.PrimaryBlue
import com.aqtanb.abc.ui.theme.ScreenBackground
import com.aqtanb.abc.ui.viewmodels.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val carouselUsers by viewModel.carouselUsers.collectAsStateWithLifecycle()
    val filteredUsers by viewModel.filteredUsers.collectAsStateWithLifecycle()
    val top3Characters by viewModel.top3Characters.collectAsStateWithLifecycle()
    val images by viewModel.images.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.fetchUsers()
    }

    MainScreenContent(
        carouselUsers = carouselUsers,
        filteredUsers = filteredUsers,
        top3Characters = top3Characters,
        images = images,
        onLoadImage = viewModel::loadImage,
        onFilterUsers = viewModel::filterUsers
    )
}

@Composable
fun MainScreenContent(
    carouselUsers: List<User>,
    filteredUsers: List<User>,
    top3Characters: List<Pair<Char, Int>>,
    images: Map<String, ImageBitmap>,
    onLoadImage: (String) -> Unit,
    onFilterUsers: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showStats by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { carouselUsers.size })

    Scaffold(
        containerColor = ScreenBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showStats = true },
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Stats")
            }
        }
    ) { paddingValues ->
        LazyColumn(contentPadding = paddingValues, modifier = Modifier.padding(horizontal = 16.dp)  .statusBarsPadding()) {
            if (carouselUsers.isNotEmpty()) {
                item {
                    ImageCarousel(carouselUsers, pagerState, images, onLoadImage)
                }
            }

            stickyHeader {
                Box(modifier = Modifier
                    .background(ScreenBackground)
                    .padding(top = 8.dp)) {
                    SearchInput(searchQuery) { query ->
                        searchQuery = query
                        onFilterUsers(query)
                    }
                }
            }

            items(filteredUsers) { user ->
                ListItem(user, images, onLoadImage)
            }
        }
    }

    if (showStats) {
        StatsBottomSheet(filteredUsers.size, top3Characters) { showStats = false }
    }
}

@Composable
fun ImageCarousel(
    users: List<User>,
    pagerState: PagerState,
    images: Map<String, ImageBitmap>,
    onLoadImage: (String) -> Unit
) {
    HorizontalPager(state = pagerState) { page ->
        CachedImage(
            url = users[page].imageUrl,
            images = images,
            onLoadImage = onLoadImage,
            contentDescription = "Carousel Image",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(users.size) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(8.dp)
                    .background(
                        if (pagerState.currentPage == index) PrimaryBlue else Color(0xFFB0BEC5),
                        CircleShape
                    )
            )
        }
    }
}

@Composable
fun SearchInput(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search") },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = "Search")
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
fun ListItem(user: User, images: Map<String, ImageBitmap>, onLoadImage: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = ListItemBackground),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CachedImage(
                url = user.imageUrl,
                images = images,
                onLoadImage = onLoadImage,
                contentDescription = "User Profile Picture",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsBottomSheet(userCount: Int, top3: List<Pair<Char, Int>>, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "List ($userCount items)",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Top 3 characters:",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            top3.forEach { (char, count) ->
                Text(
                    text = "$char = $count",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun CachedImage(
    url: String,
    images: Map<String, ImageBitmap>,
    onLoadImage: (String) -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    LaunchedEffect(url) {
        onLoadImage(url)
    }

    val bitmap = images[url]
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}