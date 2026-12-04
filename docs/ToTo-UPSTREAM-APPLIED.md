# Các sửa lỗi upstream đã nhận vào ToTo

## ToTo 1.0.1 — 04/12/2026

Đợt này chỉ port ba sửa lỗi độc lập từ Mochy, không nâng toàn bộ nền app lên 8.5.2. Giữ nguyên review_base vì chưa nhận toàn bộ khoảng upstream.

- `f93701137604a2ba104d2064e6c8193018a4643a`: Date-added sort defaults newest-first without toggling when reselected
- `b6a753a34d1fcf1b9c5161c06b67047f4c1288f4`: Official video artist matching and successful-stream cache only
- `4c69a6dc5a00e51694ec4ca29244a8b08a542e6c`: Offline search uses local library queue; chunk DB IDs and never fall back to network radio

Sửa video được bổ sung test hồi quy cho cache hết hạn, nghệ sĩ hợp tác và dấu “featuring”; thứ tự regex được điều chỉnh để không cắt “featuring” thành “uring”. Sửa offline giữ metadata file và thứ tự kết quả, chia query 500 ID, không gọi radio mạng khi bài cục bộ vừa bị xóa.

Giữ applicationId, khóa ký, Supabase Auth/profiles, Room schema, nguồn và thứ tự chọn nhạc, launcher aliases, thương hiệu, tiếng Việt/Anh và trình cập nhật ToTo. Không thêm multi-profile, mixer, local/cloud backup hay migration Supabase mới.

Checkout làm việc riêng: /tmp/toto-release-work-20261204, nhánh toto/update-20261204, dựa trên source ToTo đã công khai b15f2597. Thư mục Documents có file iCloud dataless, thao tác đọc Git/status/config không hoàn tất; chưa ghi đè hoặc reset checkout gốc. Public Supabase URL/publishable client key cho build được khôi phục từ APK release 1.0.0 đã công khai vào local.properties bị Git bỏ qua; không lấy secret/service_role hoặc phiên người dùng.

Cảnh báo Google API key kế thừa trong PoTokenWebView chưa được giải quyết ở đợt này; không đóng alert hoặc xóa/che chuỗi để né secret scanning.
