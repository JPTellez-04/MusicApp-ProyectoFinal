package com.jptellez.musicapp

import android.app.Application
import com.jptellez.musicapp.di.AppContainer

class MusicApp : Application() {
    val container: AppContainer by lazy {
        AppContainer(this)
    }
}