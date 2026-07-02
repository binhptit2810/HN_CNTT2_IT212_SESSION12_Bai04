# BÁO CÁO THIẾT KẾ KỊCH BẢN KIỂM THỬ (TEST CASE SPECIFICATION) - BÀI TẬP 04

**Phân hệ:** Đăng ký mở tài khoản trực tuyến (eKYC) - ABC Bank  
**Người thực hiện:** Đặng Thanh Bình  
**Lớp:** PTIT-HN-255  
**Mã tài liệu:** ABC-TC-eKYC-1.0  

---

## 1. PHÂN TÍCH YÊU CẦU & KỊCH BẢN KIỂM THỬ (TEST CASES)

Dưới đây là danh sách kịch bản kiểm thử (Test Cases) chi tiết cho API `POST /api/accounts/register` bao gồm các trường hợp Positive (Thành công), Negative (Lỗi nhập liệu/Lỗi nghiệp vụ) và Boundary (Giá trị biên):

| Mã Test Case | Loại Test Case | Mô tả kịch bản | Dữ liệu đầu vào giả lập (Payload Request) | Kết quả mong đợi (Expected Output) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Positive | Đăng ký thành công với thông tin đầy đủ, hợp lệ (SĐT đầu số 0) | `fullName`: "Nguyen Van An"<br>`phone`: "0912345678"<br>`email`: "vanan.nguyen@gmail.com"<br>`citizenId`: "001204001234" | HTTP 201 Created<br>`status`: 201<br>`data.status`: "PENDING"<br>`data.accountId`: ACC-...<br>`data.accountNumber`: 99... | Pass |
| **TC-02** | Positive | Đăng ký thành công với SĐT định dạng chuẩn quốc tế `+84` | `fullName`: "Tran Thi Binh"<br>`phone`: "+84987654321"<br>`email`: "binhtran@abcbank.com"<br>`citizenId`: "079204005678" | HTTP 201 Created<br>`status`: 201<br>`data.status`: "PENDING"<br>`data.accountId`: ACC-... | Pass |
| **TC-03** | Negative (Validation) | Lỗi để trống trường Họ tên (`fullName` là rỗng) | `fullName`: ""<br>`phone`: "0987654321"<br>`email`: "test@gmail.com"<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`message`: "Dữ liệu yêu cầu không hợp lệ"<br>`data.fullName`: "Họ và tên bắt buộc phải nhập" | Pass |
| **TC-04** | Negative (Validation) | Lỗi để trống trường Số điện thoại (`phone` là null) | `fullName`: "Nguyen Van An"<br>`phone`: null<br>`email`: "test@gmail.com"<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`message`: "Dữ liệu yêu cầu không hợp lệ"<br>`data.phone`: "Số điện thoại bắt buộc phải nhập" | Pass |
| **TC-05** | Negative (Validation) | Lỗi để trống trường Email (`email` chỉ gồm khoảng trắng) | `fullName`: "Nguyen Van An"<br>`phone`: "0987654321"<br>`email`: "   "<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`message`: "Dữ liệu yêu cầu không hợp lệ"<br>`data.email`: "Địa chỉ email bắt buộc phải nhập" | Pass |
| **TC-06** | Negative (Validation) | Lỗi để trống trường Số CCCD (`citizenId` là null) | `fullName`: "Nguyen Van An"<br>`phone`: "0987654321"<br>`email`: "test@gmail.com"<br>`citizenId`: null | HTTP 400 Bad Request<br>`message`: "Dữ liệu yêu cầu không hợp lệ"<br>`data.citizenId`: "Số Căn cước công dân (citizenId) bắt buộc phải nhập" | Pass |
| **TC-07** | Negative (Validation) | Lỗi nhập sai định dạng Email | `fullName`: "Nguyen Van An"<br>`phone`: "0987654321"<br>`email`: "nguyenvanan.gmail.com" (thiếu `@`)<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`data.email`: "Địa chỉ email không đúng định dạng chuẩn..." | Pass |
| **TC-08** | Negative (Validation) | Lỗi nhập Số điện thoại chứa ký tự chữ | `fullName`: "Nguyen Van An"<br>`phone`: "09876abc21"<br>`email`: "test@gmail.com"<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`data.phone`: "Số điện thoại di động không đúng định dạng..." | Pass |
| **TC-09** | Negative (Validation) | Lỗi nhập Số điện thoại sai đầu số nhà mạng VN | `fullName`: "Nguyen Van An"<br>`phone`: "0243123456" (Đầu số điện thoại bàn)<br>`email`: "test@gmail.com"<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`data.phone`: "Số điện thoại di động không đúng định dạng..." | Pass |
| **TC-10** | Negative (Validation) | Lỗi nhập Số CCCD chứa ký tự chữ | `fullName`: "Nguyen Van An"<br>`phone`: "0987654321"<br>`email`: "test@gmail.com"<br>`citizenId`: "00120400123a" | HTTP 400 Bad Request<br>`data.citizenId`: "Số Căn cước công dân bắt buộc phải đúng định dạng..." | Pass |
| **TC-11** | Negative (Validation) | Lỗi nhập Số CCCD thiếu chữ số (chỉ có 11 chữ số) | `fullName`: "Nguyen Van An"<br>`phone`: "0987654321"<br>`email`: "test@gmail.com"<br>`citizenId`: "00120400123" | HTTP 400 Bad Request<br>`data.citizenId`: "Số Căn cước công dân bắt buộc phải đúng định dạng..." | Pass |
| **TC-12** | Boundary | Đăng ký thành công với Họ tên dài đúng 100 ký tự (Giá trị biên hợp lệ) | `fullName`: "Nguyen Van A...A" (độ dài đúng 100 ký tự)<br>`phone`: "0987654321"<br>`email`: "test@gmail.com"<br>`citizenId`: "001204001234" | HTTP 201 Created<br>`status`: 201 | Pass |
| **TC-13** | Boundary | Lỗi đăng ký với Họ tên dài 101 ký tự (Giá trị biên lỗi vượt quá giới hạn) | `fullName`: "Nguyen Van A...AA" (độ dài 101 ký tự)<br>`phone`: "0987654321"<br>`email`: "test@gmail.com"<br>`citizenId`: "001204001234" | HTTP 400 Bad Request<br>`data.fullName`: "Họ và tên không được vượt quá 100 ký tự" | Pass |
| **TC-14** | Negative (Business) | Lỗi trùng số điện thoại đã tồn tại trong CSDL | `fullName`: "Le Van Cuong"<br>`phone`: "0912345678" (Đã dùng cho TC-01)<br>`email`: "cuongle@gmail.com"<br>`citizenId`: "036204009999" | HTTP 400 Bad Request<br>`data.errorCode`: "ERR_PHONE_EXIST"<br>`data.errorReason`: "Số điện thoại đã được đăng ký trên hệ thống" | Pass |
| **TC-15** | Negative (Business) | Lỗi trùng địa chỉ email đã tồn tại trong CSDL | `fullName`: "Hoang Van Dung"<br>`phone`: "0977112233"<br>`email`: "vanan.nguyen@gmail.com" (Đã dùng cho TC-01)<br>`citizenId`: "036204008888" | HTTP 400 Bad Request<br>`data.errorCode`: "ERR_EMAIL_EXIST"<br>`data.errorReason`: "Địa chỉ email đã được sử dụng trên hệ thống" | Pass |
| **TC-16** | Negative (Business) | Lỗi trùng số CCCD đã tồn tại trong CSDL | `fullName`: "Phan Van Dat"<br>`phone`: "0977445566"<br>`email`: "datphan@gmail.com"<br>`citizenId`: "001204001234" (Đã dùng cho TC-01) | HTTP 400 Bad Request<br>`data.errorCode`: "ERR_CCCD_EXIST"<br>`data.errorReason`: "Số Căn cước công dân đã được đăng ký tài khoản trước đây" | Pass |

---

## 2. GIẢI THÍCH VỀ CÁC KỊCH BẢN THIẾT KẾ
*   **Positive Test Cases:** Đảm bảo luồng chạy thành công (Happy Path) hoạt động hoàn hảo với định dạng SĐT phổ biến ở Việt Nam (đầu 0 hoặc +84), trả về tài khoản PENDING và tự sinh số tài khoản.
*   **Negative Validation Test Cases:** Spring Boot validation hoạt động đúng ở lớp DTO trước khi gọi vào Service. Mọi trường trống, SĐT chứa chữ, email sai cấu trúc, hoặc CCCD sai số lượng chữ số đều bị chặn và trả chi tiết lỗi cho Client.
*   **Boundary Test Cases:** Kiểm tra độ dài biên tối đa của Họ và Tên (100 ký tự đạt `@Size(max = 100)` và 101 ký tự bị chặn lỗi).
*   **Business Rule Test Cases:** Kiểm tra các ngoại lệ nghiệp vụ đụng độ dữ liệu trùng lặp trong Database (trùng phone, trùng email, trùng CCCD) được ném ra từ Service và đóng gói bởi Exception Handler thành cấu trúc ApiResponse đồng bộ.
