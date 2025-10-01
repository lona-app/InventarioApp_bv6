package br.com.inventarioapp_bv6.ui.users

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.inventarioapp_bv6.data.local.AppDatabase
import br.com.inventarioapp_bv6.data.local.entity.User
import br.com.inventarioapp_bv6.data.repository.UserRepository
import br.com.inventarioapp_bv6.databinding.ActivityUserListBinding

class UserListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserListBinding
    private lateinit var adapter: UserAdapter

    private val viewModel: UserListViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val userDao = AppDatabase.getDatabase(applicationContext).userDao()
                val repository = UserRepository(userDao)
                return UserListViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        // Recarrega a lista para mostrar novos usuários ou status alterados
        viewModel.loadUsers()
    }

    private fun setupRecyclerView() {
        adapter = UserAdapter { user -> // <-- MODIFICAÇÃO: Removemos o emptyList()
            onUserClicked(user)
        }
        binding.recyclerViewUsers.adapter = adapter
        binding.recyclerViewUsers.layoutManager = LinearLayoutManager(this)
    }

    private fun setupListeners() {
        binding.buttonAddUser.setOnClickListener {
            // Navega para a tela de registro/edição de usuário (UserRegisterActivity - Etapa 6)
            startActivity(Intent(this, UserRegisterActivity::class.java))
        }

        binding.buttonBack.setOnClickListener {
            finish() // Volta para a Dashboard
        }

        // Listener que será ativado quando a checkbox for implementada
        // O código do filtro/checkbox será adicionado no próximo passo.
    }

    private fun setupObservers() {
        viewModel.userList.observe(this) { users ->
            adapter.submitList(users) // <-- MODIFICAÇÃO: Chamada correta do ListAdapter
            binding.textViewEmptyList.visibility = if (users.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { errorMessage ->
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
        }
    }

    private fun onUserClicked(user: User) {
        // Envia o ID para a tela de registro/edição (Etapa 6)
        val intent = Intent(this, UserRegisterActivity::class.java).apply {
            putExtra("USER_ID_TO_EDIT", user.id)
        }
        startActivity(intent)
    }
}