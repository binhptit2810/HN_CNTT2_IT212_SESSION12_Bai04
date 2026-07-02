package com.abcbank.ekyc.controller;

import com.abcbank.ekyc.dto.request.RegisterAccountRequest;
import com.abcbank.ekyc.dto.response.RegisterAccountResponse;
import com.abcbank.ekyc.service.OnboardingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Lớp kiểm thử đơn vị (Unit Test) cho tầng điều hướng OnboardingController.
 * Sử dụng WebMvcTest kết hợp MockMvc để mô phỏng gọi API thực tế và xác minh
 * cơ chế Validation đầu vào và định dạng phản hồi chuẩn hóa.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@WebMvcTest(OnboardingController.class)
public class OnboardingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OnboardingService onboardingService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Kịch bản 1: Gửi yêu cầu đăng ký hợp lệ.
     * Xác minh Controller tiếp nhận thành công, gọi sang Service, trả về HttpStatus 201 Created
     * và dữ liệu bọc ngoài bằng cấu trúc ApiResponse chuẩn hóa.
     */
    @Test
    public void testRegisterAccount_ValidRequest_Returns201Created() throws Exception {
        // Chuẩn bị DTO Request hợp lệ
        RegisterAccountRequest request = RegisterAccountRequest.builder()
                .fullName("Nguyen Van An")
                .phone("0912345678")
                .email("vanan.nguyen@gmail.com")
                .citizenId("001204001234")
                .build();

        // Chuẩn bị DTO Response mock trả về từ Service
        RegisterAccountResponse mockResponse = RegisterAccountResponse.builder()
                .accountId("ACC-C48D2A1F")
                .accountNumber("9934158902")
                .status("PENDING")
                .build();

        // Cấu hình Mock cho Service
        when(onboardingService.registerAccount(any(RegisterAccountRequest.class))).thenReturn(mockResponse);

        // Thực hiện cuộc gọi giả lập POST /api/accounts/register
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()) // Xác minh HttpStatus trả về là 201
                .andExpect(jsonPath("$.status").value(201)) // Xác minh mã status của ApiResponse
                .andExpect(jsonPath("$.message").value("Khởi tạo đăng ký tài khoản thành công."))
                .andExpect(jsonPath("$.data.accountId").value("ACC-C48D2A1F"))
                .andExpect(jsonPath("$.data.accountNumber").value("9934158902"))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    /**
     * Kịch bản 2: Gửi yêu cầu sai định dạng dữ liệu (Validation Failed).
     * Xác minh Spring Validation chặn trước khi vào Service, trả về HTTP 400 Bad Request
     * và danh sách chi tiết lỗi cho từng trường sai phạm qua ApiResponse.
     */
    @Test
    public void testRegisterAccount_InvalidRequest_Returns400BadRequest() throws Exception {
        // Chuẩn bị DTO Request không hợp lệ (Trống tên, SĐT sai regex, Email sai cấu trúc, CCCD thiếu chữ số)
        RegisterAccountRequest request = RegisterAccountRequest.builder()
                .fullName("") // Lỗi trống tên
                .phone("12345") // Lỗi sai regex SĐT
                .email("sai-email") // Lỗi sai cấu trúc email
                .citizenId("0012") // Lỗi CCCD không đủ 12 số
                .build();

        // Thực hiện cuộc gọi giả lập API và kiểm tra lỗi validation trả về
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()) // Xác minh HttpStatus trả về là 400
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Dữ liệu yêu cầu không hợp lệ"))
                .andExpect(jsonPath("$.data.fullName").value("Họ và tên bắt buộc phải nhập"))
                .andExpect(jsonPath("$.data.phone").value("Số điện thoại di động không đúng định dạng viễn thông Việt Nam"))
                .andExpect(jsonPath("$.data.email").value("Địa chỉ email không đúng định dạng chuẩn (ví dụ: example@abcbank.com)"))
                .andExpect(jsonPath("$.data.citizenId").value("Số Căn cước công dân bắt buộc phải đúng định dạng 12 chữ số"))
                .andExpect(jsonPath("$.data.errorCode").value("ERR_VALIDATION_FAILED"));
    }
}
