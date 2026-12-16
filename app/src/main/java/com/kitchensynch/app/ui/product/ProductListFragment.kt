package com.kitchensynch.app.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.kitchensynch.app.R
import com.kitchensynch.app.data.repository.ProductDataSource
import com.kitchensynch.app.databinding.FragmentProductListBinding

class ProductListFragment : Fragment() {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ProductViewModel
    private lateinit var productAdapter: ProductAdapter
    private var renderedCategories: List<String> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[ProductViewModel::class.java]

        setupRecyclerView()
        setupSearchAndActions()
        observeUiState()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter { product ->
            val bundle = Bundle().apply {
                putParcelable(ProductDetailFragment.ARG_PRODUCT, product)
            }
            findNavController().navigate(
                R.id.action_productListFragment_to_productDetailFragment,
                bundle
            )
        }
        binding.rvProducts.adapter = productAdapter
        binding.rvProducts.setHasFixedSize(false)

        binding.swipeRefresh.setColorSchemeResources(R.color.ks_orange_primary)
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(R.color.ks_surface)
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadProducts()
        }
    }

    private fun setupSearchAndActions() {
        binding.etSearch.doAfterTextChanged { editable ->
            viewModel.setSearchQuery(editable?.toString().orEmpty())
        }

        binding.btnRetryApi.setOnClickListener {
            viewModel.loadProducts()
        }

        binding.btnOpenServerSettings.setOnClickListener {
            ServerSettingsDialogFragment().show(
                parentFragmentManager,
                ServerSettingsDialogFragment.TAG
            )
        }
    }

    private fun observeUiState() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Loading states
            val showCenterLoader = state.isLoading && !state.hasLoadedOnce
            binding.layoutLoading.visibility = if (showCenterLoader) View.VISIBLE else View.GONE
            binding.swipeRefresh.isRefreshing = state.isLoading && state.hasLoadedOnce

            // Header summary
            val totalCount = state.allProducts.size
            val availCount = state.availableCount
            val waitPart = if (state.estimatedWaitMinutes > 0) {
                " • ~${state.estimatedWaitMinutes} mnt"
            } else {
                ""
            }
            binding.tvCatalogSummary.text = "$totalCount produk • $availCount tersedia$waitPart"

            // API Source badge & Offline fallback banner
            when (state.dataSource) {
                ProductDataSource.LIVE_PUBLIC_API,
                ProductDataSource.LIVE_MENUS_API -> {
                    binding.tvApiSourceBadge.text = getString(R.string.live_api_badge)
                    binding.tvApiSourceBadge.setBackgroundResource(R.drawable.bg_badge_green)
                    binding.tvApiSourceBadge.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.ks_green_bright)
                    )
                    binding.cardOfflineBanner.visibility = View.GONE
                }

                ProductDataSource.OFFLINE_FALLBACK -> {
                    binding.tvApiSourceBadge.text = getString(R.string.offline_badge)
                    binding.tvApiSourceBadge.setBackgroundResource(R.drawable.bg_badge_amber)
                    binding.tvApiSourceBadge.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.ks_amber_text)
                    )
                    binding.cardOfflineBanner.visibility = View.VISIBLE
                    binding.tvOfflineMessage.text = state.offlineInfoMessage
                        ?: getString(R.string.offline_banner_title)
                }
            }

            // Category chips
            val allChipLabels = listOf(ProductUiState.ALL_CATEGORY) + state.categories
            if (allChipLabels != renderedCategories) {
                renderedCategories = allChipLabels
                rebuildCategoryChips(allChipLabels, state.selectedCategory)
            }

            // RecyclerView list & empty state
            productAdapter.submitList(state.filteredProducts)
            val showEmpty = state.hasLoadedOnce && !state.isLoading && state.filteredProducts.isEmpty()
            binding.layoutEmpty.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.rvProducts.visibility = if (showEmpty || showCenterLoader) View.GONE else View.VISIBLE
        }
    }

    private fun rebuildCategoryChips(labels: List<String>, selected: String) {
        val group = binding.chipGroupCategories
        group.setOnCheckedStateChangeListener(null)
        group.removeAllViews()

        labels.forEach { label ->
            val chip = Chip(
                requireContext(),
                null,
                com.google.android.material.R.attr.chipStyle
            ).apply {
                id = View.generateViewId()
                text = label
                isCheckable = true
                isCheckedIconVisible = false
                shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                    .setAllCornerSizes(resources.displayMetrics.density * 10f)
                    .build()
                chipStrokeWidth = resources.displayMetrics.density * 1f
                chipBackgroundColor = ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.chip_bg_selector
                )
                chipStrokeColor = ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.chip_stroke_selector
                )
                setTextColor(
                    ContextCompat.getColorStateList(
                        requireContext(),
                        R.color.chip_text_selector
                    )
                )
                isChecked = label.equals(selected, ignoreCase = true)
            }
            group.addView(chip)
        }

        group.setOnCheckedStateChangeListener { chipGroup, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val checkedChip = chipGroup.findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            viewModel.selectCategory(checkedChip.text.toString())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        renderedCategories = emptyList()
        _binding = null
    }
}
