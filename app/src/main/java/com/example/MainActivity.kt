package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Product
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DebtCollectionDialog
import com.example.ui.screens.EditDebtOrderDialog
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.InvoiceModalDialog
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PosScreen
import com.example.ui.screens.ProductEditorDialog
import com.example.ui.screens.QuickImportDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Indigo700
import com.example.ui.theme.SaverPosTheme
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.PosUiEvent
import com.example.ui.viewmodel.PosViewModel
import com.example.util.Formatters
import com.example.util.InvoicePngHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: PosViewModel by viewModels { PosViewModel.Factory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaverPosTheme {
                SaverPosApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaverPosApp(viewModel: PosViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog states
    var editingProductPair by remember { mutableStateOf<Pair<Boolean, Product?>?>(null) }
    var quickImportProduct by remember { mutableStateOf<Product?>(null) }

    // Text-To-Speech for voice confirmation
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("vi", "VN")
                ttsReady = true
            }
        }
        instance
    }

    // SpeechRecognizer for Vietnamese voice input
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                viewModel.setVoiceListening(true)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                viewModel.setVoiceListening(false)
            }
            override fun onError(error: Int) {
                viewModel.setVoiceListening(false)
                viewModel.setVoiceStatus("Không nghe rõ giọng nói. Bạn có thể gõ lệnh ở ô dưới.")
            }
            override fun onResults(results: Bundle?) {
                viewModel.setVoiceListening(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    viewModel.processVoiceTextCommand(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
            tts.stop()
            tts.shutdown()
        }
    }

    val startListeningAction: () -> Unit = {
        if (speechRecognizer == null) {
            viewModel.notifyMessage("Thiết bị không có dịch vụ nhận diện giọng nói. Hãy dùng ô gõ lệnh AI!", isError = true)
        } else if (uiState.session.isVoiceListening) {
            speechRecognizer.stopListening()
            viewModel.setVoiceListening(false)
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer.startListening(intent)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListeningAction()
        } else {
            viewModel.notifyMessage("Chưa cấp quyền Micro. Bạn có thể gõ lệnh trực tiếp ở ô bên dưới.", isError = true)
        }
    }

    val handleStartVoiceMic: () -> Unit = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startListeningAction()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // SAF JSON Export / Import
    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.getBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    viewModel.notifyMessage("Đã lưu tệp sao lưu JSON thành công!")
                }.onFailure {
                    viewModel.notifyMessage("Không thể lưu tệp sao lưu!", isError = true)
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }.onSuccess { json ->
                    if (json.isNotBlank()) viewModel.restoreFromJson(json)
                }.onFailure {
                    viewModel.notifyMessage("Không thể đọc tệp JSON!", isError = true)
                }
            }
        }
    }

    // Collect UI Events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PosUiEvent.ShowMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(event.message)
                }
                is PosUiEvent.SpeakText -> {
                    if (ttsReady) {
                        tts.speak(event.text, TextToSpeech.QUEUE_FLUSH, null, "pos_tts")
                    }
                }
            }
        }
    }

    if (!uiState.session.isLoggedIn) {
        LoginScreen(
            onLogin = viewModel::login,
            onQuickLogin = viewModel::quickLogin
        )
        return
    }

    // Back button returns from secondary tabs to Dashboard
    if (uiState.session.activeTab != MainTab.DASHBOARD) {
        BackHandler {
            viewModel.switchTab(MainTab.DASHBOARD)
        }
    }

    val navItems = listOf(
        NavDestination(MainTab.DASHBOARD, "Tổng quan", Icons.Filled.BarChart, Icons.Outlined.BarChart),
        NavDestination(MainTab.POS, "Bán AI", Icons.Filled.Mic, Icons.Outlined.Mic),
        NavDestination(MainTab.INVENTORY, "Kho hàng", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
        NavDestination(MainTab.ORDERS, "Đơn & Nợ", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
        NavDestination(MainTab.SETTINGS, "Cài đặt", Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    val debtCount = uiState.debtOrders.size
    val initials = uiState.storeInfo.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "TT" }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Slate900,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(Cobalt600, Indigo700))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = uiState.storeInfo.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${uiState.storeInfo.address} • ${uiState.storeInfo.phone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        if (uiState.session.activeTab != MainTab.POS) {
                            Button(
                                onClick = { viewModel.switchTab(MainTab.POS) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text("+ Bán nhanh", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        IconButton(
                            onClick = viewModel::logout,
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Đăng xuất",
                                tint = Slate500
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { dest ->
                            val selected = uiState.session.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.switchTab(dest.tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (dest.tab == MainTab.ORDERS && debtCount > 0) {
                                                Badge(containerColor = Crimson500) {
                                                    Text(debtCount.toString(), color = Color.White)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        navItems.forEach { dest ->
                            val selected = uiState.session.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.switchTab(dest.tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (dest.tab == MainTab.ORDERS && debtCount > 0) {
                                                Badge(containerColor = Crimson500) {
                                                    Text(debtCount.toString(), color = Color.White)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    when (uiState.session.activeTab) {
                        MainTab.DASHBOARD -> DashboardScreen(
                            uiState = uiState,
                            onApplyCombo = viewModel::applyComboToPos,
                            onOpenDebtModal = { orderId -> viewModel.openDebtModal(orderId) },
                            onOpenQuickImport = { prod -> quickImportProduct = prod },
                            onSelectTopMetric = viewModel::setTopMetric,
                            onNavigateTab = { tab, sub -> viewModel.switchTab(tab, sub) }
                        )
                        MainTab.POS -> PosScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onStartVoiceMic = handleStartVoiceMic
                        )
                        MainTab.INVENTORY -> InventoryScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onOpenProductEditor = { prod -> editingProductPair = true to prod },
                            onOpenQuickImport = { prod -> quickImportProduct = prod }
                        )
                        MainTab.ORDERS -> OrdersScreen(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            storeInfo = uiState.storeInfo,
                            onSaveStoreInfo = viewModel::saveStoreInfo,
                            onExportJson = {
                                val dateTag = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                exportJsonLauncher.launch("SaoLuu_TuanThienLK_$dateTag.json")
                            },
                            onImportJson = {
                                importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            onResetDemoData = viewModel::resetDemoData
                        )
                    }
                }
            }
        }
    }

    // Global Modals
    editingProductPair?.let { (_, product) ->
        ProductEditorDialog(
            initialProduct = product,
            existingCategories = uiState.categories,
            onDismiss = { editingProductPair = null },
            onSave = viewModel::saveProduct
        )
    }

    quickImportProduct?.let { prod ->
        QuickImportDialog(
            product = prod,
            onDismiss = { quickImportProduct = null },
            onConfirmImport = { qty, note ->
                viewModel.quickImport(prod.id, qty, note)
            }
        )
    }

    uiState.debtModalOrder?.let { order ->
        DebtCollectionDialog(
            order = order,
            storeInfo = uiState.storeInfo,
            onDismiss = { viewModel.openDebtModal(null) },
            onPayDebt = { amount -> viewModel.submitDebtPayment(order.id, amount) },
            onCopyReminder = { text ->
                copyToClipboard(context, "Nhắc nợ", text)
                viewModel.notifyMessage("Đã sao chép tin nhắn nhắc nợ! Bạn có thể dán gửi Zalo ngay.")
            },
            onShareReminder = { text ->
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Nhắc công nợ - ${uiState.storeInfo.name}")
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Gửi tin nhắn nhắc nợ"))
            }
        )
    }

    uiState.editDebtOrder?.let { order ->
        EditDebtOrderDialog(
            order = order,
            allProducts = uiState.products,
            onDismiss = { viewModel.openEditDebtOrder(null) },
            onSave = { newItems, name, phone, disc, extra, paid ->
                viewModel.saveEditedDebtOrder(order.id, newItems, name, phone, disc, extra, paid)
            },
            onError = { msg -> viewModel.notifyMessage(msg, isError = true) }
        )
    }

    uiState.viewedInvoiceOrder?.let { order ->
        InvoiceModalDialog(
            order = order,
            storeInfo = uiState.storeInfo,
            onDismiss = { viewModel.openInvoiceModal(null) },
            onEditDebtOrder = {
                viewModel.openInvoiceModal(null)
                viewModel.openEditDebtOrder(order.id)
            },
            onSharePng = {
                runCatching {
                    InvoicePngHelper.shareInvoicePng(context, order, uiState.storeInfo)
                }.onFailure {
                    viewModel.notifyMessage("Không thể chia sẻ ảnh hóa đơn!", isError = true)
                }
            },
            onSavePng = {
                val ok = InvoicePngHelper.saveInvoicePngToGallery(context, order, uiState.storeInfo)
                if (ok) {
                    viewModel.notifyMessage("Đã lưu ảnh HoaDon_${order.id}.png vào Thư viện ảnh!")
                } else {
                    viewModel.notifyMessage("Không thể lưu ảnh hóa đơn!", isError = true)
                }
            },
            onCopyText = {
                val text = Formatters.buildInvoicePlainText(order, uiState.storeInfo)
                copyToClipboard(context, "Hóa đơn ${order.id}", text)
                viewModel.notifyMessage("Đã sao chép chi tiết hóa đơn vào bộ nhớ tạm!")
            }
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
