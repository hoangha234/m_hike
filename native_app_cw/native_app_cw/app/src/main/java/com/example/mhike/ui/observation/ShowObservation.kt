package com.example.mhike.ui.observation

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.data.model.Observation
import com.example.mhike.databinding.ActivityShowObservationBinding

class ShowObservation : AppCompatActivity() {

    private lateinit var binding: ActivityShowObservationBinding
    private lateinit var dbHelper: MHikeDbHelper
    private lateinit var observationAdapter: ObservationAdapter
    private var hikeId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShowObservationBinding.inflate(layoutInflater)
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

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        observationAdapter = ObservationAdapter(emptyList()) { observation ->
            val intent = Intent(this, EditObservation::class.java)
            intent.putExtra("OBSERVATION_ID", observation.id)
            intent.putExtra("HIKE_ID", hikeId)
            startActivity(intent)
        }
        binding.recyclerView.adapter = observationAdapter

        binding.fabAddObservation.setOnClickListener {
            val intent = Intent(this, AddObservation::class.java)
            intent.putExtra("HIKE_ID", hikeId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadObservations()
    }

    private fun loadObservations() {
        val observations = dbHelper.getObservationsByHikeId(hikeId)
        observationAdapter.updateObservations(observations)

        if (observations.isEmpty()) {
            Toast.makeText(this, "Chưa có quan sát nào", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}