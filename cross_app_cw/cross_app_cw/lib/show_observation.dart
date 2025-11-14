import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'models/observation.dart';
import 'edit_observation.dart';
import 'db/app_db.dart';

class ShowObservationPage extends StatelessWidget {
  final Observation observation;

  const ShowObservationPage({Key? key, required this.observation}) : super(key: key);

  Future<void> _deleteObservation(BuildContext context) async {
    final bool? confirmDelete = await showDialog(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          title: const Text('Xác nhận Xóa'),
          content: Text('Bạn có chắc chắn muốn xóa quan sát này: "${observation.observation}"?'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, false),
              child: const Text('Hủy'),
            ),
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, true),
              child: const Text('Xóa'),
            ),
          ],
        );
      },
    );

    if (confirmDelete == true) {
      await DatabaseHelper.instance.deleteObservation(observation.id!);

      if (context.mounted) {
        Navigator.pop(context, 'deleted');
      }
    }
  }

  Future<void> _editObservation(BuildContext context) async {
    final result = await Navigator.push<Observation>(
      context,
      MaterialPageRoute(
        builder: (context) => EditObservationPage(observation: observation),
      ),
    );

    if (result != null && result is Observation) {
      if (context.mounted) {
        Navigator.pop(context, result);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Chi tiết Quan sát'),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit),
            onPressed: () => _editObservation(context),
          ),
          IconButton(
            icon: const Icon(Icons.delete),
            onPressed: () => _deleteObservation(context),
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            _buildDetailRow('Quan sát:', observation.observation),
            _buildDetailRow('Thời gian:', DateFormat('dd/MM/yyyy HH:mm').format(observation.time)),
            if (observation.comments != null && observation.comments!.isNotEmpty)
              _buildDetailRow('Ghi chú:', observation.comments!)
            else
              _buildDetailRow('Ghi chú:', '(Không có)'),
          ],
        ),
      ),
    );
  }

  Widget _buildDetailRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(
              fontWeight: FontWeight.bold,
              fontSize: 16,
              color: Colors.grey,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            value,
            style: const TextStyle(
              fontSize: 18,
              color: Colors.black87,
            ),
          ),
          const Divider(height: 20, thickness: 1, color: Colors.grey),
        ],
      ),
    );
  }
}
