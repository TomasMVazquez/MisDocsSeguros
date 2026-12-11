package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions

data class WelcomeUiState(
    val step: WelcomeStep = WelcomeStep.Intro,
)

enum class WelcomeStep { Intro, Notice }
