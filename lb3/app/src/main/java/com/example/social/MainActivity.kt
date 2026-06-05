package com.example.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.social.ui.theme.SocialTheme

data class User(
    val id: Int,
    val name: String,
    val status: String,
)

data class Comment(
    val author: String,
    val text: String,
)

data class Post(
    val id: Int,
    val author: String,
    val text: String,
    val comments: List<Comment>,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SocialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SocialNetworkApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun SocialNetworkApp(modifier: Modifier = Modifier) {
    var profileName by remember { mutableStateOf("Кирило") }
    var profileStatus by remember { mutableStateOf("Вивчаю Kotlin") }
    var newPostText by remember { mutableStateOf("") }
    var commentText by remember { mutableStateOf("") }
    var selectedPostId by remember { mutableStateOf(1) }

    val users = remember {
        mutableStateListOf(
            User(1, "Анна", "Люблю мобільну розробку"),
            User(2, "Максим", "Пишу пости про навчання"),
            User(3, "Олена", "Цікавлюсь Android")
        )
    }

    val friends = remember { mutableStateListOf<User>() }
    val posts = remember {
        mutableStateListOf(
            Post(
                id = 1,
                author = "Анна",
                text = "Перший пост у соціальній мережі",
                comments = listOf(Comment("Кирило", "Гарний початок!"))
            )
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Соціальна мережа",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            ProfileCard(
                profileName = profileName,
                profileStatus = profileStatus,
                onNameChange = { profileName = it },
                onStatusChange = { profileStatus = it }
            )
        }

        item {
            SectionTitle("Профілі користувачів")
        }

        items(users) { user ->
            UserCard(
                user = user,
                isFriend = friends.contains(user),
                onAddFriend = {
                    if (!friends.contains(user)) {
                        friends.add(user)
                    }
                }
            )
        }

        item {
            FriendsCard(friends)
        }

        item {
            CreatePostCard(
                postText = newPostText,
                onPostTextChange = { newPostText = it },
                onCreatePost = {
                    if (newPostText.isNotBlank()) {
                        posts.add(
                            0,
                            Post(
                                id = posts.size + 1,
                                author = profileName,
                                text = newPostText,
                                comments = emptyList()
                            )
                        )
                        newPostText = ""
                    }
                }
            )
        }

        item {
            SectionTitle("Пости")
        }

        items(posts) { post ->
            PostCard(
                post = post,
                commentText = if (selectedPostId == post.id) commentText else "",
                onCommentTextChange = {
                    selectedPostId = post.id
                    commentText = it
                },
                onCreateComment = {
                    if (commentText.isNotBlank()) {
                        val index = posts.indexOf(post)
                        posts[index] = post.copy(
                            comments = post.comments + Comment(profileName, commentText)
                        )
                        commentText = ""
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileCard(
    profileName: String,
    profileStatus: String,
    onNameChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle("Мій профіль")
            OutlinedTextField(
                value = profileName,
                onValueChange = onNameChange,
                label = { Text("Ім'я") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = profileStatus,
                onValueChange = onStatusChange,
                label = { Text("Статус") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun UserCard(
    user: User,
    isFriend: Boolean,
    onAddFriend: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = user.name, fontWeight = FontWeight.Bold)
            Text(text = user.status)
            Button(onClick = onAddFriend, enabled = !isFriend) {
                Text(if (isFriend) "Вже у друзях" else "Додати в друзі")
            }
        }
    }
}

@Composable
fun FriendsCard(friends: List<User>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle("Друзі")

            if (friends.isEmpty()) {
                Text("Список друзів порожній")
            } else {
                friends.forEach { friend ->
                    Text(friend.name)
                }
            }
        }
    }
}

@Composable
fun CreatePostCard(
    postText: String,
    onPostTextChange: (String) -> Unit,
    onCreatePost: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle("Створити пост")
            OutlinedTextField(
                value = postText,
                onValueChange = onPostTextChange,
                label = { Text("Текст поста") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onCreatePost) {
                Text("Опублікувати")
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    commentText: String,
    onCommentTextChange: (String) -> Unit,
    onCreateComment: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = post.author, fontWeight = FontWeight.Bold)
            Text(text = post.text)

            if (post.comments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Коментарі", fontWeight = FontWeight.Bold)

                post.comments.forEach { comment ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(comment.author + ":", fontWeight = FontWeight.Bold)
                        Text(comment.text)
                    }
                }
            }

            OutlinedTextField(
                value = commentText,
                onValueChange = onCommentTextChange,
                label = { Text("Коментар") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onCreateComment) {
                Text("Коментувати")
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Preview(showBackground = true)
@Composable
fun SocialNetworkPreview() {
    SocialTheme {
        SocialNetworkApp()
    }
}
