package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PhotoCropper

class CropPhotoUseCase(private val cropper: PhotoCropper) {
    suspend operator fun invoke(sourceUri: String, rect: CropRect): Result<String, CropPhotoError> =
        if (rect.isFull) Result.Success(sourceUri) else cropper.crop(sourceUri, rect)
}
