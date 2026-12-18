package edu.nus.xxandroidwalkthrough20261214

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import edu.nus.xxandroidwalkthrough20261214.data.model.User
import edu.nus.xxandroidwalkthrough20261214.data.repository.PhotoRepository
import edu.nus.xxandroidwalkthrough20261214.databinding.ActivityPictureGalleryBinding
import kotlinx.coroutines.launch

class PictureGalleryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPictureGalleryBinding
    private val repository = PhotoRepository()
    private val adapter = PhotoAdapter()
    private var userId = 1L
    private var userName: String? = null

    private val addPhotoLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) loadPhotos()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPictureGalleryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getLongExtra(EXTRA_USER_ID, -1L)
        if (userId < 0) {
            finish()
            return
        }
        userName = intent.getStringExtra(EXTRA_USER_NAME)
        binding.textTitle.text = getString(R.string.gallery_title, userName)

        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonAddPhoto.setOnClickListener {
            addPhotoLauncher.launch(AddPhotoActivity.newIntent(this, userId, userName))
        }

        binding.recyclerView.layoutManager = GridLayoutManager(this, SPAN_COUNT)
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { loadPhotos() }

        loadPhotos()
    }

    private fun loadPhotos() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            repository.getPhotos(userId)
                .onSuccess { photos ->
                    adapter.submitList(photos)
                    binding.emptyText.visibility = if (photos.isEmpty()) View.VISIBLE else View.GONE
                }
                .onFailure {
                    Toast.makeText(this@PictureGalleryActivity, it.message, Toast.LENGTH_LONG).show()
                }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    companion object {
        private const val EXTRA_USER_ID = "user_id"
        private const val EXTRA_USER_NAME = "user_name"
        private const val SPAN_COUNT = 3

        fun newIntent(context: Context, user: User): Intent =
            Intent(context, PictureGalleryActivity::class.java)
                .putExtra(PictureGalleryActivity.Companion.EXTRA_USER_ID, user.id)
                .putExtra(PictureGalleryActivity.Companion.EXTRA_USER_NAME, user.fullName)
    }
}
