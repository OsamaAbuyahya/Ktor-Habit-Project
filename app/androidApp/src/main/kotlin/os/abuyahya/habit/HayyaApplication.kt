package os.abuyahya.habit

import android.app.Application
import os.abuyahya.habit.di.initKoinAndroid

class HayyaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoinAndroid(this)
    }
}
