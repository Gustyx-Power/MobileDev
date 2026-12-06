package com.gdgocwidyatama.sukiwalls

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenConfig
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockColor
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import com.gdgocwidyatama.sukiwalls.data.network.ConnectionState
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.gallery.WallpaperGalleryExporter
import com.gdgocwidyatama.sukiwalls.theme.SukiTheme
import com.gdgocwidyatama.sukiwalls.ui.components.ImageFailurePresentation
import com.gdgocwidyatama.sukiwalls.ui.components.ImageUnavailable
import com.gdgocwidyatama.sukiwalls.ui.components.LocalConnectionState
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.PreviewCustomizationPanel
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.ApplyWallpaperScreen
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyController
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyStage
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyStatus
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.WallpaperApplyFeedbackDialog
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperTarget
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.PreviewMode
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.PreviewStudioContent
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.ScaledPreviewClock
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.components.WallpaperSaveFeedback
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperSaveFailure
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperSaveStatus
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger
import android.net.Uri
import android.provider.MediaStore
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import kotlinx.coroutines.CompletableDeferred
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.MediaType.Companion.toMediaType

/** Device regressions using Android's accessibility boundary, without extra test dependencies.
 * Run with adb shell am instrument -w <applicationId>.test/<this class>.
 * Renders stateless components only; never requests or installs a wallpaper.
 */
class PreviewAccessibilityInstrumentation : Instrumentation() {
    private lateinit var activity: MainActivity
    private var layoutOnly = false
    private var applyPopupOnly = false
    private var renderGeneration = 0

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        layoutOnly = arguments?.getString("layoutOnly") == "true"
        applyPopupOnly = arguments?.getString("applyPopupOnly") == "true"
        start()
    }

    override fun onStart() {
        // startActivitySync also waits for global window animations, which can stall
        // on the device. The monitor waits for this activity's lifecycle instead.
        val monitor = addMonitor(MainActivity::class.java.name, null, false)
        runOnMainSync {
            targetContext.startActivity(Intent(targetContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        activity = waitForMonitorWithTimeout(monitor, 10_000) as? MainActivity
            ?: error("MainActivity did not resume within 10 seconds")
        removeMonitor(monitor)
        var failures = 0
        val layoutCases = listOf(
            "inset 9 by 16 light preview contains metadata and swipes selection" to { immersiveLayout(1f, false, true) },
            "inset 9 by 16 dark preview contains controls" to { immersiveLayout(1f, true, false) },
            "inset 9 by 16 preview preserves readable controls at 200 percent" to { immersiveLayout(2f, false, false) },
            "short landscape retry stays clear of floating controls at 200 percent" to ::shortLandscapeRetry,
            "ROMBO simulation fits a short viewport without clipping minutes" to ::shortClock,
            "normal text toolbar is at most 64dp with accessible actions" to ::compactDock,
            "clickable target previews are independent and empty selection blocks apply" to { dualTargets(1f) },
            "clickable target previews remain accessible at 200 percent" to { dualTargets(2f) },
            "dual preview image retry remains accessible without changing targets" to ::dualTargetRetry,
            "save toast expires without moving the wallpaper" to ::saveToast,
            "permanent permission denial exposes an actionable settings recovery" to ::permissionRecovery,
            "compact customization stays accessible at 200 percent" to ::largeDock,
        )
        val popupCases = listOf(
            "popup follows real stages and returns Home once after success" to ::applyPopupFlow,
            "popup failure keeps targets and offers retry at 200 percent" to ::applyPopupRetry,
            "short popup keeps nine by sixteen and scrollable recovery actions" to ::shortApplyPopup,
        )
        val cases = if (applyPopupOnly) popupCases else popupCases + layoutCases + if (layoutOnly) emptyList() else listOf(
            "shading switch announces its label and toggles" to ::shadingSwitch,
            "offline retry is readable and actionable at 200 percent in a narrow canvas" to ::narrowRetry,
            "One UI preview exposes floating Done and compact save action" to ::oneUiActions,
            "gallery export preserves original bytes and publishes Pictures album" to ::galleryOriginal,
            "invalid original never publishes gallery media" to ::invalidOriginal,
            "partially decodable truncated original never publishes gallery media" to ::truncatedOriginal,
        )
        cases.forEachIndexed { index, (name, test) ->
            val status = Bundle().apply {
                putString("class", this@PreviewAccessibilityInstrumentation.javaClass.name)
                putString("test", name)
                putInt("current", index + 1)
                putInt("numtests", cases.size)
            }
            sendStatus(1, status)
            try {
                test()
                sendStatus(0, status)
            } catch (failure: Throwable) {
                failures++
                runCatching { screenshot("layout-failure-${index + 1}.png") }
                runCatching {
                    val lines = mutableListOf<String>()
                    fun collect(node: AccessibilityNodeInfo, depth: Int) {
                        val bounds = Rect().also(node::getBoundsInScreen)
                        lines += "${" ".repeat(depth)}${node.text} / ${node.contentDescription}: $bounds visible=${node.isVisibleToUser} class=${node.className} clickable=${node.isClickable} checkable=${node.isCheckable} checked=${node.isChecked} selected=${node.isSelected} scroll=${node.isScrollable}"
                        for (child in 0 until node.childCount) node.getChild(child)?.let { collect(it, depth + 1) }
                    }
                    uiAutomation.rootInActiveWindow?.let { collect(it, 0) }
                    File(targetContext.cacheDir, "layout-failure-${index + 1}.txt").writeText(lines.joinToString("\n"))
                }
                status.putString("stack", failure.stackTraceToString())
                sendStatus(-2, status)
            }
        }
        runOnMainSync { activity.finish() }
        finish(if (failures == 0) Activity.RESULT_OK else Activity.RESULT_CANCELED,
            Bundle().apply { putString("stream", "Tests run: ${cases.size}, Failures: $failures\n") })
    }

    /** Catches stretched/unsafe cards, external metadata, and stale pager callbacks. */
    private fun immersiveLayout(fontScale: Float, dark: Boolean, browse: Boolean) {
        val images = listOf(
            Wallpaper("immersive-first", "Immersive Ocean $fontScale $dark", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue),
            Wallpaper("immersive-second", "Immersive Next $fontScale $dark", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue),
        )
        val applied = AtomicReference<String>()
        val saved = AtomicReference<String>()
        val selectedMode = AtomicReference(PreviewMode.LOCK)
        render {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                SukiTheme(darkTheme = dark, dynamicColor = false) {
                    var mode by remember { mutableStateOf(PreviewMode.LOCK) }
                    val pager = rememberPagerState { images.size }
                    val scope = rememberCoroutineScope()
                    PreviewStudioContent(images, pager, images[pager.settledPage], mode, LockscreenConfig(),
                        { mode = it; selectedMode.set(it) }, {}, {},
                        { scope.launch { pager.animateScrollToPage(pager.settledPage - 1) } },
                        { scope.launch { pager.animateScrollToPage(pager.settledPage + 1) } }, {}, {},
                        { applied.set(images[pager.settledPage].id) },
                        onSaveClick = { saved.set(images[pager.settledPage].id) })
                }
            }
        }
        val image = awaitNode("current immersive image") { it.contentDescription?.toString() == images.first().title }
        screenshot("immersive-${if (dark) "dark" else "light"}-${fontScale}.png")
        val imageBounds = Rect().also(image::getBoundsInScreen)
        val done = awaitNode("Done or previous Apply action") {
            it.isClickable && (targetContext.getString(R.string.lockscreen_action_done) in labels(it) ||
                targetContext.getString(R.string.preview_apply) in labels(it))
        }
        val doneBounds = Rect().also(done::getBoundsInScreen)
        check(imageBounds.contains(doneBounds)) { "Done is outside the wallpaper: $doneBounds vs $imageBounds" }
        val metrics = targetContext.resources.displayMetrics
        check(kotlin.math.abs(imageBounds.width().toFloat() / imageBounds.height() - 9f / 16f) < 0.01f) {
            "Wallpaper must keep a 9:16 ratio: $imageBounds"
        }
        check(imageBounds.left >= 16 * metrics.density - 1 && imageBounds.right <= metrics.widthPixels - 16 * metrics.density + 1) {
            "Wallpaper must have at least 16dp side margins: $imageBounds"
        }
        val safeTop = activity.window.decorView.rootWindowInsets?.getInsets(
            android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())?.top ?: 0
        check(imageBounds.top >= safeTop + 15 * metrics.density) { "Wallpaper touches the status bar/cutout: $imageBounds, safe top=$safeTop" }
        val title = awaitNode("wallpaper metadata") { it.text?.toString() == images[0].title }
        check(imageBounds.contains(Rect().also(title::getBoundsInScreen))) { "Wallpaper title is outside its preview" }
        val author = awaitNode("wallpaper author") { it.text?.toString() == targetContext.getString(R.string.preview_crafted_by, "Suki Studio") }
        check(imageBounds.contains(Rect().also(author::getBoundsInScreen))) { "Wallpaper author is outside its preview" }
        check(targetContext.getString(R.string.lockscreen_action_done) in labels(done))
        val home = awaitNode("home mode") { it.isClickable && labels(it).trim() == targetContext.getString(R.string.preview_mode_home) }
        val homeBounds = Rect().also(home::getBoundsInScreen)
        check(imageBounds.contains(homeBounds)) { "Mode switch is outside the wallpaper: $homeBounds vs $imageBounds" }
        val save = awaitNode("save below preview") { it.isClickable && "Simpan" in labels(it) }
        val saveBounds = Rect().also(save::getBoundsInScreen)
        check(saveBounds.top >= imageBounds.bottom) { "Save dock covers the wallpaper: $saveBounds vs $imageBounds" }
        check(homeBounds.height() >= 48 * targetContext.resources.displayMetrics.density - 1)
        check(doneBounds.height() >= 48 * targetContext.resources.displayMetrics.density - 1)
        check(home.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        waitForIdleSync()
        check(selectedMode.get() == PreviewMode.HOME)
        if (browse) {
            swipeImage(imageBounds)
            awaitNode("settled second wallpaper title") { it.text?.toString() == images[1].title }
            val previous = awaitNode("accessible previous wallpaper") {
                it.isClickable && targetContext.getString(R.string.preview_previous) in labels(it)
            }
            val previousBounds = Rect().also(previous::getBoundsInScreen)
            check(previousBounds.top >= imageBounds.bottom) { "Wallpaper navigation is not below the image" }
        }
        check(awaitNode("Done callback") { it.isClickable && it.isEnabled && targetContext.getString(R.string.lockscreen_action_done) in labels(it) }
            .performAction(AccessibilityNodeInfo.ACTION_CLICK))
        check(awaitNode("Save callback") { it.isClickable && it.isEnabled && "Simpan" in labels(it) }
            .performAction(AccessibilityNodeInfo.ACTION_CLICK))
        waitForIdleSync()
        val expected = if (browse) images[1].id else images[0].id
        check(applied.get() == expected) { "Done captured ${applied.get()} instead of $expected" }
        check(saved.get() == expected) { "Save captured ${saved.get()} instead of $expected" }
    }

    private fun swipeImage(bounds: Rect) {
        val start = SystemClock.uptimeMillis()
        val from = bounds.left + bounds.width() * 0.85f
        val to = bounds.left + bounds.width() * 0.15f
        fun inject(action: Int, x: Float) {
            val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action, x, bounds.exactCenterY(), 0)
            try { check(uiAutomation.injectInputEvent(event, true)) } finally { event.recycle() }
        }
        inject(MotionEvent.ACTION_DOWN, from)
        for (step in 1..12) {
            SystemClock.sleep(16)
            inject(MotionEvent.ACTION_MOVE, from + (to - from) * step / 12)
        }
        inject(MotionEvent.ACTION_UP, to)
    }

    private fun render(content: @Composable () -> Unit) {
        val generation = ++renderGeneration
        val composed = CountDownLatch(1)
        runOnMainSync {
            activity.setContent { key(generation) { SukiTheme(dynamicColor = false) { Surface {
                content()
                SideEffect { composed.countDown() }
            } } } }
        }
        check(composed.await(5, TimeUnit.SECONDS)) { "Test content did not compose" }
        waitForRenderedFrame()
        waitForIdleSync()
    }

    private fun shortLandscapeRetry() {
        val sample = Wallpaper("short-offline", "Short landscape retry", "Suki Studio", "Nature",
            imageUrl = "file:///missing-immersive-layout-regression.jpg")
        val density = targetContext.resources.displayMetrics.density * 0.5f
        render {
            Column {
                CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f),
                    LocalConnectionState provides ConnectionState.UNAVAILABLE) {
                    Box(Modifier.size(width = 640.dp, height = 320.dp)) {
                        PreviewStudioContent(listOf(sample), rememberPagerState { 1 }, sample,
                            PreviewMode.LOCK, LockscreenConfig(), {}, {}, {}, {}, {}, {}, {}, {})
                    }
                }
            }
        }
        val retryLabel = targetContext.getString(R.string.image_retry)
        // A 9:16 card intentionally scrolls in a short window; controls must stay reachable.
        val retry = scrollToNode("short landscape retry") {
            it.isClickable && retryLabel in labels(it) && Rect().also(it::getBoundsInScreen).height() >= 48 * density - 1
        }
        val retryBounds = Rect().also(retry::getBoundsInScreen)
        screenshot("immersive-short-retry-200.png")
        check(retryBounds.height() >= 48 * density - 1) { "Retry is clipped: $retryBounds" }
        for (label in listOf(R.string.preview_mode_home, R.string.lockscreen_action_done)) {
            findNode { it.isClickable && labels(it).trim() == targetContext.getString(label) }?.let { control ->
                val bounds = Rect().also(control::getBoundsInScreen)
                check(!Rect.intersects(retryBounds, bounds)) { "Retry overlaps controls: $retryBounds vs $bounds" }
            }
        }
        check(retry.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        scrollToNode("short landscape home mode") {
            it.isClickable && labels(it).trim() == targetContext.getString(R.string.preview_mode_home) &&
                Rect().also(it::getBoundsInScreen).height() >= 48 * density - 1
        }
        awaitNode("short landscape metadata after scrolling") { it.text?.toString() == sample.title }
        screenshot("inset-short-landscape-metadata-200.png")
    }

    private fun shortClock() {
        render {
            Column {
                Box(Modifier.size(width = 280.dp, height = 96.dp)) {
                    ScaledPreviewClock(LockscreenClockStyle.ROMBO, LockscreenClockColor.PURE_WHITE,
                        Modifier.fillMaxSize())
                }
            }
        }
        awaitNode("ROMBO hour") { it.text?.toString()?.matches(Regex("\\d{2}")) == true }
        screenshot("immersive-short-clock.png")
        val digits = mutableListOf<Rect>()
        fun collect(node: AccessibilityNodeInfo) {
            if (node.isVisibleToUser && node.text?.toString()?.matches(Regex("\\d{2}")) == true) {
                digits += Rect().also(node::getBoundsInScreen)
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let(::collect)
        }
        uiAutomation.rootInActiveWindow?.let(::collect)
        check(digits.size == 2 && digits.all { it.height() > 0 } &&
            kotlin.math.abs(digits[0].height() - digits[1].height()) <= 2) {
            "ROMBO clips its minutes in a 96dp viewport: $digits"
        }
    }

    private fun shadingSwitch() {
        render {
            var config by remember { mutableStateOf(LockscreenConfig()) }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                PreviewCustomizationPanel(
                    mode = PreviewMode.LOCK,
                    config = config,
                    onCustomize = {},
                    onShadingChange = { config = config.copy(isDepthEnabled = it) },
                    onLockModeClick = {},
                )
            }
        }
        awaitNode("shading control") { it.isCheckable }
        val control = findNode { it.isCheckable }!!
        val label = targetContext.getString(R.string.preview_shading)
        check(label in labels(control)) { "Checked shading control has no accessible name: ${labels(control)}" }
        val before = control.isChecked
        check(control.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Shading control is not actionable" }
        awaitNode("changed shading state") { it.isCheckable && it.isChecked != before && label in labels(it) }
    }

    private fun oneUiActions() {
        val sample = Wallpaper("gallery-test", "Ocean test", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
        render {
            var mode by remember { mutableStateOf(PreviewMode.LOCK) }
            var applied by remember { mutableStateOf(false) }
            Column {
                if (applied) Text("Apply callback received")
                PreviewStudioContent(listOf(sample), rememberPagerState { 1 }, sample, mode,
                    LockscreenConfig(), { mode = it }, {}, {}, {}, {}, {}, {}, { applied = true })
            }
        }
        val apply = awaitNode("floating Done") { it.isClickable && targetContext.getString(R.string.lockscreen_action_done) in labels(it) }
        val bounds = Rect().also(apply::getBoundsInScreen)
        check(bounds.top < targetContext.resources.displayMetrics.heightPixels / 4) { "Apply remains at the bottom: $bounds" }
        awaitNode("compact save action") { it.isClickable && "Simpan" in labels(it) }
        check(apply.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("apply callback") { it.text?.toString() == "Apply callback received" }
        screenshot("oneui-light.png")
    }

    private fun largeDock() {
        render {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                    PreviewCustomizationPanel(PreviewMode.LOCK, LockscreenConfig(), {}, {}, {})
                }
            }
        }
        val shading = awaitNode("large shading control") { it.isCheckable && targetContext.getString(R.string.preview_shading) in labels(it) }
        val bounds = Rect().also(shading::getBoundsInScreen)
        check(bounds.height() >= 48 * targetContext.resources.displayMetrics.density - 1)
        screenshot("oneui-controls-200.png")
    }

    private fun compactDock() {
        render { Column(Modifier.padding(16.dp)) { PreviewCustomizationPanel(PreviewMode.LOCK, LockscreenConfig(), {}, {}, {}) } }
        for (label in listOf("Jam", "Warna", "Bayangan", "Simpan")) {
            val action = awaitNode("compact $label") { it.isClickable && label in labels(it) }
            val bounds = Rect().also(action::getBoundsInScreen)
            val height = bounds.height() / targetContext.resources.displayMetrics.density
            check(height in 47.5f..64.5f) { "$label target must be 48–64dp, was $height" }
        }
        screenshot("inset-compact-dock.png")
    }

    private fun dualTargets(fontScale: Float) {
        val image = Wallpaper("dual-captured-$fontScale", "Captured dual wallpaper $fontScale", "Dual Artist", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
        val controller = WallpaperApplyController().apply { open(image) }
        val applied = AtomicReference<Pair<String, Int>>()
        render {
            val density = LocalDensity.current
            val scope = rememberCoroutineScope()
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                ApplyWallpaperScreen(image, LockscreenConfig(), controller.selectedTarget, controller.status, controller::selectTarget,
                    { scope.launch { controller.confirm { captured, target -> applied.set(captured.id to target.flag) } } }, {})
            }
        }
        fun target(label: String) = awaitNode("$label preview card") {
            it.isClickable && it.isCheckable && label in labels(it) && image.title in labels(it)
        }
        val lockLabel = targetContext.getString(R.string.preview_mode_lock)
        val homeLabel = targetContext.getString(R.string.preview_mode_home)
        val lock = target(lockLabel)
        val home = target(homeLabel)
        // Compose exports selectable state as checkable/checked on this Android host.
        check(lock.isChecked && home.isChecked) { "First opening should select both preview cards" }
        check(findNode { it.className?.toString() == "android.widget.CheckBox" } == null) {
            "Target cards must not expose separate checkbox controls"
        }
        val lockBounds = Rect().also(lock::getBoundsInScreen)
        val homeBounds = Rect().also(home::getBoundsInScreen)
        check(lockBounds.right <= homeBounds.left) { "Target previews must appear side by side: $lockBounds, $homeBounds" }
        check(applied.get() == null) { "Opening the screen must not apply wallpaper" }
        // Tap the image area, away from its label, to prove the whole preview is interactive.
        val tapTime = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(tapTime, SystemClock.uptimeMillis(), action,
                homeBounds.exactCenterX(), homeBounds.top + homeBounds.height() / 3f, 0)
            try { check(uiAutomation.injectInputEvent(event, true)) } finally { event.recycle() }
        }
        waitForIdleSync()
        check(controller.selectedTarget == WallpaperTarget.LOCK)
        awaitNode("only lock selected") { it.isClickable && it.isCheckable && lockLabel in labels(it) && it.isChecked }
        awaitNode("home unselected") { it.isClickable && it.isCheckable && homeLabel in labels(it) && !it.isChecked }
        check(target(lockLabel).performAction(AccessibilityNodeInfo.ACTION_CLICK))
        waitForIdleSync()
        check(controller.selectedTarget == null)
        val disabled = scrollToNode("disabled apply with no selected target") {
            it.isClickable && targetContext.getString(R.string.apply_confirm) in labels(it) && !it.isEnabled
        }
        disabled.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        waitForIdleSync()
        check(applied.get() == null) { "No selected screen must not apply" }
        check(target(homeLabel).performAction(AccessibilityNodeInfo.ACTION_CLICK))
        waitForIdleSync()
        check(controller.selectedTarget == WallpaperTarget.HOME)
        awaitNode("lock unselected") { it.isClickable && it.isCheckable && lockLabel in labels(it) && !it.isChecked }
        awaitNode("only home selected") { it.isClickable && it.isCheckable && homeLabel in labels(it) && it.isChecked }
        screenshot("inset-dual-home-selected-$fontScale.png")
        check(scrollToNode("explicit apply") { it.isClickable && it.isEnabled && targetContext.getString(R.string.apply_confirm) in labels(it) }
            .performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("simulated application success") { it.text?.toString() == targetContext.getString(R.string.wallpaper_applied_success) }
        check(applied.get() == image.id to 1) { "Wrong captured wallpaper/target: ${applied.get()}" }
    }

    /** Only deferred fake operations are used; no WallpaperManager call is reachable here. */
    private fun applyPopupFlow() {
        val image = Wallpaper("popup-flow", "Popup Ocean", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
        val controller = WallpaperApplyController().apply { open(image); selectTarget(WallpaperTarget.LOCK) }
        val loaded = CompletableDeferred<Unit>()
        val installed = CompletableDeferred<Unit>()
        val calls = AtomicInteger()
        val homeVisits = AtomicInteger()
        render {
            val scope = rememberCoroutineScope()
            if (controller.isVisible) ApplyWallpaperScreen(image, LockscreenConfig(), controller.selectedTarget, controller.status,
                controller::selectTarget, {
                    scope.launch { controller.confirm { _, target ->
                        check(target == WallpaperTarget.LOCK)
                        calls.incrementAndGet()
                        loaded.await()
                        controller.markInstalling()
                        installed.await()
                    } }
                }, controller::dismiss, stage = controller.stage,
                onFeedbackDismissRequest = controller::returnToSelection,
                onSuccess = { if (controller.consumeSuccess()) homeVisits.incrementAndGet() })
            else Text("Popup test Home")
        }
        check(scrollToNode("start fake apply") { it.isClickable && it.isEnabled && targetContext.getString(R.string.apply_confirm) in labels(it) }
            .performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("preparing original image") { it.text?.toString() == targetContext.getString(R.string.apply_preparing) }
        val card = awaitNode("nine by sixteen popup") { it.contentDescription?.toString() == targetContext.getString(R.string.apply_popup_description) }
        val bounds = Rect().also(card::getBoundsInScreen)
        check(kotlin.math.abs(bounds.width().toFloat() / bounds.height() - 9f / 16f) < 0.01f) { "Wrong popup ratio: $bounds" }
        // Capture the settled dialog rather than its platform window fade-in.
        SystemClock.sleep(350)
        screenshot("apply-popup-preparing.png")
        sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        waitForIdleSync()
        check(controller.isApplying && calls.get() == 1 && homeVisits.get() == 0)
        runOnMainSync { loaded.complete(Unit) }
        awaitNode("installing selected lock target") { it.text?.toString() == targetContext.getString(R.string.apply_installing_lock) }
        check(findNode { it.text?.toString() == targetContext.getString(R.string.wallpaper_applied_success) } == null)
        screenshot("apply-popup-installing.png")
        runOnMainSync { installed.complete(Unit) }
        awaitNode("actual fake operation succeeded") { it.text?.toString() == targetContext.getString(R.string.wallpaper_applied_success) }
        check(homeVisits.get() == 0) { "Success confirmation must precede Home" }
        // Snapshot after the 550ms image reveal, within the 900ms confirmation.
        SystemClock.sleep(600)
        screenshot("apply-popup-success.png")
        awaitNode("returned Home") { it.text?.toString() == "Popup test Home" }
        check(homeVisits.get() == 1 && calls.get() == 1)
        check(!controller.consumeSuccess()) { "Success cannot navigate twice" }
    }

    private fun applyPopupRetry() {
        val image = Wallpaper("popup-retry", "Popup Retry Ocean", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
        val controller = WallpaperApplyController().apply { open(image); selectTarget(WallpaperTarget.HOME) }
        val calls = AtomicInteger()
        val navigated = AtomicInteger()
        render {
            val scope = rememberCoroutineScope()
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                ApplyWallpaperScreen(image, LockscreenConfig(), controller.selectedTarget, controller.status,
                    controller::selectTarget, { scope.launch { controller.confirm { captured, target ->
                        check(captured.id == image.id && target == WallpaperTarget.HOME)
                        calls.incrementAndGet()
                        throw java.io.IOException("Simulated error")
                    } } }, controller::dismiss, stage = controller.stage,
                    onFeedbackDismissRequest = controller::returnToSelection, onSuccess = { navigated.incrementAndGet() })
            }
        }
        fun confirm() = scrollToNode("fake failing apply") {
            it.isClickable && it.isEnabled && targetContext.getString(R.string.apply_confirm) in labels(it)
        }.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        check(confirm())
        awaitNode("failure title") { it.text?.toString() == targetContext.getString(R.string.apply_failure_title) }
        val retry = scrollToNode("popup retry") { it.isClickable && targetContext.getString(R.string.preview_save_retry) in labels(it) }
        val retryLabel = awaitNode("large font retry label") { it.text?.toString() == targetContext.getString(R.string.preview_save_retry) }
        val labelBounds = Rect().also(retryLabel::getBoundsInScreen)
        // At least one 14sp glyph line at 200%; accessibility bounds can omit line spacing.
        check(labelBounds.height() >= 28 * targetContext.resources.displayMetrics.density - 1) {
            "Dialog lost 200 percent font scale: retry label is only ${labelBounds.height()}px high"
        }
        SystemClock.sleep(350)
        screenshot("apply-popup-error-large-font.png")
        check(retry.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("retry finished") { it.text?.toString() == targetContext.getString(R.string.apply_failure_title) }
        check(calls.get() == 2)
        check(scrollToNode("return to target selection") { it.isClickable && targetContext.getString(R.string.action_back) in labels(it) }
            .performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("selection restored") { it.text?.toString() == targetContext.getString(R.string.apply_sheet_title) }
        check(controller.status == WallpaperApplyStatus.READY && controller.selectedTarget == WallpaperTarget.HOME)
        check(navigated.get() == 0 && controller.wallpaper == image)
    }

    private fun shortApplyPopup() {
        val image = Wallpaper("popup-short", "Short Ocean", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
        val dismissed = AtomicInteger()
        val retried = AtomicInteger()
        render {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                // A 320dp viewport with 48dp reserved for system bars.
                WallpaperApplyFeedbackDialog(image, WallpaperTarget.BOTH, WallpaperApplyStatus.ERROR, WallpaperApplyStage.PREPARING,
                    { retried.incrementAndGet() }, { dismissed.incrementAndGet() }, {}, modifier = Modifier.size(340.dp, 272.dp))
            }
        }
        val card = awaitNode("short popup") { it.contentDescription?.toString() == targetContext.getString(R.string.apply_popup_description) }
        val bounds = Rect().also(card::getBoundsInScreen)
        check(kotlin.math.abs(bounds.width().toFloat() / bounds.height() - 9f / 16f) < 0.01f) { "Stretched short popup: $bounds" }
        check(bounds.height() <= 224 * targetContext.resources.displayMetrics.density + 1) {
            "Short popup test is showing a previous full-height dialog: $bounds"
        }
        val retry = scrollToNode("short popup retry") { it.isClickable && targetContext.getString(R.string.preview_save_retry) in labels(it) }
        val retryBounds = Rect().also(retry::getBoundsInScreen)
        check(bounds.contains(retryBounds)) { "Retry action is outside the card: $retryBounds vs $bounds" }
        val retryLabel = awaitNode("readable short retry label") { it.text?.toString() == targetContext.getString(R.string.preview_save_retry) }
        val retryLabelBounds = Rect().also(retryLabel::getBoundsInScreen)
        val density = targetContext.resources.displayMetrics.density
        check(retryLabelBounds.width() >= 56 * density - 1 && retryLabelBounds.height() <= 80 * density + 1) {
            "Short popup retry text must fit within two readable lines at 200 percent: $retryLabelBounds"
        }
        check(retryBounds.height() >= 48 * density - 1)
        screenshot("apply-popup-short-retry-large-font.png")
        check(retry.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Short popup retry is not actionable" }
        check(retried.get() == 1 && dismissed.get() == 0)
        val back = scrollToNode("short popup recovery") { it.isClickable && targetContext.getString(R.string.action_back) in labels(it) }
        val actionBounds = Rect().also(back::getBoundsInScreen)
        check(bounds.contains(actionBounds)) { "Recovery action is outside the card: $actionBounds vs $bounds" }
        check(actionBounds.height() >= 48 * density - 1)
        val backLabel = awaitNode("readable short Back label") { it.text?.toString() == targetContext.getString(R.string.action_back) }
        val backLabelBounds = Rect().also(backLabel::getBoundsInScreen)
        check(backLabelBounds.width() >= 56 * density - 1 && backLabelBounds.height() <= 40 * density + 1) {
            "Short popup Back text must stay on one readable line at 200 percent: $backLabelBounds"
        }
        screenshot("apply-popup-short-large-font.png")
        check(back.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Short popup recovery is not actionable" }
        check(dismissed.get() == 1)
    }

    private fun dualTargetRetry() {
        val image = Wallpaper("dual-retry", "Missing dual preview", "Dual Artist", "Nature",
            imageUrl = "file:///missing-dual-preview-regression.jpg")
        val controller = WallpaperApplyController().apply { open(image) }
        val applied = AtomicReference<Pair<String, Int>>()
        render {
            val scope = rememberCoroutineScope()
            CompositionLocalProvider(LocalConnectionState provides ConnectionState.UNAVAILABLE) {
                ApplyWallpaperScreen(image, LockscreenConfig(), controller.selectedTarget, controller.status, controller::selectTarget,
                    { scope.launch { controller.confirm { captured, target -> applied.set(captured.id to target.flag) } } }, {})
            }
        }
        val retry = awaitNode("accessible retry within dual preview") {
            it.isClickable && it.isEnabled && labels(it).trim() == targetContext.getString(R.string.image_retry)
        }
        val bounds = Rect().also(retry::getBoundsInScreen)
        check(bounds.height() >= 48 * targetContext.resources.displayMetrics.density - 1) { "Retry is clipped: $bounds" }
        check(retry.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("retry available again for missing image") {
            it.isClickable && it.isEnabled && labels(it).trim() == targetContext.getString(R.string.image_retry)
        }
        waitForIdleSync()
        check(controller.selectedTarget == WallpaperTarget.BOTH) { "Image retry must not toggle a target" }
        check(applied.get() == null) { "Image retry must not apply a wallpaper" }
        screenshot("inset-dual-accessible-retry.png")
    }

    private fun saveToast() {
        val image = Wallpaper("toast", "Toast geometry ocean", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
        render {
            var status by remember { mutableStateOf(WallpaperSaveStatus.READY) }
            PreviewStudioContent(listOf(image), rememberPagerState { 1 }, image, PreviewMode.LOCK,
                LockscreenConfig(), {}, {}, {}, {}, {}, {}, {}, {},
                onSaveClick = { status = WallpaperSaveStatus.SUCCESS },
                saveFeedback = { WallpaperSaveFeedback(image.title, status, WallpaperSaveFailure.STORAGE, {}, {}) })
        }
        val before = Rect().also(awaitNode("toast baseline wallpaper") { it.contentDescription?.toString() == image.title }::getBoundsInScreen)
        screenshot("inset-save-before.png")
        // Accessibility bounds exclude pixels covered by a later Compose overlay.
        // Compare the static ocean below the clock to catch real resizing/repositioning.
        val sample = Rect(before.left + before.width() / 4, before.top + before.height() / 2,
            before.right - before.width() / 4, before.top + before.height() * 3 / 4)
        val baselinePixels = imageSample(sample)
        check(awaitNode("trigger simulated save") { it.isClickable && "Simpan" in labels(it) }
            .performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("custom save toast") { it.text?.toString() == targetContext.getString(R.string.preview_save_success, image.title) }
        val during = Rect().also(awaitNode("wallpaper during toast") { it.contentDescription?.toString() == image.title }::getBoundsInScreen)
        screenshot("inset-save-toast.png")
        check(before.left == during.left && before.top == during.top && before.right == during.right) {
            "Save toast moves the preview: $before -> $during"
        }
        check(sample.bottom < during.bottom) { "Toast obscures the image stability sample: $sample vs $during" }
        check(baselinePixels.contentEquals(imageSample(sample))) { "Save toast resizes or shifts the rendered wallpaper" }
        val deadline = SystemClock.uptimeMillis() + 12_000
        while (SystemClock.uptimeMillis() < deadline && findNode { it.text?.toString() == targetContext.getString(R.string.preview_save_success, image.title) } != null) {
            SystemClock.sleep(100)
        }
        check(findNode { it.text?.toString() == targetContext.getString(R.string.preview_save_success, image.title) } == null) { "Save result remains permanently visible" }
        val after = Rect().also(awaitNode("wallpaper after toast") { it.contentDescription?.toString() == image.title }::getBoundsInScreen)
        check(before == after) { "Expired toast changes the preview: $before -> $after" }
        check(baselinePixels.contentEquals(imageSample(sample))) { "Expired toast changes the rendered wallpaper" }
        File(targetContext.cacheDir, "toast-geometry.txt").writeText(
            "before=$before\nduring_visible=$during\nafter=$after\nsample=$sample\npixels_unchanged=true\n")
    }

    private fun imageSample(bounds: Rect): IntArray {
        val frame = captureFrame()
        return try {
            IntArray(bounds.width() * bounds.height()).also {
                frame.getPixels(it, 0, bounds.width(), bounds.left, bounds.top, bounds.width(), bounds.height())
            }
        } finally {
            frame.recycle()
        }
    }

    private fun galleryOriginal() = runBlocking {
        val image = Wallpaper("export-regression", "GalleryRegression", "Test", "Test",
            imageUrl = "https://example.com/preview.jpg", downloadUrl = "https://example.com/original.jpg")
        val bytes = targetContext.resources.openRawResource(R.drawable.hyperos_ocean_blue).use { it.readBytes() }
        val requests = mutableListOf<String>()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            requests += chain.request().url.toString()
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body(bytes.toResponseBody("image/jpeg".toMediaType())).build()
        }.build()
        val result = WallpaperGalleryExporter(targetContext, client).save(image)
        val uri = Uri.parse(result.uri)
        try {
            check(requests == listOf(image.downloadUrl)) { "Export downloaded the preview instead of the original: $requests" }
            val actual = targetContext.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
            check(bytes.contentEquals(actual)) { "Gallery export changed the original bytes" }
            check(result.mimeType == "image/jpeg")
            val columns = arrayOf(MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.RELATIVE_PATH, MediaStore.Images.Media.IS_PENDING)
            targetContext.contentResolver.query(uri, columns, null, null, null)!!.use { cursor ->
                check(cursor.moveToFirst())
                check(cursor.getString(0).endsWith(".jpg"))
                check(cursor.getString(1) == "Pictures/SukiWalls/")
                check(cursor.getInt(2) == 0) { "Saved row is still pending" }
            }
            File(targetContext.cacheDir, "gallery-regression.txt").writeText("uri=${result.uri}\nbytes=${bytes.size}\nsha256=${MessageDigest.getInstance("SHA-256").digest(actual).joinToString("") { "%02x".format(it) }}\npath=Pictures/SukiWalls/\npending=0\n")
        } finally {
            check(targetContext.contentResolver.delete(uri, null, null) == 1) { "Cannot remove test export" }
        }
        check(File(targetContext.cacheDir, "gallery-export").listFiles().orEmpty().isEmpty())
    }

    private fun invalidOriginal() = runBlocking {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body("<html>not an image</html>".toResponseBody("text/html".toMediaType())).build()
        }.build()
        try {
            WallpaperGalleryExporter(targetContext, client).save(Wallpaper("bad", "GalleryRegressionInvalid", "Test", "Test", imageUrl = "https://example.com/bad"))
            error("Invalid original was accepted")
        } catch (_: com.gdgocwidyatama.sukiwalls.data.gallery.OriginalImageUnavailable) { }
        check(File(targetContext.cacheDir, "gallery-export").listFiles().orEmpty().isEmpty())
    }

    private fun truncatedOriginal() = runBlocking {
        val original = targetContext.resources.openRawResource(R.drawable.hyperos_ocean_blue).use { it.readBytes() }
        val truncated = original.copyOf(original.size * 3 / 4)
        // This is the dangerous input: transport length is correct and BitmapFactory accepts it.
        checkNotNull(BitmapFactory.decodeByteArray(truncated, 0, truncated.size)).recycle()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body(truncated.toResponseBody("image/jpeg".toMediaType())).build()
        }.build()
        var unexpected: com.gdgocwidyatama.sukiwalls.data.gallery.SavedWallpaper? = null
        var rejected = false
        try {
            unexpected = WallpaperGalleryExporter(targetContext, client).save(
                Wallpaper("truncated", "GalleryRegressionTruncated", "Test", "Test", imageUrl = "https://example.com/truncated.jpg"))
        } catch (_: com.gdgocwidyatama.sukiwalls.data.gallery.OriginalImageUnavailable) {
            rejected = true
        } finally {
            unexpected?.let { check(targetContext.contentResolver.delete(Uri.parse(it.uri), null, null) == 1) }
        }
        check(rejected) { "Partially decodable truncated original was published as a successful save" }
        check(File(targetContext.cacheDir, "gallery-export").listFiles().orEmpty().isEmpty())
    }

    private fun permissionRecovery() {
        render {
            var opened by remember { mutableStateOf(false) }
            Column(Modifier.padding(16.dp)) {
                Text("Permanent permission recovery case")
                WallpaperSaveFeedback("Captured Ocean", WallpaperSaveStatus.ERROR,
                    WallpaperSaveFailure.PERMISSION_SETTINGS, {}, {},
                    onOpenSettings = { opened = true })
                if (opened) Text("Settings recovery requested")
            }
        }
        awaitNode("permission recovery case") { it.text?.toString() == "Permanent permission recovery case" }
        val settings = awaitNode("settings recovery action") {
            it.isClickable && targetContext.getString(R.string.preview_save_settings) in labels(it)
        }
        check(settings.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        awaitNode("settings recovery callback") { it.text?.toString() == "Settings recovery requested" }
        screenshot("oneui-permission-recovery.png")
    }

    private fun screenshot(name: String) {
        captureFrame().let { bitmap ->
            try {
                File(targetContext.cacheDir, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                bitmap.recycle()
            }
        }
    }

    private fun waitForRenderedFrame() {
        val ready = CountDownLatch(1)
        runOnMainSync { activity.window.decorView.postOnAnimation { activity.window.decorView.postOnAnimation { ready.countDown() } } }
        check(ready.await(5, TimeUnit.SECONDS))
    }

    private fun captureFrame(): Bitmap {
        waitForRenderedFrame()
        return checkNotNull(uiAutomation.takeScreenshot())
    }

    private fun narrowRetry() {
        render {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                var retried by remember { mutableStateOf(false) }
                Column(Modifier.padding(16.dp)) {
                    Box(Modifier.size(width = 157.dp, height = 340.dp)) {
                        ImageUnavailable(offline = true, onRetry = { retried = true },
                            presentation = ImageFailurePresentation.EXPANDED)
                    }
                    if (retried) Text("Retry received")
                }
            }
        }
        val label = targetContext.getString(R.string.image_retry)
        val retry = awaitNode("visible retry button") { it.isClickable && label in labels(it) }
        val bounds = Rect().also(retry::getBoundsInScreen)
        val minimumHeight = 48 * targetContext.resources.displayMetrics.density
        check(bounds.height() >= minimumHeight - 1) {
            "Retry touch target is clipped: ${bounds.height()}px; expected at least ${minimumHeight}px"
        }
        val text = awaitNode("retry label") { label == it.text?.toString() }
        val textBounds = Rect().also(text::getBoundsInScreen)
        // Accessibility can expose new semantics before the compositor displays them.
        val frameReady = CountDownLatch(1)
        runOnMainSync {
            activity.window.decorView.postOnAnimation {
                activity.window.decorView.postOnAnimation { frameReady.countDown() }
            }
        }
        check(frameReady.await(5, TimeUnit.SECONDS)) { "Retry frame did not render" }
        checkNotNull(uiAutomation.takeScreenshot()) { "Retry screenshot was unavailable" }.let { screenshot ->
            File(targetContext.cacheDir, "preview-retry-200.png").outputStream().use {
                screenshot.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            screenshot.recycle()
        }
        check(bounds.contains(textBounds) && textBounds.height() > 0) { "Retry label is clipped: $textBounds in $bounds" }
        val minimumTextHeight = 28 * targetContext.resources.displayMetrics.density
        check(textBounds.height() >= minimumTextHeight - 1) {
            "Retry label has less than one 14sp line at 200 percent: ${textBounds.height()}px; expected ${minimumTextHeight}px"
        }
        check(retry.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Retry button is not actionable" }
        awaitNode("retry callback result") { it.text?.toString() == "Retry received" }
    }

    private fun labels(node: AccessibilityNodeInfo): String = buildList {
        node.text?.let { add(it.toString()) }
        node.contentDescription?.let { add(it.toString()) }
        for (index in 0 until node.childCount) node.getChild(index)?.let { add(labels(it)) }
    }.joinToString(" ")

    private fun findNode(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && predicate(node)) return node
            for (index in 0 until node.childCount) node.getChild(index)?.let { child ->
                visit(child)?.let { return it }
            }
            return null
        }
        return uiAutomation.rootInActiveWindow?.let(::visit)
    }

    private fun awaitNode(description: String, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 5_000
        do {
            findNode(predicate)?.let { return it }
            SystemClock.sleep(50)
        } while (SystemClock.uptimeMillis() < deadline)
        error("Missing $description in the rendered accessibility tree")
    }

    private fun scrollToNode(description: String, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        repeat(8) {
            findNode(predicate)?.let { return it }
            findNode { it.isScrollable }?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            SystemClock.sleep(300)
        }
        return awaitNode(description, predicate)
    }
}
