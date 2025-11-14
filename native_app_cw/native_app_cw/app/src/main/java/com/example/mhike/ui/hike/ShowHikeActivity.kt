package com.example.mhike.ui.hike

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.mhike.R
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.databinding.ActivityShowHikeBinding
import com.example.mhike.ui.observation.ShowObservation

class ShowHikeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShowHikeBinding
    private lateinit var dbHelper: MHikeDbHelper
    private var hikeId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShowHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = MHikeDbHelper(this)
        hikeId = intent.getLongExtra("HIKE_ID", -1)

        if (hikeId == -1L) {
            Toast.makeText(this, "Lỗi: Không tìm thấy chuyến đi", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadHikeDetails()

        binding.btnEditHike.setOnClickListener {
            val intent = Intent(this, EditHikeActivity::class.java)
            intent.putExtra("HIKE_ID", hikeId)
            startActivity(intent)
        }

        binding.btnViewObservations.setOnClickListener {
            val intent = Intent(this, ShowObservation::class.java)
            intent.putExtra("HIKE_ID", hikeId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadHikeDetails()
    }

    private fun loadHikeDetails() {
        val hike = dbHelper.getHikeById(hikeId)
        if (hike == null) {
            Toast.makeText(this, "Không tìm thấy chuyến đi", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.tvHikeName.text = hike.name
        binding.tvLocation.text = hike.location
        binding.tvDate.text = hike.date
        binding.tvParking.text = if (hike.parkingAvailable) "Có" else "Không"
        binding.tvLength.text = "${hike.length} km"
        binding.tvDifficulty.text = hike.difficulty
        binding.tvDescription.text = hike.description?.ifEmpty { "Không có mô tả" } ?: "Không có mô tả"
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.edit_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_delete -> {
                showDeleteConfirmationDialog()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Xóa chuyến đi")
            .setMessage("Bạn có chắc chắn muốn xóa chuyến đi này? Tất cả quan sát liên quan cũng sẽ bị xóa.")
            .setPositiveButton("Xóa") { _, _ ->
                deleteHike()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteHike() {
        val result = dbHelper.deleteHike(hikeId)
        if (result > 0) {
            Toast.makeText(this, "Đã xóa chuyến đi", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Lỗi khi xóa chuyến đi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}