package com.example.blur_o_matic


import android.app.Application

class BlurApp : Application() {
    lateinit var repository: BlurRepository

    override fun onCreate() {
        super.onCreate()
        repository = WorkManagerBlurRepository(this)
    }
}