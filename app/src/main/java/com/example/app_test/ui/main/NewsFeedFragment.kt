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
import com.google.android.material.navigation.NavigationBarView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NewsFeedFragment : Fragment() {

    private var _binding: FragmentNewsFeedBinding? = null
    private val binding get() = _binding!!

    private lateinit var pagerAdapter: MainPagerAdapter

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
        setupToolbar()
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

    private fun setupToolbar() {
        binding.toolbar.inflateMenu(R.menu.menu_news_feed)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_search -> {
                    val searchView = menuItem.actionView as SearchView
                    searchView.queryHint = getString(R.string.search_news)
                    true
                }
                else -> false
            }
        }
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
