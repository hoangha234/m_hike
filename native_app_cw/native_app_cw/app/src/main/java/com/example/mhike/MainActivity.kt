package com.example.mhike

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.data.model.Hike
import com.example.mhike.databinding.ActivityMainBinding
import com.example.mhike.ui.hike.AddHikeActivity
import com.example.mhike.ui.hike.HikeAdapter
import com.example.mhike.ui.hike.ShowHikeActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: MHikeDbHelper
    private lateinit var hikeAdapter: HikeAdapter
    private var allHikes = listOf<Hike>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        dbHelper = MHikeDbHelper(this)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        hikeAdapter = HikeAdapter(emptyList<Hike>()) { hike ->
            val intent = Intent(this, ShowHikeActivity::class.java)
            intent.putExtra("HIKE_ID", hike.id)
            startActivity(intent)
        }
        binding.recyclerView.adapter = hikeAdapter

        binding.fab.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            startActivity(intent)
        }

        // Setup search functionality
        binding.searchInputLayout.editText?.addTextChangedListener { text ->
            val query = text.toString().trim()
            if (query.isEmpty()) {
                hikeAdapter.updateHikes(allHikes)
            } else {
                val filteredHikes = dbHelper.searchHikes(query)
                hikeAdapter.updateHikes(filteredHikes)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadHikes()
    }

    private fun loadHikes() {
        allHikes = dbHelper.getAllHikes()
        hikeAdapter.updateHikes(allHikes)

        // Clear search when reloading
        binding.searchInputLayout.editText?.setText("")
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_reset_db -> {
                showResetDatabaseDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showResetDatabaseDialog() {
        AlertDialog.Builder(this)
            .setTitle("Xóa toàn bộ dữ liệu")
            .setMessage("Bạn có chắc chắn muốn xóa tất cả chuyến đi và quan sát? Hành động này không thể hoàn tác.")
            .setPositiveButton("Xóa") { _, _ ->
                dbHelper.deleteAllHikes()
                loadHikes()
                Toast.makeText(this, "Đã xóa toàn bộ dữ liệu", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}