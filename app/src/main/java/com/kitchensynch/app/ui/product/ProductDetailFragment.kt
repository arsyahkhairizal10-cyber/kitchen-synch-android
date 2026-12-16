package com.kitchensynch.app.ui.product

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.kitchensynch.app.R
import com.kitchensynch.app.data.model.ProductItem
import com.kitchensynch.app.databinding.FragmentProductDetailBinding

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val product = arguments?.let { args ->
            BundleCompat.getParcelable(args, ARG_PRODUCT, ProductItem::class.java)
        } ?: return

        bindProductDetail(product)
    }

    private fun bindProductDetail(product: ProductItem) {
        val context = requireContext()

        binding.tvDetailName.text = product.name
        binding.tvDetailPrice.text = product.formattedPrice
        binding.tvDetailPrepTime.text = if (product.displayPrepMinutes > 0) {
            "~${product.displayPrepMinutes} menit"
        } else {
            "Siap Saji"
        }
        binding.tvDetailStation.text = product.displayStation
        binding.tvDetailCategory.text = product.category
        binding.tvDetailHeroCategory.text = "${product.category} • Kitchen Synch"

        binding.tvDetailDescription.text = product.description.ifBlank {
            getString(R.string.no_description)
        }

        if (product.isAvailable) {
            binding.tvDetailStatusBadge.text = getString(R.string.status_available)
            binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_badge_green)
            binding.tvDetailStatusBadge.setTextColor(
                ContextCompat.getColor(context, R.color.ks_green_bright)
            )
            binding.tvDetailStockText.text = getString(R.string.stock_ready_desc)
            binding.tvDetailStockText.setTextColor(
                ContextCompat.getColor(context, R.color.ks_green_bright)
            )
        } else {
            binding.tvDetailStatusBadge.text = getString(R.string.status_sold_out)
            binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_badge_red)
            binding.tvDetailStatusBadge.setTextColor(
                ContextCompat.getColor(context, R.color.ks_red_text)
            )
            binding.tvDetailStockText.text = getString(R.string.stock_empty_desc)
            binding.tvDetailStockText.setTextColor(
                ContextCompat.getColor(context, R.color.ks_red_text)
            )
        }

        val placeholderIconRes = when {
            product.isDrinkCategory() -> R.drawable.ic_drink
            product.isSnackCategory() -> R.drawable.ic_snack
            else -> R.drawable.ic_restaurant
        }
        binding.imgDetailPlaceholderIcon.setImageResource(placeholderIconRes)

        val imageUrl = product.imageUrl
        if (!imageUrl.isNullOrBlank()) {
            binding.imgDetailProduct.visibility = View.VISIBLE
            binding.layoutDetailPlaceholder.visibility = View.GONE
            Glide.with(this)
                .load(imageUrl)
                .centerCrop()
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable>,
                        isFirstResource: Boolean
                    ): Boolean {
                        binding.imgDetailProduct.visibility = View.GONE
                        binding.layoutDetailPlaceholder.visibility = View.VISIBLE
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        binding.imgDetailProduct.visibility = View.VISIBLE
                        binding.layoutDetailPlaceholder.visibility = View.GONE
                        return false
                    }
                })
                .into(binding.imgDetailProduct)
        } else {
            binding.imgDetailProduct.visibility = View.GONE
            binding.layoutDetailPlaceholder.visibility = View.VISIBLE
        }

        binding.tvDetailMetaSource.text = "Sumber: ${product.dataSourceLabel}"
        binding.tvDetailMetaId.text = "Menu ID: ${product.id}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PRODUCT = "product"
    }
}
