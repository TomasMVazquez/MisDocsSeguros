package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect

interface PhotoCropper {
    /** Writes only [rect] as a new camera capture and removes the photo at [sourceUri]; on failure that photo is left untouched. */
    suspend fun crop(sourceUri: String, rect: CropRect): Result<String, CropPhotoError>
}
