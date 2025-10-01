package br.com.inventarioapp_bv6.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.inventarioapp_bv6.data.PasswordHasher
import br.com.inventarioapp_bv6.data.local.entity.User
import br.com.inventarioapp_bv6.data.model.UserStatus // <-- LINHA FALTANTE ADICIONADA AQUI
import br.com.inventarioapp_bv6.data.repository.UserRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<Result<User>>()
    val loginResult: LiveData<Result<User>> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun authenticate(loginOrIdString: String, passwordInput: String) {
        if (loginOrIdString.isBlank() || passwordInput.isBlank()) {
            _loginResult.value = Result.failure(Exception("Preencha todos os campos."))
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val user = userRepository.authenticateUserByLoginOrId(loginOrIdString)

                if (user == null) {
                    _loginResult.postValue(Result.failure(Exception("Usuário não encontrado.")))
                    return@launch
                }

                // Regra de Segurança (V1.2.9): Bloquear Login de Usuários Inativos
                if (user.status == UserStatus.INATIVO) { // <-- AGORA O KOTLIN RECONHECE UserStatus
                    _loginResult.postValue(Result.failure(Exception("Este usuário parece estar Inativo. Contate seu gestor.")))
                    return@launch
                }


                val inputPasswordHash = PasswordHasher.hash(passwordInput)
                if (inputPasswordHash == user.passwordHash) {
                    _loginResult.postValue(Result.success(user))
                } else {
                    _loginResult.postValue(Result.failure(Exception("Senha incorreta.")))
                }

            } catch (e: Exception) {
                _loginResult.postValue(Result.failure(Exception("Erro de acesso ao banco de dados: ${e.message}")))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}