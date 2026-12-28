/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.grit.shared.ui.task.ui.component

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.shub39.grit.core.interfaces.SettingsDatastore
import com.shub39.grit.core.tasks.Category
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.shared.ui.task.scanTasksFromImage
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.ai_not_configured
import grit.shared.ui.generated.resources.scan_failed
import grit.shared.ui.generated.resources.scan_no_tasks
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
actual fun TaskUpsertSheet(
    task: Task,
    categories: List<Category>,
    onDismissRequest: () -> Unit,
    onUpsert: (Task) -> Unit,
    onDelete: () -> Unit,
    is24Hr: Boolean,
    modifier: Modifier,
    isEditSheet: Boolean,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsDatastore = koinInject<SettingsDatastore>()

    val notConfiguredText = stringResource(Res.string.ai_not_configured)
    val noTasksText = stringResource(Res.string.scan_no_tasks)
    val scanFailedText = stringResource(Res.string.scan_failed)

    var showDateTimePicker by rememberSaveable { mutableStateOf(false) }
    var showScanIntroSheet by rememberSaveable { mutableStateOf(false) }
    var isScanning by rememberSaveable { mutableStateOf(false) }
    var scanError by rememberSaveable { mutableStateOf<String?>(null) }
    var scannedTasks by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }

    var notificationPermission by rememberSaveable {
        mutableStateOf(
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED) ||
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        )
    }

    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {
            granted ->
            if (granted) {
                showDateTimePicker = true
                notificationPermission = true
            } else
                Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }

    fun processScannedImage(imageUri: Uri) {
        isScanning = true
        scanError = null
        scannedTasks = emptyList()

        scope.launch {
            val aiEnabled = settingsDatastore.getAiEnabledFlow().first()
            val baseUrl = settingsDatastore.getAiBaseUrlFlow().first()
            val apiKey = settingsDatastore.getAiApiKeyFlow().first()
            val model = settingsDatastore.getAiModelFlow().first()

            if (!aiEnabled || apiKey.isBlank()) {
                isScanning = false
                scanError = notConfiguredText
                return@launch
            }

            val imageBytes = readCompressedJpeg(context, imageUri)
            if (imageBytes == null) {
                isScanning = false
                scanError = scanFailedText
                return@launch
            }

            val result =
                scanTasksFromImage(
                    baseUrl = baseUrl,
                    apiKey = apiKey,
                    model = model,
                    imageBytes = imageBytes,
                )

            isScanning = false
            result.fold(
                onSuccess = { items ->
                    if (items.isEmpty()) {
                        scanError = noTasksText
                    } else {
                        scannedTasks = items
                    }
                },
                onFailure = { err -> scanError = "$scanFailedText: ${err.message ?: ""}".trim() },
            )
        }
    }

    val cameraLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.TakePicture()) {
            success ->
            val photoUri = pendingPhotoUri
            if (success && photoUri != null) {
                processScannedImage(photoUri)
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) {
            uri ->
            if (uri != null) {
                processScannedImage(uri)
            }
        }

    TaskUpsertSheetContent(
        task = task,
        categories = categories,
        onDismissRequest = onDismissRequest,
        onUpsert = onUpsert,
        onDelete = onDelete,
        is24Hr = is24Hr,
        isEditSheet = isEditSheet,
        notificationPermission = notificationPermission,
        showDateTimePicker = showDateTimePicker,
        updateDateTimePickerVisibility = { showDateTimePicker = it },
        onPermissionRequest = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        isScanning = isScanning,
        scanError = scanError,
        scannedTasks = scannedTasks,
        onClearScannedTasks = {
            scannedTasks = emptyList()
            scanError = null
        },
        onScanClick = { showScanIntroSheet = true },
        modifier = modifier,
    )

    if (showScanIntroSheet) {
        TaskScanIntroSheet(
            onDismissRequest = { showScanIntroSheet = false },
            onGalleryClick = {
                showScanIntroSheet = false
                scope.launch {
                    val aiEnabled = settingsDatastore.getAiEnabledFlow().first()
                    val apiKey = settingsDatastore.getAiApiKeyFlow().first()
                    if (!aiEnabled || apiKey.isBlank()) {
                        scanError = notConfiguredText
                        return@launch
                    }
                    scanError = null
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            },
            onCameraClick = {
                showScanIntroSheet = false
                scope.launch {
                    val aiEnabled = settingsDatastore.getAiEnabledFlow().first()
                    val apiKey = settingsDatastore.getAiApiKeyFlow().first()
                    if (!aiEnabled || apiKey.isBlank()) {
                        scanError = notConfiguredText
                        return@launch
                    }
                    scanError = null
                    val imageDir = File(context.cacheDir, "camera_images").apply { mkdirs() }
                    val photoFile = File(imageDir, "scan_${System.currentTimeMillis()}.jpg")
                    val uri =
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            photoFile,
                        )
                    pendingPhotoUri = uri
                    cameraLauncher.launch(uri)
                }
            },
        )
    }
}

private suspend fun readCompressedJpeg(context: Context, uri: Uri): ByteArray? =
    withContext(Dispatchers.IO) {
        runCatching {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@runCatching null
                val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                    ?: return@runCatching null
                val maxDim = 1600
                val scaled =
                    if (bitmap.width > maxDim || bitmap.height > maxDim) {
                        val ratio = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height)
                        Bitmap.createScaledBitmap(
                            bitmap,
                            (bitmap.width * ratio).toInt().coerceAtLeast(1),
                            (bitmap.height * ratio).toInt().coerceAtLeast(1),
                            true,
                        )
                    } else {
                        bitmap
                    }
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
                if (scaled !== bitmap) scaled.recycle()
                bitmap.recycle()
                out.toByteArray()
            }
            .getOrNull()
    }
