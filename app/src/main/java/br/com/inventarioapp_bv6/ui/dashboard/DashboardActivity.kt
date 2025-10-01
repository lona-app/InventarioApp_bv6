package br.com.inventarioapp_bv6.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity // <-- IMPORT NECESSÁRIO
import br.com.inventarioapp_bv6.data.model.UserProfile
import br.com.inventarioapp_bv6.databinding.ActivityDashboardBinding
import br.com.inventarioapp_bv6.ui.auth.LoginActivity
import br.com.inventarioapp_bv6.ui.users.UserListActivity
import java.util.Locale

// CORREÇÃO: Adicionando : AppCompatActivity()
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private var userProfile: UserProfile = UserProfile.USUARIO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Receber e validar o Perfil do Usuário
        val profileName = intent.getStringExtra("USER_PROFILE")
        userProfile = try {
            UserProfile.valueOf(profileName ?: UserProfile.USUARIO.name)
        } catch (e: Exception) {
            UserProfile.USUARIO
        }

        setupPermissions()
        setupListeners()
    }

    private fun setupPermissions() {
        // Regra de Permissão V1.2.8: Admin e Coordenador podem gerenciar Usuários
        when (userProfile) {
            UserProfile.ADMINISTRADOR, UserProfile.COORDENADOR -> {
                binding.buttonInventarios.visibility = View.VISIBLE
                binding.buttonUsuarios.visibility = View.VISIBLE
            }
            UserProfile.USUARIO -> {
                // Usuário Básico só vê Inventários
                binding.buttonInventarios.visibility = View.VISIBLE
                binding.buttonUsuarios.visibility = View.GONE
            }
        }

        // Exibe uma mensagem amigável no topo
        binding.textViewTitle.text = "Bem-vindo(a), ${userProfile.name.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase() }}!"
    }

    private fun setupListeners() {
        binding.buttonInventarios.setOnClickListener {
            Toast.makeText(this, "Módulo Inventários em construção...", Toast.LENGTH_SHORT).show()
        }

        binding.buttonUsuarios.setOnClickListener {
            if (userProfile == UserProfile.ADMINISTRADOR || userProfile == UserProfile.COORDENADOR) {
                // Este botão só será ligado na Etapa 5
                Toast.makeText(this, "Módulo Usuários em construção...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permissão Negada.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun performLogout() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}