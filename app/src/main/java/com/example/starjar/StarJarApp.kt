package com.example.starjar

import android.app.Application
import com.example.starjar.data.StarJarDatabase
import com.example.starjar.data.StarRepository
import com.example.starjar.security.PinStore

class StarJarApp : Application() {
    val database by lazy { StarJarDatabase.build(this) }
    val repository by lazy { StarRepository(database) }
    val pinStore by lazy { PinStore(this) }
}
