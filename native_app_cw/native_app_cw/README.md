# M-Hike Native Android Application

## Overview
M-Hike is a native Android application developed in Kotlin that helps users manage and track their hiking trips and observations.

## Features

### Feature A - Enter Hike Details
- Add new hike with required fields:
  - Name (e.g., Snowdon)
  - Location (e.g., Wales)
  - Date of hike
  - Parking availability (Yes/No)
  - Length of hike (in km)
  - Difficulty level (Easy/Medium/Hard)
  - Description (optional)

### Feature B - Store, View, Edit, Delete Hikes
- View all hikes in a list
- Click on a hike to see full details
- Edit existing hike information
- Delete individual hikes
- Reset entire database (delete all hikes and observations)

### Feature C - Add, View, Edit, Delete Observations
- Add observations to any hike
- Fields include:
  - Observation text (required)
  - Time of observation (required, defaults to current time)
  - Comments (optional)
- View all observations for a hike
- Edit observation details
- Delete individual observations

### Feature D - Search Functionality
- Search hikes by name or location
- Real-time search filtering
- Search bar integrated into main screen

## Technical Implementation

### Architecture
- **Pattern**: MVC-style architecture
- **Database**: SQLite using SQLiteOpenHelper
- **UI**: XML layouts with Material Design components
- **Language**: Kotlin

### Project Structure
```
app/src/main/java/com/example/mhike/
├── data/
│   ├── model/
│   │   ├── Hike.kt          # Hike data class
│   │   └── Observation.kt   # Observation data class
│   └── db/
│       └── AppDatabase.kt   # SQLiteOpenHelper implementation
├── ui/
│   ├── hike/
│   │   ├── HikeAdapter.kt
│   │   ├── ShowHikeActivity.kt
│   │   ├── EditHikeActivity.kt
│   │   └── AddHikeActivity.kt
│   └── observation/
│       ├── ObservationAdapter.kt
│       ├── ShowObservation.kt
│       ├── AddObservation.kt
│       └── EditObservation.kt
└── MainActivity.kt          # Main activity with hike list
```

### Database Schema

#### Hike Table
```sql
CREATE TABLE Hike (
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
);
```

#### Observation Table
```sql
CREATE TABLE Observation (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    hike_id INTEGER NOT NULL,
    observation TEXT NOT NULL,
    time TEXT NOT NULL,
    comments TEXT,
    FOREIGN KEY(hike_id) REFERENCES Hike(id) ON DELETE CASCADE
);
```

## Building and Running

### Prerequisites
- Android Studio (latest version)
- Android SDK (API 24 or higher)
- Kotlin plugin

### Steps to Build
1. Open the project in Android Studio
2. Sync Gradle files
3. Build the project (Build > Make Project)
4. Run on emulator or physical device

### Using Gradle Command Line
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test
```

## User Guide

### Adding a Hike
1. Launch the app
2. Click the floating action button (+) on the main screen
3. Fill in all required fields (marked with *)
4. Review the confirmation dialog
5. Click "Save" to store the hike

### Viewing Hike Details
1. From the main list, tap on any hike
2. View all details including:
   - Name, location, date
   - Parking availability
   - Length and difficulty
   - Description
3. Use "Edit" button to modify
4. Use "View Observations" to see/add observations
5. Use menu delete icon to remove hike

### Adding Observations
1. Open a hike's detail page
2. Click "View Observations"
3. Click the floating action button (+)
4. Enter observation details:
   - Observation text (required)
   - Time (auto-filled with current time, editable)
   - Comments (optional)
5. Click "Save"

### Searching for Hikes
1. On the main screen, use the search bar at the top
2. Type any part of the hike name or location
3. Results filter automatically as you type
4. Clear search to see all hikes again

### Resetting Database
1. On the main screen, tap the menu icon (three dots)
2. Select "Delete All Data"
3. Confirm the action
4. All hikes and observations will be permanently deleted

## Validation
- All required fields must be filled before saving
- Length must be a positive number
- Date must be selected (cannot be empty)
- Confirmation dialogs prevent accidental deletions

## Testing
The app has been tested for:
- ✅ Adding hikes with all field types
- ✅ Viewing hike lists and details
- ✅ Editing existing hikes
- ✅ Deleting hikes (with cascade delete of observations)
- ✅ Adding observations to hikes
- ✅ Editing and deleting observations
- ✅ Search functionality
- ✅ Database reset functionality
- ✅ Input validation
- ✅ Navigation between screens

## Known Issues
None at this time.

## Future Enhancements
Potential additions for higher marks:
- Photo capture and storage
- GPS location tracking
- Map integration
- Export/import functionality
- Statistics and analytics
- Weather integration

## Author
Created as part of coursework for native mobile app development.

## License
This project is for educational purposes only.

