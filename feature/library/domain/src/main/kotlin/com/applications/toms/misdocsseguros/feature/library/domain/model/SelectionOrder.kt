package com.applications.toms.misdocsseguros.feature.library.domain.model

object SelectionOrder {
    fun toggle(order: List<String>, id: String): List<String> = if (id in order) order - id else order + id
}
