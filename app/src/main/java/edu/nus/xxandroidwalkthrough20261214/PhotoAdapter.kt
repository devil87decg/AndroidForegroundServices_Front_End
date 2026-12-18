package edu.nus.xxandroidwalkthrough20261214

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import edu.nus.xxandroidwalkthrough20261214.data.model.Photo
import edu.nus.xxandroidwalkthrough20261214.data.repository.PhotoRepository
import edu.nus.xxandroidwalkthrough20261214.databinding.ItemPhotoBinding

class PhotoAdapter: ListAdapter<Photo, PhotoAdapter.PhotoViewHolder>(Diff) {

    class PhotoViewHolder(private val binding: ItemPhotoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(photo: Photo) {
            Glide.with(binding.imagePhoto)
                .load(PhotoRepository.imageUrl(photo))
                .centerCrop()
                .placeholder(android.R.color.darker_gray)
                .error(android.R.drawable.ic_menu_report_image)
                .into(binding.imagePhoto)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        PhotoViewHolder(ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: PhotoAdapter.PhotoViewHolder, position: Int) =
        holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<Photo>() {
        override fun areItemsTheSame(a: Photo, b: Photo) = a.id == b.id
        override fun areContentsTheSame(a: Photo, b: Photo) = a == b
    }
}