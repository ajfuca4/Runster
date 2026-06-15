package ca.runster.ui.Views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import ca.runster.R
import ca.runster.domain.AvatarMood
import ca.runster.ui.theme.RunsterBackground
import ca.runster.ui.theme.RunsterCream
import ca.runster.ui.theme.RunsterOrange
import ca.runster.ui.viewmodels.monsterDrawable
import ca.runster.ui.viewmodels.filterList
import ca.runster.ui.viewmodels.Friend
import ca.runster.ui.viewmodels.FriendsViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.runster.data.UserAuthService

// displays list of friends with search and add functionality
@Composable
fun FriendsScreen(
    modifier: Modifier = Modifier,
    viewModel: FriendsViewModel = viewModel(),
    onChallengeFriend: ((Friend) -> Unit)? = null
) {
    val context = LocalContext.current
    val userId = remember { UserAuthService.getUserId(context) }
    
    val friends by viewModel.friends.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showAddFriendDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(userId) {
        userId?.let { viewModel.loadFriends(it) }
    }
    
    var searchText by remember { mutableStateOf("") }

    // filter friends list based on search text
    val filteredFriends = filterList(searchText, friends)
    
    if (showAddFriendDialog && userId != null) {
        AddFriendDialog(
            onDismiss = { showAddFriendDialog = false },
            viewModel = viewModel,
            currentUserId = userId
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
                .testTag("friendsScreenColumn"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search Friends") },
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .testTag("searchFriendsTextField"),
                    shape = RoundedCornerShape(25),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = { userId?.let { viewModel.loadFriends(it) } },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("refreshFriendsButton"),
                    shape = RoundedCornerShape(25),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RunsterOrange
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh friends",
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { showAddFriendDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("addFriendButton"),
                    shape = RoundedCornerShape(25),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RunsterOrange
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Add friend",
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }



            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("friendsList")
            ) {

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Loading friends...", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                } else if (filteredFriends.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No friends yet. Add some friends!", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                } else {
                    items(filteredFriends, key = { it.id }) { friend ->
                        FriendItem(
                            friend = friend,
                            onDelete = { toDelete ->
                                userId?.let {
                                    viewModel.removeFriend(it, toDelete.id)
                                }
                            },
                            onChallenge = { 
                                onChallengeFriend?.invoke(it)
                            }
                        )
                    }
                }
            }
        }
    }
}


//individual friend row with avatar, stats and options menu
@Composable
fun FriendItem(
    friend: Friend,
    onDelete: (Friend) -> Unit,
    onChallenge: (Friend) -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
            .testTag("friendItem_${friend.name}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(monsterDrawable(friend.avatarNum, friend.avatarMood)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(40.dp)
                .padding(0.dp, 1.dp, 6.dp, 1.dp)
        )

        Column(
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = friend.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("friendName_${friend.name}")
            )
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.footprints),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(12.dp)
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = friend.totalDist.toString() + " km",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFFF9800), // Orange
                    modifier = Modifier.testTag("friendDistance_${friend.name}")
                )
            }
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )


        Text(
            text = "Lvl. ${friend.level}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.testTag("friendLevel_${friend.name}")
        )


        Button(
            onClick = { menuExpanded = true },
            modifier = Modifier
                .size(40.dp)
                .testTag("friendMenuButton_${friend.name}"),
            shape = RoundedCornerShape(100),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                modifier = Modifier.size(24.dp)
            )
        }

        Box(contentAlignment = Alignment.TopEnd) {
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("Challenge '${friend.name}'") },
                    onClick = {
                        menuExpanded = false
                        onChallenge(friend)
                    },
                    modifier = Modifier.testTag("challengeFriend_${friend.name}")
                )
                DropdownMenuItem(
                    text = { Text("Delete '${friend.name}' as a Friend", color = Color.Red) },
                    onClick = {
                        menuExpanded = false
                        onDelete(friend)
                    },
                    modifier = Modifier.testTag("deleteFriend_${friend.name}")
                )
            }
        }
    }
}
