package com.example.app_test.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.app_test.R
import com.example.app_test.databinding.FragmentNewsFeedBinding
import com.example.app_test.ui.adapter.MainPagerAdapter
import com.example.app_test.ui.common.SharedSearchManager
import com.example.app_test.ui.state.NewsFeedUiState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NewsFeedFragment : Fragment() {

    private var _binding: FragmentNewsFeedBinding? = null
    private val binding get() = _binding!!

    private lateinit var pagerAdapter: MainPagerAdapter

    @Inject
    lateinit var sharedSearchManager: SharedSearchManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewPager()
        setupSearchView()
        setupBottomNavigation()
    }

    private fun setupViewPager() {
        pagerAdapter = MainPagerAdapter(requireActivity())
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.isUserInputEnabled = true

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateBottomNavSelection(position)
            }
        })
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                sharedSearchManager.updateSearchQuery(newText ?: "")
                return true
            }
        })
    }

    private fun setupBottomNavigation() {
        binding.tabHome.setOnClickListener {
            binding.viewPager.currentItem = 0
        }
        binding.tabPerson.setOnClickListener {
            binding.viewPager.currentItem = 1
        }
    }

    private fun updateBottomNavSelection(position: Int) {
        val tintColor = requireContext().getColor(R.color.blue)
        val grayColor = 0xFF888888.toInt()

        when (position) {
            0 -> {
                binding.tabHome.setColorFilter(tintColor)
                binding.tabPerson.setColorFilter(grayColor)
            }
            1 -> {
                binding.tabHome.setColorFilter(grayColor)
                binding.tabPerson.setColorFilter(tintColor)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}