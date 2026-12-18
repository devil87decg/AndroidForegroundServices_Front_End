package edu.nus.xxandroidwalkthrough20261214

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.nus.xxandroidwalkthrough20261214.data.model.User
import edu.nus.xxandroidwalkthrough20261214.databinding.ItemUserBinding

class UserAdapter(
    private val onClick: (User) -> Unit,
    private val onEdit: (User) -> Unit,
    private val onDelete: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserViewHolder>(Diff) {

    inner class UserViewHolder(private val binding: ItemUserBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {
            binding.textFullName.text = user.fullName
            binding.textUserName.text = "@${user.userName}"
            binding.textStatus.setText(if (user.active) R.string.active else R.string.inactive)
            binding.root.setOnClickListener { onClick(user) }
            binding.buttonEdit.setOnClickListener { onEdit(user) }
            binding.buttonDelete.setOnClickListener { onDelete(user) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        UserViewHolder(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: UserAdapter.UserViewHolder, position: Int) =
        holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(a: User, b: User) = a.id == b.id
        override fun areContentsTheSame(a: User, b: User) = a == b
    }
}