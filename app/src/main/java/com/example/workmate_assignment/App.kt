package com.example.workmate_assignment

import android.app.Application
import com.example.workmate_assignment.data.di.dataModule
import com.example.workmate_assignment.data.di.networkModule
import com.example.workmate_assignment.domain.di.domainModule
import com.example.workmate_assignment.presentation.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(
                presentationModule,
                domainModule,
                dataModule,
                networkModule
            )
        }
    }
}