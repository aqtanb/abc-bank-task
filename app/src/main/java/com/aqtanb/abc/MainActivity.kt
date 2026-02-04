package com.aqtanb.abc

import android.graphics.Color
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.aqtanb.abc.databinding.ActivityMainBinding
import com.aqtanb.abc.ui.adapters.CarouselAdapter
import com.aqtanb.abc.ui.adapters.ListAdapter
import com.aqtanb.abc.ui.viewmodels.MainViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var listAdapter: ListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        listAdapter = ListAdapter(emptyList())
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = listAdapter

        viewModel.carouselUsers.observe(this) { users ->
            binding.viewPager.adapter = CarouselAdapter(users)
            setupPageIndicator(users.size)
        }

        viewModel.filteredUsers.observe(this) { users ->
            listAdapter.updateList(users)
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String) = false
            override fun onQueryTextChange(newText: String): Boolean {
                viewModel.filterUsers(newText)
                return true
            }
        })

        binding.fab.setOnClickListener { showStatsBottomSheet() }

        viewModel.fetchUsers()
    }

    private fun setupPageIndicator(count: Int) {
        binding.pageIndicator.removeAllViews()
        for (i in 0 until count) {
            val dot = View(this)
            val shape = ShapeDrawable(OvalShape())
            shape.intrinsicWidth = 16
            shape.intrinsicHeight = 16
            shape.paint.color = if (i == 0) Color.BLACK else Color.GRAY
            dot.background = shape
            dot.layoutParams = LinearLayout.LayoutParams(16, 16).apply {
                marginStart = 6
                marginEnd = 6
            }
            binding.pageIndicator.addView(dot)
        }

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                for (i in 0 until binding.pageIndicator.childCount) {
                    val dot = binding.pageIndicator.getChildAt(i)
                    val shape = ShapeDrawable(OvalShape())
                    shape.intrinsicWidth = 16
                    shape.intrinsicHeight = 16
                    shape.paint.color = if (i == position) Color.BLACK else Color.GRAY
                    dot.background = shape
                }
            }
        })
    }

    private fun showStatsBottomSheet() {
        val users = viewModel.filteredUsers.value ?: emptyList()
        val charCount = mutableMapOf<Char, Int>()
        for (user in users) {
            for (char in user.fullName.lowercase()) {
                if (!char.isWhitespace()) {
                    charCount[char] = (charCount[char] ?: 0) + 1
                }
            }
        }
        val top3 = charCount.entries.sortedByDescending { it.value }.take(3)

        val bottomSheet = BottomSheetDialog(this)
        val container = FrameLayout(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_stats, container)
        view.findViewById<TextView>(R.id.statsItemCount).text = getString(R.string.stats_list_count, users.size)
        view.findViewById<TextView>(R.id.statsTopChars).text = top3.joinToString("\n") { "${it.key} = ${it.value}" }

        bottomSheet.setContentView(view)
        bottomSheet.show()
    }
}
