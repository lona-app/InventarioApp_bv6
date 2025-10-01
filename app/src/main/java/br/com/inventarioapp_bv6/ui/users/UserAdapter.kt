package br.com.inventarioapp_bv6.ui.users

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter // <-- NOVO IMPORT
import androidx.recyclerview.widget.RecyclerView
import br.com.inventarioapp_bv6.R
import br.com.inventarioapp_bv6.data.local.entity.User
import br.com.inventarioapp_bv6.data.model.UserStatus
import br.com.inventarioapp_bv6.databinding.ItemUserBinding

/**
 * Adapter que usa ListAdapter para lidar com mudanças de lista e filtros de forma eficiente.
 */
class UserAdapter(
    private val onUserClick: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserViewHolder>(UserDiffCallback()) { // <-- MUDANÇA: Agora herda de ListAdapter

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position)) // Usamos getItem(position) do ListAdapter
    }

    inner class UserViewHolder(private val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {
            binding.textViewUserName.text = user.name
            binding.textViewUserLogin.text = "Login/ID: ${user.login} (${user.id})"
            binding.textViewUserProfile.text = "Perfil: ${user.profile.name}"
            binding.textViewUserStatus.text = user.status.name

            // Define a cor baseada no status
            val colorResId = if (user.status == UserStatus.ATIVO) {
                R.color.color_active_green
            } else {
                R.color.color_inactive_red
            }
            binding.textViewUserStatus.setTextColor(ContextCompat.getColor(binding.root.context, colorResId))

            binding.root.setOnClickListener {
                onUserClick(user)
            }
        }
    }
}

/**
 * Callback de diferença para o ListAdapter.
 */
class UserDiffCallback : DiffUtil.ItemCallback<User>() {
    override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
        // Verifica se o conteúdo é o mesmo (se todos os campos são iguais)
        return oldItem == newItem
    }
}