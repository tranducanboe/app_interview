package com.example.app_test.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_test.R
import com.example.app_test.databinding.PageHomeBinding
import com.example.app_test.ui.adapter.NewsAdapter
import com.example.app_test.ui.state.NewsFeedUiState
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomePageFragment : Fragment() {

    private var _binding: PageHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NewsFeedViewModel by activityViewModels()

    private lateinit var adapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PageHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeState()
    }

    private fun setupRecyclerView() {
        adapter = NewsAdapter { newsItem ->
            val bundle = Bundle().apply {
                putString("documentId", newsItem.documentId)
                putString("title", newsItem.title)
            }
            findNavController().navigate(R.id.action_newsFeedFragment_to_detailFragment, bundle)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomePageFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshNews()
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is NewsFeedUiState.Loading -> {
                                binding.progressBar.isVisible = true
                                binding.recyclerView.isVisible = false
                                binding.errorLayout.isVisible = false
                            }
                            is NewsFeedUiState.Success -> {
                                binding.progressBar.isVisible = false
                                binding.recyclerView.isVisible = true
                                binding.errorLayout.isVisible = false
                                adapter.submitList(state.news)
                            }
                            is NewsFeedUiState.Empty -> {
                                binding.progressBar.isVisible = false
                                binding.recyclerView.isVisible = false
                                binding.errorLayout.isVisible = true
                                binding.tvError.text = getString(R.string.khong_co_ket_qua)
                            }
                            is NewsFeedUiState.Error -> {
                                binding.progressBar.isVisible = false
                                if (state.cachedNews.isNotEmpty()) {
                                    // Có cache: hiển thị data cũ + snackbar báo lỗi mạng
                                    binding.recyclerView.isVisible = true
                                    binding.errorLayout.isVisible = false
                                    adapter.submitList(state.cachedNews)

                                    if (state.isNetworkError) {
                                        Snackbar.make(
                                            binding.root,
                                            getString(R.string.khong_co_ket_noi_mang),
                                            Snackbar.LENGTH_INDEFINITE
                                        ).setAction(getString(R.string.thu_lai)) {
                                            viewModel.refreshNews()
                                        }.show()
                                    }
                                } else {
                                    // Không có cache: hiển thị error
                                    binding.recyclerView.isVisible = false
                                    binding.errorLayout.isVisible = true
                                    binding.tvError.text = state.message
                                }
                            }
                        }
                    }
                }

                launch {
                    viewModel.isRefreshing.collect { isRefreshing ->
                        binding.swipeRefresh.isRefreshing = isRefreshing
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
