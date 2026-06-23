### Phần 1 - Phân tích logic: Phân tích đoạn code TokenService được cung cấp. Xác định và mô tả chính xác tại sao người dùng lại phải đăng nhập lại chỉ sau 30 giây, trong khi yêu cầu nghiệp vụ ban đầu là Access Token phải có thời hạn 15 phút (như đã nêu trong tài liệu Lesson 01).
- Người dùng phải đăng nhập lại chỉ sau 30s vì đang để ACCESS_TOKEN_EXPIRATION_MS là 30s
- Đúng là phải để 5-30p
- Nên phải chỉnh sửa lại thành là     private final long ACCESS_TOKEN_EXP_MS = TimeUnit.MINUTES.toMillis(15);
