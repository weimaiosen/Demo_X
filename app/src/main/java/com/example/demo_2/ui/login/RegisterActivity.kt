package com.example.demo_2.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.demo_2.MainActivity
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.UserEntity
import com.example.demo_2.data.repository.UserRepository
import com.example.demo_2.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var repo: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dao = AppDatabase.getDatabase(this).userDao()
        repo = UserRepository(dao)

        // 注册按钮点击事件
        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            // 基础校验
            if (username.isBlank() || password.isBlank()) {
                Toast.makeText(this, "账号或密码不能为空", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (username.length < 3) {
                Toast.makeText(this, "用户名至少3位", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "密码至少6位", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = UserEntity(
                    username = username,
                    password = password
                )
                repo.register(user)

                val createdUser = repo.login(username, password)

                if (createdUser != null) {
                    SessionManager.saveLogin(
                        this@RegisterActivity,
                        createdUser.id,
                        createdUser.username
                    )
                    // 扫描并同步本地音乐
                    com.example.demo_2.core.InitManager.init(this@RegisterActivity)
                    Toast.makeText(this@RegisterActivity, "注册并登录成功", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this@RegisterActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@RegisterActivity, "注册失败", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 返回登录按钮点击事件
        binding.btnBackLogin.setOnClickListener {
            val intent = Intent(this@RegisterActivity, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}