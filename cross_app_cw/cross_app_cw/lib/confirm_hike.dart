import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/hike.dart'; // Import model Hike

class ConfirmHikePage extends StatelessWidget {
  final Hike hike; // Nhận đối tượng Hike (chưa lưu) để hiển thị

  const ConfirmHikePage({Key? key, required this.hike}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Xác nhận thông tin chuyến đi'),
        automaticallyImplyLeading: false, // Ẩn nút back mặc định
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

            // Chỉ hiển thị mô tả nếu nó không rỗng
            if (hike.description != null && hike.description!.isNotEmpty)
              _buildDetailRow('Mô tả:', hike.description!),

            // <-- SỬA ĐỔI: Hiển thị 2 trường mới (từ TODO) -->
            if (hike.weatherCondition != null && hike.weatherCondition!.isNotEmpty)
              _buildDetailRow('Thời tiết:', hike.weatherCondition!),

            if (hike.equipmentNeeded != null && hike.equipmentNeeded!.isNotEmpty)
              _buildDetailRow('Trang bị:', hike.equipmentNeeded!),
            // <-- KẾT THÚC SỬA ĐỔI -->

            const SizedBox(height: 32.0), // Thêm khoảng cách

            // --- NÚT CANCEL VÀ CONFIRM (Giữ nguyên) ---
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Expanded(
                  child: OutlinedButton.icon(
                    icon: const Icon(Icons.cancel_outlined),
                    label: const Text('Quay lại sửa'),
                    style: OutlinedButton.styleFrom(
                      minimumSize: const Size.fromHeight(50),
                      foregroundColor: Colors.grey[700],
                    ),
                    onPressed: () {
                      Navigator.pop(context, false);
                    },
                  ),
                ),
                const SizedBox(width: 16.0),
                Expanded(
                  child: ElevatedButton.icon(
                    icon: const Icon(Icons.check_circle),
                    label: const Text('Xác nhận'),
                    style: ElevatedButton.styleFrom(
                      minimumSize: const Size.fromHeight(50),
                    ),
                    onPressed: () {
                      Navigator.pop(context, true);
                    },
                  ),
                ),
              ],
            )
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