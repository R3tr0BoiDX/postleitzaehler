package r3tr0boidx.postleitzaehler

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var db: Db

    /** The app is German on every phone, including the texts Material brings along for screen readers. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        applyOverrideConfiguration(Configuration().apply {
            fontScale = 0f // 0 = undefined, keeps the phone's text size
            setLocale(Locale.GERMANY)
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Db(applicationContext)
        setContent {
            val dark = isSystemInDarkTheme()
            LaunchedEffect(dark) { matchSystemBars(dark) }
            AppTheme(dark) { InputScreen(db, dark) }
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InputScreen(db: Db, dark: Boolean) {
    var digits by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<Job?>(null) }
    val haptics = LocalHapticFeedback.current

    fun count(plz: String) {
        val entry = db.add(plz)
        digits = ""
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        message?.cancel() // the newest entry replaces the message at once instead of queueing behind it
        message = scope.launch {
            val result = snackbar.showSnackbar("$plz gezählt", actionLabel = "Rückgängig", duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) db.undo(entry)
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Postleitzähler") }) }) { padding ->
        Column(
            Modifier.padding(padding).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Digits(digits)
                // Fixed height so nothing jumps; with large text the message may grow into the space around it.
                Box(Modifier.fillMaxWidth().height(76.dp), Alignment.Center) {
                    SnackbarHost(snackbar, Modifier.wrapContentHeight(unbounded = true))
                }
            }
            Button(
                onClick = { count(ABROAD) },
                shapes = keyShapes(),
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(colorScheme.tertiaryContainer, colorScheme.onTertiaryContainer),
            ) { Text(ABROAD, fontSize = 20.sp) }

            Column(Modifier.weight(1.8f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val digit: @Composable RowScope.(String) -> Unit = { d ->
                    Key(onClick = { if (digits.length < 5) digits += d }) { Text(d, fontSize = 38.sp) }
                }
                for (row in listOf("123", "456", "789")) {
                    KeyRow { row.forEach { digit("$it") } }
                }
                KeyRow {
                    Key(onClick = { digits = digits.dropLast(1) }, colors = deleteColors(dark)) {
                        Icon(painterResource(R.drawable.backspace), "Ziffer löschen", Modifier.size(36.dp))
                    }
                    digit("0")
                    Key(onClick = { count(digits) }, enabled = digits.length == 5, colors = enterColors(dark)) {
                        Icon(painterResource(R.drawable.keyboard_return), "Eingabe", Modifier.size(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Digits(digits: String) = Row(
    Modifier.fillMaxWidth().clearAndSetSemantics {
        contentDescription = if (digits.isEmpty()) "Noch keine Ziffer eingegeben" else "Eingegeben: ${digits.toList().joinToString(" ")}"
    },
    horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    repeat(5) { i ->
        Box(
            Modifier.weight(1f).height(76.dp).background(colorScheme.surfaceContainerHigh, RoundedCornerShape(16.dp)),
            Alignment.Center,
        ) { Text(digits.getOrNull(i)?.toString().orEmpty(), fontSize = 44.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun ColumnScope.KeyRow(keys: @Composable RowScope.() -> Unit) =
    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp), content = keys)

@Composable
private fun RowScope.Key(
    onClick: () -> Unit,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(colorScheme.secondaryContainer, colorScheme.onSecondaryContainer),
    content: @Composable RowScope.() -> Unit,
) = Button(
    onClick, keyShapes(), Modifier.weight(1f).fillMaxHeight(), enabled, colors,
    contentPadding = PaddingValues(0.dp), content = content,
)

@Composable
private fun keyShapes() = ButtonDefaults.shapes(RoundedCornerShape(28.dp), pressedShape = RoundedCornerShape(14.dp))
