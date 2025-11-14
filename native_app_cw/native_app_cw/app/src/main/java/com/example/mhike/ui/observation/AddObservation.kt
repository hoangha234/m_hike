package com.example.mhike.ui.observation

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.data.model.Observation
import com.example.mhike.databinding.ActivityAddObservationBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddObservation : AppCompatActivity() {

    private lateinit var binding: ActivityAddObservationBinding
    private lateinit var dbHelper: MHikeDbHelper
    private var hikeId: Long = -1
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddObservationBinding.inflate(layoutInflater)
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

        // Set current time as default
        updateTimeInView(calendar)

        binding.timeInput.setOnClickListener {
            showTimePickerDialog()
        }

        binding.saveButton.setOnClickListener {
            saveObservation()
        }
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

    private fun saveObservation() {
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
            hikeId = hikeId,
            observation = observationText,
            time = time,
            comments = comments.ifEmpty { null }
        )

        val id = dbHelper.insertObservation(observation)
        if (id > 0) {
            Toast.makeText(this, "Đã lưu quan sát thành công!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Lỗi khi lưu quan sát", Toast.LENGTH_SHORT).show()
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