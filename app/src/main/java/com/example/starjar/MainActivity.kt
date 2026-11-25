package com.example.starjar

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.starjar.ui.AppNav
import com.example.starjar.ui.AppViewModel
import com.example.starjar.ui.StarJarTheme

class MainActivity : AppCompatActivity() {

    private val vm: AppViewModel by viewModels {
        val app = application as StarJarApp
        viewModelFactory { initializer { AppViewModel(app.repository, app.pinStore, app.backupManager, app.appPrefs) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StarJarTheme { AppNav(vm) } }
    }

    override fun onStop() {
        super.onStop()
        // Leaving the app always re-locks the parent area (but not on rotation or language change).
        if (!isChangingConfigurations) vm.lock()
    }
}
