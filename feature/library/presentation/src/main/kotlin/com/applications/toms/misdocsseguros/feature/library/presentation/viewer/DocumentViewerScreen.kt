package com.applications.toms.misdocsseguros.feature.library.presentation.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import java.io.File
import org.koin.compose.koinInject
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DocumentViewerRoute(
    documentId: String,
    onBack: () -> Unit,
    viewModel: DocumentViewerViewModel = koinViewModel { parametersOf(documentId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentViewerUiEffect.NavigateBack -> onBack()
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        DocumentViewerScreen(state = state, onAction = viewModel::onAction)
    }
}

@Composable
fun DocumentViewerScreen(
    state: DocumentViewerUiState,
    onAction: (DocumentViewerUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onBack = { onAction(DocumentViewerUiAction.OnBackClick) }
    when (val content = state.content) {
        ViewerContent.Loading -> ViewerFrame(name = state.name, isBarVisible = true, onBack = onBack, modifier = modifier) {
            ViewerLoading()
        }
        is ViewerContent.Image -> ViewerFrame(name = state.name, isBarVisible = state.areBarsVisible, onBack = onBack, modifier = modifier) {
            ZoomableImage(
                path = content.path,
                name = state.name.orEmpty(),
                onTap = { onAction(DocumentViewerUiAction.OnImageTap) },
                onLoadFailed = { onAction(DocumentViewerUiAction.OnImageLoadFailed) },
            )
        }
        ViewerContent.Error -> ViewerError(name = state.name, onBack = onBack, modifier = modifier)
    }
}

@Composable
private fun ViewerFrame(
    name: String?,
    isBarVisible: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.viewerColors.background)) {
        content()
        if (isBarVisible) ViewerBar(name = name, onBack = onBack)
    }
}

@Composable
private fun ViewerBar(name: String?, onBack: () -> Unit) {
    val colors = MaterialTheme.viewerColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(colors.barScrim, Color.Transparent)))
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(
                start = MaterialTheme.spacing.extraSmall,
                end = MaterialTheme.spacing.medium,
                bottom = MaterialTheme.spacing.mediumSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.action_back),
                tint = colors.content,
            )
        }
        if (name != null) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = colors.content,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
    }
}

@Composable
private fun ZoomableImage(
    path: String,
    name: String,
    onTap: () -> Unit,
    onLoadFailed: () -> Unit,
) {
    // Plain remember on purpose: after a rotation the image is fitted again (spec, AC3).
    var zoom by remember { mutableStateOf(ZoomState()) }
    var viewportSize by remember { mutableStateOf(Viewport(0f, 0f)) }
    var imageSize by remember { mutableStateOf<Size?>(null) }
    // The gesture detectors start once, so they must read the latest sizes, not the first ones.
    val viewport by rememberUpdatedState(
        imageSize
            ?.takeIf { it.isSpecified && it.width > 0f && it.height > 0f }
            ?.let { viewportSize.withFittedImage(it.width, it.height) }
            ?: viewportSize,
    )
    val currentOnTap by rememberUpdatedState(onTap)
    val isDecoding = imageSize == null
    val toggleBarLabel = stringResource(R.string.viewer_toggle_bar)
    val file = remember(path) { File(path) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AsyncImage(
            model = file,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = stringResource(R.string.viewer_image_description, name),
            contentScale = ContentScale.Fit,
            onSuccess = { success -> imageSize = success.painter.intrinsicSize },
            onError = { onLoadFailed() },
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewportSize = Viewport(it.width.toFloat(), it.height.toFloat()) }
                // TalkBack cannot use the tap gesture, so the same toggle is offered as its click action.
                .semantics { onClick(label = toggleBarLabel) { currentOnTap(); true } }
                // Gestures read untransformed coordinates, so they go before graphicsLayer.
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { currentOnTap() },
                        onDoubleTap = { point -> zoom = zoom.doubleTapped(viewport, point.x, point.y) },
                    )
                }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoomChange, _ ->
                        zoom = zoom.transformed(viewport, centroid.x, centroid.y, pan.x, pan.y, zoomChange)
                    }
                }
                .graphicsLayer {
                    scaleX = zoom.scale
                    scaleY = zoom.scale
                    translationX = zoom.offsetX
                    translationY = zoom.offsetY
                },
        )
        if (isDecoding) ViewerLoading()
    }
}

@Composable
private fun ViewerLoading() {
    Column(
        modifier = Modifier.fillMaxSize().padding(MaterialTheme.spacing.large).accessibilityBlock(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.viewerColors.content)
        Text(
            text = stringResource(R.string.viewer_loading),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.viewerColors.content,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ViewerError(name: String?, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                title = {
                    if (name != null) {
                        Text(text = name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.accessibilityBlock(),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_warning),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
                Text(
                    text = stringResource(R.string.viewer_error),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
            Button(onClick = onBack) {
                Text(text = stringResource(R.string.viewer_back_to_library))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DocumentViewerLoadingPreview() {
    AppTheme { DocumentViewerScreen(state = DocumentViewerUiState(name = "DNI"), onAction = {}) }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DocumentViewerErrorPreview() {
    AppTheme { DocumentViewerScreen(state = DocumentViewerUiState(name = "DNI", content = ViewerContent.Error), onAction = {}) }
}
