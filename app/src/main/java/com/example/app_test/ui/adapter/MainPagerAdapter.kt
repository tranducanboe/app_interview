package com.example.app_test.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.app_test.ui.main.HomePageFragment
import com.example.app_test.ui.main.PersonFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomePageFragment()
            1 -> PersonFragment()
            else -> HomePageFragment()
        }
    }
}