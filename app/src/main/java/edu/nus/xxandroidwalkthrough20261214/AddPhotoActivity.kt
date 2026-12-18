package edu.nus.xxandroidwalkthrough20261214

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import edu.nus.xxandroidwalkthrough20261214.databinding.ActivityAddPhotoBinding
import edu.nus.xxandroidwalkthrough20261214.upload.UploadService

class AddPhotoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddPhotoBinding
    private var userId = -1L
    private var selectedUri: Uri? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedUri = uri
                binding.imagePreview.setImageURI(uri)
                binding.textSelected.text = displayName(uri)
            }
        }

    private val notifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {/* run either way*/}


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

        if (android.os.Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
        ){
            notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    private fun upload() {
        val uri = selectedUri
        if (uri == null) {
            toast(getString(R.string.select_photo_first))
            return
        }
        val intent = Intent(this, UploadService::class.java).apply {
            putExtra(UploadService.EXTRA_USER_ID, userId)
            clipData = ClipData.newRawUri("photo", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ContextCompat.startForegroundService(this, intent)
        toast("Uploading in the background")
        setResult(RESULT_OK)
        finish()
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