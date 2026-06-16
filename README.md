# UltraViewsdaj - LAN Remote Desktop & Communication Tool

**UltraViewsdaj** là một ứng dụng Java hỗ trợ điều khiển máy tính từ xa, truyền hình ảnh màn hình (Remote Screen), nhắn tin (Chat) và giao tiếp âm thanh (Audio Chat) giữa các máy tính trong cùng mạng nội bộ (LAN) theo mô hình Client-Server. Dự án được cấu trúc theo mô hình phân lớp chuẩn (GUI - BLL - DTO - NET - OS).

---

## 🚀 Tính Năng Chính

- **Remote Desktop (Điều khiển từ xa):** 
  - Chụp ảnh và truyền màn hình máy tính theo thời gian thực (`ScreenCapturer`).
  - Nhận và xử lý sự kiện chuột, bàn phím từ máy điều khiển gửi sang (`MouseKeyExcuter`).
- **LAN Chat:** Hỗ trợ nhắn tin văn bản hai chiều giữa Client và Server (giao diện `ChatForm`, `ClientChatForm`, `ServerChatForm`).
- **LAN Audio Chat:** Truyền dữ liệu âm thanh trực tiếp qua mạng nội bộ để đàm thoại (`Audio`, `LANAudioClient`, `LANAudioServer`).
- **Đa ngôn ngữ (Internationalization):** Hỗ trợ chuyển đổi ngôn ngữ linh hoạt giữa tiếng Việt (`language_vi.properties`) và tiếng Anh (`language_en.properties`).

---
🛠️ Công Nghệ Sử Dụng
Ngôn ngữ: Java (JDK 8 trở lên).

Giao diện: Java Swing & AWT.

Mạng (Networking): Java Socket (TCP cho Chat/Hình ảnh, UDP/Targeted Streaming cho Audio).

Thư viện OS: java.awt.Robot để điều khiển chuột/bàn phím và chụp ảnh màn hình.

IDE Khuyến nghị: Eclipse IDE (Dự án đã có sẵn file cấu hình cấu trúc .project).
## 📂 Cấu Trúc Thư Mục Dự Án

Dự án được phân chia thành các package rõ ràng trong thư mục `src/`:

```text
UltraViewsdaj/
├── src/
│   ├── GUI/                           # Giao diện người dùng (Swing/AWT)
│   │   ├── LANForm.java               # Giao diện chính kết nối
│   │   ├── RemoteScreenForm.java      # Cửa sổ hiển thị màn hình từ xa
│   │   ├── ChatForm.java              # Giao diện nhắn tin chung
│   │   ├── ClientChatForm.java        # Giao diện chat phía Client
│   │   └── ServerChatForm.java        # Giao diện chat phía Server
│   │
│   ├── BLL/                           # Tầng xử lý logic nghiệp vụ (Business Logic Layer)
│   │   ├── BLL_LANForm.java
│   │   ├── BLL_RemoteScreenForm.java
│   │   ├── BLL_LANChat.java
│   │   └── BLL_LANAudioChat.java (và các file hỗ trợ Client/Server khác)
│   │
│   ├── DTO/                           # Đối tượng truyền dữ liệu (Data Transfer Object)
│   │   ├── DTO_LANImageInforObject.java       # Đối tượng bọc thông tin hình ảnh màn hình
│   │   └── DTO_ArrayLANImageInforObject.java  # Mảng đối tượng hình ảnh
│   │
│   ├── NET/                           # Tầng kết nối mạng Socket (TCP/UDP)
│   │   ├── LANChat.java, LANSocketInfor.java
│   │   ├── LANServerThread.java       # Luồng xử lý kết nối phía Server
│   │   └── LANClientThread.java       # Luồng xử lý kết nối phía Client
│   │
│   ├── OS/                            # Tương tác trực tiếp với Hệ điều hành máy tính
│   │   ├── ScreenCapturer.java        # Chụp ảnh màn hình hệ thống
│   │   ├── MouseKeyExcuter.java       # Thực thi lệnh chuột/bàn phím nhận được
│   │   └── Audio.java                 # Xử lý luồng thu/phát âm thanh qua Micro/Loa
│   │
│   └── internationalization/          # Thư mục lưu trữ file ngôn ngữ (i18n)
│       └── message/
│           ├── language_en.properties # Tiếng Anh
│           └── language_vi.properties # Tiếng Việt
└── .project, .classpath               # Các file cấu hình của Eclipse IDE

