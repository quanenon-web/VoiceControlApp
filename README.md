# VoiceControlApp - Trợ lý AI điều khiển điện thoại bằng giọng nói (Bản ẩn)

## Cấu trúc thư mục
- `app/src/main/AndroidManifest.xml`: Khai báo quyền Micro, ForegroundService và AccessibilityService.
- `app/src/main/java/com/q2a/voicecontrol/MainActivity.kt`: Giao diện ngụy trang dạng sổ ghi chú tối màu (chạm 3 lần vào tiêu đề `Ghi chú nhanh` để ẩn/hiện bảng cài đặt quyền).
- `app/src/main/java/com/q2a/voicecontrol/VoiceAssistantService.kt`: Dịch vụ chạy ngầm lắng nghe giọng nói tiếng Việt liên tục (mặc định bật chế độ im lặng).
- `app/src/main/java/com/q2a/voicecontrol/PhoneControlAccessibilityService.kt`: Dịch vụ Trợ năng thực hiện bấm nút, cuộn trang, mở app, nhận/từ chối cuộc gọi.
- `.github/workflows/build-apk.yml`: Workflow GitHub Actions tự động đóng gói file `app-debug.apk` mà không cần cài Android Studio trên máy tính.

## Cách xuất file APK & tạo mã QR nhanh trên VS Code
1. Giải nén thư mục `VoiceControlApp` và mở bằng **VS Code**.
2. Đẩy toàn bộ thư mục lên một repository **GitHub**.
3. Vào tab **Actions** trên GitHub -> chọn workflow **Build Android Debug APK** -> tải về artifact `VoiceControlApp-debug-apk` chứa `app-debug.apk`.
4. Tải file `app-debug.apk` lên Google Drive (bật chia sẻ công khai) hoặc GitHub Release, lấy đường dẫn dán vào trình tạo mã QR để quét cài trực tiếp lên điện thoại.

## Các câu lệnh giọng nói hỗ trợ
- `"mở zalo"`, `"mở youtube"`, `"mở chrome"` (mở ứng dụng bất kỳ theo tên).
- `"lướt xuống"`, `"cuộn lên"`, `"về màn hình chính"`, `"quay lại"`, `"đa nhiệm"`, `"thông báo"`.
- `"bấm [tên nút]"` (ví dụ: `"bấm gửi"`, `"bấm tiếp theo"`).
- `"nghe máy"`, `"trả lời"`, `"từ chối"`, `"cúp máy"`.
- `"bật phản hồi"` / `"tắt phản hồi"` (bật hoặc tắt giọng đọc phản hồi của AI).
