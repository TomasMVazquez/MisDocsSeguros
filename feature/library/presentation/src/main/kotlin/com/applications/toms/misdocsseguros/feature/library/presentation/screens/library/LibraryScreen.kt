package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import android.Manifest
import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.device.LocalExternalActivityLaunches
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryBanner
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.OnLibraryNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.share.SharePreparingOverlay
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun LibraryScreen(
    onNavigation: (OnLibraryNavigation) -> Unit,
    screenState: LibraryState = rememberLibraryState(),
    viewModel: LibraryViewModel = koinViewModel(),
    banner: LibraryBanner = LibraryBanner.None,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val externalLaunches = LocalExternalActivityLaunches.current
    BackHandler(enabled = state.searchQuery != null) { viewModel.onAction(LibraryUiAction.OnSearchClose) }
    BackHandler(enabled = state.selection != null) { viewModel.onAction(LibraryUiAction.OnSelectionClose) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAction(LibraryUiAction.OnScreenResumed) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onAction(LibraryUiAction.OnPhotoPicked(uri?.toString()))
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.onAction(LibraryUiAction.OnFilePicked(uri?.toString()))
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted, screenState.canAskCameraPermissionAgain()))
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onAction(LibraryUiAction.OnPhotoTaken(success, screenState.photoName(), screenState.scanName()))
    }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            LibraryUiEffect.RequestCameraPermission ->
                if (screenState.hasCameraPermission()) {
                    viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = true, canAskAgain = true))
                } else {
                    externalLaunches.beforeLaunch()
                    cameraPermission.launch(Manifest.permission.CAMERA)
                }
            is LibraryUiEffect.LaunchCamera -> {
                externalLaunches.beforeLaunch()
                try {
                    camera.launch(Uri.parse(effect.outputUri))
                } catch (e: ActivityNotFoundException) {
                    viewModel.onAction(LibraryUiAction.OnCameraLaunchFailed)
                }
            }
            LibraryUiEffect.OpenAppSettings -> {
                externalLaunches.beforeLaunch()
                screenState.openAppSettings()
            }
            LibraryUiEffect.LaunchPhotoPicker -> {
                externalLaunches.beforeLaunch()
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            LibraryUiEffect.LaunchFilePicker -> {
                externalLaunches.beforeLaunch()
                filePicker.launch(IMPORTABLE_MIME_TYPES)
            }
            is LibraryUiEffect.LaunchShare -> {
                externalLaunches.beforeLaunch()
                screenState.share(effect.files)
                viewModel.onAction(LibraryUiAction.OnShareLaunched)
            }
            is LibraryUiEffect.NavigateToWatermark -> onNavigation(OnLibraryNavigation.OnOpenWatermark(effect.documentIds))
            is LibraryUiEffect.NavigateToDocumentViewer ->
                onNavigation(OnLibraryNavigation.OnOpenDocument(effect.documentId))
            is LibraryUiEffect.NavigateToEditDocument ->
                onNavigation(OnLibraryNavigation.OnEditDocument(effect.documentId))
            is LibraryUiEffect.NavigateToDocumentDetails ->
                onNavigation(OnLibraryNavigation.OnOpenDocumentDetails(effect.sourceUri, effect.suggestedName, effect.categoryId))
            is LibraryUiEffect.NavigateToCrop ->
                onNavigation(OnLibraryNavigation.OnOpenCrop(effect.photoUri, effect.suggestedName, effect.categoryId))
            is LibraryUiEffect.NavigateToScan ->
                onNavigation(OnLibraryNavigation.OnOpenScan(effect.photoUri, effect.suggestedName, effect.categoryId))
            LibraryUiEffect.NavigateToCategories -> onNavigation(OnLibraryNavigation.OnOpenCategories)
            LibraryUiEffect.NavigateToSettings -> onNavigation(OnLibraryNavigation.OnOpenSettings)
            LibraryUiEffect.NavigateToPdfSelection -> onNavigation(OnLibraryNavigation.OnOpenPdfSelection)
            is LibraryUiEffect.ShowError -> screenState.showMessage(effect.message)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        Box(Modifier.fillMaxSize()) {
            LibraryContent(
                state = state.copy(canTakePhoto = screenState.isCameraAvailable),
                onAction = viewModel::onAction,
                snackbarHostState = screenState.snackbarHostState,
                banner = banner,
            )
            if (state.isPreparingShare) SharePreparingOverlay()
        }
    }
}

private val IMPORTABLE_MIME_TYPES = arrayOf("image/*", "application/pdf")
