import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

// <-- SỬA ĐỔI: Import các file cần thiết
import 'add_hike.dart';
import 'db/app_db.dart';
import 'show_hike.dart';
import 'models/hike.dart';


// Widget HikeListItem (Giữ nguyên không đổi)
class HikeListItem extends StatelessWidget {
  final String title;
  final String location;
  final String date;
  final VoidCallback onTap;

  const HikeListItem({
    Key? key,
    required this.title,
    required this.location,
    required this.date,
    required this.onTap,
  }) : super(key: key);

  @override
  Widget build(BuildContext context) {
    // ... (Phần code này giữ nguyên, không đổi)
    return Card(
      margin: const EdgeInsets.symmetric(vertical: 8.0, horizontal: 0.0),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12.0)),
      elevation: 2,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(12.0),
        child: Padding(
          padding: const EdgeInsets.all(16.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                title,
                style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold),
              ),
              const SizedBox(height: 8.0),
              Row(
                children: [
                  const Icon(Icons.location_on, size: 16.0, color: Colors.grey),
                  const SizedBox(width: 4.0),
                  Text(
                    location,
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[700]),
                  ),
                ],
              ),
              const SizedBox(height: 4.0),
              Row(
                children: [
                  const Icon(Icons.calendar_today, size: 16.0, color: Colors.grey),
                  const SizedBox(width: 4.0),
                  Text(
                    date,
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[700]),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class HomePage extends StatefulWidget {
  const HomePage({Key? key}) : super(key: key);

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {

  // <-- SỬA ĐỔI: Khởi tạo CSDL
  late DatabaseHelper _dbHelper;

  // <-- SỬA ĐỔI: Danh sách rỗng, không còn dữ liệu cứng
  List<Hike> _hikes = [];
  List<Hike> _filteredHikes = [];

  final TextEditingController _searchController = TextEditingController();

  @override
  void initState() {
    super.initState();
    // <-- SỬA ĐỔI: Khởi tạo và tải CSDL
    _dbHelper = DatabaseHelper.instance;
    _loadHikes(); // Tải dữ liệu từ SQLite

    _searchController.addListener(_filterHikes);
  }

  // <-- SỬA ĐỔI: Hàm mới để tải CSDL
  Future<void> _loadHikes() async {
    final hikes = await _dbHelper.getAllHikes();
    setState(() {
      _hikes = hikes;
      _filteredHikes = List.from(_hikes); // Cập nhật cả danh sách lọc
    });
  }

  @override
  void dispose() {
    _searchController.removeListener(_filterHikes);
    _searchController.dispose();
    super.dispose();
  }

  // Lọc trên List<Hike> (Giữ nguyên)
  void _filterHikes() {
    final query = _searchController.text.toLowerCase();
    setState(() {
      _filteredHikes = _hikes.where((hike) {
        final name = hike.name.toLowerCase();
        final location = hike.location.toLowerCase();
        return name.contains(query) || location.contains(query);
      }).toList();
    });
  }

  // <-- SỬA ĐỔI: Chuyển đến ShowHikePage và tải lại CSDL
  void _onHikeTapped(Hike hike) async {
    final result = await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => ShowHikePage(hike: hike),
      ),
    );

    // Xử lý kết quả trả về từ ShowHikePage
    if (result == 'deleted' || result is Hike) {
      // Dù là Xóa hay Sửa, chỉ cần tải lại CSDL là cách an toàn nhất
      await _loadHikes();

      if (context.mounted) {
        if (result == 'deleted') {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('Đã xóa chuyến đi.')),
          );
        } else if (result is Hike) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text('Đã cập nhật chuyến đi "${result.name}".')),
          );
        }
      }
    }
  }

  // <-- SỬA ĐỔI: Chuyển đến AddHikePage và tải lại CSDL
  void _onAddHikePressed() async {
    final result = await Navigator.push(
      context,
      MaterialPageRoute(builder: (context) => const AddHikePage()),
    );

    if (result != null && result is Map<String, dynamic>) {
      // Khi thêm mới thành công, tải lại toàn bộ CSDL
      await _loadHikes();

      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Đã thêm chuyến đi mới "${result['name']}".')),
        );
      }
    }
  }

  // <-- SỬA ĐỔI: Hàm mới để Reset CSDL (Yêu cầu b)
  Future<void> _resetDatabase() async {
    final bool? confirmReset = await showDialog(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          title: const Text('Xác nhận Reset'),
          content: const Text('Bạn có chắc chắn muốn XÓA TẤT CẢ dữ liệu chuyến đi? Hành động này không thể hoàn tác.'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, false),
              child: const Text('Hủy'),
            ),
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, true),
              child: const Text('XÓA', style: TextStyle(color: Colors.red)),
            ),
          ],
        );
      },
    );

    // Nếu người dùng xác nhận
    if (confirmReset == true) {
      await _dbHelper.deleteAllHikes();
      await _loadHikes(); // Tải lại danh sách (giờ sẽ rỗng)
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Đã xóa toàn bộ dữ liệu.')),
        );
      }
    }
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('M-Hike'),
        actions: [
          // <-- SỬA ĐỔI: Nút Reset Database
          IconButton(
            icon: const Icon(Icons.delete_forever),
            tooltip: 'Reset Database',
            onPressed: _resetDatabase,
          ),
        ],
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          children: [
            // Thanh tìm kiếm (Giữ nguyên)
            Container(
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.surfaceVariant,
                borderRadius: BorderRadius.circular(28.0),
              ),
              padding: const EdgeInsets.symmetric(horizontal: 16.0),
              child: TextField(
                controller: _searchController,
                decoration: InputDecoration(
                  hintText: 'Tìm theo tên, vị trí...',
                  border: InputBorder.none,
                  prefixIcon: Icon(Icons.search, color: Theme.of(context).colorScheme.onSurfaceVariant),
                  suffixIcon: _searchController.text.isNotEmpty
                      ? IconButton(
                    icon: Icon(Icons.clear, color: Theme.of(context).colorScheme.onSurfaceVariant),
                    onPressed: () {
                      _searchController.clear();
                    },
                  )
                      : null,
                ),
              ),
            ),
            const SizedBox(height: 16.0),

            // Danh sách các chuyến đi
            Expanded(
              child: _filteredHikes.isEmpty
                  ? Center(
                child: Text(
                  _searchController.text.isEmpty ? 'Chưa có chuyến đi nào.' : 'Không tìm thấy chuyến đi nào.',
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              )
                  : ListView.builder(
                itemCount: _filteredHikes.length,
                itemBuilder: (context, index) {
                  final hike = _filteredHikes[index];

                  // Lấy dữ liệu từ đối tượng Hike (Giữ nguyên)
                  String formattedDate;
                  try {
                    formattedDate = DateFormat('dd/MM/yyyy').format(hike.date);
                  } catch (e) {
                    formattedDate = 'Ngày không hợp lệ';
                  }

                  return HikeListItem(
                    title: hike.name,
                    location: hike.location,
                    date: formattedDate,
                    onTap: () => _onHikeTapped(hike),
                  );
                },
              ),
            ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _onAddHikePressed,
        tooltip: 'Thêm chuyến đi mới',
        child: const Icon(Icons.add),
        backgroundColor: Theme.of(context).colorScheme.primaryContainer,
        foregroundColor: Theme.of(context).colorScheme.onPrimaryContainer,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16.0)),
      ),
    );
  }
}