package com.example.mhike.ui.hike

import android.app.DatePickerDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.mhike.data.db.MHikeDbHelper
import com.example.mhike.data.model.Hike
import com.example.mhike.databinding.ActivityAddHikeBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddHikeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddHikeBinding
    private lateinit var dbHelper: MHikeDbHelper
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = MHikeDbHelper(this)

        val difficultyLevels = arrayOf("Dễ", "Vừa phải", "Khó")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, difficultyLevels)
        (binding.difficultyInput as? AutoCompleteTextView)?.setAdapter(adapter)

        binding.dateInput.setOnClickListener {
            showDatePickerDialog()
        }

        binding.saveButton.setOnClickListener {
            saveHike()
        }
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

    private fun saveHike() {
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
            .setTitle("Xác nhận thông tin")
            .setMessage(message)
            .setPositiveButton("Lưu") { _, _ ->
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

        val id = dbHelper.insertHike(hike)
        if (id > 0) {
            Toast.makeText(this, "Đã lưu chuyến đi thành công!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Lỗi khi lưu chuyến đi", Toast.LENGTH_SHORT).show()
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