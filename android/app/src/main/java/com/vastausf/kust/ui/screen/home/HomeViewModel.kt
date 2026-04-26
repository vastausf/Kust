package com.vastausf.kust.ui.screen.home

import androidx.lifecycle.ViewModel
import com.vastausf.capture.FrameSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val frameSource: FrameSource,

    ) : ViewModel() {
    val frames = frameSource.frames
}
