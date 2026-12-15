package com.applications.toms.misdocsseguros.feature.library.data.repository

import java.util.UUID

fun interface DocumentIdGenerator {
    fun next(): String
}

class UuidDocumentIdGenerator : DocumentIdGenerator {
    override fun next(): String = UUID.randomUUID().toString()
}
