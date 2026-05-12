package com.example.demo_2.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.demo_2.MainActivity
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.ui.login.LoginActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("DEBUG", "login = " + SessionManager.isLogin(this))

        android.util.Log.d("SPLASH", "entered splash")

        val isLogin = SessionManager.isLogin(this)

        android.util.Log.d("SPLASH", "isLogin = $isLogin")

        val intent = if (SessionManager.isLogin(this)) {
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}