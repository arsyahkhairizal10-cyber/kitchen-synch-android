package com.kitchensynch.app.ui.product

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.kitchensynch.app.R
import com.kitchensynch.app.data.model.ProductItem
import com.kitchensynch.app.databinding.ItemProductBinding

class ProductAdapter(
    private val onProductClick: (ProductItem) -> Unit
) : ListAdapter<ProductItem, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: ProductItem) {
            val context = binding.root.context

            binding.tvProductName.text = product.name
            binding.tvProductPrice.text = product.formattedPrice

            val subtitleParts = mutableListOf<String>()
            if (product.categoryPrepSubtitle.isNotBlank()) {
                subtitleParts.add(product.categoryPrepSubtitle)
            }
            if (product.displayStation.isNotBlank()) {
                subtitleParts.add(product.displayStation)
            }
            binding.tvProductSubtitle.text = subtitleParts.joinToString(" • ")

            if (product.description.isNotBlank()) {
                binding.tvProductDescription.visibility = View.VISIBLE
                binding.tvProductDescription.text = product.description
            } else {
                binding.tvProductDescription.visibility = View.GONE
            }

            // Status Ketersediaan (Tersedia vs Habis)
            if (product.isAvailable) {
                binding.tvStatusBadge.text = context.getString(R.string.status_available)
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_green)
                binding.tvStatusBadge.setTextColor(
                    ContextCompat.getColor(context, R.color.ks_green_bright)
                )
                binding.thumbnailContainer.alpha = 1.0f
                binding.tvProductName.alpha = 1.0f
                binding.tvProductPrice.alpha = 1.0f
            } else {
                binding.tvStatusBadge.text = context.getString(R.string.status_sold_out)
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_red)
                binding.tvStatusBadge.setTextColor(
                    ContextCompat.getColor(context, R.color.ks_red_text)
                )
                binding.thumbnailContainer.alpha = 0.45f
                binding.tvProductName.alpha = 0.6f
                binding.tvProductPrice.alpha = 0.6f
            }

            // Balancing Badge dari Kitchen Synch API (opsional)
            if (product.isAvailable && product.balancingBadge.isNotBlank()) {
                binding.tvBalancingBadge.visibility = View.VISIBLE
                binding.tvBalancingBadge.text = product.balancingBadge
            } else {
                binding.tvBalancingBadge.visibility = View.GONE
            }

            // Ikon kategori placeholder & pemuatan gambar URL dengan Glide
            val placeholderIconRes = when {
                product.isDrinkCategory() -> R.drawable.ic_drink
                product.isSnackCategory() -> R.drawable.ic_snack
                else -> R.drawable.ic_restaurant
            }
            binding.imgPlaceholderIcon.setImageResource(placeholderIconRes)

            val imageUrl = product.imageUrl
            if (!imageUrl.isNullOrBlank()) {
                binding.imgProduct.visibility = View.VISIBLE
                binding.imgPlaceholderIcon.visibility = View.GONE
                Glide.with(binding.imgProduct)
                    .load(imageUrl)
                    .centerCrop()
                    .listener(object : RequestListener<Drawable> {
                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable>,
                            isFirstResource: Boolean
                        ): Boolean {
                            binding.imgProduct.visibility = View.GONE
                            binding.imgPlaceholderIcon.visibility = View.VISIBLE
                            return false
                        }

                        override fun onResourceReady(
                            resource: Drawable,
                            model: Any,
                            target: Target<Drawable>?,
                            dataSource: DataSource,
                            isFirstResource: Boolean
                        ): Boolean {
                            binding.imgProduct.visibility = View.VISIBLE
                            binding.imgPlaceholderIcon.visibility = View.GONE
                            return false
                        }
                    })
                    .into(binding.imgProduct)
            } else {
                Glide.with(binding.imgProduct).clear(binding.imgProduct)
                binding.imgProduct.setImageDrawable(null)
                binding.imgProduct.visibility = View.GONE
                binding.imgPlaceholderIcon.visibility = View.VISIBLE
            }

            binding.cardProduct.setOnClickListener {
                onProductClick(product)
            }
        }
    }

    private class ProductDiffCallback : DiffUtil.ItemCallback<ProductItem>() {
        override fun areItemsTheSame(oldItem: ProductItem, newItem: ProductItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ProductItem, newItem: ProductItem): Boolean {
            return oldItem == newItem
        }
    }
}
