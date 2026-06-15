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
import ca.runster.R
import ca.runster.domain.AvatarMood
import ca.runster.ui.theme.RunsterBackground
import ca.runster.ui.theme.RunsterCream
import ca.runster.ui.theme.RunsterOrange
import ca.runster.ui.viewmodels.monsterDrawable
import ca.runster.ui.viewmodels.filterList
import ca.runster.ui.viewmodels.Friend



// Dummy Friend Structure


// Dummy Array of Friends
val friends = listOf(
    Friend("Anthony Fuca", 1, AvatarMood.NEUTRAL, 23.4.toFloat(), 5),
    Friend("Gurjot Kooner", 3, AvatarMood.NEUTRAL, 23.3.toFloat(), 5),
    Friend("AbCdEfGh", 1, AvatarMood.HAPPY, 23.4.toFloat(), 12),
    Friend("AbCdEfG", 2, AvatarMood.NEUTRAL, 232.4.toFloat(), 14),
    Friend("Satya Patel", 2, AvatarMood.TIRED, 92.0.toFloat(), 23),
    Friend("AbCdEf", 2, AvatarMood.TIRED, 92.0.toFloat(), 29),
    Friend("AbCdE", 3, AvatarMood.NEUTRAL, 23.3.toFloat(), 21),
    Friend("AbCd", 1, AvatarMood.TIRED, 23.4.toFloat(), 13),
    Friend("Henil Desai", 2, AvatarMood.NEUTRAL, 232.4.toFloat(), 30),
    Friend("AbC", 2, AvatarMood.NEUTRAL, 232.4.toFloat(), 60),
    Friend("A", 2, AvatarMood.TIRED, 92.0.toFloat(), 12),
    Friend("Anthony Fuca 2", 3, AvatarMood.NEUTRAL, 23.3.toFloat(), 123),

)

@Composable
fun FriendsScreen(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RunsterBackground)
            .padding(16.dp)
    ) {
        var searchText by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp))
                .background(RunsterCream)
                .padding(16.dp),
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
                        .fillMaxWidth(0.7f),
                    shape = RoundedCornerShape(25),
                    singleLine = true
                )

                Spacer(modifier = Modifier.weight(0.15f))

                Button(
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(0.dp),
                    shape = RoundedCornerShape(25),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RunsterOrange
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "More options",
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val filteredFriends = filterList(searchText, friends)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredFriends) { friend ->
                    FriendItem(friend)
                }
            }
        }
    }
}

@Composable
fun FriendItem(friend: Friend) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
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
                fontWeight = FontWeight.Medium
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
                    color = Color(0xFFFF9800) // Orange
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
            color = Color.DarkGray
        )

        Button(
            onClick = { menuExpanded = true },
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(100),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                modifier = Modifier.size(24.dp)
            )
        }

        // Popup menu
        Box (
            contentAlignment = Alignment.TopEnd
        ) {


            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },

                ) {
                DropdownMenuItem(
                    text = { Text("Challenge \'${friend.name}\'") },
                    onClick = {
                        menuExpanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete \'${friend.name}\' as a Friend", color = Color.Red) },
                    onClick = {
                        menuExpanded = false
                    }
                )
            }
        }
    }
}
