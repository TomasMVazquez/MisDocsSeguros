package com.applications.toms.misdocsseguros.feature.library.presentation.di

import com.applications.toms.misdocsseguros.feature.library.presentation.details.DocumentDetailsViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.library.LibraryViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.viewer.DocumentViewerViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ImportDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryPresentationModule = module {
    factoryOf(::ObserveDocumentsUseCase)
    factoryOf(::ObserveCategoriesUseCase)
    factoryOf(::ImportDocumentUseCase)
    factoryOf(::OpenDocumentUseCase)
    factoryOf(::ResolveDocumentPathUseCase)
    viewModelOf(::LibraryViewModel)
    viewModelOf(::DocumentDetailsViewModel)
    viewModelOf(::DocumentViewerViewModel)
}
