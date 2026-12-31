package com.application.synccartandroid.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.application.synccartandroid.data.remote.NecessityResponseDto
import com.application.synccartandroid.data.remote.NecessityStates
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.application.synccartandroid.R

private enum class ShoppingFilter(val label: String) {
    PENDING("Pendientes"),
    ALL("Todas"),
    PURCHASED("Compradas")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    userEmail: String,
    onRefresh: () -> Unit,
    onCreateNecessity: (name: String, onCreated: () -> Unit) -> Unit,
    onMarkAsPurchased: (necessityId: Int) -> Unit,
    onDeleteNecessity: (necessityId: Int) -> Unit,
    onClearError: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(ShoppingFilter.PENDING) }
    var showAddSheet by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<NecessityResponseDto?>(null) }

    val items = uiState.items
    val pendingCount = items.count { !it.isPurchased }
    val purchasedCount = items.count { it.isPurchased }
    val totalCount = items.size

    val filteredItems = when (selectedFilter) {
        ShoppingFilter.PENDING -> items.filter { !it.isPurchased }
        ShoppingFilter.ALL -> items.sortedBy { it.isPurchased }
        ShoppingFilter.PURCHASED -> items.filter { it.isPurchased }
    }

    val userName = userEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.houseName ?: "Mis compras",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Hola, $userName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !uiState.isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar lista"
                        )
                    }
                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = { Text("Añadir compra") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Tarjeta resumen de compras pendientes
            item(key = "summary_card") {
                ShoppingSummaryCard(
                    pendingCount = pendingCount,
                    purchasedCount = purchasedCount,
                    totalCount = totalCount
                )
            }

            // 2. Aviso de error de API (si lo hay)
            if (uiState.errorMessage != null) {
                item(key = "error_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.errorMessage.asString(),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                onClearError()
                                onRefresh()
                            }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }

            // 3. Filtros rápidos
            item(key = "filter_row") {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ShoppingFilter.entries.forEachIndexed { index, filter ->
                        val count = when (filter) {
                            ShoppingFilter.PENDING -> pendingCount
                            ShoppingFilter.ALL -> totalCount
                            ShoppingFilter.PURCHASED -> purchasedCount
                        }

                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ShoppingFilter.entries.size
                            ),
                            onClick = { selectedFilter = filter },
                            selected = selectedFilter == filter,
                            icon = {}, // Oculta el check para aprovechar todo el ancho
                            label = {
                                Text(
                                    text = "${filter.label} ($count)",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }

            // 4. Cargando, vacío o lista de productos de la API
            when {
                uiState.isLoading && items.isEmpty() -> {
                    item(key = "loading_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                filteredItems.isEmpty() -> {
                    item(key = "empty_state") {
                        EmptyShoppingState(filter = selectedFilter)
                    }
                }

                else -> {
                    items(
                        items = filteredItems,
                        key = { it.idNecessity }
                    ) { item ->
                        ShoppingItemCard(
                            item = item,
                            isUpdating = item.idNecessity in uiState.updatingIds,
                            onMarkAsPurchased = { onMarkAsPurchased(item.idNecessity) },
                            onDelete = { itemToDelete = item },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddShoppingItemSheet(
            isCreating = uiState.isCreating,
            onDismiss = {
                if (!uiState.isCreating) showAddSheet = false
            },
            onAddItem = { name ->
                onCreateNecessity(name) {
                    showAddSheet = false
                }
            }
        )
    }

    itemToDelete?.let { item ->
        DeleteProductDialog(
            productName = item.name,
            onConfirm = {
                onDeleteNecessity(item.idNecessity)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null }
        )
    }
}

private const val itemsAllBought = 0

@Composable
private fun ShoppingSummaryCard(
    pendingCount: Int,
    purchasedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val targetProgress = if (totalCount == 0) 0f else purchasedCount.toFloat() / totalCount
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "shopping_progress"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (pendingCount) {
                            itemsAllBought -> stringResource(R.string.home_summary_all_purchased)
                            else -> pluralStringResource(R.plurals.home_summary_pending, pendingCount)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.home_summary_completed_progress, purchasedCount, totalCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (pendingCount == 0 && totalCount > 0) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.ShoppingCart
                            },
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: NecessityResponseDto,
    isUpdating: Boolean,
    onMarkAsPurchased: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val creatorLabel = item.creationUserEmail?.substringBefore("@")
    val buyerLabel = item.userGetEmail?.substringBefore("@")

    val subtitle = buildString {
        if (!item.stateName.isNullOrBlank()) append(item.stateName)
        if (item.isPurchased && !buyerLabel.isNullOrBlank()) {
            if (isNotEmpty()) append(" · ")
            append(stringResource(R.string.home_item_paid_by, buyerLabel))
        } else if (!creatorLabel.isNullOrBlank()) {
            if (isNotEmpty()) append(" · ")
            append(stringResource(R.string.home_item_added_by, creatorLabel))
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (item.isPurchased) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = if (item.isPurchased) 16.dp else 4.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isUpdating) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else {
                Checkbox(
                    checked = item.isPurchased,
                    enabled = !item.isPurchased,
                    onCheckedChange = { checked ->
                        if (checked) onMarkAsPurchased()
                    }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (item.isPurchased) FontWeight.Normal else FontWeight.SemiBold,
                    textDecoration = if (item.isPurchased) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    color = if (item.isPurchased) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!item.isPurchased) {
                IconButton(
                    onClick = onDelete,
                    enabled = !isUpdating
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.home_item_delete_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyShoppingState(
    filter: ShoppingFilter,
    modifier: Modifier = Modifier
) {
    val (title, subtitle) = when (filter) {
        ShoppingFilter.PENDING -> stringResource(R.string.home_empty_pending_title) to stringResource(R.string.home_empty_pending_subtitle)
        ShoppingFilter.ALL -> stringResource(R.string.home_empty_all_title) to stringResource(R.string.home_empty_all_subtitle)
        ShoppingFilter.PURCHASED -> stringResource(R.string.home_empty_purchased_title) to stringResource(R.string.home_empty_purchased_subtitle)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddShoppingItemSheet(
    isCreating: Boolean,
    onDismiss: () -> Unit,
    onAddItem: (name: String) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val nameState = rememberTextFieldState()
    var showNameError by remember { mutableStateOf(false) }

    fun saveItem() {
        if (isCreating) return
        val cleanName = nameState.text.toString().trim()
        if (cleanName.isEmpty()) {
            showNameError = true
        } else {
            onAddItem(cleanName)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.home_add_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                state = nameState,
                enabled = !isCreating,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.home_add_sheet_label)) },
                placeholder = { Text(stringResource(R.string.home_add_sheet_placeholder)) },
                isError = showNameError && nameState.text.isBlank(),
                supportingText = if (showNameError && nameState.text.isBlank()) {
                    { Text(stringResource(R.string.home_add_sheet_error_empty)) }
                } else null,
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                onKeyboardAction = { saveItem() },
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { saveItem() },
                enabled = !isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.home_add_sheet_saving),
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Text(
                        text = stringResource(R.string.home_add_sheet_save),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun DeleteProductDialog(
    productName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = null
            )
        },
        iconContentColor = MaterialTheme.colorScheme.error,
        title = {
            Text(text = stringResource(R.string.home_delete_dialog_title))
        },
        text = {
            Text(text = stringResource(R.string.home_delete_dialog_message, productName))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = stringResource(R.string.home_delete_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.common_cancel))
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun DeleteProductDialogPreview() {
    MaterialExpressiveTheme(
        motionScheme = MotionScheme.expressive()
    ) {
        DeleteProductDialog(
            productName = "Leche entera",
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    MaterialExpressiveTheme(
        motionScheme = MotionScheme.expressive()
    ) {
        HomeScreen(
            uiState = HomeUiState(
                items = listOf(
                    NecessityResponseDto(
                        idNecessity = 1,
                        name = "Leche entera",
                        idState = NecessityStates.PENDING,
                        stateName = "Pendiente",
                        creationUserEmail = "carlos@correo.com",
                        houseName = "Casa Centro"
                    ),
                    NecessityResponseDto(
                        idNecessity = 2,
                        name = "Detergente",
                        idState = NecessityStates.PURCHASED,
                        stateName = "Comprado",
                        creationUserEmail = "ana@correo.com",
                        houseName = "Casa Centro"
                    )
                )
            ),
            userEmail = "carlos@correo.com",
            onRefresh = {},
            onCreateNecessity = { _, _ -> },
            onClearError = {},
            onLogoutClick = {},
            onMarkAsPurchased = {},
            onDeleteNecessity = {}
        )
    }
}