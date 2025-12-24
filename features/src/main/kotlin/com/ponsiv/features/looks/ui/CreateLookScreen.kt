package com.ponsiv.features.looks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AnimatedContent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.FileProvider
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.os.Build
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.Product
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class CreateLookStep(val title: String) {
    Photos("Fotos"),
    Products("Productos"),
    Tags("Etiquetas"),
    Details("Detalles")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateLookScreen(
    appViewModel: AppViewModel,
    onLookCreated: () -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val products = state.products
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val tagSaver = listSaver<Look.ProductTag, String>(
        save = { tags ->
            tags.map { tag ->
                listOf(
                    tag.id,
                    tag.productID,
                    tag.photoIndex.toString(),
                    tag.position.x.toString(),
                    tag.position.y.toString()
                ).joinToString("|")
            }
        },
        restore = { saved ->
            saved.mapNotNull { encoded ->
                val parts = encoded.split("|")
                if (parts.size < 5) return@mapNotNull null
                Look.ProductTag(
                    id = parts[0],
                    productID = parts[1],
                    photoIndex = parts[2].toIntOrNull() ?: 0,
                    position = Look.ProductTag.Position(
                        x = parts[3].toDoubleOrNull() ?: 0.5,
                        y = parts[4].toDoubleOrNull() ?: 0.5
                    )
                )
            }
        }
    )

    var step by rememberSaveable { mutableStateOf(CreateLookStep.Photos) }
    var selectedPhotos by rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it }
    )) { mutableStateOf<List<String>>(emptyList()) }
    var coverPath by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedProductIDs by rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toSet() }
    )) { mutableStateOf<Set<String>>(emptySet()) }
    var tags by rememberSaveable(saver = tagSaver) { mutableStateOf<List<Look.ProductTag>>(emptyList()) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNullOrEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val imported = uris.mapNotNull { uri ->
                appViewModel.importImageFromUri(context, uri, "look_${System.currentTimeMillis()}")
            }
            if (imported.isNotEmpty()) {
                selectedPhotos = selectedPhotos + imported
                if (coverPath == null) {
                    coverPath = selectedPhotos.firstOrNull()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (!success) return@rememberLauncherForActivityResult
        val file = pendingCameraFile ?: return@rememberLauncherForActivityResult
        val path = appViewModel.persistImageFromFile(file, "look_${System.currentTimeMillis()}")
        selectedPhotos = selectedPhotos + path
        if (coverPath == null) {
            coverPath = selectedPhotos.firstOrNull()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            galleryLauncher.launch("image/*")
        } else {
            permissionMessage = "Permiso de galería denegado."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            val file = File.createTempFile("ponsiv_camera_", ".jpg", context.cacheDir)
            pendingCameraFile = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(uri)
        } else {
            permissionMessage = "Permiso de cámara denegado."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear look", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        when (step) {
                            CreateLookStep.Photos -> onLookCreated()
                            else -> step = CreateLookStep.values()[step.ordinal - 1]
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PonsivColors.Surface
                )
            )
        },
        containerColor = PonsivColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.m)
            )

            AnimatedContent(targetState = step, label = "look_step") { target ->
                when (target) {
                    CreateLookStep.Photos -> {
                        PhotoSelectionStep(
                            products = products,
                            selectedPhotos = selectedPhotos,
                            coverPath = coverPath,
                            onTogglePhoto = { path ->
                                val updated = if (selectedPhotos.contains(path)) {
                                    selectedPhotos.filterNot { it == path }
                                } else {
                                    selectedPhotos + path
                                }
                                selectedPhotos = updated
                                if (coverPath == null || coverPath !in updated) {
                                    coverPath = updated.firstOrNull()
                                }
                            },
                            onSetCover = { coverPath = it },
                            onPickFromGallery = {
                                val permission = if (Build.VERSION.SDK_INT >= 33) {
                                    android.Manifest.permission.READ_MEDIA_IMAGES
                                } else {
                                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                                }
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    permission
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPermission) {
                                    permissionMessage = null
                                    galleryLauncher.launch("image/*")
                                } else {
                                    permissionLauncher.launch(permission)
                                }
                            },
                            onCapturePhoto = {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    android.Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPermission) {
                                    permissionMessage = null
                                    val file = File.createTempFile("ponsiv_camera_", ".jpg", context.cacheDir)
                                    pendingCameraFile = file
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file
                                    )
                                    cameraLauncher.launch(uri)
                                } else {
                                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                }
                            },
                            permissionMessage = permissionMessage
                        )
                    }
                    CreateLookStep.Products -> {
                        ProductSelectionStep(
                            products = products,
                            selectedIDs = selectedProductIDs,
                            onToggleProduct = { id ->
                                selectedProductIDs = if (selectedProductIDs.contains(id)) {
                                    selectedProductIDs - id
                                } else {
                                    selectedProductIDs + id
                                }
                            }
                        )
                    }
                    CreateLookStep.Tags -> {
                        TagProductsStep(
                            coverPath = coverPath,
                            products = products.filter { selectedProductIDs.contains(it.id) },
                            tags = tags,
                            onAddTag = { tag -> tags = tags + tag },
                            onRemoveTag = { tagId -> tags = tags.filterNot { it.id == tagId } }
                        )
                    }
                    CreateLookStep.Details -> {
                        DetailsStep(
                            title = title,
                            description = description,
                            selectedPhotos = selectedPhotos,
                            selectedProducts = products.filter { selectedProductIDs.contains(it.id) },
                            onTitleChange = { title = it },
                            onDescriptionChange = { description = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            StepActions(
                step = step,
                canContinue = when (step) {
                    CreateLookStep.Photos -> selectedPhotos.isNotEmpty()
                    CreateLookStep.Products -> selectedProductIDs.isNotEmpty()
                    CreateLookStep.Tags -> coverPath != null
                    CreateLookStep.Details -> title.isNotBlank()
                },
                onBack = {
                    if (step.ordinal > 0) {
                        step = CreateLookStep.values()[step.ordinal - 1]
                    }
                },
                onNext = {
                    if (step.ordinal < CreateLookStep.values().lastIndex) {
                        step = CreateLookStep.values()[step.ordinal + 1]
                    }
                },
                onSubmit = {
                    val user = state.user
                    val author = Look.Author(
                        name = user?.name ?: "Ponsiv",
                        avatarPath = user?.avatarPath
                    )
                    val look = Look(
                        id = UUID.randomUUID().toString(),
                        title = title.trim(),
                        author = author,
                        userId = user?.id?.toString() ?: "",
                        productIDs = selectedProductIDs.toList(),
                        coverPath = coverPath ?: selectedPhotos.first(),
                        galleryPaths = selectedPhotos,
                        description = description.trim().ifBlank { null },
                        productTags = tags
                    )
                    appViewModel.createLook(look)
                    onLookCreated()
                }
            )
        }
    }
}

@Composable
private fun PhotoSelectionStep(
    products: List<Product>,
    selectedPhotos: List<String>,
    coverPath: String?,
    onTogglePhoto: (String) -> Unit,
    onSetCover: (String) -> Unit,
    onPickFromGallery: () -> Unit,
    onCapturePhoto: () -> Unit,
    permissionMessage: String?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s),
            horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
        ) {
            Button(
                onClick = onPickFromGallery,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                Text("Galería")
            }
            Button(
                onClick = onCapturePhoto,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                Text("Cámara")
            }
        }

        if (selectedPhotos.isNotEmpty()) {
            Text(
                text = "Portada",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s)
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = PonsivSpacing.l)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
            ) {
                selectedPhotos.take(4).forEach { path ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(PonsivRadii.s))
                            .border(
                                width = if (coverPath == path) 2.dp else 0.dp,
                                color = if (coverPath == path) PonsivColors.Accent else PonsivColors.Surface,
                                shape = RoundedCornerShape(PonsivRadii.s)
                            )
                            .clickable { onSetCover(path) }
                    ) {
                        PonsivAsyncImage(
                            imageUrl = path,
                            contentDescription = "Foto seleccionada",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }

        permissionMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = PonsivColors.Destructive,
                modifier = Modifier.padding(horizontal = PonsivSpacing.l)
            )
        }

        Text(
            text = "Selecciona fotos",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.m)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s),
            horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s),
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
        ) {
            val options = (selectedPhotos + products.flatMap { product ->
                product.imagePaths.take(3)
            }).distinct()
            items(options) { path ->
                val isSelected = selectedPhotos.contains(path)
                Box(
                    modifier = Modifier
                        .aspectRatio(0.75f)
                        .clip(RoundedCornerShape(PonsivRadii.s))
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) PonsivColors.Accent else PonsivColors.Surface,
                            shape = RoundedCornerShape(PonsivRadii.s)
                        )
                        .clickable { onTogglePhoto(path) }
                ) {
                    PonsivAsyncImage(
                        imageUrl = path,
                        contentDescription = "Foto look",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PonsivColors.Accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Seleccionado", tint = PonsivColors.Surface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductSelectionStep(
    products: List<Product>,
    selectedIDs: Set<String>,
    onToggleProduct: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s),
        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.m),
        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
    ) {
        items(products, key = { it.id }) { product ->
            val selected = selectedIDs.contains(product.id)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) PonsivColors.Surface else PonsivColors.SurfaceMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleProduct(product.id) }
            ) {
                Column(modifier = Modifier.padding(PonsivSpacing.s)) {
                    PonsivAsyncImage(
                        imageUrl = product.imagePaths.firstOrNull(),
                        contentDescription = product.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(PonsivRadii.s)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(PonsivSpacing.s))
                    Text(product.brand, style = MaterialTheme.typography.labelSmall, color = PonsivColors.SecondaryText)
                    Text(
                        product.title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(product.displayPrice, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TagProductsStep(
    coverPath: String?,
    products: List<Product>,
    tags: List<Look.ProductTag>,
    onAddTag: (Look.ProductTag) -> Unit,
    onRemoveTag: (String) -> Unit
) {
    if (coverPath == null) {
        Column(modifier = Modifier.padding(PonsivSpacing.l)) {
            Text("Selecciona una portada para empezar a etiquetar.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    if (products.isEmpty()) {
        Column(modifier = Modifier.padding(PonsivSpacing.l)) {
            Text("Elige productos en el paso anterior para poder etiquetarlos.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    var expanded by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf(products.first()) }

    Column(modifier = Modifier.fillMaxSize()) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.l)
        ) {
            OutlinedTextField(
                value = selectedProduct.title,
                onValueChange = {},
                readOnly = true,
                label = { Text("Producto a etiquetar") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                products.forEach { product ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(product.title) },
                        onClick = {
                            selectedProduct = product
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(PonsivSpacing.m))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.l)
                .height(420.dp)
                .clip(RoundedCornerShape(PonsivRadii.m))
                .background(PonsivColors.Surface)
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedProduct.id) {
                        detectTapGestures { offset ->
                            val normalizedX = (offset.x / widthPx).coerceIn(0.05f, 0.95f)
                            val normalizedY = (offset.y / heightPx).coerceIn(0.05f, 0.95f)
                            onAddTag(
                                Look.ProductTag(
                                    id = UUID.randomUUID().toString(),
                                    productID = selectedProduct.id,
                                    photoIndex = 0,
                                    position = Look.ProductTag.Position(
                                        x = normalizedX.toDouble(),
                                        y = normalizedY.toDouble()
                                    )
                                )
                            )
                        }
                    }
            ) {
                PonsivAsyncImage(
                    imageUrl = coverPath,
                    contentDescription = "Portada",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                tags.forEach { tag ->
                    val product = products.firstOrNull { it.id == tag.productID } ?: return@forEach
                    val offsetX = (tag.position.x * widthPx).roundToInt()
                    val offsetY = (tag.position.y * heightPx).roundToInt()
                    TagChip(
                        label = product.title,
                        onRemove = { onRemoveTag(tag.id) },
                        modifier = Modifier.offset { IntOffset(offsetX, offsetY) }
                    )
                }
            }
        }

        Text(
            text = "Toca la foto para colocar etiquetas.",
            style = MaterialTheme.typography.bodyMedium,
            color = PonsivColors.SecondaryText,
            modifier = Modifier.padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.m)
        )
    }
}

@Composable
private fun TagChip(
    label: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(PonsivRadii.l))
            .background(PonsivColors.Surface.copy(alpha = 0.85f))
            .border(1.dp, PonsivColors.SurfaceMuted, RoundedCornerShape(PonsivRadii.l))
            .padding(horizontal = PonsivSpacing.s, vertical = PonsivSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Quitar etiqueta",
            modifier = Modifier
                .padding(start = PonsivSpacing.xs)
                .size(16.dp)
                .clickable { onRemove() }
        )
    }
}

@Composable
private fun DetailsStep(
    title: String,
    description: String,
    selectedPhotos: List<String>,
    selectedProducts: List<Product>,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = PonsivSpacing.l)) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Título del look") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(PonsivSpacing.m))
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Spacer(modifier = Modifier.height(PonsivSpacing.l))
        Text("Resumen", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "${selectedPhotos.size} fotos · ${selectedProducts.size} productos",
            style = MaterialTheme.typography.bodyMedium,
            color = PonsivColors.SecondaryText
        )
    }
}

@Composable
private fun StepActions(
    step: CreateLookStep,
    canContinue: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(PonsivSpacing.l),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (step.ordinal > 0) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PonsivColors.SurfaceMuted,
                    contentColor = PonsivColors.PrimaryText
                )
            ) {
                Text("Atrás")
            }
        } else {
            Spacer(modifier = Modifier.size(1.dp))
        }

        if (step == CreateLookStep.Details) {
            Button(
                onClick = onSubmit,
                enabled = canContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PonsivColors.Accent,
                    contentColor = PonsivColors.Surface
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                Text("Publicar")
            }
        } else {
            Button(
                onClick = onNext,
                enabled = canContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PonsivColors.Accent,
                    contentColor = PonsivColors.Surface
                )
            ) {
                Text("Siguiente")
            }
        }
    }
}
