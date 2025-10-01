package br.com.inventarioapp_bv6.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.com.inventarioapp_bv6.data.local.AppDatabase
import br.com.inventarioapp_bv6.data.repository.UserRepository
import br.com.inventarioapp_bv6.databinding.ActivityLoginBinding
import br.com.inventarioapp_bv6.ui.dashboard.DashboardActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val loginViewModel: LoginViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val userDao = AppDatabase.getDatabase(applicationContext).userDao()
                val repository = UserRepository(userDao)
                return LoginViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.buttonLogin.setOnClickListener {
            val login = binding.editTextLogin.text.toString()
            val password = binding.editTextPassword.text.toString()
            loginViewModel.authenticate(login, password)
        }
    }

    private fun setupObservers() {
        loginViewModel.loginResult.observe(this) { result ->
            if (result.isSuccess) {
                val user = result.getOrThrow()
                val passwordInput = binding.editTextPassword.text.toString()

                // Regra de Troca de Senha Obrigatória (V1.2.0)
                val isDefaultPassword = passwordInput == "user123"

                if (isDefaultPassword) {
                    // Navegação para a tela de troca de senha (Etapa 3)
                    val intent = Intent(this, PasswordChangeActivity::class.java).apply {
                        putExtra("USER_ID", user.id)
                    }
                    startActivity(intent)
                } else {
                    // Navegação para o Dashboard (passando o perfil para permissões)
                    Toast.makeText(this, "Login bem-sucedido!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, DashboardActivity::class.java).apply {
                        putExtra("USER_PROFILE", user.profile.name)
                    }
                    startActivity(intent)
                }
                finish()
            } else {
                Toast.makeText(this, result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
            }
        }

        loginViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.buttonLogin.isEnabled = !isLoading
        }
    }
}