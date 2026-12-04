package com.helpshift.liteyagami.ui.screens.configScreen

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DynamicForm
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.R
import com.helpshift.liteyagami.ui.components.SDKInfoTitle
import com.helpshift.liteyagami.ui.components.ShowInputTextBox
import com.helpshift.liteyagami.ui.theme.AppBackground
import com.helpshift.liteyagami.util.LoadingConfigUtil
import com.helpshift.liteyagami.util.LoadingImageUtil
import com.helpshift.liteyagami.util.Utils
import com.helpshift.liteyagami.util.copyToClipboard
import kotlin.random.Random

@Composable
fun ConfigScreen(
    viewModel: ConfigScreenViewModel
) {

    val rememberState = rememberLazyListState()
    val uiState by viewModel
        .uiState
        .collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(8.dp)
    ) {
        LazyColumn(
            state = rememberState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SDKInfoTitle(
                    "Config Setup",
                    Icons.Default.ConfirmationNumber,
                    "config setup icon"
                ) {
                    ShowConfigInputView(viewModel)
                }
            }

            item {
                SDKInfoTitle(
                    "Custom Config Setup", Icons.Default.Tune, ""
                ) {
                    ShowCustomConfigRow(viewModel)
                }
            }
            item {
                SDKInfoTitle(
                    "Loading Config", Icons.Default.DynamicForm, ""
                ) {
                    ShowLoadingImageConfig(viewModel)
                }
            }
            item {
                SDKInfoTitle(
                    "Custom Issue Field", Icons.AutoMirrored.Filled.FactCheck, ""
                ) {
                    ShowCustomIssueField(uiState, viewModel)
                }
            }
            item {
                SDKInfoTitle(
                    "Config Preview", Icons.Default.Preview, "config preview",
                    action = {
                        TextButton(
                            onClick = { viewModel.resetConfig() }
                        ) {
                            Icon(Icons.Default.Restore, "reset config icon")
                            Spacer(Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                ) {
                    ShowPreview(uiState)
                }
            }
        }
    }
}

@Composable
fun ShowLoadingImageConfig(viewModel: ConfigScreenViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val imageKeys = listOf("portraitImageSrc", "landscapeImageSrc")
    val assetNames = remember(context) {
        Utils.imageAssetNames(context)
    }
    val drawableNames = remember {
        Utils.drawableNames(context)
    }
    val imageTypes = when (uiState.loadingImageSource) {
        LoadingImageUtil.ASSET_SOURCE -> listOf(
            LoadingImageUtil.URI,
            LoadingImageUtil.STRING
        )
        LoadingImageUtil.DRAWABLE_SOURCE -> listOf(
            LoadingImageUtil.DRAWABLE_ID,
            LoadingImageUtil.DRAWABLE_URI
        )
        else -> LoadingImageUtil.pickedImageTypes
    }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.setPickedLoadingImage(context, it) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Load BG Image", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GenericDropDown(
                selectedValue = uiState.loadingImageKey,
                options = imageKeys,
                label = "image key",
                modifier = Modifier.weight(1f)
            ) { viewModel.onLoadingImageKeyChanged(it) }
        }
        GenericDropDown(
            selectedValue = uiState.loadingImageSource,
            options = LoadingImageUtil.imageSources,
            label = "image source",
            modifier = Modifier.fillMaxWidth()
        ) { viewModel.onLoadingImageSourceChanged(it) }
        if (uiState.loadingImageSource == LoadingImageUtil.PATH_SOURCE) {
            ShowInputTextBox(
                uiState.loadingImagePath,
                "Image file path",
                modifier = Modifier.fillMaxWidth(),
                onValueChange = { viewModel.onLoadingImagePathChanged(context, it) }
            )
        }
        if (uiState.loadingImageSource != LoadingImageUtil.PATH_SOURCE) {
            GenericDropDown(
                selectedValue = uiState.loadingImageType,
                options = imageTypes,
                label = "image representation",
                modifier = Modifier.fillMaxWidth()
            ) { viewModel.onLoadingImageTypeChanged(context, it) }
        }

        if (uiState.loadingImageSource == LoadingImageUtil.ASSET_SOURCE) {
            if (assetNames.isEmpty()) {
                Text("No image assets are available in the sample app")
            } else {
                GenericDropDown(
                    selectedValue = uiState.loadingImageAssetName,
                    options = assetNames,
                    label = "asset image",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    viewModel.onLoadingImageAssetNameChanged(context, it)
                }
            }
        }

        if (uiState.loadingImageSource == LoadingImageUtil.DRAWABLE_SOURCE) {
            GenericDropDown(
                selectedValue = uiState.loadingDrawableName,
                options = drawableNames,
                label = "drawable",
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.onLoadingDrawableNameChanged(context, it)
            }
        }

        if (
            uiState.loadingImageSource == LoadingImageUtil.PICKER_SOURCE
        ) {
            Button(
                onClick = { picker.launch(arrayOf("image/*")) },
                enabled = uiState.loadingImageKey.isNotBlank()
            ) {
                Text("Choose image from system", color = Color.White)
            }
        }

        if (uiState.loadingImageValue.isNotBlank()) {
            Text("Selected: ${uiState.loadingImageValue}")
        }
        val configuredImages = LoadingConfigUtil.buildConfig()
        listOf(
            "portraitImageSrc" to configuredImages["portraitImageSrc"],
            "landscapeImageSrc" to configuredImages["landscapeImageSrc"]
        ).forEach { (key, value) ->
            if (value != null) {
                LoadingImagePreview(key, value)
            }
        }
        HorizontalDivider()
        Text("Loading colors", style = MaterialTheme.typography.titleMedium)
        GenericDropDown(
            selectedValue = uiState.loadingConfigKey,
            options = LoadingConfigUtil.colorKeys,
            label = "color key",
            modifier = Modifier.fillMaxWidth()
        ) { viewModel.onLoadingConfigKeyChanged(it) }

        if (uiState.loadingConfigKey.isNotBlank()) {
            LoadingColorPicker(
                color = uiState.loadingConfigColor,
                onColorChanged = viewModel::onLoadingConfigColorChanged
            )
            Button(onClick = viewModel::addLoadingConfigColor) {
                Text(
                    if (uiState.loadingConfigKey == "gradientColors") {
                        "Add gradient color"
                    } else {
                        "Apply color"
                    },
                    color = Color.White
                )
            }
            if (uiState.loadingGradientColors.isNotEmpty()) {
                Text("Gradient: ${uiState.loadingGradientColors.joinToString()}")
            }
        }
        LoadingColorPreviews(configuredImages)

        TextButton(
            onClick = { viewModel.resetLoadingImage() },
            enabled = LoadingConfigUtil.hasConfig() ||
                uiState.loadingImageValue.isNotBlank() ||
                uiState.loadingConfigKey.isNotBlank() ||
                uiState.loadingGradientColors.isNotEmpty()
        ) {
            Text("Reset loading config")
        }
    }
}

@Composable
private fun LoadingImagePreview(key: String, value: Any) {
    val context = LocalContext.current
    val bitmap = remember(value) { loadPreviewBitmap(context, value) }
    val drawableId = value as? Int
    val copyableValue = copyableImagePath(value)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(key)
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "$key preview",
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        } else if (drawableId != null && drawableId != 0) {
            Image(
                painter = painterResource(drawableId),
                contentDescription = "$key preview",
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        } else {
            Text("Preview unavailable")
        }
        copyableValue?.let {
            IconButton(
                onClick = { copyToClipboard(context, it) }
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy $key path"
                )
            }
        }
    }
}

private fun copyableImagePath(value: Any): String? {
    return when (value) {
        is File -> value.absolutePath
        is Uri -> value.toString()
        is String -> value.takeIf { it.isNotBlank() }
        else -> null
    }
}

private fun loadPreviewBitmap(context: Context, value: Any): Bitmap? {
    return when (value) {
        is Bitmap -> value
        is ByteArray -> BitmapFactory.decodeByteArray(value, 0, value.size)
        is File -> BitmapFactory.decodeFile(value.absolutePath)
        is Uri -> loadPreviewBitmap(context, value)
        is String -> {
            val uri = Uri.parse(value)
            if (uri.scheme == null) {
                BitmapFactory.decodeFile(value)
            } else {
                loadPreviewBitmap(context, uri)
            }
        }
        else -> null
    }
}

private fun loadPreviewBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (uri.scheme == "asset") {
            val assetPath = uri.path?.trimStart('/') ?: return null
            context.assets.open(assetPath).use(BitmapFactory::decodeStream)
        } else {
            context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun LoadingColorPreviews(config: Map<String, Any>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(
            LoadingConfigUtil.ICON_COLOR,
            LoadingConfigUtil.ACTION_COLOR
        ).forEach { key ->
            (config[key] as? String)?.let { color ->
                LoadingColorPreview(key, listOf(color))
            }
        }
        (config[LoadingConfigUtil.GRADIENT_COLORS] as? List<*>)
            ?.filterIsInstance<String>()
            ?.takeIf { it.isNotEmpty() }
            ?.let { LoadingColorPreview(LoadingConfigUtil.GRADIENT_COLORS, it) }
    }
}

@Composable
private fun LoadingColorPreview(key: String, colors: List<String>) {
    val validColors = colors
        .filter { Utils.isValidColor(it) }
        .map { Color(Utils.colorChannels(it).let { channels ->
            android.graphics.Color.argb(
                channels[0],
                channels[1],
                channels[2],
                channels[3]
            )
        }) }
    if (validColors.isEmpty()) {
        return
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(key)
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .then(
                    if (validColors.size == 1) {
                        Modifier.background(validColors.first())
                    } else {
                        Modifier.background(Brush.horizontalGradient(validColors))
                    }
                )
        )
        Text(colors.joinToString())
    }
}

@Composable
private fun LoadingColorPicker(
    color: String,
    onColorChanged: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val initialChannels = remember(color) { Utils.colorChannels(color) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(onClick = { showPicker = true }) {
            Text("Pick color", color = Color.White)
        }
        Text(color.ifBlank { "Choose a color" })
    }
    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Done")
                }
            },
            title = { Text("Choose color") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    var alpha by remember { mutableStateOf(initialChannels[0]) }
                    var red by remember { mutableStateOf(initialChannels[1]) }
                    var green by remember { mutableStateOf(initialChannels[2]) }
                    var blue by remember { mutableStateOf(initialChannels[3]) }

                    LaunchedEffect(color) {
                        val channels = Utils.colorChannels(color)
                        alpha = channels[0]
                        red = channels[1]
                        green = channels[2]
                        blue = channels[3]
                    }

                    fun updateArgb(a: Int, r: Int, g: Int, b: Int) {
                        alpha = a
                        red = r
                        green = g
                        blue = b
                        onColorChanged(Utils.argbHex(a, r, g, b))
                    }

                    Button(
                        onClick = {
                            updateArgb(
                                Random.nextInt(256),
                                Random.nextInt(256),
                                Random.nextInt(256),
                                Random.nextInt(256)
                            )
                        }
                    ) {
                        Text("Random ARGB", color = Color.White)
                    }
                    Text("ARGB channels")
                    ColorChannelSlider("A", alpha) {
                        updateArgb(it, red, green, blue)
                    }
                    ColorChannelSlider("R", red) {
                        updateArgb(alpha, it, green, blue)
                    }
                    ColorChannelSlider("G", green) {
                        updateArgb(alpha, red, it, blue)
                    }
                    ColorChannelSlider("B", blue) {
                        updateArgb(alpha, red, green, it)
                    }
                    Text("Current color")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(Color(android.graphics.Color.argb(alpha, red, green, blue)))
                    )
                        Text(Utils.argbHex(alpha, red, green, blue))
                    ShowInputTextBox(
                        color,
                        "Hex color (#RRGGBB or #AARRGGBB)",
                        modifier = Modifier.fillMaxWidth(),
                        onValueChange = onColorChanged
                    )
                }
            }
        )
    }
}

@Composable
private fun ColorChannelSlider(
    channel: String,
    value: Int,
    onValueChanged: (Int) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$channel: $value", modifier = Modifier.width(48.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChanged(it.toInt()) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ShowConfigInputView(viewModel: ConfigScreenViewModel) {

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {

        ShowInputTextBox(
            viewModel.tags,
            "Enter comma separated tags here",
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            viewModel.onTagsValueChange(it)
        }
        ShowInputTextBox(
            viewModel.userMessage,
            "Enter first message (auto send)",
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            viewModel.onUserMessageChange(it)
        }
        ShowInputTextBox(
            viewModel.conversationPrefilledText,
            "Conversation prefilled text (allow user editing)",
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            viewModel.onConversationPrefilledTextChange(it)
        }

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            ConfigCheckbox(
                "Full Privacy", viewModel.isFullPrivacySelected
            ) { viewModel.onFullPrivacyCheckChange(it) }
            ConfigCheckbox(
                "Chat On Load", viewModel.isChatOnLoadSelected
            ) { viewModel.onChatOnLoadChange(it) }
        }
    }
}

@Composable
fun ConfigCheckbox(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )

        Text(
            text = title,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericDropDown(
    selectedValue: String,
    options: List<String>,
    label: String,
    modifier: Modifier = Modifier,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }
    var textValue: String = selectedValue
    if (textValue.isBlank()) {
        textValue = label
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        },
        modifier = modifier
    ) {

        TextField(
            value = textValue,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            },
            modifier = Modifier.height(48.dp).menuAnchor(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White
            )

        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = {
                        Text(option, style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp))
                    },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
                if (index < options.lastIndex) {
                    HorizontalDivider(thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun ShowCustomConfigRow(viewModel: ConfigScreenViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ShowInputTextBox(
            viewModel.customConfigKey,
            "key",
            modifier = Modifier.weight(1.2f).height(48.dp)
        ) {
            viewModel.onConfigKeyChange(it)
        }

        ShowInputTextBox(
            viewModel.customConfigValue,
            "value",
            modifier = Modifier.weight(1.2f).height(48.dp)
        ) {
            viewModel.onConfigValueChange(it)
        }

        Button(
            onClick = { viewModel.addCustomConfig() },
            modifier = Modifier.padding(0.dp, 8.dp, 6.dp, 0.dp)
        ) {
            Text("Add", color = Color.White)
        }
    }
}

@Composable
fun ShowCustomIssueField(
    uiState: ConfigScreenUIState,
    viewModel: ConfigScreenViewModel
) {
    val cifTypeList = stringArrayResource(R.array.ciftypes).toList()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        GenericDropDown(
            selectedValue = uiState.attributeType,
            options = cifTypeList,
            label = "type",
            modifier = Modifier
                .weight(1.4f)
                .height(48.dp)
        ) { selectedType ->
            viewModel.onAttributeTypeChanged(selectedType)
        }


        ShowInputTextBox(
            viewModel.cifKey,
            "key",
            modifier = Modifier.weight(1.2f).height(48.dp)
        ) {
            viewModel.onCifKeyChange(it)
        }

        ShowInputTextBox(
            viewModel.cifValue,
            "value",
            modifier = Modifier.weight(1.2f).height(48.dp)
        ) {
            viewModel.onCifValueChange(it)
        }

        Button(
            onClick = { viewModel.addCif() },
            modifier = Modifier.padding(0.dp, 8.dp, 6.dp, 0.dp)
        ) {
            Text("Add", color = Color.White)
        }
    }
}

@Composable
fun ShowPreview(uiState: ConfigScreenUIState) {
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 300.dp)
            .verticalScroll(scrollState)
    ) {
        SelectionContainer {
            Text(
                text = uiState.configPreview,
                fontFamily = FontFamily.Monospace,
                color = Color.Black,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}