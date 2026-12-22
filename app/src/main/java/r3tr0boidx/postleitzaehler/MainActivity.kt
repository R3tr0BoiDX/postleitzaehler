package r3tr0boidx.postleitzaehler

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.time.LocalDate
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
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        setContent {
            var design by remember { mutableStateOf(Design.valueOf(prefs.getString("design", null) ?: Design.System.name)) }
            val dark = design.isDark()
            LaunchedEffect(dark) { matchSystemBars(dark) }
            AppTheme(dark) {
                App(db, dark, design) {
                    design = it
                    prefs.edit().putString("design", it.name).apply()
                    applyToSplash(it)
                }
            }
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}

@Composable
private fun App(db: Db, dark: Boolean, design: Design, onDesign: (Design) -> Unit) {
    var showList by rememberSaveable { mutableStateOf(false) }
    var byCount by rememberSaveable { mutableStateOf(false) }
    var pickDesign by rememberSaveable { mutableStateOf(false) }

    if (showList) {
        BackHandler { showList = false }
        ListScreen(db, byCount, onSort = { byCount = it }, onBack = { showList = false })
    } else {
        InputScreen(db, dark, onDesign = { pickDesign = true }, onList = { showList = true })
    }
    if (pickDesign) DesignDialog(design, onDesign, onDismiss = { pickDesign = false })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InputScreen(db: Db, dark: Boolean, onDesign: () -> Unit, onList: () -> Unit) {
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

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Postleitzähler") },
            actions = {
                if (dark) IconAction(R.drawable.dark_mode, "Design wählen, aktuell dunkel", onDesign)
                else IconAction(R.drawable.light_mode, "Design wählen, aktuell hell", onDesign)
                IconAction(R.drawable.list, "Liste öffnen", onList)
            },
        )
    }) { padding ->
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListScreen(db: Db, byCount: Boolean, onSort: (Boolean) -> Unit, onBack: () -> Unit) {
    var cleared by remember { mutableStateOf(false) }
    val totals = remember(byCount, cleared) { db.totals(byCount) }
    val visitors = totals.sumOf { it.count }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Postleitzahlen") },
            navigationIcon = { IconAction(R.drawable.arrow_back, "Zurück", onBack) },
            actions = {
                if (totals.isNotEmpty()) {
                    IconAction(R.drawable.share, "Exportieren") { context.shareCsv(db) }
                    ListMenu(byCount, onSort, onDelete = { confirmDelete = true })
                }
            },
        )
    }) { padding ->
        if (totals.isEmpty()) {
            Column(Modifier.padding(padding).padding(32.dp).fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                Text("Noch nichts gezählt", style = typography.headlineSmall)
                Text("Eingegebene Postleitzahlen erscheinen hier.", color = colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }
        LazyColumn(
            Modifier.padding(top = padding.calculateTopPadding()).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            item {
                Surface(color = colorScheme.primaryContainer, shape = shapes.extraLarge) {
                    Row(Modifier.fillMaxWidth().padding(24.dp, 16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Besucher gesamt", style = typography.titleMedium)
                        Text("$visitors", style = typography.displaySmall)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(16.dp, 12.dp, 16.dp, 4.dp), Arrangement.SpaceBetween) {
                    Text("PLZ", style = typography.labelLarge, color = colorScheme.onSurfaceVariant)
                    Text("Anzahl", style = typography.labelLarge, color = colorScheme.onSurfaceVariant)
                }
            }
            itemsIndexed(totals, key = { _, it -> it.plz }) { i, total ->
                val abroad = total.plz == ABROAD
                val container = if (abroad) colorScheme.tertiaryContainer else colorScheme.surfaceContainerHigh
                val text = if (abroad) colorScheme.onTertiaryContainer else colorScheme.onSurface
                SegmentedListItem(
                    shapes = ListItemDefaults.segmentedShapes(i, totals.size),
                    colors = ListItemDefaults.segmentedColors(container, contentColor = text, trailingContentColor = text),
                    trailingContent = { Text("${total.count}", style = typography.titleLarge) },
                ) { Text(total.plz, style = typography.titleLarge) }
            }
        }
    }

    if (confirmDelete) DeleteDialog(
        visitors,
        onExport = { context.shareCsv(db) },
        onDelete = { db.clear(); cleared = !cleared; confirmDelete = false },
        onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun ListMenu(byCount: Boolean, onSort: (Boolean) -> Unit, onDelete: () -> Unit) = Box {
    var open by remember { mutableStateOf(false) }
    IconAction(R.drawable.more_vert, "Weitere Optionen") { open = true }
    DropdownMenuPopup(open, onDismissRequest = { open = false }) {
        DropdownMenuGroup(MenuDefaults.groupShape(0, 2)) {
            MenuDefaults.DropdownMenuGroupLabel { Text("Sortieren nach") }
            listOf("PLZ", "Anzahl").forEachIndexed { i, label ->
                SelectableDropdownMenuItem(
                    selected = byCount == (i == 1),
                    onClick = { onSort(i == 1); open = false },
                    text = { Text(label) },
                    shapes = MenuDefaults.itemShape(i, 2),
                    selectedLeadingIcon = { Icon(painterResource(R.drawable.check), null) },
                )
            }
        }
        Spacer(Modifier.height(MenuDefaults.GroupSpacing))
        DropdownMenuGroup(MenuDefaults.groupShape(1, 2)) {
            DropdownMenuItem(
                onClick = { open = false; onDelete() },
                text = { Text("Alle Daten löschen", color = colorScheme.error) },
                shape = MenuDefaults.itemShape(0, 1).shape,
            )
        }
    }
}

@Composable
private fun DeleteDialog(visitors: Int, onExport: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Alle Daten löschen?") },
    text = {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val what = if (visitors == 1) "1 Eintrag wird" else "$visitors Einträge werden"
            Text("$what endgültig gelöscht. Das lässt sich nicht rückgängig machen.")
            FilledTonalButton(onExport, Modifier.fillMaxWidth()) { Text("Zuerst exportieren") }
        }
    },
    dismissButton = { TextButton(onDismiss) { Text("Abbrechen") } },
    confirmButton = {
        Button(onDelete, colors = ButtonDefaults.buttonColors(colorScheme.error, colorScheme.onError)) { Text("Löschen") }
    },
)

@Composable
private fun DesignDialog(current: Design, onPick: (Design) -> Unit, onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Design") },
    text = {
        Column(Modifier.selectableGroup()) {
            Design.entries.forEach { d ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(d == current, role = Role.RadioButton) { onPick(d) },
                    Arrangement.spacedBy(16.dp),
                    Alignment.CenterVertically,
                ) {
                    RadioButton(d == current, onClick = null)
                    Text(d.label, style = typography.bodyLarge)
                }
            }
        }
    },
    confirmButton = { TextButton(onDismiss) { Text("Fertig") } },
)

@Composable
private fun IconAction(@DrawableRes icon: Int, label: String, onClick: () -> Unit) =
    IconButton(onClick) { Icon(painterResource(icon), label) }

private fun Context.shareCsv(db: Db) {
    val file = File(cacheDir, "export/postleitzahlen-${LocalDate.now()}.csv")
    file.parentFile!!.mkdirs()
    file.writeText(db.csv())
    val uri = FileProvider.getUriForFile(this, "$packageName.export", file)
    val send = Intent(Intent.ACTION_SEND).setType("text/csv").putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(null, uri)
    startActivity(Intent.createChooser(send, null))
}
