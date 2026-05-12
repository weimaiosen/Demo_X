package com.example.demo_2.core.session

import android.content.Context

object SessionManager {

    private const val SP_NAME = "user_session"

    private const val KEY_LOGIN = "is_login"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USERNAME = "username"
    private const val KEY_LOGIN_TIME = "login_time"

    // 👇 登录有效期（例如 7天）
    private const val EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000L

    fun saveLogin(context: Context, userId: Int, username: String) {

        val sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)

        sp.edit()
            .putBoolean(KEY_LOGIN, true)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
            .apply()
    }

    // ⭐ 核心：带过期判断
    fun isLogin(context: Context): Boolean {

        val sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)

        val isLogin = sp.getBoolean(KEY_LOGIN, false)
        val loginTime = sp.getLong(KEY_LOGIN_TIME, 0)

        val now = System.currentTimeMillis()

        // ❌ 没登录
        if (!isLogin) return false

        // ❌ 过期
        if (now - loginTime > EXPIRE_TIME) {
            logout(context)
            return false
        }

        return true
    }

    fun getUserId(context: Context): Int {
        return context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_USER_ID, -1)
    }

    fun getUsername(context: Context): String {
        return context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USERNAME, "") ?: ""
    }

    fun logout(context: Context) {
        context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}