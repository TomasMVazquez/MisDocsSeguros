package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import android.Manifest
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import com.applications.toms.misdocsseguros.feature.library.presentation.share.startShareChooser
import java.util.Locale
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberLibraryState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
    locale: Locale = LocalConfiguration.current.locales[0],
): LibraryState = remember(scope, snackbarHostState, context, locale) { LibraryState(scope, snackbarHostState, context, locale) }

class LibraryState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
    private val locale: Locale,
) {
    val isCameraAvailable: Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

    fun hasCameraPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    /** False once the system stops showing the permission dialog (denied for good). */
    fun canAskCameraPermissionAgain(): Boolean =
        context.findActivity()?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) ?: false

    fun scanName(): String =
        context.getString(CoreUiR.string.document_default_scan_name, formatDocumentDate(Clock.System.now(), locale))

    fun photoName(): String =
        context.getString(CoreUiR.string.document_default_photo_name, formatDocumentDate(Clock.System.now(), locale))

    fun openAppSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
        )
    }

    fun share(files: List<ShareFile>) = context.startShareChooser(files)

    fun showMessage(message: UiText) {
        scope.launch { snackbarHostState.showSnackbar(message.asString(context)) }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
