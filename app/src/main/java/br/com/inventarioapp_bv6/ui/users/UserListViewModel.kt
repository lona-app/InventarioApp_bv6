package br.com.inventarioapp_bv6.ui.users

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.inventarioapp_bv6.data.local.entity.User
import br.com.inventarioapp_bv6.data.model.UserProfile
import br.com.inventarioapp_bv6.data.model.UserStatus
import br.com.inventarioapp_bv6.data.repository.UserRepository
import kotlinx.coroutines.launch

class UserListViewModel(private val repository: UserRepository) : ViewModel() {

    private val _userList = MutableLiveData<List<User>>()
    val userList: LiveData<List<User>> = _userList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    // Filtros
    private var filterActiveOnly: Boolean = true
    private var allUsersCache: List<User> = emptyList()

    init {
        loadUsers()
    }

    /**
     * Carrega todos os usuários do banco e armazena na lista de cache (exclui Admin).
     */
    fun loadUsers() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // Carrega todos e imediatamente remove o Administrador (V1.2.11)
                allUsersCache = repository.getAllUsers()
                    .filter { it.profile != UserProfile.ADMINISTRADOR }

                applyFilters()

            } catch (e: Exception) {
                _error.postValue("Erro ao carregar usuários: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun setFilterActiveOnly(isActive: Boolean) {
        filterActiveOnly = isActive
        applyFilters()
    }

    private fun applyFilters() {
        var filteredList = allUsersCache

        if (filterActiveOnly) {
            filteredList = filteredList.filter { it.status == UserStatus.ATIVO }
        }

        _userList.value = filteredList
    }
}