package com.example.demo_2.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.demo_2.MainActivity
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.repository.UserRepository
import com.example.demo_2.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Repository & ViewModel
        val dao = AppDatabase.getDatabase(this).userDao()
        val repo = UserRepository(dao)
        viewModel = LoginViewModel(repo)

        // 监听登录状态
        lifecycleScope.launch {
            viewModel.state.collect { state ->

                // loading
                binding.btnLogin.isEnabled = !state.isLoading

                // error
                state.error?.let {
                    Toast.makeText(this@LoginActivity, it, Toast.LENGTH_SHORT).show()
                }

                // success ✔ 核心逻辑
                if (state.isSuccess && state.user != null) {

                    //  1. 保存登录状态
                    SessionManager.saveLogin(
                        this@LoginActivity,
                        state.user.id,
                        state.user.username
                    )

                    // 扫描并同步本地音乐
                    com.example.demo_2.core.InitManager.init(this@LoginActivity)

                    //  2. 跳转 MainActivity（清空栈，防止回退回登录页）
                    val intent = Intent(this@LoginActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }

                    startActivity(intent)
                    finish()
                }
            }
        }


        // 登录按钮

        binding.btnLogin.setOnClickListener {

            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            viewModel.login(this, username, password)
        }
        // 去注册
        binding.btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}