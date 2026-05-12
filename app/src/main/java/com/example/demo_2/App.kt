package com.example.demo_2

import android.app.Application
import com.example.demo_2.core.InitManager

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        android.util.Log.e("TEST", "App启动")
        android.util.Log.e("INIT", "=== App类已执行 ===")
        InitManager.init(this)
        android.util.Log.e("INIT", "InitManager已调用")
    }
}