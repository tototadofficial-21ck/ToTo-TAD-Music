# Kết quả kiểm tra — 06–07/11/2026

## Đã chạy

- Build `:app:assembleUniversalFossDebug`: thành công. APK universal debug, application ID **vn.ToTo.music**, tên **ToTo TAD Music** cho cả tiếng Anh và Việt, minSdk 24 / targetSdk 36.
- `:app:testUniversalFossDebugUnitTest`: **136 test, 0 lỗi, 0 thất bại, 0 bỏ qua**. Sửa lời gọi API cũ trong `VideoDashTest` để khớp chữ ký hiện tại; không đổi mã phát video. Đồng bộ danh sách chọn locale với các thư mục tài nguyên hiện có; giữ nguyên các ngôn ngữ đã hỗ trợ.
- `python3 scripts/check_personal_resources.py`: qua; 2.091 tài nguyên mặc định, 2.090 tài nguyên tiếng Việt (mảng mã locale không dịch), không trùng tên, không thiếu string có thể dịch, không sai placeholder/plurals. Đã gộp và loại override `vi-rVN` cũ.
- `bash scripts/test_personal_rls_local.sh`: qua trên PostgreSQL 16 cục bộ tách biệt, với `auth.users`/`auth.uid()` giả lập và hai UUID thử nghiệm. Kiểm tra backfill tài khoản cũ, trigger tài khoản mới mặc định chưa cấp quyền, đọc đúng hồ sơ/quyền của mình, chặn đọc chéo, chặn ghi qua GRANT, hồ sơ của tài khoản bị khóa không đọc được, anon không có quyền và FK cascade. Không chạy migration hay test lên Supabase của bạn.
- `apksigner verify`: APK có chữ ký debug v2 hợp lệ. Kiểm tra manifest APK: tên/ID đúng và không có `REQUEST_INSTALL_PACKAGES`, kể cả manifest debug.
- Kiểm tra mã manifest: **50 launcher alias** dùng cùng tên và launcher icon cá nhân, cùng đích MainActivity. Sửa shortcuts main/debug sang ID cá nhân. Adaptive icon có vùng đệm cho mặt nạ tròn; QR là ảnh gốc người dùng gửi.
- Emulator tạm **Android 36.1, arm64, 720 × 1280 px, 320 dpi (360 × 640 dp)**: cài APK, mở mặc định không crash; gate hiện trước navigation. Chuyển English → Tiếng Việt; tiếng Việt được giữ sau force-stop/mở lại. Thử nhập thông tin QA giả khi URL/key trống: báo chưa cấu hình và không qua gate. Không có tài khoản/token thật được sử dụng.
- Emulator: mở lạnh qua deep link YouTube; gửi share intent khi app đang mở; broadcast nút phát của cả hai widget; gửi media play. Gate vẫn hiện, MediaSession ở `NONE(0)`, metadata null, hàng đợi rỗng; không phát nhạc. Đây là kiểm tra **trước đăng nhập**, chưa phải ca đăng xuất lúc đang phát.
- Emulator: kiểm tra gate tiếng Việt ở cỡ chữ **130%**, không cắt nội dung. Kiểm tra mở lạnh không có mạng và không có phiên: vẫn bị giữ ở gate. Không suy diễn kết quả này thành kiểm tra offline với phiên đã xác minh.
- `git diff --check`: qua. Có cảnh báo build sẵn có về DSL/API cũ, metadata Room và tài nguyên bedside cũ; build vẫn thành công. Không sửa schema Room hoặc thuật toán nguồn nhạc.

Ảnh kiểm tra nằm trong `docs/verification/`: gate English, gate tiếng Việt và tiếng Việt cỡ chữ lớn. Không chứa thông tin đăng nhập thật.

## Chưa chạy / chỉ rà mã

- Đăng nhập Supabase thật; sai mật khẩu thật; chưa cấp quyền/bị khóa; refresh token hết hạn/thu hồi; mất mạng khi có phiên đã xác minh; khóa khi đang phát nền; đăng xuất khi đang phát/Crossmix/Cast. Hai cấu hình Supabase hiện để trống nên không vượt gate để thử các luồng này.
- RLS/GRANT với JWT từ hai tài khoản Supabase Auth thật. Test PostgreSQL cục bộ không thay thế bài kiểm tra tích hợp này; có script và hướng dẫn để chạy trên project thử nghiệm.
- Tìm kiếm/phát từ nguồn ngoài, phát file trên máy, tải nhạc, lời, playlist, import, backup/restore và phát nền sau đăng nhập. Không xác nhận nguồn ngoài đang hoạt động hay đang lỗi vì chưa thể qua gate hợp lệ.
- Home/Tìm kiếm/Thư viện/trình phát/Cài đặt/Support sau đăng nhập: đã sửa resources và rà mã, chưa kiểm tra hình ảnh hoặc âm thanh thực tế. Đặc biệt cần xem QR và bố cục các màn này trên thiết bị sau cấu hình.
- Alias thay thế: đã rà cả 50 alias trong mã; chỉ alias mặc định được khởi chạy trên emulator. Android 36.1 từ chối lệnh shell bật alias vốn bị tắt, nên chưa thử đổi icon qua màn tùy chỉnh (màn này ở sau gate).
- Ở đợt emulator ban đầu chưa chạy thiết bị thật. Phiên USB mới được ghi riêng bên dưới; Android 7/minSdk, build release, GMS/F-Droid và Cast thực vẫn chưa thử.

## APK và cấu hình còn thiếu

APK: `app/build/outputs/apk/universalFoss/debug/app-universal-foss-debug.apk`.

Cập nhật ngày 07/11/2026: đã thêm Project URL và Publishable key được cung cấp vào `local.properties` (Git bỏ qua) và build lại APK. Kiểm tra chỉ đọc: Auth health HTTP 200; REST `app_access` trả HTTP 404 / PGRST205 (chưa có bảng trong schema cache). Chưa chạy migration lên project; bạn cần áp dụng SQL rồi tạo/cấp quyền tài khoản theo `docs/ToTo-TAD-Music.md`. Các thử nghiệm emulator với cấu hình trống phía trên là kết quả của bản trước lần cấu hình này; chưa thử đăng nhập tài khoản thật. Liên hệ chủ app còn là placeholder `toto_contact` trong hai bản ngôn ngữ. Nguồn phát hành riêng chưa có; cả updater cũ/mới và tải/cài APK upstream đều bị vô hiệu hóa.

Khi đã xác minh, app cho nghe offline/nền. Khóa có hiệu lực ở lần xác minh mở lạnh/foreground kế tiếp; không có kiểm tra nền liên tục. Nếu không xác minh được khi trở lại foreground, app dừng phát và đóng gate. Dừng/ngắt Cast được gửi theo khả năng kết nối; thiết bị nhận ở mạng khác hoặc đã mất kết nối có thể không nhận được lệnh dừng. Không xóa thư viện khi đăng xuất.

SHA-256 APK cuối: `ff485bb201032a82196c2e3b5e1cef822a352d6606272d72073fb17620fd7ff9`. Dung lượng: 89306022 byte.


## Phiên kiểm thử USB trên điện thoại thật — 07/11/2026

- Thiết bị USB: Samsung SM-S948B, Android 17 (API 37), serial `R5GL13NRSBZ`; adb trạng thái `device`, đã được cấp quyền gỡ lỗi. Mọi lệnh thiết bị dùng serial cụ thể này.
- Xác nhận hai giá trị Supabase có trong `local.properties`, không in giá trị.
- `:app:assembleUniversalFossDebug`: thành công (6 giây); cài bằng `adb -s R5GL13NRSBZ install -r ...`: Success. Không gỡ app, không xóa dữ liệu, không có lỗi khác chữ ký.
- Mở alias mặc định: cold start thành công, Android hiện hộp thoại quyền thông báo. Chờ người dùng tự xử lý quyền và nhập thông tin đăng nhập.
- Kiểm tra kết nối chỉ đọc: Auth health HTTP 200; REST app_access với Publishable key và không có phiên người dùng trả HTTP 401 / 42501. Không còn phản hồi thiếu bảng PGRST205 ở lần kiểm tra này; chưa xác nhận quyền đọc của tài khoản đăng nhập.
- Chưa lấy logcat hay ghi hình trong lúc người dùng nhập mật khẩu. Chưa xác định lỗi runtime để sửa.

Thứ tự đang chờ người dùng thử và xác nhận:
1. Đăng nhập bằng tài khoản đã cấp quyền — đang chờ kết quả.
2. Tìm và phát một bài online — chưa thử.
3. Khóa màn hình, xác nhận nhạc vẫn phát — chưa thử.
4. Phát một tệp nhạc có sẵn trên điện thoại — chưa thử.
5. Xem giao diện tiếng Việt và mục Ủng hộ/QR — chưa thử.
6. Đăng xuất trong khi đang phát, kiểm tra nhạc dừng và không phát lại bằng thông báo/widget — chưa thử.

Nếu có lỗi: lấy log quanh lần tái hiện, chỉ tiến trình app hoặc crash, loại nội dung xác thực trước khi lưu; xác định nguyên nhân rồi mới sửa nhỏ, build và cài đè để thử lại đúng ca. Không bỏ gate, không đổi nguồn hoặc luồng phát.


### Tái hiện lỗi đăng nhập và cải thiện giao diện trên máy USB

- Người dùng báo thông báo "tài khoản bị khóa hoặc chưa được cấp quyền". Kiểm tra log tiến trình app bằng bộ lọc chỉ trích dấu crash/tên lớp ngoại lệ: không thấy crash trong cửa sổ kiểm tra; không lưu nội dung log thô hoặc thông tin xác thực.
- Người dùng tự chạy truy vấn chỉ đọc trong Dashboard: `da_cap_quyen=false`, `dang_bi_khoa=false`. Nguyên nhân đã xác định: tài khoản Auth tồn tại nhưng chưa được bật quyền app, đúng thiết kế mặc định từ chối; không phải lỗi mật khẩu và không bỏ gate.
- Hướng dẫn người dùng tự cấp quyền cho đúng email bằng upsert có RETURNING. Người dùng xác nhận kết quả true và đã vào được app. Không có thao tác ghi Supabase nào do agent tự thực hiện.
- Đổi riêng màn gate: logo ToTo, nền tối và màu nhấn ấm, form gọn trong thẻ bo góc, nút đăng nhập toàn chiều ngang, IME Next/Done, hiện/ẩn mật khẩu, ngôn ngữ phía trên. Không còn hiện nút đăng xuất và thử lại không cần thiết ở trạng thái đăng nhập ban đầu. Giao diện tự cuộn theo bàn phím/insets và cỡ chữ.
- Tách thông báo tài khoản chưa được bật quyền, Auth ban, email chưa xác nhận, cấu hình database/key và lỗi mạng. Thêm 3 unit test để bảo đảm lỗi quyền/database không bị báo thành sai mật khẩu. Không thay điều kiện cấp quyền, lưu phiên, nguồn hoặc luồng phát nhạc.
- Thêm log chẩn đoán debug chỉ gồm tên bước, kết quả thuộc danh sách cố định và HTTP status; không log URL có UUID, email, mật khẩu, response, token, cookie hoặc nội dung exception.
- Build debug và 139 unit test thành công (0 thất bại). Cài đè Success trên cùng SM-S948B và mở alias mặc định thành công; không gỡ hoặc xóa dữ liệu.
- Đăng nhập tài khoản được cấp quyền: **qua theo xác nhận người dùng**. Kiểm tra tìm/phát online: đang chờ người dùng. Phát nền khi khóa, tệp trên máy, UI tiếng Việt/Ủng hộ và đăng xuất lúc phát vẫn chưa hoàn tất.
- Chưa chụp màn hình máy thật khi người dùng nhập thông tin xác thực. Cần đánh giá bố cục gate mới trên máy thật khi người dùng đăng xuất ở cuối quy trình.

Chẩn đoán an toàn sau cài đè: `stage=access outcome=GRANTED`, `stage=access outcome=GRANTED`.


### Rà giao diện tiếng Việt trên máy thật theo yêu cầu người dùng

- Tạm hoãn các ca âm thanh để ưu tiên kiểm tra từng màn hình. Người dùng chưa xác nhận bài online đã phát được.
- Bằng chứng trên máy: màn chào mừng còn "Welcome to mochy!", mô tả tiếng Anh và nút "Next"; đây là chuỗi viết cứng trong `WelcomeStep.kt` và `SetupWizardScreen.kt`, không phải do thiếu tài nguyên `values-vi`. Máy dùng vi-VN; sau đó đặt locale riêng của app thành vi bằng LocaleManager qua adb.
- Đã chuyển nội dung luồng thiết lập (chào mừng, nhập/khôi phục, chọn dịch vụ, đăng nhập dịch vụ, hồ sơ, chọn nghệ sĩ, hiệu năng và hoàn tất) sang resources Anh/Việt. Đổi tiêu đề chào mừng sang thương hiệu ToTo TAD Music và giảm cỡ chữ để tên dài không bị cắt. Giữ thứ tự bước và các điều kiện thiết lập gốc.
- Rà thêm chuỗi UI viết cứng ở thành phần dùng chung, tìm kiếm, thư viện, menu trình phát, nhập/đồng bộ, bộ nhớ, âm thanh, thống kê và giới thiệu. Tái sử dụng resources sẵn có khi cùng nội dung; bổ sung resources có định dạng cho các câu chứa tên bài, nghệ sĩ, nguồn và số lượng. Không dịch tên bài/nghệ sĩ/dịch vụ do nguồn trả về; giữ nội dung giấy phép và ghi công gốc.
- Danh tính tìm kiếm cài đặt và nhãn model nội bộ bằng tiếng Anh được giữ ổn định khi cần; nội dung hiển thị được lấy từ resources để không đổi routing hoặc thuật toán.
- Kiểm tra thực tế của bản dịch mới và kết quả build cuối được cập nhật tiếp dưới đây. Các màn chưa mở trên máy thật không được tính là đã qua.


Kiểm tra trực tiếp bản dịch trên SM-S948B (locale app vi):

| Màn | Kết quả quan sát |
| --- | --- |
| Chào mừng | Tiếng Việt, tên ToTo TAD Music, tiêu đề và nút Tiếp tục không bị cắt |
| Hỏi nhập nhạc | Tiêu đề, mô tả, Nhập nhạc và Để sau đều tiếng Việt |
| Chọn cách nhập | Chuyển dữ liệu, Nhập, Khôi phục và mô tả đều tiếng Việt |
| Chọn dịch vụ | Tiêu đề và mô tả tiếng Việt; giữ tên Spotify/Apple Music/YouTube Music/Tidal. Còn cụm My Tracks, đã đưa vào đợt sửa tiếp |
| Hồ sơ ban đầu | Phần chính đã tiếng Việt nhưng còn {username}, joined at và chữ phụ quá tối; đã xác định dòng nguồn và sửa tiếp, chưa coi là qua trước khi cài bản sửa |

Không nhập tài khoản dịch vụ nhạc, không mở trang đăng nhập nguồn, không chạy import/restore và không thay đổi lựa chọn nguồn trong lúc xem các màn này. Các lựa chọn nhập chỉ được mở để kiểm tra rồi quay lại. Ảnh không chứa mật khẩu/token/cookie được lưu tại docs/verification/usb-*.png.


## Rà giao diện USB tiếp theo — 07/11/2026

- Đã mở Trang chủ, Tìm kiếm, Thư viện, trình phát, Hồ sơ, Cài đặt, Hành vi ứng dụng, bảng Ngôn ngữ và Ủng hộ trên SM-S948B. Phần nội dung hiện trên các màn này được đối chiếu trực tiếp; chưa coi toàn bộ màn con/tình huống lỗi là đã kiểm tra.
- Trang chủ và Thư viện: các tiêu đề, bộ lọc, hướng dẫn nhập, trạng thái trống hiện tiếng Việt. Trình phát mở được và có trạng thái đang phát; chưa có xác nhận âm thanh từ người dùng nên chưa đánh dấu ca phát online thành công.
- Tìm kiếm: phát hiện Gaming/Party từ dữ liệu nguồn; sửa riêng nhãn hiển thị thành Chơi game/Tiệc tùng, giữ nguyên browse ID, thứ tự và truy vấn.
- Hiệu ứng chuyển bài: phát hiện None; chuyển nhãn hiệu ứng sang resources, giữ nguyên enum và giá trị lưu.
- Hồ sơ: phát hiện About app trong nút giới thiệu; chuyển sang resource Giới thiệu ứng dụng. Tăng logo Trang chủ lên 44dp để tránh hiển thị quá nhỏ.
- Bảng chọn ngôn ngữ: phát hiện hai câu tiếng Anh từ bản vi cũ (theo ngôn ngữ điện thoại/cảnh báo bản dịch); đã dịch. Các mục đang hiển thị trong Hành vi ứng dụng đã tiếng Việt.
- Ủng hộ: xác nhận tên, lời mời ủng hộ và QR đúng ảnh người dùng cung cấp, ảnh hiện trọn chiều rộng và đầy đủ QR. Cột có cuộn; thông tin liên hệ phía dưới còn placeholder do chưa được cung cấp.
- Ảnh tạm của trình phát không lưu vào repo vì có lớp phủ chat của ứng dụng khác. Không thu thập thông tin đăng nhập.
- Còn thiếu: rà mọi màn con, đổi qua lại Anh/Việt bằng picker, hồ sơ sau sửa, màn lỗi tải xuống/thông báo; xác nhận âm thanh online, khóa màn hình/phát nền, file cục bộ và đăng xuất khi đang phát. Các ca gate/sai mật khẩu/khóa/mất mạng/hết hạn/deep link chưa được thử đầy đủ trên máy thật.

### Bản cài cuối của lượt rà UI

- Build và unit test: thành công; 139 test, 0 failure/error/skipped. Resource checker: 2.566 mặc định/2.565 tiếng Việt; diff check qua.
- Cài đè USB bằng install -r: Success, mở lại app thành công và phiên đăng nhập được giữ. Không gỡ app hoặc xóa dữ liệu.
- Đối chiếu lại trực tiếp sau cài: Tìm kiếm đã hiện Chơi game/Tiệc tùng; Hồ sơ đã hiện Giới thiệu ứng dụng. Các nhãn hiệu ứng và hai câu trong picker đã sửa/build, chưa đối chiếu lại sau cài.
- APK: app/build/outputs/apk/universalFoss/debug/app-universal-foss-debug.apk (89.594.750 byte).
- SHA-256: cbd8cf9298fb7ab6baa3c903f507a4a0ff6e494ec3a5cdfa18d941cd1d7e8d40.


## Hồ sơ gắn UUID Supabase — 07/11/2026

- Thêm migration 202611070001_account_profiles.sql: UPDATE theo cột, RLS hồ sơ của chính mình khi có quyền, bucket ảnh private 2 MiB JPEG và policy đúng UUID/avatar.jpg. Không chạy lên project thật.
- PostgreSQL cục bộ với hai UUID và mock Auth/Storage: qua các ca đọc/sửa của mình, chặn đọc/sửa người khác, chặn thay UUID/ngày tạo/quyền, chặn đường dẫn ảnh người khác và tài khoản bị khóa. Mock không thay cho HTTP Storage thật.
- App tải hồ sơ sau khi xác minh quyền, trước navigation; lưu hồ sơ từ onboarding/editor lên tài khoản, tải ảnh riêng tư bằng header auth; lỗi có thông báo/retry, không in dữ liệu nhạy cảm. Hồ sơ cũ chỉ được dùng khi người dùng chọn và lưu.
- Chưa cài đợt tính năng này lên USB: cần người dùng áp dụng migration trước để tránh làm bản đang dùng bị chặn vì thiếu cột/bucket. Chưa thử upload/download thật, chuyển tài khoản hay khôi phục hồ sơ trên thiết bị thứ hai.

- Người dùng xác nhận đã chạy migration hồ sơ thành công trên Supabase. Build/test mới nhất: 139 JVM tests qua, checker 2.570/2.569 tài nguyên qua, diff check qua. RLS local fixture qua. Việc upload/download trên project thật vẫn cần thử từ app.

- APK hồ sơ tài khoản mới: `app/build/outputs/apk/universalFoss/debug/app-universal-foss-debug.apk`, 89597530 byte; SHA-256 `79b226cb44c07a5a25141776dc3be2bcb1cba6bd68488b1d1696c44c0d30933f`.

- USB SM-S948B: cài đè tính năng hồ sơ thành công, không gỡ/xóa dữ liệu. Mở app giữ phiên, log cố định `stage=access outcome=GRANTED` sau bước đọc hồ sơ mới. Đã mở đến Tạo hồ sơ nghe nhạc: tên/ảnh trống theo row Supabase chưa tạo; có nút Dùng hồ sơ cũ trên máy, thông báo lưu theo tài khoản và Tiếp tục. Đang chờ người dùng chọn và lưu hồ sơ để kiểm tra ghi/upload thật.

### Kết quả thực tế sau migration và cài bản hồ sơ

- Người dùng đã tạo/lưu hồ sơ trên máy USB và xác nhận **tên và ảnh đều đúng**; app chỉ chuyển bước khi lưu và đọc lại từ Supabase thành công.
- Đóng hẳn app bằng am force-stop rồi mở lại: auth refresh và tải hồ sơ qua, log cố định GRANTED. App vào Trang chủ, không yêu cầu tạo lại hồ sơ. Mở Hồ sơ và người dùng xác nhận lần hai **tên và ảnh vẫn đúng**. Ca lưu/tải hồ sơ và ảnh trên tài khoản hiện tại qua.
- Chưa thử thực tế: sửa hồ sơ lần tiếp theo, thiết bị thứ hai, chuyển A/B trên điện thoại, mất mạng giữa upload và PATCH. Hai tài khoản chỉ được kiểm tra policy/GRANT bằng PostgreSQL mock cô lập. Không khẳng định các ca đó đã qua trên project thật.
- Tài liệu thao tác: docs/ToTo-SUPABASE-PROFILE.md. Không thu thập tên hồ sơ, ảnh cá nhân hay dữ liệu đăng nhập vào báo cáo/ảnh chụp repo.


## Sửa nháy màn đăng nhập và liên kết YouTube — 07/11/2026

- Người dùng báo mở lại app hiện form đăng nhập một lúc, và đăng nhập YouTube vẫn ở trang Google/YouTube.
- Nguyên nhân form nháy xác định trong AuthGate: nhánh checking dùng LoginScreen. Đổi sang màn xác minh riêng (logo/spinner, không có form email/mật khẩu); vẫn xác minh quyền mỗi lần foreground, không mở navigation trước khi thành công. Chặn xếp trùng tác vụ verify.
- AuthGate trước đó bỏ composition navigation trong lúc kiểm tra, có thể hủy WebView đăng nhập khi chuyển ra/vào Google/2FA. Giữ composition đã xác minh trong tiến trình dưới lớp che kín, chặn tương tác và ẩn accessibility khi kiểm tra; nếu xác minh lỗi/khóa thì bỏ nội dung bảo vệ. Không giữ nội dung sau logout hoặc bỏ gate.
- Luồng YouTube chỉ bắt onPageFinished của Music và im lặng nếu cookie chưa tới. Thêm Hoàn tất liên kết để thử lại sau chuyển trang động; từ trang YouTube chính có thể mở Music để nhận phiên. Kiểm tra host HTTPS chính xác.
- Trước đây accountInfo().getOrNull() vẫn ghi tài khoản rỗng và báo thành công khi API lỗi; đổi sang chỉ lưu/báo liên kết sau xác minh thành công. Lỗi hiển thị rõ và thử lại, không ghi stack/request/cookie. Log debug ToToYouTubeLogin chỉ nhãn cố định VERIFYING/COOKIE_PENDING/LINKED hoặc nhóm lỗi.
- Không thay đổi thứ tự nguồn, logic phát hay đồng bộ thư viện. Tài khoản YouTube được xem ở Cài đặt → Tích hợp → YouTube Music; tên/ảnh hồ sơ Supabase không bị tài khoản YouTube thay thế.
- Chờ kiểm tra APK mới trên USB và người dùng tự đăng nhập Google; chưa khẳng định lỗi liên kết đã hết chỉ dựa vào kiểm tra mã.

- Bản sửa build thành công (43s), 139 test qua, resource checker 2.577/2.576 qua, diff check qua. USB install -r Success, khởi động lạnh vào được app, phiên/hồ sơ được giữ. Đi từ Cài đặt → Tích hợp tiện ích → YouTube Music → Đăng nhập YouTube. Đang chờ người dùng tự đăng nhập và xác nhận kết quả.
- APK lượt sửa: 89602294 byte, SHA-256 `a20db91abfee8d31944ca836305141ad4d783bdefdecec1c221e052ffbfe10ce`.

### Xác nhận trên USB sau sửa

- Log debug được lọc chỉ nhãn cố định: `event=VERIFYING`, `event=LINKED`. UI đã tự quay về Đồng bộ và hiện nút Đăng xuất thay cho Đăng nhập YouTube. Không lưu ảnh chụp tên/email tài khoản.
- Người dùng xác nhận **Đã quay về và hiện tên tài khoản YouTube**.
- Người dùng tự ra Home của điện thoại rồi mở lại app và xác nhận **Tên YouTube hiện đúng, không còn nháy form**. Hai lỗi báo trong lượt này đã thử lại và qua trên SM-S948B.
- Chính sách xác minh quyền Supabase khi cold start/foreground vẫn giữ. Khi đang kiểm tra chỉ hiện logo/trạng thái xác minh; khi lỗi thật mới hiện màn phục hồi/đăng nhập.
- Chưa thử trong lượt này: đăng nhập Google bằng 2FA bên ngoài/đổi Google account, lỗi mạng Google/API và toàn bộ đồng bộ playlist. Không bật thêm tùy chọn upload hoặc bấm Đồng bộ ngay thay người dùng.


## Thương hiệu còn sót theo 7 ảnh người dùng — 07/11/2026

- Phát hiện: tác giả dự án gốc hiển thị như chủ app, link Discord gốc nằm ở vị trí cộng đồng bản cá nhân, logo Mochy trong About/header/navigation và các mẫu preview biểu tượng cũ, nhãn About và trạng thái mô-đun còn tiếng Anh.
- Thêm OwnerSheet dùng tên/logo/QR ToTo TAD Music. Các điểm vào từ Hồ sơ/About/Mô-đun mở trang chủ app; URL cá nhân cấu hình riêng một file, chưa có dữ liệu thì không tạo link và hiển thị chưa cấu hình.
- Tác giả gốc vẫn được ghi công riêng; bỏ nút dẫn tới QR chủ bản cá nhân khỏi trang tác giả gốc để tránh nhầm người nhận. Giữ giấy phép, copyright, repo Mochy và ghi công thư viện/dự án nền tảng.
- Biểu tượng thật trong picker, header, About và tab Hồ sơ dùng logo cá nhân. Trạng thái No account needed chuyển sang Không cần tài khoản ở lớp hiển thị; không đổi mã module/nguồn/thuật toán phát.
- Đang kiểm tra build và USB; các link cá nhân chờ chủ app cung cấp.

- Người dùng cung cấp Facebook tho.do.188, Instagram tho.anh.do01 và Discord invite hQatWSBBe; đã đưa đúng link vào cấu hình tập trung, OwnerSheet và mục liên hệ/ủng hộ. Cộng đồng từ Hồ sơ/Mô-đun mở Discord cá nhân. Không thêm email/website/repo vì người dùng xác nhận ngoài ra không có.

- Build cuối kèm link cá nhân thành công (49s), 139 test, 0 failure, 0 error, 0 skipped. Resource checker 2.606/2.599 qua (7 tài nguyên không dịch gồm các URL và danh sách locale), diff check qua. Kiểm tra chính xác 3 URL người dùng cung cấp qua.
- APK: `app/build/outputs/apk/universalFoss/debug/app-universal-foss-debug.apk`, 89619238 byte; SHA-256 `3616872a00fe513f28302cc4a6270dd125cedf2e71f6aeae03cc907442a9700d`.

### Đối chiếu USB bản thương hiệu mới

- USB install -r: Success, mở app giữ phiên và dữ liệu.
- Hồ sơ: đã hiện Chủ app · ToTo TAD Music và Cộng đồng Discord, logo header/tab cá nhân đúng ảnh cung cấp.
- OwnerSheet: mở thực tế, logo đúng, tên/mô tả vừa khung; đủ ba nút Facebook, Instagram, Cộng đồng Discord cùng Ủng hộ và Ghi công dự án gốc. Đã kiểm tra URL trong resources đúng chính xác link người dùng gửi; không mở mạng xã hội hoặc gửi tin nhắn để thử.
- Giới thiệu: mở thực tế, tên và logo cá nhân; tiêu đề Liên kết và ủng hộ, Tác giả và người đóng góp dự án gốc bằng tiếng Việt. Giữ nguồn Mochy rõ tên.
- Tùy chỉnh: mở thực tế, chỉ còn logo ToTo TAD Music và chú thích đúng, không còn preview anime/mark gốc.
- Mô-đun: mở và xem ảnh thực tế, banner logo cá nhân/Cộng đồng Discord; Monochrome và JioSaavn hiển thị Tắt · Không cần tài khoản. Không bật/tắt/đổi module trong lúc kiểm tra.
- Phần thông tin liên hệ mới của Support/Donate và nhãn ở trang tác giả gốc đã kiểm tra mã/build; chưa mở lại toàn bộ các phần dưới cuộn trong lượt này.


## Chính sách vào ngay, kiểm tra quyền nền — 07/11/2026

Theo yêu cầu mới đã được người dùng chấp thuận, thay thế chính sách chặn foreground/cold start trước đó:
- Biên nhận cấp quyền gắn UUID/project chỉ ghi sau xác minh server và hồ sơ, mã hóa cùng refresh token bằng Keystore trong noBackupFilesDir. Access token vẫn chỉ ở RAM. Đối chiếu owner của cache trước khi mở bằng biên nhận. Không có đăng nhập khách/nhánh bỏ qua kiểm tra cho phiên chưa từng được cấp quyền.
- Khôi phục cục bộ trước Activity/service; phiên được cấp quyền mở navigation ngay. Kiểm tra nền khi khởi động/foreground, gộp 60 giây cùng tiến trình, retry chủ động bỏ qua gộp. Deep link không bị chờ do busy của kiểm tra nền khi đã có quyền.
- Lỗi tạm thời giữ phiên, thông báo có Thử lại/Tiếp tục nghe nhạc. Xác nhận thu hồi/khóa/phiên không hợp lệ thì xóa cache quyền/refresh, dừng phát và về đăng nhập. Không xóa thư viện. Không kiểm tra định kỳ liên tục khi ở nền, nên khóa có hiệu lực khi lần xác minh kế tiếp hoàn tất; offline kéo dài vẫn dùng được quyền đã xác minh theo yêu cầu mới.
- Phiên refresh-only cũ được nâng định dạng sau một lần xác minh online. Không cần migration Supabase mới.
- Bổ sung SessionPolicyTest kiểm tra lỗi tạm không cấp quyền cho user chưa xác minh và thu hồi luôn thắng cache. Đang build và kiểm tra USB.

### Kết quả bản kiểm tra nền

- Build universalFossDebug thành công (47s), **142 JVM tests, 0 failure/error/skipped**; checker 2.610 mặc định/2.603 tiếng Việt qua; diff check qua.
- USB install -r Success. Lần đầu sau cập nhật xác minh online và nâng phiên refresh-only cũ; lần khởi động lạnh kế tiếp log `stage=restore outcome=CACHED_GRANT` trước `stage=access outcome=GRANTED`, app vào Trang chủ.
- Tạm tắt Wi-Fi và mobile data qua adb, cold start: khôi phục CACHED_GRANT rồi nhận CONNECTION_FAILURE. App hiện popup Chưa kiểm tra được quyền tài khoản, có Tiếp tục nghe nhạc/Thử xác minh lại; không về form đăng nhập. Đã khôi phục hai cài đặt mạng về trạng thái gốc trong finally.
- Đang đối chiếu tiếp thao tác bên trong app khi đóng popup, rồi mở lại có mạng. Thu hồi quyền/khóa/refresh không hợp lệ được kiểm tra logic/JVM, chưa thao tác khóa user thật trong lượt này. Không chạy SQL lên project.

- Đóng popup bằng Tiếp tục nghe nhạc trong lúc cả Wi-Fi/mobile data đang tắt rồi chuyển sang Thư viện: thao tác được, không quay về đăng nhập. Đã phục hồi hai cài đặt mạng. Đây là kiểm tra truy cập/thao tác offline; chưa xác nhận âm thanh file cục bộ trong lượt này.
- Sau phục hồi mạng, mở lạnh lại: log CACHED_GRANT và UI Trang chủ hiện trong khi kiểm tra nền chưa hoàn tất, chứng minh không cần chờ role mới mở navigation.

- APK kiểm tra nền: `app/build/outputs/apk/universalFoss/debug/app-universal-foss-debug.apk`, 89621854 byte; SHA-256 `dd8cd6746367bfb04fae021ec811e84f9ed3ba81860ffaa1cddc29e6f5d15518`.


## Splash bị cắt và crash sau cào thẻ — 07/11/2026

- Mở đúng màn cào thẻ trên USB, cào barcode để vào recap. Đọc báo cáo crash lưu trên máy, chỉ xuất tên exception/stack frame: UnknownFormatConversionException tại UiText.get → RecapStoryPagesKt.MonthPage (dòng 268). Không sao chép nội dung báo cáo raw/tên/ảnh hồ sơ vào repo.
- Root cause: UiText luôn gọi overload getString với vararg, kể cả khi rỗng, nên chuỗi literal “trên tổng 100%”/“out of 100%” bị xử lý như printf và lỗi. Helper mới chỉ định dạng khi có tham số; áp dụng cả plurals, giữ nguyên locale/placeholder. Thêm regression test phần trăm literal Anh/Việt và positional arguments + escaped percent.
- Splash: bitmap logo phủ kín vùng icon, bị mặt nạ Android cắt. Thêm inset 28% để toàn bộ ảnh nằm trong vòng tròn an toàn; style alias Android 12+ dùng cùng drawable có đệm thay vì fallback launcher. Không sửa ảnh QR/ảnh logo nguồn, không đổi launcher ID hay luồng nghe nhạc.
- Đang build, sau đó cài đè USB để kiểm tra lại recap và nhờ người dùng đối chiếu splash.

### Kết quả sửa splash/recap trên USB

- Build thành công (58s), 144 JVM tests qua gồm regression phần trăm literal và template có tham số. Checker tài nguyên và diff check qua. Install -r Success, không gỡ/xóa dữ liệu.
- Người dùng xem cold start trên bản mới và xác nhận **Logo đã hiện trọn vẹn**.
- Đã mở Hồ sơ, kéo mở mặt sau, cào barcode và vào story; thao tác chạm tiếp trên bản mới. UI tới trang hành trình có Hẹn gặp lại nhé!/CHẠM!, sau chạm tiếp đã qua trang tháng từng gây crash để tới trang thứ trong tuần; app vẫn chạy. Không có marker UnknownFormatConversionException/FATAL trong log lỗi của tiến trình hiện tại. Không đánh dấu đây là xác nhận âm thanh snippet/phát nền.
- APK `app/build/outputs/apk/universalFoss/debug/app-universal-foss-debug.apk`, 89621854 byte; SHA-256 `c950678deafb842bca32aec31a01dfeb8fa806538ec8d0c8aba6af19a64a3c08`.

- Kiểm tra tiếp qua các trang sau: thấy Xem tổng kết của bạn, tới đúng CHẠM ĐỂ KẾT THÚC; bấm kết thúc đã quay về Hồ sơ bình thường. Không chỉ dừng ở trang hành trình.
- Bổ sung drawable-v26 giữ inset phần trăm cho Android mới; fallback Android 24/25 dùng inset 80dp, vì InsetDrawable của API 24 chỉ đọc dimension, không hỗ trợ fraction. Đối chiếu mã AOSP android-7.0.0_r1 (graphics/java/android/graphics/drawable/InsetDrawable.java); nhánh Android 24/25 kiểm tra mã/build, chưa có thiết bị API đó để thử. Android 17 dùng đúng drawable 28% đã được người dùng xác nhận.

- Đóng gói cuối có fallback API 24/25: build 8s qua, 144 tests qua, checker/diff check qua. Cài đè bản cuối Success. APK 89621995 byte, SHA-256 `34db594dfd9215cc9481afdb413c783d4556d21cabf56135dd04fff5e8352a39`.


## Nút Đăng xuất cuối trang Hồ sơ — 07/11/2026

- Thêm hàng Đăng xuất ở dưới Mở cài đặt và trước khoảng đệm đáy của Hồ sơ. Dùng icon logout và màu đỏ nhạt để phân biệt thao tác tài khoản; chuỗi Việt/Anh có sẵn.
- Gọi PersonalAuth.logout hiện có: thu hồi quyền cục bộ, xóa phiên/biên nhận, dừng phát và về gate; không xóa thư viện hay phiên nguồn nhạc. Không thêm API/luồng đăng xuất khác.
- Đang build/cài đè và kiểm tra vị trí nút trên USB.

- Build 45s thành công, 144 tests qua, diff check qua. APK 89621995 byte, SHA-256 `6a1eb750741dee07a15683ed9a6bdee8f5339683a44ab0a86bcc5c70a7a40410`.

- USB install -r Success. Đã mở Hồ sơ và cuộn cuối trang: Đăng xuất hiện ngay dưới Mở cài đặt; toàn bộ hàng nằm trên mini player, chữ không bị cắt/che. Chưa bấm đăng xuất trong lượt này để giữ phiên đang dùng; liên kết tới hàm logout hiện có đã kiểm tra mã.


## Rà bug upstream và bảo toàn bản cá nhân — 07/11/2026

- Người dùng ưu tiên ổn định, chỉ sửa bug thực sự của bản đang dùng. Đã đọc 8 issue đang mở gắn nhãn bug trên repo gốc và đối chiếu đường mã; chưa tái hiện đầy đủ các ca đó trên bản cá nhân, không sửa engine/Room/source order theo suy đoán. Chi tiết và mức xác minh ở ToTo-UPSTREAM-BUG-AUDIT.md.
- Chỉ fetch main từ origin chính thức: 21 commit mới, 223 file thay đổi, 60 file trùng vùng cá nhân. Không merge/cherry-pick/apply commit nào; không đổi APK trên điện thoại trong lượt này.
- Tạo nhánh cục bộ toto/personal, lưu toàn bộ bản cá nhân đã kiểm tra và tag toto-stable-20261107. Không push. Local.properties, phiên đăng nhập, khóa ký và APK build không đưa vào Git.
- Công cụ review_upstream.py chạy online và --no-fetch qua; check_personal_contract.py và check_personal_resources.py qua; diff check qua. Không chạy lại build/JVM vì lượt này chỉ thêm script/config/tài liệu, không sửa mã Android. APK nền hiện tại là bản 144 tests đã qua trước đó.
- Guard chỉ là kiểm tra hồi quy tích hợp/nhận diện, không chứng minh an toàn quyền truy cập hay tự giải quyết xung đột. Quy trình nhận commit phải review và thử trên nhánh riêng/USB trước khi cập nhật bản ổn định.


## Tạm ẩn nút mã nguồn ở Giới thiệu — 07/11/2026

- Theo yêu cầu chủ app, bỏ hàng Mã nguồn Mochy Music khỏi nhóm hành động của AboutSheet; không để nút vô hiệu hoặc vùng bấm trống. Giữ phần ghi công, copyright và giấy phép. Repo cá nhân chưa có nên không tạo URL thay thế.
- Đổi đúng một hàng UI; không đổi cơ chế cập nhật hoặc các URL ghi công trong màn tác giả gốc. Guard bản cá nhân và diff check qua; đang build/cài đè USB và kiểm tra màn thực tế.

- Build debug thành công (1m12s), guard và diff check qua. Không chạy lại JVM cho thay đổi chỉ bỏ một hàng UI; bộ 144 tests gần nhất vẫn là lượt trước, không ghi nhận là đã chạy lại. Thêm AboutSheet vào vùng review bảo vệ và guard cảnh báo nếu nút nguồn cũ xuất hiện lại.

- USB install -r Success, mở lại About thực tế: nhóm Liên kết và ủng hộ không còn Mã nguồn Mochy Music; vẫn thấy Tác giả và người đóng góp dự án gốc. APK 89621995 byte, SHA-256 `53b0121c46c761d316930e4ae42a15ec54cb4665f6721d8003b45d93f54231a1`.


## Một hồ sơ chủ app trong Giới thiệu — 07/11/2026

- Thay hai thẻ tác giả gốc bằng một PersonRow ToTo TAD Music, logo cá nhân, phụ đề Chủ app và mở trang link cá nhân. Đổi tiêu đề thành Chủ app, bỏ nút chủ app trùng ở phía trên.
- Ghi công Roo/realidkroo và key/realkeichi giữ dạng chữ, không có avatar/link hồ sơ ở section này. OwnerSheet cũng ghi công bằng chữ thay vì mở hai profile cũ. Giữ giấy phép/copyright/các dự án nền tảng và ghi công còn lại.
- Guard cảnh báo khi vòng lặp thẻ tác giả cũ được đưa lại. Checker tài nguyên 2.612/2.605 và diff check qua. Đang build/cài USB; không chạy JVM lại cho thay đổi trình bày UI.

- Build debug thành công (2m1s), guard/checker/diff check qua. APK 89623247 byte, SHA-256 `6e9d3de50759a09324f8d805d957ea59698898435ce8e5a874059179e0d54b26`.

- USB install -r Success. Đã mở About: mục Chủ app có đúng một thẻ ToTo TAD Music, không còn hai avatar/hàng bấm Roo/key; dòng ghi công gốc chỉ là Text. Bấm thẻ mới mở đúng Facebook, Instagram, Discord và Ủng hộ cá nhân. Nội dung không bị cắt trong vùng quan sát.


## Chuẩn bị cập nhật trong app — bước 1, 08/11/2026

- Chuẩn bị scripts/prepare_release_signing.py để người dùng tự nhập mật khẩu trong Terminal; không nhận mật khẩu qua chat, không tự tạo khóa trước khi người dùng chạy lệnh. Khóa/config riêng tư nằm ngoài repo, quyền 0600 trong thư mục 0700; metadata certificate công khai tách riêng. Không ghi đè khóa/config/metadata đã tồn tại.
- Gradle release đọc cấu hình riêng và không còn fallback ký debug. Thử assembleUniversalFossDebug --dry-run: qua (kiểm tra cấu hình/task graph, không build APK mới). Thử assembleUniversalFossRelease --dry-run với config cố ý không tồn tại: dừng đúng lỗi thiếu signing trước khi build, không tạo APK giả release ký debug. Guard bản cá nhân và diff check qua.
- Tại thời điểm chuẩn bị ban đầu chưa có khóa ký; các kết quả tạo khóa/build thực tế được ghi tiếp bên dưới. Chưa triển khai nguồn GitHub/trình cập nhật. App trên điện thoại giữ nguyên debug; không cài/gỡ/xóa dữ liệu. Đang chờ người dùng tự tạo khóa.

### Người dùng đã tạo khóa — 08/11/2026

- Người dùng xác nhận công cụ tạo khóa thành công. Kiểm tra chỉ trạng thái/mode file: keystore và private signing properties tồn tại, đều 0600; public certificate metadata có SHA-256 hợp lệ. Không in/thu thập mật khẩu hoặc nội dung file riêng tư.
- Chuẩn bị version cá nhân 1.0.0 (versionCode 1000) trong config/toto-version.properties, tách khỏi version upstream. Thêm đối chiếu certificate với metadata công khai trước tác vụ release, không cho đổi signer nhầm.
- Đang build universalFossRelease ký khóa riêng; chưa cài lên điện thoại debug, chưa phát hành GitHub, chưa thử cập nhật release → release. Người dùng chưa có repo và đang được hướng dẫn tạo.


## 2026-11-11 — nguồn phát hành cá nhân và updater

- Chủ app cung cấp repo `https://github.com/tototadofficial-21ck/ToTo-TAD-Music.git`. Đọc GitHub API và git ls-remote: repo public, chưa có commit/Release. Thêm remote local `personal`; `origin` giữ upstream, không push/publish.
- Bản release đầu trước khi thêm updater build thành công (versionCode 1000 / versionName 1.0.0, minSdk 24). apksigner verify thành công, SHA256 certificate khớp metadata công khai. Không cài bản này lên máy đang dùng debug.
- Thêm Kiểm tra cập nhật trong Giới thiệu, dùng latest stable release của repo riêng; yêu cầu tag v<versionCode>, asset ToTo-TAD-Music.apk và digest GitHub SHA256. Kiểm tra HTTPS/redirect, giới hạn kích thước, SHA256, package, phiên bản và certificate trước installer; quyền cài APK chỉ thêm cho FOSS. Debug không mời cài release khác khóa. Updater Mochy gốc vẫn chặn.
- Giữ auth gate, nguồn nhạc, dữ liệu thư viện và khóa ký hiện có. Không tự gỡ app/clear data; không đọc/in mật khẩu ký. Public repo URL được cấu hình tập trung, nút mã nguồn cũ vẫn ẩn.
- Guard personal contract, resource coverage/printf và git diff --check: PASS. Kiểm tra mới không chứa secret/JWT mẫu: PASS (không thay thế review toàn bộ lịch sử trước khi public).
- ADB devices -l hiện không có thiết bị; emulator -list-avds không có AVD. Chưa cài/kiểm tra updater trên máy thật, chưa thử release→release, chưa thử cấp quyền unknown sources/hủy installer/tải bị ngắt, chưa xác nhận giữ phiên/thư viện sau nâng cấp. Repo chưa có asset để kiểm thử tải end-to-end.
- Hiện kiểm tra cập nhật thủ công, chưa tự thông báo khi khởi động. Không coi APK sẵn sàng phân phối trước khi thử cài đè release→release.

- JVM `:app:testUniversalFossDebugUnitTest`: 147 tests, 0 failures, 0 errors, 0 skipped; gồm 3 ca mới chặn redirect không tin cậy, phiên bản cũ và tag sai định dạng. Đây là unit test, chưa thay thế ca tải/cài APK thực tế.
- Chủ app đang bật gỡ lỗi Wi-Fi; ADB devices/mdns chưa phát hiện máy. Đã hướng dẫn ghép đôi tại Terminal và đang chờ địa chỉ IP:cổng kết nối.

- Release lintVital báo 9 `ExtraTranslation` trong values-in/player_bedside_strings.xml (thiếu chuỗi mặc định bedside_*); file không thay đổi so với review_base. Không sửa ngoài phạm vi, không báo lint sạch. Debug assembly mới đã hoàn tất; release tối ưu R8 đang chạy.

- Build tổng hợp cuối `:app:testUniversalFossDebugUnitTest :app:assembleUniversalFossDebug :app:assembleUniversalFossRelease`: BUILD SUCCESSFUL (9m04s). 147 tests đạt; các lỗi lint dịch cũ nêu trên vẫn tồn tại.
- APK release cuối được apksigner verify; đúng applicationId vn.ToTo.music, versionCode 1000, versionName 1.0.0, minSdk24, không debuggable, permission cài APK FOSS có mặt, certificate khớp metadata. Bản sao để chuẩn bị phát hành: build/toto-release/ToTo-TAD-Music.apk (chưa phân phối, chưa test cài đè). Báo cáo checksum cục bộ: build/toto-release/verification.json.
- Thử ADB Wi-Fi pair chưa thành công (protocol fault), devices/mdns vẫn trống. Không lưu mã ghép đôi vào tài liệu/log repo; chờ ghép đôi lại.


### 2026-11-11 — cài và kiểm tra qua ADB Wi-Fi

- Sau khi khởi động lại dịch vụ ADB trên Mac, ghép đôi Wi-Fi thành công với đúng Samsung SM-S948B/R5GL13NRSBZ. Không lưu mã ghép đôi. Dùng định danh ADB Wi-Fi cụ thể cho từng lệnh.
- `install -r` APK universalFossDebug mới: Success; không gỡ app, không clear dữ liệu, không gặp lỗi chữ ký.
- Mở app sau cài đè: vào Home với phiên/thư viện hiện hữu; không yêu cầu thiết lập hay đăng nhập lại trong lượt quan sát này. Chưa xác minh đầy đủ toàn bộ dữ liệu.
- Mở Hồ sơ → Giới thiệu: Kiểm tra cập nhật hiển thị tiếng Việt. Bấm nút: hiện cảnh báo bản ký khác và hướng dẫn giữ bản cài đặt/dữ liệu hiện tại; không mở installer hay đề nghị cài release lên debug. Đóng hộp thoại thành công, không thấy app thoát trong thao tác này.
- Chưa thử tải APK mới từ Release, cấp quyền cài APK, cài đè release→release, giữ phiên/thư viện sau nâng cấp release hoặc các nguồn phát trong lượt này. Không coi ca debug chặn khác chữ ký là bằng chứng luồng release đã qua.


## 2026-11-11 — tên thương hiệu trên thẻ cào

- Thay chữ vẽ cứng `SCRATCH · MOCHY` trên lớp phủ thẻ bằng resource: tiếng Việt `CÀO · ToTo TAD`, tiếng Anh `SCRATCH · ToTo TAD`. Biên nhận cuối recap dùng tên ngắn ToTo TAD. Giữ cơ chế cào và chuyển trang.
- Thêm hai file recap vào protected_paths để review khi lấy upstream.
- Resource/printf checker, personal contract và diff --check: PASS. `:app:assembleUniversalFossDebug`: BUILD SUCCESSFUL (2m43s). Không chạy lại JVM vì chỉ đổi nhãn; kết quả 147 tests ở thay đổi updater trước đó không tính là chạy lại cho thay đổi này. KSP có exception AWT trong log nhưng task/build hoàn tất; không thay công cụ build trong sửa nhãn này.
- Cài đè debug trên cùng Samsung qua ADB Wi-Fi: Success. App mở lại vào Home, không yêu cầu đăng nhập trong lượt quan sát. Chưa xác nhận trực quan chữ Canvas trên thẻ cào ở hai locale; đã nhờ chủ app mở lại và xác nhận. Chưa build lại release/phát hành GitHub với thay đổi nhãn này.


### 2026-11-11 — họa tiết thẻ cào nghiêng

- Chủ app xác nhận tên ToTo TAD trên lớp bạc đúng và đọc được, yêu cầu chữ nghiêng thay vì hàng ngang.
- Xoay riêng họa tiết chữ -18 độ, mở rộng vùng lặp để không hở khi xoay, clip trong vùng lớp bạc; giữ nguyên đường cào và tương tác.
- Debug assembly BUILD SUCCESSFUL (38s); personal contract và diff --check PASS. Cài đè qua Wi-Fi Success, mở app lại. Không chạy lại JVM cho thay đổi vẽ đơn giản; chưa build release mới. Chờ chủ app xác nhận trực quan độ nghiêng và thao tác cào.


## 2026-11-11 — logo màn tổng kết

- Xác định trên màn đang mở: logo Mochy góc trên bên phải trang biên nhận tổng kết, thuộc StoryLogo trong RecapStory.kt. Thay bằng drawable/toto_logo, dùng Image giữ màu gốc, khung vuông 44dp và điều chỉnh neo bên phải tương ứng; giữ chuyển động của logo.
- Thêm file vào protected_paths khi review upstream. Personal contract và diff --check PASS; debug assembly đã khởi chạy trước khi chủ app thu hẹp yêu cầu, hoàn tất BUILD SUCCESSFUL (37s).
- Chủ app yêu cầu chỉ sửa logo, tạm không test cập nhật. Không cài APK qua ADB, không chạy thử UI/JVM, không đổi version, không build release mới, không push/publish GitHub. Logo mới hiện chỉ có trong source/APK debug vừa build, chưa ở app đang cài trên điện thoại.


### 2026-11-11 — cài bản có logo mới và đưa source lên GitHub

- Chủ app yêu cầu cài lên điện thoại và cập nhật GitHub. Cài đè APK universalFossDebug đã build có StoryLogo ToTo lên cùng Samsung qua ADB Wi-Fi: Success, không gỡ app/clear dữ liệu, không lỗi chữ ký. Đã gửi lệnh mở app. Chưa kiểm tra trực quan logo mới trong story ở lượt này.
- Kiểm tra danh sách file/lịch sử Git không có local.properties, file ký riêng hoặc keystore. Quét mẫu secret/JWT/GitHub token trong file được theo dõi và patch lịch sử cá nhân: không có kết quả. Đây là kiểm tra mẫu, không phải chứng nhận không có mọi loại bí mật.
- Thêm đầu README riêng cho ToTo, giữ README gốc làm tham khảo, GPL và ghi công. Chuẩn bị push source nhánh main tới personal repo do chủ app cung cấp; không tạo GitHub Release hoặc upload APK trong thao tác cập nhật source này.

- Push `personal HEAD:main` bị GitHub từ chối HTTP403: tài khoản GitHub CLI hiện tại chưa có quyền ghi repo chủ app. Remote main vẫn trống. Không đổi remote sang repo khác, không force push và không yêu cầu mật khẩu/token qua chat. Chờ chủ app cấp quyền cộng tác viên hoặc đăng nhập đúng tài khoản để thử lại.


### 2026-11-11 — GitHub source đã được công khai

- Sau khi chủ repo gửi lời mời, đã chấp nhận đúng lời mời cộng tác viên cho ToTo-TAD-Music và xác minh quyền push.
- Push HTTPS mặc định lần đầu lỗi HTTP400, remote chưa có main. Thử lại với HTTP/1.1 và buffer theo từng lệnh (không đổi cấu hình Git toàn máy): thành công.
- Đã đẩy toàn bộ source/lịch sử hiện tại lên `https://github.com/tototadofficial-21ck/ToTo-TAD-Music`, nhánh main; GitHub API xác nhận commit khớp HEAD local tại thời điểm đẩy.
- Chỉ công khai source, không upload APK, không tạo Release; API releases trả 0. Các ca kiểm thử release→release vẫn còn thiếu như ghi ở trên.


## 2026-11-11 — chữ chạy nền thẻ cào

- Đổi GiantTextState của ProfileScreen và RecapStory sang resource tên ngắn ToTo TAD. Đổi cả các slideIn/reset/so sánh ở đoạn chuyển trang để không quay về MOCHY khi chạy hoặc kết thúc story. Giữ tốc độ, góc xoay và tương tác cũ.
- Personal contract và diff --check PASS, tìm chuỗi cứng MOCHY trong hai file không còn kết quả. `assembleUniversalFossDebug` BUILD SUCCESSFUL (34s); không chạy lại JVM cho đổi nhãn này.
- Cài đè APK debug trên cùng Samsung qua ADB Wi-Fi: Success; không gỡ app/clear dữ liệu. Đã gửi lệnh mở app; chưa kiểm tra trực quan toàn bộ chuỗi chuyển cảnh, cần chủ app mở lại thẻ cào xác nhận. Không build/publish APK release mới.


## 2026-11-11 — phát hành công khai 1.0.0 (v1000)

- Chủ app yêu cầu build và đăng APK để gửi người dùng. Giữ versionCode 1000 / versionName 1.0.0 vì chưa từng có APK release phân phối trước đó. Source đúng tag: 9ddfda6d5a96fc2be34542da0ede0c3bb00e3ff8. Không thay khóa hoặc applicationId.
- Supabase URL/publishable key cục bộ có cấu hình (không in giá trị); private signing config/keystore vẫn ngoài Git. Personal contract, resource checker và diff --check PASS. Không chạy lại JVM cho phần nhãn/logo; 147 tests của updater/app đã đạt ở lần trước, Release notes phân biệt rõ.
- `assembleUniversalFossRelease`: BUILD SUCCESSFUL (4m15s). 9 lỗi lint ExtraTranslation Indonesia từ code gốc vẫn có; không báo lint sạch. apksigner verify thành công, certificate khớp pin; APK đúng vn.ToTo.music, không debuggable, minSdk24, đủ 4 ABI universal, FOSS install permission hiện diện.
- APK 30258629 bytes; SHA256 3f25575a29693419a74ae13f24cc38757434d0316155a20a862daefca2a7407f. Đã upload tên ToTo-TAD-Music.apk và checksum sidecar vào draft, xác minh digest/size từ GitHub API trước khi công khai. Sau đó publish stable/latest v1000 theo yêu cầu.
- Đọc latest API không xác thực: v1000, draft=false, prerelease=false. Tải APK từ public browser_download_url, tính lại checksum/size: khớp local. Đây là kiểm tra tải HTTP, không thay thế cài Android thực tế.
- Release: https://github.com/tototadofficial-21ck/ToTo-TAD-Music/releases/tag/v1000
- APK: https://github.com/tototadofficial-21ck/ToTo-TAD-Music/releases/download/v1000/ToTo-TAD-Music.apk
- Không cài release lên điện thoại chủ app đang dùng debug; chưa có ca release→release giữ phiên/thư viện, unknown sources/installer, cài mới và đăng nhập trên thiết bị người dùng. Release notes ghi rõ giới hạn. Chủ app cần tạo/cấp quyền tài khoản Supabase và sao lưu khóa ký riêng; agent không thực hiện thao tác admin Supabase.


## 2026-12-04 — ToTo 1.0.1 / v1001

- Chủ app yêu cầu phát hành để người dùng cập nhật. Port chọn lọc ba commit upstream, không nhận toàn bộ Mochy 8.5.2: f9370113 (sort playlist), b6a753a3 (official video lookup/cache), 4c69a6dc (offline search). Chi tiết điều chỉnh và SHA đầy đủ trong ToTo-UPSTREAM-APPLIED.md/config/toto-upstream.json. Giữ review_base cũ vì phần lớn upstream chưa nhận.
- Checkout Documents có file iCloud compressed,dataless; Git status và đọc local.properties không hoàn tất. Không reset, ghi đè file app, hoặc merge trên checkout đó. Dùng checkout riêng từ main đã phát hành b15f2597. Khôi phục URL/publishable key public từ APK v1000 vào file local.properties bị ignore, xác minh dự án khớp; không lấy session hay secret/service_role. Khóa ký vẫn đọc ngoài repo như trước.
- Android Studio/JDK cũ không còn trên máy. Tải portable Eclipse Temurin JDK21 từ Adoptium API chính thức, xác minh SHA256, đặt trong ~/Library/Caches/ToToBuild. Không sửa Java toàn hệ thống.
- Personal contract, resource checker và diff --check PASS. Quét diff mới không có secret/JWT/GitHub-token/Google-key mới, config/keystore riêng không được Git theo dõi. Cảnh báo Google API key cũ ở PoToken giữ nguyên, không đóng/che alert.
- `:app:testUniversalFossDebugUnitTest :app:assembleUniversalFossRelease`: BUILD SUCCESSFUL (9m55s); 151 tests, 0 failures, 0 errors, 0 skipped, gồm 4 test mới về nghệ sĩ hợp tác, featuring, cache stream còn hạn/hết hạn. Không coi unit test là kiểm chứng mạng YouTube thật.
- LintVital vẫn có 9 ExtraTranslation cũ ở values-in/player_bedside_strings.xml; không báo lint sạch.
- APK vn.ToTo.music, versionCode1001/versionName1.0.1, minSdk24, không debuggable, đủ 4 ABI, có quyền installer FOSS. apksigner verify và certificate khớp cả pin ToTo lẫn APK v1000 đã tải từ GitHub. Supabase URL/publishable key trong DEX khớp v1000 (không in giá trị). APK 30261005 bytes; SHA256 d2fcd4f94d549c6c93abd7f4f1d25740c1f98ca117d3f388b451431ef1955db3. Source/tag v1001: 5eb00980be9020d48c9afd7570829927d5cf95e8.
- Upload APK + checksum sidecar vào draft. Endpoint API lấy draft theo tag trả 404; CLI publish thành công. Sau publish đã xác minh API latest công khai là v1001, stable/non-draft; GitHub asset digest/size khớp local; tải APK công khai không đăng nhập qua curl và tính lại SHA256/size khớp; source tag resolve đúng commit build.
- Release: https://github.com/tototadofficial-21ck/ToTo-TAD-Music/releases/tag/v1001
- Không có điện thoại kết nối (adb devices trống). Chưa thử lại UI sắp xếp, bài offline, video YouTube online, đăng nhập/logout/khóa tài khoản hay cài đè release→release giữ dữ liệu trên thiết bị thật. Không có thay đổi schema Room/migration Supabase, Auth hay thứ tự nguồn nhạc ở đợt này. Release notes nêu rõ các ca thiếu và phạm vi port ba sửa lỗi. Không cài release đè lên máy debug, không uninstall/clear data.


## 2026-12-04 — chuyển điện thoại chủ app từ debug sang release

- Nhận đúng Samsung qua USB. Xác minh bản đang cài debuggable=true, versionCode1000/1.0.0; certificate APK cài trên máy khác certificate release. Không thử bỏ qua kiểm tra chữ ký.
- Dùng Export everything của app, lưu ZIP trong Downloads điện thoại và chép sang thư mục backup riêng trên Mac (ngoài repo, quyền thư mục700/file600). Giữ thêm APK debug cũ. ZIP testzip/CRC PASS, manifest hợp lệ, SQLite integrity_check ok, count thư viện/lịch sử/playlist khớp manifest; phiên Supabase không có trong archive, các khóa cookie/token phổ biến không xuất trong settings. Không đưa archive, DB, giá trị profile hay số liệu nghe cá nhân lên GitHub.
- Sau khi backup đã kiểm tra, hỏi xác nhận vì chủ app trước đó dặn không tự gỡ/xóa dữ liệu. Chủ app đồng ý rõ ràng chuyển sang release và khôi phục ZIP. Đối chiếu lại checksum backup/APK release rồi force-stop, uninstall bản debug và install release1.0.1: cả hai Success.
- Bản cài mới debuggable=false, versionCode1001/versionName1.0.1. Đã mở app; đang chờ chủ app xử lý quyền ban đầu và tự nhập Supabase. Chưa nhập password/token/cookie, chưa bypass Auth gate. ZIP chưa được import ở thời điểm ghi này; chưa kết luận khôi phục thành công hay dữ liệu sau chuyển đã được xác nhận.


### 2026-12-05 — hoàn tất khôi phục và kiểm tra khóa ký

- Sau khi chủ app tự đăng nhập Supabase và YouTube, vào Import everything, chọn đúng ZIP đã xuất trong Downloads. SHA256 file trên điện thoại khớp bản Mac đã kiểm tra. Người dùng đã đồng ý rõ ràng khôi phục ZIP trong xác nhận chuyển release trước đó.
- Import báo Done/restarting, app tự khởi động lại vào Home, không yêu cầu Supabase đăng nhập lại. Dùng luồng import của app, không ghi thẳng DB hoặc phiên bằng adb/run-as.
- Xuất ZIP kiểm chứng sau restore bằng tên khác, giữ nguyên backup gốc, chép vào cùng thư mục backup riêng trên Mac. CRC ZIP và SQLite integrity_check ok; count thư viện/playlist/event khớp backup gốc; tập ID bài trong thư viện và toàn bộ hàng event (history) khớp. Không đưa dữ liệu, số liệu nghe cá nhân hoặc phiên đăng nhập lên GitHub.
- Kiểm tra live Hồ sơ → Giới thiệu → Kiểm tra cập nhật ngày05/12: báo “Chưa có phiên bản mới hơn”, không còn cảnh báo khác chữ ký. Xác nhận package đang cài versionCode1001/1.0.1, không debuggable. Đóng hộp cập nhật và trở về Profile.
- Đây là ca debug → gỡ có xác nhận → cài release → restore thành công; không gọi là đã thử cài đè release1.0.0→release1.0.1 trên thiết bị. YouTube do chủ app tự đăng nhập trước import; chưa chạy lại phát online/local/nền sau khôi phục trong lượt này.
