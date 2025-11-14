package com.example.mhike.ui.hike

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.data.model.Hike
import com.example.mhike.databinding.ActivityEditHikeBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditHikeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditHikeBinding
    private lateinit var dbHelper: MHikeDbHelper
    private var hikeId: Long = -1
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditHikeBinding.inflate(layoutInflater)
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

        val difficultyLevels = arrayOf("Dễ", "Vừa phải", "Khó")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, difficultyLevels)
        (binding.difficultyInput as? AutoCompleteTextView)?.setAdapter(adapter)

        binding.dateInput.setOnClickListener {
            showDatePickerDialog()
        }

        binding.updateButton.setOnClickListener {
            updateHike()
        }

        loadHikeData()
    }

    private fun loadHikeData() {
        val hike = dbHelper.getHikeById(hikeId)
        if (hike == null) {
            Toast.makeText(this, "Không tìm thấy chuyến đi", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.hikeNameInput.setText(hike.name)
        binding.locationInput.setText(hike.location)
        binding.dateInput.setText(hike.date)
        if (hike.parkingAvailable) {
            binding.parkingYes.isChecked = true
        } else {
            binding.parkingNo.isChecked = true
        }
        binding.lengthInput.setText(hike.length.toString())
        binding.difficultyInput.setText(hike.difficulty, false)
        binding.descriptionInput.setText(hike.description ?: "")
    }

    private fun showDatePickerDialog() {
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                updateDateInView(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun updateDateInView(calendar: Calendar) {
        val myFormat = "dd/MM/yyyy"
        val sdf = SimpleDateFormat(myFormat, Locale.getDefault())
        binding.dateInput.setText(sdf.format(calendar.time))
    }

    private fun updateHike() {
        val name = binding.hikeNameInput.text.toString().trim()
        val location = binding.locationInput.text.toString().trim()
        val date = binding.dateInput.text.toString().trim()
        val parkingAvailable = binding.parkingYes.isChecked
        val lengthStr = binding.lengthInput.text.toString().trim()
        val difficulty = binding.difficultyInput.text.toString().trim()
        val description = binding.descriptionInput.text.toString().trim()

        // Validation
        if (name.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên chuyến đi", Toast.LENGTH_SHORT).show()
            binding.hikeNameInput.requestFocus()
            return
        }

        if (location.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập vị trí", Toast.LENGTH_SHORT).show()
            binding.locationInput.requestFocus()
            return
        }

        if (date.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ngày", Toast.LENGTH_SHORT).show()
            return
        }

        if (lengthStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập độ dài", Toast.LENGTH_SHORT).show()
            binding.lengthInput.requestFocus()
            return
        }

        val length = lengthStr.toDoubleOrNull()
        if (length == null || length <= 0) {
            Toast.makeText(this, "Độ dài phải là số dương", Toast.LENGTH_SHORT).show()
            binding.lengthInput.requestFocus()
            return
        }

        if (difficulty.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn độ khó", Toast.LENGTH_SHORT).show()
            return
        }

        // Show confirmation dialog
        showConfirmationDialog(name, location, date, parkingAvailable, length, difficulty, description)
    }

    private fun showConfirmationDialog(
        name: String,
        location: String,
        date: String,
        parkingAvailable: Boolean,
        length: Double,
        difficulty: String,
        description: String
    ) {
        val message = """
            Tên: $name
            Vị trí: $location
            Ngày: $date
            Chỗ đỗ xe: ${if (parkingAvailable) "Có" else "Không"}
            Độ dài: $length km
            Độ khó: $difficulty
            Mô tả: ${description.ifEmpty { "Không có" }}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Xác nhận cập nhật")
            .setMessage(message)
            .setPositiveButton("Cập nhật") { _, _ ->
                saveToDatabase(name, location, date, parkingAvailable, length, difficulty, description)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun saveToDatabase(
        name: String,
        location: String,
        date: String,
        parkingAvailable: Boolean,
        length: Double,
        difficulty: String,
        description: String
    ) {
        val hike = Hike(
            id = hikeId,
            name = name,
            location = location,
            date = date,
            parkingAvailable = parkingAvailable,
            length = length,
            difficulty = difficulty,
            description = description.ifEmpty { null },
            weatherCondition = null,
            equipmentNeeded = null
        )

        val result = dbHelper.updateHike(hike)
        if (result > 0) {
            Toast.makeText(this, "Đã cập nhật chuyến đi thành công!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Lỗi khi cập nhật chuyến đi", Toast.LENGTH_SHORT).show()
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