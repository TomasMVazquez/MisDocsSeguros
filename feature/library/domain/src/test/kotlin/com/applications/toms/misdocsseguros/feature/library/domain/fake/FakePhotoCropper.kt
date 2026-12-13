package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PhotoCropper

class FakePhotoCropper : PhotoCropper {
    var result: Result<String, CropPhotoError> = Result.Success("content://captures/cropped.jpg")
    val calls = mutableListOf<Pair<String, CropRect>>()

    override suspend fun crop(sourceUri: String, rect: CropRect): Result<String, CropPhotoError> {
        calls += sourceUri to rect
        return result
    }
}
