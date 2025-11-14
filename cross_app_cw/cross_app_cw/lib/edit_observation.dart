import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'models/observation.dart';
import 'db/app_db.dart';

class EditObservationPage extends StatefulWidget {
  final Observation observation;

  const EditObservationPage({Key? key, required this.observation}) : super(key: key);

  @override
  State<EditObservationPage> createState() => _EditObservationPageState();
}

class _EditObservationPageState extends State<EditObservationPage> {
  final _formKey = GlobalKey<FormState>();
  late TextEditingController _observationController;
  late TextEditingController _commentsController;
  late DateTime _selectedTime;

  @override
  void initState() {
    super.initState();
    _observationController = TextEditingController(text: widget.observation.observation);
    _commentsController = TextEditingController(text: widget.observation.comments);
    _selectedTime = widget.observation.time;
  }

  @override
  void dispose() {
    _observationController.dispose();
    _commentsController.dispose();
    super.dispose();
  }

  Future<void> _updateObservation() async {
    if (_formKey.currentState!.validate()) {
      final updatedObservation = Observation(
        id: widget.observation.id,
        hikeId: widget.observation.hikeId,
        observation: _observationController.text,
        time: _selectedTime,
        comments: _commentsController.text,
      );

      await DatabaseHelper.instance.updateObservation(updatedObservation);

      if (context.mounted) {
        Navigator.pop(context, updatedObservation);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Sửa quan sát'),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            children: [
              TextFormField(
                controller: _observationController,
                decoration: const InputDecoration(
                  labelText: 'Quan sát',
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
              TextFormField(
                controller: _commentsController,
                decoration: const InputDecoration(
                  labelText: 'Ghi chú',
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 16.0),
              ElevatedButton(
                onPressed: _updateObservation,
                child: const Text('Lưu thay đổi'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
