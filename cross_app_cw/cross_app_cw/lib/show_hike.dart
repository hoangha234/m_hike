import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

// Import các file cần thiết
import 'models/hike.dart';
import 'edit_hike.dart';
import 'observation_list.dart';
import 'db/app_db.dart'; // <-- SỬA ĐỔI: Import CSDL

class ShowHikePage extends StatelessWidget {
  final Hike hike;

  const ShowHikePage({Key? key, required this.hike}) : super(key: key);

  // --- HÀM XỬ LÝ XÓA ---
  Future<void> _deleteHike(BuildContext context) async { // <-- SỬA ĐỔI: Thêm async
    final bool? confirmDelete = await showDialog(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          title: const Text('Xác nhận Xóa'),
          content: Text('Bạn có chắc chắn muốn xóa chuyến đi "${hike.name}"?'),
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
      // <-- SỬA ĐỔI: Thêm logic xóa khỏi SQLite
      await DatabaseHelper.instance.deleteHike(hike.id!);

      if (context.mounted) {
        Navigator.pop(context, 'deleted');
      }
    }
  }

  // --- HÀM XỬ LÝ SỬA ---
  Future<void> _editHike(BuildContext context) async { // <-- SỬA ĐỔI: Thêm async
    final result = await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => EditHikePage(hikeData: hike.toMap()),
      ),
    );

    if (result != null && result is Map<String, dynamic>) {
      // <-- SỬA ĐỔI: Xóa // TODO thừa (logic đã ở EditHikePage)
      final updatedHike = Hike.fromMap(result);
      if (context.mounted) {
        Navigator.pop(context, updatedHike);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(hike.name),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit),
            onPressed: () {
              _editHike(context); // Gọi hàm xử lý Sửa
            },
          ),
          IconButton(
            icon: const Icon(Icons.delete),
            onPressed: () {
              _deleteHike(context); // Gọi hàm xử lý Xóa
            },
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Hiển thị các chi tiết của chuyến đi
            _buildDetailRow('Tên chuyến đi:', hike.name),
            _buildDetailRow('Vị trí:', hike.location),
            _buildDetailRow('Ngày đi:', DateFormat('dd/MM/yyyy').format(hike.date)),
            _buildDetailRow('Có chỗ đỗ xe:', hike.parkingAvailable ? 'Có' : 'Không'),
            _buildDetailRow('Độ dài:', '${hike.length} km'),
            _buildDetailRow('Độ khó:', hike.difficulty.displayName),

            if (hike.description != null && hike.description!.isNotEmpty)
              _buildDetailRow('Mô tả:', hike.description!),

            // <-- SỬA ĐỔI: Hiển thị 2 trường mới từ CSDL -->
            if (hike.weatherCondition != null && hike.weatherCondition!.isNotEmpty)
              _buildDetailRow('Thời tiết:', hike.weatherCondition!),

            if (hike.equipmentNeeded != null && hike.equipmentNeeded!.isNotEmpty)
              _buildDetailRow('Trang bị:', hike.equipmentNeeded!),
            // <-- KẾT THÚC SỬA ĐỔI -->

            const SizedBox(height: 20),

            // --- KHU VỰC QUAN SÁT (PHẦN C) ---
            Text(
              'Các quan sát:',
              style: Theme.of(context).textTheme.headlineSmall,
            ),
            const SizedBox(height: 10),
            Align(
              alignment: Alignment.centerLeft,
              child: ElevatedButton.icon(
                onPressed: () {
                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (context) => ObservationListPage(hike: hike),
                    ),
                  );
                },
                icon: const Icon(Icons.list_alt),
                label: const Text('Xem & Thêm Quan Sát'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  // Widget helper (Giữ nguyên, không đổi)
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