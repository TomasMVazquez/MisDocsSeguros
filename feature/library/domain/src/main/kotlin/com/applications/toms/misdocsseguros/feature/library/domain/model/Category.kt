package com.applications.toms.misdocsseguros.feature.library.domain.model

@JvmInline
value class CategoryId(val value: Long)

/** Declaration order is the order shown to the user. */
enum class PredefinedCategory { IDENTITY, WORK, VEHICLE, HEALTH, OTHER }

/** Declaration order is the order of the icon picker. */
enum class CategoryIcon { HOME, PETS, TRAVEL, EDUCATION, BANK, DOCUMENT, RECEIPT, CARD, CLINIC, KEY, CAMERA, STAR }

sealed interface Category {
    val id: CategoryId

    data class Predefined(override val id: CategoryId, val type: PredefinedCategory) : Category

    data class Custom(override val id: CategoryId, val name: String, val icon: CategoryIcon) : Category
}
