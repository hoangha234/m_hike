// lib/screens/add_observation_page.dart
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/observation.dart';
import 'db/app_db.dart';


class AddObservationPage extends StatefulWidget {
  final int hikeId; // Bắt buộc phải biết đang thêm cho Hike nào

  const AddObservationPage({Key? key, required this.hikeId}) : super(key: key);

  @override
  State<AddObservationPage> createState() => _AddObservationPageState();
}

class _AddObservationPageState extends State<AddObservationPage> {
  final _formKey = GlobalKey<FormState>();
  final _observationController = TextEditingController();
  final _commentsController = TextEditingController();

  // Yêu cầu (c): Mặc định là ngày giờ hiện tại
  DateTime _selectedDateTime = DateTime.now();

  @override
  void dispose() {
    _observationController.dispose();
    _commentsController.dispose();
    super.dispose();
  }

  // Hàm chọn cả Ngày và Giờ (Unchanged)
  Future<void> _selectDateTime(BuildContext context) async {
    final DateTime? pickedDate = await showDatePicker(
      context: context,
      initialDate: _selectedDateTime,
      firstDate: DateTime(2000),
      lastDate: DateTime(2101),
    );

    if (pickedDate != null && context.mounted) {
      final TimeOfDay? pickedTime = await showTimePicker(
        context: context,
        initialTime: TimeOfDay.fromDateTime(_selectedDateTime),
      );

      if (pickedTime != null) {
        setState(() {
          _selectedDateTime = DateTime(
            pickedDate.year,
            pickedDate.month,
            pickedDate.day,
            pickedTime.hour,
            pickedTime.minute,
          );
        });
      }
    }
  }

  // --- EDIT: This function is now async and saves to the DB ---
  void _saveObservation() async { // <-- Add 'async'
    if (_formKey.currentState!.validate()) {
      final newObservation = Observation(
        id: null, // ID will be set by the database
        hikeId: widget.hikeId,
        observation: _observationController.text,
        time: _selectedDateTime,
        comments: _commentsController.text.isEmpty ? null : _commentsController.text,
      );

      // --- EDIT: Save to SQLite ---
      // Call the insert function, which returns the new ID
      final newId = await DatabaseHelper.instance.insertObservation(newObservation);

      // Create a new object with the ID from the database
      // This is safer than trying to modify the 'final' id field
      final observationWithId = Observation(
        id: newId,
        hikeId: newObservation.hikeId,
        observation: newObservation.observation,
        time: newObservation.time,
        comments: newObservation.comments,
      );
      // --- END EDIT ---

      if (!context.mounted) return; // Check context after await

      // Trả về Observation mới (có ID) cho màn hình List
      Navigator.pop(context, observationWithId);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Thêm Quan Sát Mới'),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              TextFormField(
                controller: _observationController,
                decoration: const InputDecoration(
                  labelText: '*Quan sát (ví dụ: Thấy hươu)',
                  border: OutlineInputBorder(),
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Quan sát không được để trống';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16.0),
              GestureDetector(
                onTap: () => _selectDateTime(context),
                child: AbsorbPointer(
                  child: TextFormField(
                    readOnly: true,
                    controller: TextEditingController(
                      text: DateFormat('dd/MM/yyyy HH:mm').format(_selectedDateTime),
                    ),
                    decoration: const InputDecoration(
                      labelText: '*Thời gian quan sát',
                      border: OutlineInputBorder(),
                      suffixIcon: Icon(Icons.calendar_today),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 16.0),
              TextFormField(
                controller: _commentsController,
                decoration: const InputDecoration(
                  labelText: 'Ghi chú thêm (Không bắt buộc)',
                  border: OutlineInputBorder(),
                ),
                maxLines: 3,
                keyboardType: TextInputType.multiline,
              ),
              const SizedBox(height: 24.0),
              ElevatedButton(
                onPressed: _saveObservation,
                style: ElevatedButton.styleFrom(
                  minimumSize: const Size.fromHeight(50),
                ),
                child: const Text(
                  'LƯU QUAN SÁT',
                  style: TextStyle(fontSize: 18),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}