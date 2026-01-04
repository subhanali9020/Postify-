package com.example.postifyapp.ui.screens

import android.content.Context
import androidx.compose.ui.text.TextStyle
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.postifyapp.api.RetrofitInstance
import com.example.postifyapp.data.Post
import com.example.postifyapp.ui.viewmodel.PostViewModel
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.filesDir, "post_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        inputStream?.use { it.copyTo(outputStream) }
        file.absolutePath
    } catch (e: Exception) { null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(postViewModel: PostViewModel, onLogout: () -> Unit) {
    val context = LocalContext.current
    var postContent by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val posts by postViewModel.allPosts.collectAsState(initial = emptyList())
    val currentUser = FirebaseAuth.getInstance().currentUser

    var quoteText by remember { mutableStateOf("Fetching your daily spark...") }
    var quoteAuthor by remember { mutableStateOf("") }

    val mainGradient = Brush.verticalGradient(colors = listOf(Color(0xFFF3E5F5), Color(0xFFFFFFFF)))

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitInstance.api.getRandomQuote()
            if (response.isNotEmpty()) {
                quoteText = response[0].q
                quoteAuthor = response[0].a
            }
        } catch (e: Exception) {
            quoteText = "Stay positive and keep creating!"
            quoteAuthor = "Postify"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Postify", fontWeight = FontWeight.Black, fontSize = 24.sp, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF673AB7)),
                actions = { IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.Logout, "Logout", tint = Color.White) } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(mainGradient)) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.FormatQuote, null, tint = Color(0xFF673AB7), modifier = Modifier.size(24.dp))
                            Text(quoteText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF311B92))
                            Text("- $quoteAuthor", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.align(Alignment.End))
                        }
                    }
                }
                item {
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 4.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            OutlinedTextField(
                                value = postContent,
                                onValueChange = { postContent = it },
                                placeholder = { Text("What's on your mind?", color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                // --- Typing Text Color Fix ---
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.Black),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,   // Likhte waqt black nazar ayega
                                    unfocusedTextColor = Color.Black, // Likhne ke baad bhi black rahega
                                    focusedBorderColor = Color(0xFF673AB7),
                                    unfocusedBorderColor = Color.LightGray,
                                    cursorColor = Color(0xFF673AB7)
                                )
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selectedImageUri = it }
                                IconButton(onClick = { launcher.launch("image/*") }) { Icon(Icons.Default.PhotoLibrary, "Gallery", tint = Color(0xFF673AB7)) }
                                if (selectedImageUri != null) Text("Ready ✅", fontSize = 11.sp, color = Color(0xFF4CAF50))
                                Spacer(modifier = Modifier.weight(1f))
                                Button(onClick = {
                                    if (postContent.isNotBlank() || selectedImageUri != null) {
                                        val path = selectedImageUri?.let { saveImageToInternalStorage(context, it) }
                                        postViewModel.addPost(postContent, currentUser?.uid ?: "", currentUser?.displayName ?: "User", path)
                                        postContent = ""; selectedImageUri = null
                                    }
                                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))) { Text("Post") }
                            }
                        }
                    }
                }
                items(posts) { post -> ProfessionalPostItem(post, currentUser?.uid ?: "", postViewModel) }
            }
        }
    }
}

@Composable
fun ProfessionalPostItem(post: Post, currentUserId: String, viewModel: PostViewModel) {
    var showMenu by remember { mutableStateOf(false) }

    // Edit Feature ke liye Variables
    var showEditDialog by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(post.content) }

    // 1. Edit Dialog (Black Text fix ke sath)
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Post", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                OutlinedTextField(
                    value = editedContent,
                    onValueChange = { editedContent = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.Black), // Typing text BLACK fix
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updatePost(post.copy(content = editedContent)) //
                    showEditDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))) {
                    Text("Update", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = Color.Gray) }
            }
        )
    }

    // 2. Main Post Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Avatar + Aligned Name/Time
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(45.dp).clip(CircleShape).background(Color(0xFFD1C4E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(post.userName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = Color(0xFF673AB7), fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                    Text(post.userName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    val timeString = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(post.timestamp))
                    Text(timeString, fontSize = 11.sp, color = Color.Gray)
                }

                // 3-dots Menu
                if (post.userId == currentUserId) {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, "Options", tint = Color.Gray)
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                onClick = {
                                    showMenu = false
                                    showEditDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete", color = Color.Red) },
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) },
                                onClick = {
                                    showMenu = false
                                    viewModel.deletePost(post) //
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Post Content Text (BLACK fix)
            Text(
                text = post.content,
                color = Color.Black,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            // Post Image
            post.imageUri?.let { path ->
                Spacer(modifier = Modifier.height(12.dp))
                AsyncImage(
                    model = File(path),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Like Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                val isLiked = post.likedByUsers.contains(currentUserId)
                IconButton(onClick = { viewModel.likePost(post, currentUserId) }) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isLiked) Color.Red else Color.Gray,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text("${post.likesCount}", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            }
        }
    }
}