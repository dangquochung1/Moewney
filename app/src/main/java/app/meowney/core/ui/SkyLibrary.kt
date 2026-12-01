package app.meowney.core.ui

import android.content.res.AssetManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import app.meowney.core.sprite.SpriteAtlas

/**
 * The planets under the cat (assets/planet, made by tools/pack_assets.py), loaded once each.
 * The sky around them is painted, not loaded: see [drawSeasonSky].
 */
class SkyLibrary(private val assets: AssetManager) {
    private val planets = HashMap<String, ImageBitmap>()

    /** "earth" or "moon": the ground under the cat. */
    fun planet(name: String): ImageBitmap = synchronized(planets) {
        planets.getOrPut(name) { SpriteAtlas.loadBitmap(assets, "planet/$name.png") }
    }
}

/**
 * While shown, the status bar icons are light when [darkBehind] (a night sky behind them) and
 * dark otherwise; the app's normal dark icons come back when this leaves the screen.
 */
@Composable
fun StatusBarIcons(darkBehind: Boolean) {
    val view = androidx.compose.ui.platform.LocalView.current
    if (view.isInEditMode) return
    androidx.compose.runtime.DisposableEffect(darkBehind) {
        val window = (view.context as? android.app.Activity)?.window
        val controller = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = !darkBehind
        onDispose { controller?.isAppearanceLightStatusBars = true }
    }
}
