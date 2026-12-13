package com.applications.toms.misdocsseguros.feature.library.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@DrawableRes
fun Category.iconRes(): Int = when (this) {
    is Category.Predefined -> type.iconRes()
    is Category.Custom -> icon.drawableRes()
}

@DrawableRes
fun CategoryIcon.drawableRes(): Int = when (this) {
    CategoryIcon.HOME -> R.drawable.ic_category_home
    CategoryIcon.PETS -> R.drawable.ic_category_pets
    CategoryIcon.TRAVEL -> R.drawable.ic_category_travel
    CategoryIcon.EDUCATION -> R.drawable.ic_category_education
    CategoryIcon.BANK -> R.drawable.ic_category_bank
    CategoryIcon.DOCUMENT -> R.drawable.ic_category_document
    CategoryIcon.RECEIPT -> R.drawable.ic_category_receipt
    CategoryIcon.CARD -> R.drawable.ic_category_card
    CategoryIcon.CLINIC -> R.drawable.ic_category_clinic
    CategoryIcon.KEY -> R.drawable.ic_category_key
    CategoryIcon.CAMERA -> R.drawable.ic_category_camera
    CategoryIcon.STAR -> R.drawable.ic_category_star
}

@StringRes
fun CategoryIcon.descriptionRes(): Int = when (this) {
    CategoryIcon.HOME -> CoreUiR.string.category_icon_home
    CategoryIcon.PETS -> CoreUiR.string.category_icon_pets
    CategoryIcon.TRAVEL -> CoreUiR.string.category_icon_travel
    CategoryIcon.EDUCATION -> CoreUiR.string.category_icon_education
    CategoryIcon.BANK -> CoreUiR.string.category_icon_bank
    CategoryIcon.DOCUMENT -> CoreUiR.string.category_icon_document
    CategoryIcon.RECEIPT -> CoreUiR.string.category_icon_receipt
    CategoryIcon.CARD -> CoreUiR.string.category_icon_card
    CategoryIcon.CLINIC -> CoreUiR.string.category_icon_clinic
    CategoryIcon.KEY -> CoreUiR.string.category_icon_key
    CategoryIcon.CAMERA -> CoreUiR.string.category_icon_camera
    CategoryIcon.STAR -> CoreUiR.string.category_icon_star
}

@DrawableRes
private fun PredefinedCategory.iconRes(): Int = when (this) {
    PredefinedCategory.IDENTITY -> R.drawable.ic_category_identity
    PredefinedCategory.WORK -> R.drawable.ic_category_work
    PredefinedCategory.VEHICLE -> R.drawable.ic_category_vehicle
    PredefinedCategory.HEALTH -> R.drawable.ic_category_health
    PredefinedCategory.OTHER -> R.drawable.ic_category_other
}
