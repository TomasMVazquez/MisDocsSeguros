package com.applications.toms.misdocsseguros.feature.library.domain.model

object ShareSelection {
    fun toggle(selected: Set<String>, id: String): Set<String> = if (id in selected) selected - id else selected + id
}
