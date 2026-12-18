package edu.nus.xxandroidwalkthrough20261214

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import edu.nus.xxandroidwalkthrough20261214.data.repository.PhotoRepository
import edu.nus.xxandroidwalkthrough20261214.databinding.ActivityAddPhotoBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddPhotoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddPhotoBinding
    private val repository = PhotoRepository()
    private var userId = -1L
    private var selectedUri: Uri? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedUri = uri
                binding.imagePreview
                binding.textSelected.text = displayName(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPhotoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getLongExtra(EXTRA_USER_ID, -1L)
        if (userId < 0) {
            finish()
            return
        }
        binding.textTitle.text =
            getString(R.string.add_photo_title, intent.getStringExtra(EXTRA_USER_NAME))

        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonChoose.setOnClickListener {
            pickImage.launch(
                androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.buttonUpload.setOnClickListener { upload() }


    }
    private fun upload() {
        val uri = selectedUri
        if (uri == null) {
            toast(getString(R.string.select_photo_first))
            return
        }
        setBusy(true)
        lifecycleScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (bytes == null) {
                toast("Could not read the selected photo")
                setBusy(false)
                return@launch
            }
            repository.uploadPhoto(
                userId,
                displayName(uri),
                contentResolver.getType(uri),
                bytes
            )
                .onSuccess {
                    toast(getString(R.string.photo_uploaded))
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                .onFailure {
                    toast(it.message)
                    setBusy(false)
                }
        }
    }

    private fun setBusy(busy: Boolean) {
        binding.buttonUpload.isEnabled = !busy
        binding.buttonChoose.isEnabled = !busy
    }

    private fun displayName(uri: Uri): String =
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use {
                if (it.moveToFirst()) it.getString(0) else null
            } ?: "photo"

    private fun toast(message: String?) =
        Toast.makeText(this, message ?: "Unexpected error", Toast.LENGTH_LONG).show()

    companion object {
        private const val EXTRA_USER_ID = "user_id"
        private const val EXTRA_USER_NAME = "user_name"

        fun newIntent(context: Context, userId: Long, userName: String?): Intent =
            Intent(context, AddPhotoActivity::class.java)
                .putExtra(EXTRA_USER_ID, userId)
                .putExtra(EXTRA_USER_NAME, userName)
    }
}