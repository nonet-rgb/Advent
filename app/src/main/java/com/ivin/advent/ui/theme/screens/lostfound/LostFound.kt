package com.ivin.advent.ui.theme.screens.lostfound

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ivin.advent.data.LostItem
import com.ivin.advent.models.LostFoundViewModel
import com.ivin.advent.ui.theme.AdventTheme

@Composable
fun LostFoundScreen(
    navController: androidx.navigation.NavController,
    viewModel: LostFoundViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initCloudinary(context)
    }

    LostFoundContent(
        lostItems = viewModel.lostItems,
        onPostItem = { imageUri, description, contact, onComplete ->
            viewModel.uploadItem(context, imageUri, description, contact, onComplete)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostFoundContent(
    lostItems: List<LostItem>,
    onPostItem: (Uri, String, String, () -> Unit) -> Unit
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var description by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lost and Found") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Upload Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(onClick = { launcher.launch("image/*") }) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (imageUri == null) "Select Image" else "Image Selected")
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Item Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text("Contact Number") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    if (isUploading) {
                        CircularProgressIndicator()
                    } else {
                        Button(
                            onClick = {
                                if (imageUri != null && description.isNotEmpty() && contact.isNotEmpty()) {
                                    isUploading = true
                                    onPostItem(imageUri!!, description, contact) {
                                        isUploading = false
                                        imageUri = null
                                        description = ""
                                        contact = ""
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Post Item")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Recent Findings", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(lostItems) { item ->
                    LostItemCard(item)
                }
            }
        }
    }
}

@Composable
fun LostItemCard(item: LostItem) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.description,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = item.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Contact: ${item.contact}", style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${item.contact}")
                        }
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LostFoundPreview() {
    AdventTheme {
        LostFoundContent(
            lostItems = listOf(
                LostItem(id = "1", description = "Sample Item 1", contact = "123456789"),
                LostItem(id = "2", description = "Sample Item 2", contact = "987654321")
            ),
            onPostItem = { _, _, _, _ -> }
        )
    }
}
