# Phát hành và cập nhật trong app ToTo TAD Music

## Bước 1: khóa ký riêng

Khóa ký riêng đã được tạo. Điện thoại chủ app hiện vẫn dùng bản debug; không cài release khác chữ ký đè lên máy này. Các bước tạo khóa bên dưới chỉ dành cho lần đầu, không tạo lại khóa khi đã có.

Mở Terminal trên Mac và chạy:

```sh
python3 '/Users/thoanhdo/Documents/Mochy-Music/scripts/prepare_release_signing.py'
```

Tự nhập mật khẩu ít nhất 12 ký tự và nhập lại. Terminal không hiện ký tự khi nhập. Không gửi mật khẩu, keystore hay file cấu hình qua chat.

Công cụ tạo khóa RSA 3072 / PKCS12 với alias toto-tad-music, kiểm tra certificate và ghi:

- `~/.config/toto-tad-music/toto-tad-music-release.p12`: khóa ký riêng.
- `~/.config/toto-tad-music/release-signing.properties`: cấu hình Gradle có mật khẩu, quyền đọc/ghi chỉ cho chủ máy (0600). Thư mục chứa khóa là 0700.
- `config/toto-release-certificate.json`: chỉ fingerprint certificate công khai, được phép lưu Git để đối chiếu các bản sau.

Hai file riêng tư nằm ngoài repo; không được đưa vào Git/GitHub Releases hoặc gửi cho người dùng app. Công cụ không in mật khẩu, không đưa mật khẩu vào đối số lệnh keytool, không ghi đè khóa/config đã có. Nếu đã có khóa hoặc metadata thì dừng để review, không tự tạo khóa mới thay thế.

Sao lưu keystore và cấu hình vào nơi riêng an toàn; lưu mật khẩu trong nơi quản lý mật khẩu của bạn. Đây là dữ liệu cần giữ cho các bản cập nhật sau. Không chỉ giữ một bản trên Mac.

Kiểm tra có file (không đọc/in mật khẩu):

```sh
python3 scripts/prepare_release_signing.py --check
```

Gradle đọc mặc định file cấu hình trên. Có thể đặt `TOTO_SIGNING_PROPERTIES` tới file riêng tương đương trên máy build/CI. Release không còn dự phòng ký bằng debug key; nếu thiếu cấu hình, lệnh assemble/bundle/package Release dừng với hướng dẫn.

## Sau bước 1

1. Chốt versionName/versionCode riêng và build bản release ký bằng khóa trên; kiểm tra certificate/APK.
2. Chuẩn bị repo GitHub riêng và GitHub Releases làm nguồn cập nhật. Chưa có link riêng thì không tự tạo đường dẫn hoặc dùng APK Mochy gốc.
3. Thêm kiểm tra bản mới, thông tin phiên bản, tải APK an toàn và mở xác nhận cài đặt của Android; giữ nguyên applicationId và khóa ký, kiểm tra versionCode và chữ ký trước khi mở installer. Không tự cập nhật âm thầm hoặc bỏ qua xác nhận hệ thống.
4. Thử cài đè release v1 → release v2 trên cùng khóa và kiểm tra dữ liệu/phiên. Đây là ca cần xác minh; nếu chưa chạy phải ghi rõ trong ghi chú phát hành, không coi updater đã được kiểm chứng end-to-end.

Khóa release mới khác khóa debug đang dùng. Đã thử chuyển debug → release trên điện thoại chủ app ngày04–05/12/2026 bằng Export everything, kiểm tra ZIP/DB và giữ backup trên Mac, sau đó được chủ app xác nhận gỡ debug/cài release/khôi phục ZIP. Không thể cài đè trực tiếp giữa hai khóa khác nhau, không tự gỡ hoặc clear dữ liệu khi chưa có xác nhận và backup đã kiểm tra. Điều này không ảnh hưởng khả năng cài đè các bản release sau nếu ngay từ bản đầu chia sẻ dùng cùng khóa.

Theo dõi tiến độ/thử nghiệm tại ToTo-TEST-RESULTS.md. Giữ GPL-3.0 và ghi công dự án gốc như phạm vi đã thống nhất.

## Nguồn phát hành cá nhân

Repo do chủ app cung cấp: https://github.com/tototadofficial-21ck/ToTo-TAD-Music (public).
Remote `personal` trỏ repo này; `origin` vẫn là upstream Mochy, tuyệt đối không push bản cá nhân vào origin.

Phiên bản riêng đầu tiên: `config/toto-version.properties`, versionCode 1000, versionName 1.0.0. Mỗi lần phát hành tăng VERSION_CODE; không tái dùng số đã phát hành.

Trong Hồ sơ → Giới thiệu ứng dụng → Kiểm tra cập nhật:

- Chỉ đọc GitHub Releases của repo cá nhân, không cần GitHub token trong app.
- Chỉ dùng latest stable release (không draft/prerelease). Tag theo **v<versionCode>**, ví dụ `v1000`, `v1001`; tên release có thể là `ToTo TAD Music 1.0.1`.
- APK đính kèm phải có tên chính xác **ToTo-TAD-Music.apk**. GitHub API phải trả digest `sha256:` cho asset; thiếu digest sẽ từ chối tải/cài. Không lấy asset ở repo khác.
- Giới hạn APK 512MiB; kiểm tra kích thước và SHA256, applicationId, versionCode cao hơn bản hiện tại, certificate khớp khóa release đã chốt và bản đang cài. Chỉ theo redirect HTTPS đến các host GitHub được cho phép. Không log nội dung mạng.
- FOSS xin quyền “Cài ứng dụng không rõ nguồn gốc” khi cần. Sau khi cấp quyền, quay lại bấm Cài đặt; Android vẫn hỏi xác nhận cài đặt. Nếu hủy có thể bấm lại. F-Droid tiếp tục loại permission này.
- Bản debug hoặc bản ký khác không mời cài release. Không gỡ app hay xóa dữ liệu để vượt lỗi chữ ký.
- Hiện kiểm tra thủ công trong Giới thiệu; chưa tự thông báo khi mở app. Khi tải cần giữ màn này mở; lỗi mạng có thể thử lại từ đầu, chưa hỗ trợ resume.

Source đã được đẩy lên GitHub. Bản phát hành đầu 1.0.0 (v1000) đã được công khai theo yêu cầu chủ app ngày 11/11/2026. Trước khi phát hành: review file được Git theo dõi, loại keystore/local.properties, cấu hình CI upstream và thông tin riêng không dành công khai; build/kiểm tra release mới có updater; thử release→release trên thiết bị hoặc emulator riêng, giữ bản debug trên điện thoại chủ app.

Khi được chủ app cho phép công khai, push source tương ứng đúng tag cùng LICENSE GPL và thay đổi; upload APK đã xác minh. Không upload khóa ký, cấu hình chứa mật khẩu hoặc log. Giữ bản mã nguồn tương ứng mỗi APK để tuân thủ GPL. Tải APK đầu tiên một lần; các bản release cùng khóa sau đó cài đè qua updater, không yêu cầu gỡ app.

## Phát hành đầu 1.0.0 (v1000)

Bản phát hành dành cho người dùng cài mới; versionCode 1000 / versionName 1.0.0, universal FOSS, ký bằng khóa ToTo riêng. Không gửi APK debug làm bản chính thức.

Sau khi có Release, gửi đường dẫn trang Release cho người dùng; trong Assets chọn ToTo-TAD-Music.apk, cho phép cài từ trình duyệt khi Android yêu cầu, rồi đăng nhập bằng tài khoản do chủ app cấp. Không yêu cầu gỡ bản release cũ khi cập nhật cùng khóa. Nếu gặp lỗi chữ ký, dừng và liên hệ chủ app; không hướng dẫn xóa dữ liệu tự động.

Chủ app tạo từng user trong Supabase Auth, sau đó cấp quyền enabled=true đúng UUID trong app_access theo migration và tài liệu Supabase hiện có. Không có đăng ký công khai. Không gửi mật khẩu qua repo/issue công khai.

Giữ một bản sao riêng an toàn của keystore và cấu hình ký ngoài Mac. Các bản sau tăng VERSION_CODE, giữ applicationId và khóa ký. Bản đầu chưa xác minh luồng tải/cài release→release trên thiết bị; phải ghi giới hạn này trong Release notes.

### Link đã phát hành

- Trang Release: https://github.com/tototadofficial-21ck/ToTo-TAD-Music/releases/tag/v1000
- APK tải trực tiếp: https://github.com/tototadofficial-21ck/ToTo-TAD-Music/releases/download/v1000/ToTo-TAD-Music.apk
- Source tag: `v1000`, commit `9ddfda6d5a96fc2be34542da0ede0c3bb00e3ff8`.
- SHA256 APK: `3f25575a29693419a74ae13f24cc38757434d0316155a20a862daefca2a7407f`.
- Đã xác minh latest feed và tải APK công khai không cần đăng nhập GitHub; checksum tải về khớp bản local. Chưa thử tải/cài release→release trong app; không cài release lên điện thoại debug của chủ app.

## Bản 1.0.1 — 04/12/2026

Đã phát hành stable/latest tag v1001, versionCode1001, cùng khóa ký với v1000. Link: https://github.com/tototadofficial-21ck/ToTo-TAD-Music/releases/tag/v1001 . Người đang dùng release1.0.0 mở Hồ sơ → Giới thiệu ứng dụng → Kiểm tra cập nhật → Tải bản cập nhật; cho phép cài từ ToTo trong Android nếu được hỏi, quay lại bấm Cài đặt và xác nhận. Không cần đổi tài khoản hoặc cấu hình Supabase.

Chỉ port ba sửa lỗi playlist/video/offline; không nâng toàn bộ lên Mochy8.5.2. Test chi tiết và các ca máy thật chưa chạy trong ToTo-TEST-RESULTS.md. JDK máy build hiện có tại đường dẫn trong ~/Library/Caches/ToToBuild/jdk21-home.txt; có thể đặt JAVA_HOME theo file đó khi Android Studio không được cài.

## Điện thoại chủ app sau chuyển bản (05/12/2026)

Đã dùng release1.0.1 đúng khóa ký; thư viện và lịch sử được đối chiếu từ ZIP sau restore, khớp backup trước chuyển. Kiểm tra cập nhật trong app báo chưa có bản mới hơn và không báo khác chữ ký. Phiên Supabase được tạo lại bằng đăng nhập trực tiếp, không chép từ backup. Các bản release tiếp theo giữ applicationId/khóa ký và tăng versionCode; không cần lặp lại việc gỡ debug. Bản ZIP và APK debug cũ vẫn được giữ ở thư mục backup riêng trên Mac, ngoài Git.
