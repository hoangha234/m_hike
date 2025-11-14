package com.example.mhike.ui.observation

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.mhike.R
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.data.model.Observation
import com.example.mhike.databinding.ActivityEditObservationBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditObservation : AppCompatActivity() {

    private lateinit var binding: ActivityEditObservationBinding
    private lateinit var dbHelper: MHikeDbHelper
    private var observationId: Long = -1
    private var hikeId: Long = -1
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = MHikeDbHelper(this)
        observationId = intent.getLongExtra("OBSERVATION_ID", -1)
        hikeId = intent.getLongExtra("HIKE_ID", -1)

        if (observationId == -1L) {
            Toast.makeText(this, "Lỗi: Không tìm thấy quan sát", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.timeInput.setOnClickListener {
            showTimePickerDialog()
        }

        binding.saveButton.setOnClickListener {
            updateObservation()
        }

        loadObservationData()
    }

    private fun loadObservationData() {
        val observation = dbHelper.getObservationById(observationId)
        if (observation == null) {
            Toast.makeText(this, "Không tìm thấy quan sát", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.observationInput.setText(observation.observation)
        binding.timeInput.setText(observation.time)
        binding.commentsInput.setText(observation.comments ?: "")
    }

    private fun showTimePickerDialog() {
        val timePickerDialog = TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val selectedTime = Calendar.getInstance()
                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedTime.set(Calendar.MINUTE, minute)
                updateTimeInView(selectedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePickerDialog.show()
    }

    private fun updateTimeInView(calendar: Calendar) {
        val myFormat = "dd/MM/yyyy HH:mm"
        val sdf = SimpleDateFormat(myFormat, Locale.getDefault())
        binding.timeInput.setText(sdf.format(calendar.time))
    }

    private fun updateObservation() {
        val observationText = binding.observationInput.text.toString().trim()
        val time = binding.timeInput.text.toString().trim()
        val comments = binding.commentsInput.text.toString().trim()

        // Validation
        if (observationText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập nội dung quan sát", Toast.LENGTH_SHORT).show()
            binding.observationInput.requestFocus()
            return
        }

        if (time.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn thời gian", Toast.LENGTH_SHORT).show()
            return
        }

        val observation = Observation(
            id = observationId,
            hikeId = hikeId,
            observation = observationText,
            time = time,
            comments = comments.ifEmpty { null }
        )

        val result = dbHelper.updateObservation(observation)
        if (result > 0) {
            Toast.makeText(this, "Đã cập nhật quan sát thành công!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Lỗi khi cập nhật quan sát", Toast.LENGTH_SHORT).show()
        }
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
            .setTitle("Xóa quan sát")
            .setMessage("Bạn có chắc chắn muốn xóa quan sát này?")
            .setPositiveButton("Xóa") { _, _ ->
                deleteObservation()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteObservation() {
        val result = dbHelper.deleteObservation(observationId)
        if (result > 0) {
            Toast.makeText(this, "Đã xóa quan sát", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Lỗi khi xóa quan sát", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}