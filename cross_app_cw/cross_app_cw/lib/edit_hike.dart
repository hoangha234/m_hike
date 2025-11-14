import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/hike.dart';
import '../db/app_db.dart';

class EditHikePage extends StatefulWidget {
  final Map<String, dynamic> hikeData;

  const EditHikePage({Key? key, required this.hikeData}) : super(key: key);

  @override
  State<EditHikePage> createState() => _EditHikePageState();
}

class _EditHikePageState extends State<EditHikePage> {
  final _formKey = GlobalKey<FormState>();

  final TextEditingController _nameController = TextEditingController();
  final TextEditingController _locationController = TextEditingController();
  final TextEditingController _lengthController = TextEditingController();
  final TextEditingController _descriptionController = TextEditingController();
  final TextEditingController _weatherController = TextEditingController();
  final TextEditingController _equipmentController = TextEditingController();

  DateTime? _selectedDate;
  bool _parkingAvailable = false;
  DifficultyLevel? _selectedDifficulty;

  @override
  void initState() {
    super.initState();
    _nameController.text = widget.hikeData['name'] ?? '';
    _locationController.text = widget.hikeData['location'] ?? '';
    _lengthController.text = widget.hikeData['length']?.toString() ?? '';
    _descriptionController.text = widget.hikeData['description'] ?? '';
    _selectedDate = DateTime.parse(widget.hikeData['date']);
    _parkingAvailable = widget.hikeData['parking_available'] == 1;
    _selectedDifficulty = DifficultyLevelExtension.fromDisplayName(widget.hikeData['difficulty']);
    _weatherController.text = widget.hikeData['weather_condition'] ?? '';
    _equipmentController.text = widget.hikeData['equipment_needed'] ?? '';
  }

  @override
  void dispose() {
    _nameController.dispose();
    _locationController.dispose();
    _lengthController.dispose();
    _descriptionController.dispose();
    _weatherController.dispose();
    _equipmentController.dispose();
    super.dispose();
  }

  Future<void> _selectDate(BuildContext context) async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: _selectedDate ?? DateTime.now(),
      firstDate: DateTime(2000),
      lastDate: DateTime(2101),
    );
    if (picked != null && picked != _selectedDate) {
      setState(() {
        _selectedDate = picked;
      });
    }
  }

  void _updateHike() async {
    if (_formKey.currentState!.validate()) {
      final updatedDataMap = {
        'id': widget.hikeData['id'],
        'name': _nameController.text,
        'location': _locationController.text,
        'date': _selectedDate!.toIso8601String().split('T')[0],
        'parking_available': _parkingAvailable ? 1 : 0,
        'length': double.parse(_lengthController.text),
        'difficulty': _selectedDifficulty!.displayName,
        'description': _descriptionController.text.isEmpty ? null : _descriptionController.text,
        'weather_condition': _weatherController.text.isEmpty ? null : _weatherController.text,
        'equipment_needed': _equipmentController.text.isEmpty ? null : _equipmentController.text,
      };

      if (!context.mounted) return;
      final bool? isConfirmed = await showDialog(
        context: context,
        builder: (BuildContext dialogContext) {
          return AlertDialog(
            title: const Text('Xác nhận cập nhật'),
            content: const Text('Bạn có chắc chắn muốn lưu các thay đổi này không?'),
            actions: [
              TextButton(
                onPressed: () => Navigator.pop(dialogContext, false),
                child: const Text('Hủy'),
              ),
              TextButton(
                onPressed: () => Navigator.pop(dialogContext, true),
                child: const Text('Lưu'),
              ),
            ],
          );
        },
      );

      if (isConfirmed == true) {
        final updatedHike = Hike.fromMap(updatedDataMap);
        await DatabaseHelper.instance.updateHike(updatedHike);

        if (!context.mounted) return;
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Đã cập nhật chuyến đi!')),
        );
        Navigator.pop(context, updatedDataMap);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Sửa Chuyến Đi'),
        actions: const [],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              TextFormField(
                controller: _nameController,
                decoration: const InputDecoration(
                  labelText: '*Tên chuyến đi (ví dụ: Snowdon)',
                  border: OutlineInputBorder(),
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) { return 'Tên không được để trống'; }
                  return null;
                },
              ),
              const SizedBox(height: 16.0),
              TextFormField(
                controller: _locationController,
                decoration: const InputDecoration(
                  labelText: '*Vị trí (ví dụ: Wales)',
                  border: OutlineInputBorder(),
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) { return 'Vị trí không được để trống'; }
                  return null;
                },
              ),
              const SizedBox(height: 16.0),
              GestureDetector(
                onTap: () => _selectDate(context),
                child: AbsorbPointer(
                  child: TextFormField(
                    readOnly: true,
                    controller: TextEditingController(
                      text: _selectedDate == null
                          ? ''
                          : DateFormat('dd/MM/yyyy').format(_selectedDate!),
                    ),
                    decoration: const InputDecoration(
                      labelText: '*Chọn ngày đi:',
                      border: OutlineInputBorder(),
                      suffixIcon: Icon(Icons.calendar_today),
                    ),
                    validator: (value) {
                      if (_selectedDate == null) { return 'Ngày đi không được để trống'; }
                      return null;
                    },
                  ),
                ),
              ),
              const SizedBox(height: 16.0),
              Text('*Có chỗ đỗ xe?', style: Theme.of(context).textTheme.titleMedium),
              Row(
                children: [
                  Expanded(
                    child: RadioListTile<bool>(
                      title: const Text('Có'),
                      value: true,
                      groupValue: _parkingAvailable,
                      onChanged: (bool? value) { setState(() { _parkingAvailable = value!; }); },
                    ),
                  ),
                  Expanded(
                    child: RadioListTile<bool>(
                      title: const Text('Không'),
                      value: false,
                      groupValue: _parkingAvailable,
                      onChanged: (bool? value) { setState(() { _parkingAvailable = value!; }); },
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 16.0),
              TextFormField(
                controller: _lengthController,
                decoration: const InputDecoration(
                  labelText: '*Độ dài (km)',
                  border: OutlineInputBorder(),
                ),
                keyboardType: TextInputType.number,
                validator: (value) {
                  if (value == null || value.isEmpty) { return 'Độ dài không được để trống'; }
                  if (double.tryParse(value) == null) { return 'Vui lòng nhập số hợp lệ'; }
                  return null;
                },
              ),
              const SizedBox(height: 16.0),
              DropdownButtonFormField<DifficultyLevel>(
                value: _selectedDifficulty,
                decoration: const InputDecoration(
                  labelText: '*Độ khó',
                  border: OutlineInputBorder(),
                ),
                items: DifficultyLevel.values.map((level) {
                  return DropdownMenuItem(
                    value: level,
                    child: Text(level.displayName),
                  );
                }).toList(),
                onChanged: (DifficultyLevel? newValue) { setState(() { _selectedDifficulty = newValue; }); },
                validator: (value) {
                  if (value == null) { return 'Độ khó không được để trống'; }
                  return null;
                },
              ),
              const SizedBox(height: 16.0),
              TextFormField(
                controller: _descriptionController,
                decoration: const InputDecoration(
                  labelText: 'Mô tả (Không bắt buộc)',
                  border: OutlineInputBorder(),
                ),
                maxLines: 3,
                keyboardType: TextInputType.multiline,
              ),
              const SizedBox(height: 16.0),
              TextFormField(
                controller: _weatherController,
                decoration: const InputDecoration(
                  labelText: 'Điều kiện thời tiết (ví dụ: Nắng, nhiều mây)',
                  border: OutlineInputBorder(),
                ),
                keyboardType: TextInputType.text,
              ),
              const SizedBox(height: 16.0),
              TextFormField(
                controller: _equipmentController,
                decoration: const InputDecoration(
                  labelText: 'Trang bị (ví dụ: Nước, Áo khoác, Bản đồ)',
                  border: OutlineInputBorder(),
                ),
                keyboardType: TextInputType.text,
              ),
              const SizedBox(height: 24.0),
              ElevatedButton(
                onPressed: _updateHike,
                style: ElevatedButton.styleFrom(
                  minimumSize: const Size.fromHeight(50),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12.0),
                  ),
                ),
                child: const Text(
                  'TIẾP TỤC',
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
