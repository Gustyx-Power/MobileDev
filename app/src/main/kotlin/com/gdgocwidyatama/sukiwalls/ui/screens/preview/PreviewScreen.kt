package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import android.app.WallpaperManager
import android.app.Activity
import android.content.ContextWrapper
import android.graphics.BitmapFactory
import android.Manifest
import android.content.Intent
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.app.ActivityCompat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.gallery.WallpaperGalleryExporter
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockColor
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenConfig
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.components.ImageCacheManager
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.ApplyWallpaperScreen
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.ClockCustomizationSheet
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.ClockCustomizationTab
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.PreviewMode
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.PreviewStudioContent
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.WallpaperSaveFeedback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Owns visual drafts and the system boundary; the studio itself uses the app's Material theme. */
@Composable
fun PreviewScreen(
    wallpaper: Wallpaper,
    wallpapers: List<Wallpaper>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    preferredClockStyle: LockscreenClockStyle? = null,
    onWallpaperApplied: () -> Unit = onBackClick,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val activity = remember(context) {
        generateSequence(context) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()
    }
    val scope = rememberCoroutineScope()
    // A catalog refresh must not shift the image being browsed in this preview session.
    val collection = rememberSaveable(wallpaper.id, saver = PreviewCollectionSaver) {
        previewWallpapers(wallpaper, wallpapers)
    }
    val pager = rememberPagerState(pageCount = { collection.size })
    val currentWallpaper = collection.getOrElse(pager.settledPage) { wallpaper }
    var mode by rememberSaveable(wallpaper.id) { mutableStateOf(PreviewMode.LOCK) }
    // A late DataStore value remains authoritative until an explicit local choice is made.
    var clockDraft by rememberSaveable(wallpaper.id) { mutableStateOf<LockscreenClockStyle?>(null) }
    var clockColor by rememberSaveable(wallpaper.id) { mutableStateOf(LockscreenClockColor.PURE_WHITE) }
    var shading by rememberSaveable(wallpaper.id) { mutableStateOf(true) }
    var customization by rememberSaveable { mutableStateOf<ClockCustomizationTab?>(null) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val application = rememberSaveable(wallpaper.id, saver = WallpaperApplyController.Saver) {
        WallpaperApplyController()
    }
    val saving = rememberSaveable(wallpaper.id, saver = WallpaperSaveController.Saver) { WallpaperSaveController() }
    var saveFeedbackVisible by rememberSaveable(wallpaper.id) { mutableStateOf(false) }
    var saveFeedbackEvent by rememberSaveable(wallpaper.id) { mutableStateOf(0) }
    val exporter = remember(appContext) { WallpaperGalleryExporter(appContext) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val canAskAgain = activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } ?: true
        if (saving.permissionResult(granted, canAskAgain)) scope.launch { saving.save(exporter::save) }
    }
    fun requestSave(image: Wallpaper) {
        saveFeedbackVisible = true
        saveFeedbackEvent++
        val needsPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (saving.request(image, needsPermission)) {
            if (needsPermission) permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            else scope.launch { saving.save(exporter::save) }
        }
    }
    val config = LockscreenConfig(
        clockStyle = clockDraft ?: initialPreviewClockStyle(preferredClockStyle, wallpaper.category),
        clockColor = clockColor,
        isDepthEnabled = shading,
    )

    BackHandler(enabled = application.isApplying) { /* Wait for the explicit operation to finish. */ }

    if (!application.isVisible) PreviewStudioContent(
        wallpapers = collection,
        pagerState = pager,
        wallpaper = currentWallpaper,
        mode = mode,
        config = config,
        onModeChange = { mode = it },
        onCustomize = { customization = it },
        onShadingChange = { shading = it },
        onPrevious = { scope.launch { pager.animateScrollToPage(pager.settledPage - 1) } },
        onNext = { scope.launch { pager.animateScrollToPage(pager.settledPage + 1) } },
        onBackClick = onBackClick,
        onInfoClick = { showInfo = true },
        onApplyClick = {
            if (!pager.isScrollInProgress) application.open(currentWallpaper)
        },
        modifier = modifier,
        onSaveClick = {
            if (!pager.isScrollInProgress) {
                if (saving.status == WallpaperSaveStatus.ERROR && saving.wallpaper == currentWallpaper) {
                    saveFeedbackEvent++
                    saveFeedbackVisible = true
                } else requestSave(currentWallpaper)
            }
        },
        saveEnabled = !saving.isBusy && !(saving.status == WallpaperSaveStatus.SUCCESS && saving.wallpaper == currentWallpaper),
        isSaving = saving.isBusy,
        isSaved = saving.status == WallpaperSaveStatus.SUCCESS && saving.wallpaper == currentWallpaper,
        applyEnabled = !saving.isBusy,
        saveFeedback = {
            saving.wallpaper?.let { captured ->
                WallpaperSaveFeedback(captured.title, saving.status, saving.failure,
                    eventKey = saveFeedbackEvent,
                    visible = saveFeedbackVisible,
                    onDismiss = { saveFeedbackVisible = false },
                    onRetry = { requestSave(captured) },
                    onOpen = {
                        saving.saved?.let { image ->
                            try {
                                appContext.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(image.uri), image.mimeType)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                })
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(appContext, R.string.preview_save_no_viewer, Toast.LENGTH_LONG).show()
                            } catch (_: SecurityException) {
                                Toast.makeText(appContext, R.string.preview_save_no_viewer, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onOpenSettings = {
                        try {
                            appContext.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${appContext.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(appContext, R.string.preview_save_no_settings, Toast.LENGTH_LONG).show()
                        } catch (_: SecurityException) {
                            Toast.makeText(appContext, R.string.preview_save_no_settings, Toast.LENGTH_LONG).show()
                        }
                    })
            }
        },
    )

    customization?.let { tab ->
        ClockCustomizationSheet(
            tab = tab,
            config = config,
            onStyleChange = { clockDraft = it },
            onColorChange = { clockColor = it },
            onDismissRequest = { customization = null },
        )
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(stringResource(R.string.preview_info_title)) },
            text = { Text(stringResource(R.string.preview_simulation_explanation)) },
            confirmButton = {
                TextButton(onClick = { showInfo = false }, modifier = Modifier.testTag("preview_info_done")) {
                    Text(stringResource(R.string.lockscreen_action_done))
                }
            },
        )
    }

    application.wallpaper?.let { captured ->
        ApplyWallpaperScreen(
            wallpaper = captured,
            config = config,
            selectedTarget = application.selectedTarget,
            status = application.status,
            onSelectTarget = application::selectTarget,
            onDismissRequest = application::dismiss,
            stage = application.stage,
            onFeedbackDismissRequest = application::returnToSelection,
            onSuccess = { if (application.consumeSuccess()) onWallpaperApplied() },
            onConfirm = {
                scope.launch {
                    application.confirm { image, target ->
                        withContext(Dispatchers.IO) {
                            val url = image.downloadUrl.ifBlank { image.imageUrl }
                            applyWallpaper(
                                target = target.flag,
                                loadImage = {
                                    when {
                                        image.drawableResId != 0 -> BitmapFactory.decodeResource(appContext.resources, image.drawableResId)
                                        url.isNotBlank() -> ImageCacheManager.loadImage(appContext, url)
                                        else -> null
                                    }
                                },
                                setImage = { bitmap, flag ->
                                    WallpaperManager.getInstance(appContext).setBitmap(bitmap, null, true, flag)
                                },
                                onImageReady = { withContext(Dispatchers.Main.immediate) { application.markInstalling() } },
                            )
                        }
                    }
                }
            },
        )
    }
}
