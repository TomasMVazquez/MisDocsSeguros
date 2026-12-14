package com.applications.toms.misdocsseguros.feature.library.presentation.di

import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.CategoriesViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.SettingsViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.WatermarkViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.WelcomeViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.CropViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.PagesViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.ScanViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.PdfSelectionViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ComposePdfFromDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.DocumentDetailsViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit.EditDocumentViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.LibraryViewModel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.DocumentViewerViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ConfirmCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CropPhotoUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CorrectScanPageUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardScanUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.FinishScanUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepCameraCapturesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ImportDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.InspectImportSourceUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.MoveCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SearchDocumentsByNameUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.image.documentImageLoader
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ReleaseDocumentFileUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryPresentationModule = module {
    factoryOf(::ObserveDocumentsUseCase)
    factoryOf(::ReleaseDocumentFileUseCase)
    factoryOf(::ObserveCategoriesUseCase)
    factoryOf(::SearchDocumentsByNameUseCase)
    factoryOf(::ImportDocumentUseCase)
    factoryOf(::OpenDocumentUseCase)
    factoryOf(::ResolveDocumentPathUseCase)
    factoryOf(::InspectImportSourceUseCase)
    factoryOf(::DeleteDocumentUseCase)
    factoryOf(::CreateCategoryUseCase)
    factoryOf(::UpdateCategoryUseCase)
    factoryOf(::DeleteCategoryUseCase)
    factoryOf(::MoveCategoryUseCase)
    factoryOf(::UpdateDocumentUseCase)
    factoryOf(::PrepareCameraCaptureUseCase)
    factoryOf(::ConfirmCameraCaptureUseCase)
    factoryOf(::DiscardCameraCaptureUseCase)
    factoryOf(::SweepCameraCapturesUseCase)
    factoryOf(::PrepareShareUseCase)
    factoryOf(::SweepShareFilesUseCase)
    factoryOf(::CropPhotoUseCase)
    factoryOf(::CorrectScanPageUseCase)
    factoryOf(::FinishScanUseCase)
    factoryOf(::DiscardScanUseCase)
    factoryOf(::ComposePdfFromDocumentsUseCase)
    // One loader for cards and previews, so PDF thumbnails share its memory cache.
    singleOf(::documentImageLoader)
    viewModelOf(::LibraryViewModel)
    viewModelOf(::DocumentDetailsViewModel)
    viewModelOf(::CropViewModel)
    viewModelOf(::ScanViewModel)
    viewModelOf(::PagesViewModel)
    viewModelOf(::PdfSelectionViewModel)
    viewModelOf(::EditDocumentViewModel)
    viewModelOf(::DocumentViewerViewModel)
    viewModelOf(::CategoriesViewModel)
    viewModelOf(::WelcomeViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::WatermarkViewModel)
}
