package com.applications.toms.misdocsseguros.feature.library.domain.model

object SelectionOrder {
    /** Adds [id] at the end, or removes it when it was already chosen; the rest keep their relative order. */
    fun toggle(order: List<String>, id: String): List<String> = if (id in order) order - id else order + id
}
