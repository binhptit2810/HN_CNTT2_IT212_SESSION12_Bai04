package com.abcbank.ekyc.service;

import com.abcbank.ekyc.dto.request.RegisterAccountRequest;
import com.abcbank.ekyc.dto.response.RegisterAccountResponse;
import com.abcbank.ekyc.entity.OnboardingSession;
import com.abcbank.ekyc.entity.TempCustomer;
import com.abcbank.ekyc.exception.CustomException;
import com.abcbank.ekyc.repository.OnboardingSessionRepository;
import com.abcbank.ekyc.repository.TempCustomerRepository;
import com.abcbank.ekyc.service.impl.OnboardingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Lớp kiểm thử đơn vị (Unit Test) cho dịch vụ OnboardingServiceImpl.
 * Sử dụng JUnit 5 kết hợp Mockito để cô lập tầng Repository và xác minh các luồng xử lý nghiệp vụ chính.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
public class OnboardingServiceTest {

    @Mock
    private OnboardingSessionRepository onboardingSessionRepository;

    @Mock
    private TempCustomerRepository tempCustomerRepository;

    @InjectMocks
    private OnboardingServiceImpl onboardingService;

    /**
     * Kịch bản 1: Đăng ký mở tài khoản thành công (Happy Path).
     * Xác minh thông tin đầu vào sạch, không trùng lặp, lưu dữ liệu thành công xuống DB
     * và trả về đúng thông tin tài khoản được cấp tự động với status PENDING.
     */
    @Test
    public void testRegisterAccount_Success() {
        // Chuẩn bị dữ liệu yêu cầu (Request DTO)
        RegisterAccountRequest request = RegisterAccountRequest.builder()
                .fullName("Nguyen Van An")
                .phone("0912345678")
                .email("vanan.nguyen@gmail.com")
                .citizenId("001204001234")
                .build();

        // Cấu hình mock cho các Repository trả về false (Không bị trùng lặp dữ liệu)
        when(onboardingSessionRepository.existsByPhoneNumber(request.getPhone())).thenReturn(false);
        when(onboardingSessionRepository.existsByEmail(request.getEmail())).thenReturn(false);
        
        // Mã hóa CCCD đầu vào để giả lập đầu vào Repository
        String encryptedCccd = Base64.getEncoder().encodeToString(request.getCitizenId().getBytes());
        when(tempCustomerRepository.existsByRawCccdNumber(encryptedCccd)).thenReturn(false);

        // Cấu hình mock cho hàm save
        when(onboardingSessionRepository.save(any(OnboardingSession.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(tempCustomerRepository.save(any(TempCustomer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Thực thi nghiệp vụ cần test
        RegisterAccountResponse response = onboardingService.registerAccount(request);

        // Xác minh kết quả trả về (Assertions)
        assertNotNull(response, "Response không được rỗng");
        assertEquals("PENDING", response.getStatus(), "Trạng thái mặc định phải là PENDING");
        assertNotNull(response.getAccountId(), "AccountId tự sinh không được null");
        assertTrue(response.getAccountId().startsWith("ACC-"), "AccountId phải bắt đầu bằng tiền tố ACC-");
        assertNotNull(response.getAccountNumber(), "AccountNumber tự sinh không được null");
        assertTrue(response.getAccountNumber().startsWith("99"), "AccountNumber phải bắt đầu bằng mã 99");

        // Xác minh xem Service có thực thi lưu dữ liệu qua repository đầy đủ không
        verify(onboardingSessionRepository, times(1)).save(any(OnboardingSession.class));
        verify(tempCustomerRepository, times(1)).save(any(TempCustomer.class));
    }

    /**
     * Kịch bản 2: Lỗi trùng Số điện thoại đăng ký.
     * Xác minh Service sẽ ngăn chặn xử lý và ném CustomException mã ERR_PHONE_EXIST.
     */
    @Test
    public void testRegisterAccount_DuplicatePhone_ThrowsCustomException() {
        // Chuẩn bị dữ liệu yêu cầu
        RegisterAccountRequest request = RegisterAccountRequest.builder()
                .fullName("Nguyen Van An")
                .phone("0912345678")
                .email("vanan.nguyen@gmail.com")
                .citizenId("001204001234")
                .build();

        // Cấu hình mock báo số điện thoại đã tồn tại
        when(onboardingSessionRepository.existsByPhoneNumber(request.getPhone())).thenReturn(true);

        // Kiểm tra xem Service có ném đúng Exception mong muốn hay không
        CustomException exception = assertThrows(CustomException.class, () -> {
            onboardingService.registerAccount(request);
        });

        // Xác minh nội dung lỗi
        assertEquals("ERR_PHONE_EXIST", exception.getErrorCode(), "Mã lỗi phải là ERR_PHONE_EXIST");
        assertEquals("Số điện thoại đã được đăng ký trên hệ thống", exception.getMessage());

        // Xác minh hệ thống dừng xử lý ngay và không gọi hàm lưu dữ liệu
        verify(onboardingSessionRepository, never()).save(any(OnboardingSession.class));
        verify(tempCustomerRepository, never()).save(any(TempCustomer.class));
    }

    /**
     * Kịch bản 3: Lỗi trùng Email đăng ký.
     * Xác minh Service ném CustomException mã ERR_EMAIL_EXIST.
     */
    @Test
    public void testRegisterAccount_DuplicateEmail_ThrowsCustomException() {
        // Chuẩn bị dữ liệu yêu cầu
        RegisterAccountRequest request = RegisterAccountRequest.builder()
                .fullName("Nguyen Van An")
                .phone("0912345678")
                .email("vanan.nguyen@gmail.com")
                .citizenId("001204001234")
                .build();

        // Cấu hình mock SĐT chưa trùng nhưng Email bị trùng
        when(onboardingSessionRepository.existsByPhoneNumber(request.getPhone())).thenReturn(false);
        when(onboardingSessionRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // Chạy kiểm tra ném ngoại lệ
        CustomException exception = assertThrows(CustomException.class, () -> {
            onboardingService.registerAccount(request);
        });

        // Xác minh nội dung lỗi
        assertEquals("ERR_EMAIL_EXIST", exception.getErrorCode(), "Mã lỗi phải là ERR_EMAIL_EXIST");
        assertEquals("Địa chỉ email đã được sử dụng trên hệ thống", exception.getMessage());

        // Xác minh không lưu dữ liệu
        verify(onboardingSessionRepository, never()).save(any(OnboardingSession.class));
        verify(tempCustomerRepository, never()).save(any(TempCustomer.class));
    }

    /**
     * Kịch bản 4: Lỗi trùng số Căn cước công dân (CCCD).
     * Xác minh Service ném CustomException mã ERR_CCCD_EXIST.
     */
    @Test
    public void testRegisterAccount_DuplicateCccd_ThrowsCustomException() {
        // Chuẩn bị dữ liệu yêu cầu
        RegisterAccountRequest request = RegisterAccountRequest.builder()
                .fullName("Nguyen Van An")
                .phone("0912345678")
                .email("vanan.nguyen@gmail.com")
                .citizenId("001204001234")
                .build();

        // Cấu hình mock SĐT và Email không trùng nhưng CCCD bị trùng
        when(onboardingSessionRepository.existsByPhoneNumber(request.getPhone())).thenReturn(false);
        when(onboardingSessionRepository.existsByEmail(request.getEmail())).thenReturn(false);

        String encryptedCccd = Base64.getEncoder().encodeToString(request.getCitizenId().getBytes());
        when(tempCustomerRepository.existsByRawCccdNumber(encryptedCccd)).thenReturn(true);

        // Chạy kiểm tra ném ngoại lệ
        CustomException exception = assertThrows(CustomException.class, () -> {
            onboardingService.registerAccount(request);
        });

        // Xác minh nội dung lỗi
        assertEquals("ERR_CCCD_EXIST", exception.getErrorCode(), "Mã lỗi phải là ERR_CCCD_EXIST");
        assertEquals("Số Căn cước công dân đã được đăng ký tài khoản trước đây", exception.getMessage());

        // Xác minh không lưu dữ liệu
        verify(onboardingSessionRepository, never()).save(any(OnboardingSession.class));
        verify(tempCustomerRepository, never()).save(any(TempCustomer.class));
    }
}
