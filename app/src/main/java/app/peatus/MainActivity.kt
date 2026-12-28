package app.peatus

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import app.peatus.board.Board
import app.peatus.data.LOCATION_PERMISSIONS
import app.peatus.data.Locator
import app.peatus.data.Places
import app.peatus.data.TransitApi
import app.peatus.ui.Access
import app.peatus.ui.BoardScreen
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Look
import app.peatus.ui.theme.Looks
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val REFRESH_MS = 20_000L
private const val TICK_MS = 5_000L

class MainActivity : ComponentActivity() {
    private lateinit var board: Board
    private lateinit var locator: Locator
    private var access by mutableStateOf(Access.OK)

    private val askLocation =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            checkAccess()
            locator.stop()
            locator.start()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val places = Places(this)
        board = Board(TransitApi(cacheDir), places, getSharedPreferences("stops", MODE_PRIVATE))
        locator = Locator(this) {
            val first = !board.located
            board.moveTo(it.latitude, it.longitude)
            if (first) lifecycleScope.launch { board.refresh() }
        }
        Looks.load(this)
        Langs.load(this)
        setContent {
            val backdrop = Looks.current.backdrop
            val light = Looks.current == Look.PAPER
            SideEffect { paintBars(backdrop.toArgb(), light) }
            BoardScreen(
                board,
                access,
                onFixAccess = ::fixAccess,
                onRefresh = { lifecycleScope.launch { board.refresh() } },
                onSearch = { query -> search(places, query) },
            )
        }
        if (!locator.allowed()) askLocation.launch(LOCATION_PERMISSIONS)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    while (true) {
                        board.refresh()
                        delay(REFRESH_MS)
                    }
                }
                while (true) {
                    board.now = System.currentTimeMillis()
                    delay(TICK_MS)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        checkAccess()
        locator.start()
    }

    override fun onStop() {
        locator.stop()
        super.onStop()
    }

    /** Moves the board to a typed address; returns what went wrong, if anything. */
    private suspend fun search(places: Places, query: String): String? {
        val place = try {
            places.find(query) ?: return Langs.text.addressNotFound
        } catch (e: java.io.IOException) {
            return Langs.text.searchUnavailable
        }
        board.lookAt(place)
        lifecycleScope.launch { board.refresh() }
        return null
    }

    /** The system bars take the colour of the theme. */
    private fun paintBars(color: Int, light: Boolean) {
        window.statusBarColor = color
        window.navigationBarColor = color
        WindowCompat.getInsetsController(window, window.decorView).run {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    private fun checkAccess() {
        access = when {
            !locator.allowed() -> Access.NO_PERMISSION
            !locator.enabled() -> Access.LOCATION_OFF
            else -> Access.OK
        }
    }

    private fun fixAccess() {
        val intent = if (access == Access.LOCATION_OFF) {
            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        }
        startActivity(intent)
    }
}
