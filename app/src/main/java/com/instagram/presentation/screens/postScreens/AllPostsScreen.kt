package com.instagram.presentation.screens.postScreens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.instagram.navigation.MainNavRoutes
import com.instagram.presentation.components.posts.Comment
import com.instagram.presentation.components.posts.PostCard
import com.instagram.presentation.components.posts.mediaList
import com.instagram.presentation.components.posts.mediaList2
import com.instagram.presentation.components.posts.mediaList3
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import com.instagram.data.UserDatastoreRepository
import com.instagram.data.repository.UserRepository
import com.instagram.domain.repository.IAuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: IAuthRepository,
    private val userPreferencesRepository: UserDatastoreRepository
) : ViewModel() {
    // ViewModel logic here
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllPostsScreen(
    navigateTo: ((id: Any) -> Unit),
    hiltViewModel: FeedViewModel = hiltViewModel()
) {
    Box(modifier = Modifier.fillMaxSize()) {

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val scope = rememberCoroutineScope()
        var showBottomSheet by remember { mutableStateOf(false) }

        LazyColumn {
            item {
                PostCard(onComment = { showBottomSheet = true }, mediaList)
                PostCard(onComment = { showBottomSheet = true }, mediaList2)
                PostCard(onComment = { showBottomSheet = true }, mediaList3)
                Spacer(modifier = Modifier.height(110.dp))
            }
        }

        FloatingActionButton(
            onClick = { navigateTo(MainNavRoutes.CreatePostScreen) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                Column {
                    LazyColumn {
                        stickyHeader {
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Comments")
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    modifier = Modifier.clickable { showBottomSheet = false }
                                )
                            }
                            Divider()
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                var commentText by remember { mutableStateOf("") }
                                OutlinedTextField(
                                    placeholder = { Text("Add Your Comment") },
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    shape = MaterialTheme.shapes.extraLarge,
                                    modifier = Modifier.weight(1f),
                                    trailingIcon = {
                                        IconButton(onClick = { /* Send Comment */ }) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Send"
                                            )
                                        }
                                    }
                                )
                            }
                            Divider()
                        }
                        items(15) {
                            Column(Modifier.padding(horizontal = 12.dp)) {
                                Comment()
                            }
                        }
                    }
                }
            }
        }
    }
}
