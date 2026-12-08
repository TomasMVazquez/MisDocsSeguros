package com.applications.toms.misdocsseguros.feature.library.domain.model

@JvmInline
value class CategoryId(val value: Long)

/** Declaration order is the order shown to the user. */
enum class PredefinedCategory { IDENTITY, WORK, VEHICLE, HEALTH, OTHER }

sealed interface Category {
    val id: CategoryId

    data class Predefined(override val id: CategoryId, val type: PredefinedCategory) : Category
}
