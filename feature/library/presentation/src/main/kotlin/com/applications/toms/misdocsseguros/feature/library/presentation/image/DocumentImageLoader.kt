package com.applications.toms.misdocsseguros.feature.library.presentation.image

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext

fun documentImageLoader(context: Context, decrypter: DocumentDecrypter): ImageLoader =
    ImageLoader.Builder(context)
        .components {
            add(EncryptedFileFactory(decrypter))
            add(EncryptedFilePreviewFactory(decrypter))
            add(PdfPageDecoder.Factory())
        }
        .build()

/** Provided by the routes from Koin; previews have none and fall back to Coil's default loader. */
val LocalDocumentImageLoader: ProvidableCompositionLocal<ImageLoader?> = staticCompositionLocalOf { null }

@Composable
fun currentDocumentImageLoader(): ImageLoader =
    LocalDocumentImageLoader.current ?: SingletonImageLoader.get(LocalPlatformContext.current)
