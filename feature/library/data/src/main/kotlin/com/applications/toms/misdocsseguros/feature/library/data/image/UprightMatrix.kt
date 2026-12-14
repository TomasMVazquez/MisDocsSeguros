package com.applications.toms.misdocsseguros.feature.library.data.image

import android.graphics.Matrix

/** Null when the stored pixels are already upright. */
internal fun uprightMatrix(orientation: Int): Matrix? = Matrix().apply {
    when (orientation) {
        ExifOrientation.FLIP_HORIZONTAL -> setScale(-1f, 1f)
        ExifOrientation.ROTATE_180 -> setRotate(180f)
        ExifOrientation.FLIP_VERTICAL -> {
            setRotate(180f)
            postScale(-1f, 1f)
        }
        ExifOrientation.TRANSPOSE -> {
            setRotate(90f)
            postScale(-1f, 1f)
        }
        ExifOrientation.ROTATE_90 -> setRotate(90f)
        ExifOrientation.TRANSVERSE -> {
            setRotate(-90f)
            postScale(-1f, 1f)
        }
        ExifOrientation.ROTATE_270 -> setRotate(-90f)
    }
}.takeUnless { it.isIdentity }
