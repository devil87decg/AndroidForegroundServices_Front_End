package edu.nus.xxandroidwalkthrough20261214

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import edu.nus.xxandroidwalkthrough20261214.data.model.User
import edu.nus.xxandroidwalkthrough20261214.data.model.UserRequest
import edu.nus.xxandroidwalkthrough20261214.data.repository.UserRepository
import edu.nus.xxandroidwalkthrough20261214.databinding.ActivityMainBinding
import edu.nus.xxandroidwalkthrough20261214.databinding.DialogUserFormBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val repository = UserRepository()
    private val adapter = UserAdapter(
        onClick = { startActivity(PictureGalleryActivity.newIntent(this, it)) },
        onEdit = { showUserForm(it) },
        onDelete = { confirmDelete(it) }
    )

    private val localNetworkPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { loadUsers() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadUsers() }
        binding.fabAdd.setOnClickListener { showUserForm(null) }

        loadUsersAfterPermission()
    }

    private fun loadUsersAfterPermission() {
        val needsPermission = Build.VERSION.SDK_INT >= 37 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_LOCAL_NETWORK) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            localNetworkPermission.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        } else {
            loadUsers()
        }
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            repository.getUsers()
                .onSuccess { users ->
                    adapter.submitList(users)
                }
                .onFailure {
                    Toast.makeText(
                        this@MainActivity,
                        it.message ?: "Failed to load users",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun showUserForm(user: User?) {
        val form = DialogUserFormBinding.inflate(LayoutInflater.from(this))
        if (user != null) {
            form.editFullName.setText(user.fullName)
            form.editUserName.setText(user.userName)
            form.layoutPassword.hint = getString(R.string.password_keep_hint)
            form.switchActive.isChecked = user.active
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (user == null) R.string.add_user else R.string.edit_user)
            .setView(form.root)
            .setPositiveButton(
                R.string.save,
                null
            ) // overridden below so validation can keep the dialog open
            .setNegativeButton(R.string.cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val fullName = form.editFullName.text.toString().trim()
                val userName = form.editUserName.text.toString().trim()
                val password = form.editPassword.text.toString()

                form.layoutFullName.error =
                    if (fullName.isEmpty()) getString(R.string.required) else null
                form.layoutUserName.error =
                    if (userName.isEmpty()) getString(R.string.required) else null
                // Password is required on create, optional on edit.
                form.layoutPassword.error =
                    if (user == null && password.isEmpty()) getString(R.string.required) else null

                if (listOf(form.layoutFullName, form.layoutUserName, form.layoutPassword)
                        .any { it.error != null }
                ) return@setOnClickListener

                val request = UserRequest(
                    fullName = fullName,
                    userName = userName,
                    password = password.ifEmpty { null },
                    active = form.switchActive.isChecked
                )
                dialog.dismiss()
                saveUser(user, request)
            }
        }
        dialog.show()
    }

    private fun confirmDelete(user: User) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, user.fullName))
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    repository.deleteUser(user.id)
                        .onSuccess { loadUsers() }
                        .onFailure { toast(it.message) }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun saveUser(existing: User?, request: UserRequest) {
        lifecycleScope.launch {
            val result = if (existing == null) repository.createUser(request)
            else repository.updateUser(existing.id, request)
            result.onSuccess { loadUsers() }.onFailure { toast(it.message) }
        }
    }

    private fun toast(message: String?) =
        Toast.makeText(this, message ?: "Unexpected error", Toast.LENGTH_LONG).show()
}
