package com.example.mhike.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.mhike.data.model.Hike
import com.example.mhike.data.model.Observation

class MHikeDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE Hike(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                location TEXT NOT NULL,
                date TEXT NOT NULL,
                parking_available INTEGER NOT NULL,
                length REAL NOT NULL,
                difficulty TEXT NOT NULL,
                description TEXT,
                weather_condition TEXT,
                equipment_needed TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE Observation(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                hike_id INTEGER NOT NULL,
                observation TEXT NOT NULL,
                time TEXT NOT NULL,
                comments TEXT,
                FOREIGN KEY(hike_id) REFERENCES Hike(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS Observation")
        db.execSQL("DROP TABLE IF EXISTS Hike")
        onCreate(db)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // Hike CRUD operations
    fun insertHike(hike: Hike): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", hike.name)
            put("location", hike.location)
            put("date", hike.date)
            put("parking_available", if (hike.parkingAvailable) 1 else 0)
            put("length", hike.length)
            put("difficulty", hike.difficulty)
            put("description", hike.description)
            put("weather_condition", hike.weatherCondition)
            put("equipment_needed", hike.equipmentNeeded)
        }
        return db.insert("Hike", null, values)
    }

    fun getAllHikes(): List<Hike> {
        val hikes = mutableListOf<Hike>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM Hike ORDER BY date DESC", null)

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val hike = Hike(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        name = it.getString(it.getColumnIndexOrThrow("name")),
                        location = it.getString(it.getColumnIndexOrThrow("location")),
                        date = it.getString(it.getColumnIndexOrThrow("date")),
                        parkingAvailable = it.getInt(it.getColumnIndexOrThrow("parking_available")) == 1,
                        length = it.getDouble(it.getColumnIndexOrThrow("length")),
                        difficulty = it.getString(it.getColumnIndexOrThrow("difficulty")),
                        description = it.getString(it.getColumnIndexOrThrow("description")),
                        weatherCondition = it.getString(it.getColumnIndexOrThrow("weather_condition")),
                        equipmentNeeded = it.getString(it.getColumnIndexOrThrow("equipment_needed"))
                    )
                    hikes.add(hike)
                } while (it.moveToNext())
            }
        }
        return hikes
    }

    fun getHikeById(id: Long): Hike? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM Hike WHERE id = ?", arrayOf(id.toString()))

        cursor.use {
            if (it.moveToFirst()) {
                return Hike(
                    id = it.getLong(it.getColumnIndexOrThrow("id")),
                    name = it.getString(it.getColumnIndexOrThrow("name")),
                    location = it.getString(it.getColumnIndexOrThrow("location")),
                    date = it.getString(it.getColumnIndexOrThrow("date")),
                    parkingAvailable = it.getInt(it.getColumnIndexOrThrow("parking_available")) == 1,
                    length = it.getDouble(it.getColumnIndexOrThrow("length")),
                    difficulty = it.getString(it.getColumnIndexOrThrow("difficulty")),
                    description = it.getString(it.getColumnIndexOrThrow("description")),
                    weatherCondition = it.getString(it.getColumnIndexOrThrow("weather_condition")),
                    equipmentNeeded = it.getString(it.getColumnIndexOrThrow("equipment_needed"))
                )
            }
        }
        return null
    }

    fun updateHike(hike: Hike): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", hike.name)
            put("location", hike.location)
            put("date", hike.date)
            put("parking_available", if (hike.parkingAvailable) 1 else 0)
            put("length", hike.length)
            put("difficulty", hike.difficulty)
            put("description", hike.description)
            put("weather_condition", hike.weatherCondition)
            put("equipment_needed", hike.equipmentNeeded)
        }
        return db.update("Hike", values, "id = ?", arrayOf(hike.id.toString()))
    }

    fun deleteHike(id: Long): Int {
        val db = writableDatabase
        return db.delete("Hike", "id = ?", arrayOf(id.toString()))
    }

    fun searchHikes(query: String): List<Hike> {
        val hikes = mutableListOf<Hike>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM Hike WHERE name LIKE ? OR location LIKE ? ORDER BY date DESC",
            arrayOf("%$query%", "%$query%")
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val hike = Hike(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        name = it.getString(it.getColumnIndexOrThrow("name")),
                        location = it.getString(it.getColumnIndexOrThrow("location")),
                        date = it.getString(it.getColumnIndexOrThrow("date")),
                        parkingAvailable = it.getInt(it.getColumnIndexOrThrow("parking_available")) == 1,
                        length = it.getDouble(it.getColumnIndexOrThrow("length")),
                        difficulty = it.getString(it.getColumnIndexOrThrow("difficulty")),
                        description = it.getString(it.getColumnIndexOrThrow("description")),
                        weatherCondition = it.getString(it.getColumnIndexOrThrow("weather_condition")),
                        equipmentNeeded = it.getString(it.getColumnIndexOrThrow("equipment_needed"))
                    )
                    hikes.add(hike)
                } while (it.moveToNext())
            }
        }
        return hikes
    }

    fun deleteAllHikes() {
        val db = writableDatabase
        db.execSQL("DELETE FROM Observation")
        db.execSQL("DELETE FROM Hike")
    }

    // Observation CRUD operations
    fun insertObservation(observation: Observation): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("hike_id", observation.hikeId)
            put("observation", observation.observation)
            put("time", observation.time)
            put("comments", observation.comments)
        }
        return db.insert("Observation", null, values)
    }

    fun getObservationsByHikeId(hikeId: Long): List<Observation> {
        val observations = mutableListOf<Observation>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM Observation WHERE hike_id = ? ORDER BY time DESC",
            arrayOf(hikeId.toString())
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val observation = Observation(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        hikeId = it.getLong(it.getColumnIndexOrThrow("hike_id")),
                        observation = it.getString(it.getColumnIndexOrThrow("observation")),
                        time = it.getString(it.getColumnIndexOrThrow("time")),
                        comments = it.getString(it.getColumnIndexOrThrow("comments"))
                    )
                    observations.add(observation)
                } while (it.moveToNext())
            }
        }
        return observations
    }

    fun getObservationById(id: Long): Observation? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM Observation WHERE id = ?", arrayOf(id.toString()))

        cursor.use {
            if (it.moveToFirst()) {
                return Observation(
                    id = it.getLong(it.getColumnIndexOrThrow("id")),
                    hikeId = it.getLong(it.getColumnIndexOrThrow("hike_id")),
                    observation = it.getString(it.getColumnIndexOrThrow("observation")),
                    time = it.getString(it.getColumnIndexOrThrow("time")),
                    comments = it.getString(it.getColumnIndexOrThrow("comments"))
                )
            }
        }
        return null
    }

    fun updateObservation(observation: Observation): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("observation", observation.observation)
            put("time", observation.time)
            put("comments", observation.comments)
        }
        return db.update("Observation", values, "id = ?", arrayOf(observation.id.toString()))
    }

    fun deleteObservation(id: Long): Int {
        val db = writableDatabase
        return db.delete("Observation", "id = ?", arrayOf(id.toString()))
    }

    companion object {
        private const val DB_NAME = "mhike.db"
        private const val DB_VERSION = 1
    }
}