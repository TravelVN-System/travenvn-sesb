package com.travelvn.tourbookingsytem.controller;

import com.travelvn.tourbookingsytem.dto.request.UserAccountRequest;
import com.travelvn.tourbookingsytem.dto.request.lite.CustomerProviderRequest;
import com.travelvn.tourbookingsytem.dto.request.useraccount.ChangePwdRequest;
import com.travelvn.tourbookingsytem.dto.request.useraccount.PasswordCreationRequest;
import com.travelvn.tourbookingsytem.dto.response.ApiResponse;
import com.travelvn.tourbookingsytem.dto.response.AuthenticationResponse;
import com.travelvn.tourbookingsytem.dto.response.UserAccountResponse;
import com.travelvn.tourbookingsytem.service.AuthenticationService;
import com.travelvn.tourbookingsytem.service.UserAccountService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@Slf4j
@RequiredArgsConstructor
@RestController
public class UserAccountController {
    private final UserAccountService userAccountService;
    private final AuthenticationService authenticationService;

    /**
     * Đăng ký tài khoản (Tạo tài khoản)
     *
     * @param userAccountRequest Tài khoản đăng ký
     * @return API kết quả đăng ký tài khoản
     */
    //Ví dụ phân quyền theo method: Kiểm tra quyền trước
    //@PostAuthorize(...): Kiểm tả quyền sau khi phương thức được gọi chạy xong
    //Ứng dụng postauth.. : cho phép đọc thông tin của mình: "returnObject.username == authentication.name"
//    @PreAuthorize("hasRole('CUSTOMER')")
//    @PostMapping("/register")
//    public ApiResponse<Boolean> register(@RequestBody @Valid UserAccountRequest userAccountRequest) {
//        ApiResponse<Boolean> apiResponse = new ApiResponse<>();
//
//        apiResponse.setResult(userAccountService.addUserAccount(userAccountRequest));
//
//        return apiResponse;
//    }

    /**
     * API Đăng ký tài khoản
     *
     * @param userAccountRequest yêu cầu đăng ký
     * @return token
     */
    @PostMapping("/register")
    public ApiResponse<AuthenticationResponse> register(@RequestBody @Valid UserAccountRequest userAccountRequest, HttpServletResponse response) {
//        log.info("UserAccountRequest : {}", userAccountRequest);
//        log.info("Before");
        userAccountService.addUserAccount(userAccountRequest);

//        log.info("After");

        AuthenticationResponse authenticationResponse = authenticationService.authenticate(userAccountRequest);
        // Lấy token được tạo sau khi kiểm tra username & password
        String jwtToken = authenticationResponse.getToken();

        // Tạo HttpOnly Cookie
        ResponseCookie cookie = ResponseCookie.from("token", jwtToken)
                .httpOnly(true)   // Chặn truy cập từ JavaScript (chống XSS)
                .secure(true)     // Chỉ gửi qua HTTPS (tắt nếu đang test localhost)
                .sameSite("None")  // Chống CSRF (Chỉ gửi request từ cùng domain)
                .path("/")        // Cookie áp dụng cho toàn bộ trang
                .maxAge(Duration.ofDays(7))  // Token có hiệu lực trong 7 ngày
                .domain("")
                .build();
        ResponseCookie cookie2 = ResponseCookie.from("refresh-token", authenticationResponse.getRefreshToken())
                .httpOnly(true)   // Chặn truy cập từ JavaScript (chống XSS)
                .secure(true)     // Chỉ gửi qua HTTPS (tắt nếu đang test localhost)
                .sameSite("None")  // Chống CSRF (Chỉ gửi request từ cùng domain)
                .path("/")        // Cookie áp dụng cho toàn bộ trang
                .maxAge(Duration.ofDays(7))  // Token có hiệu lực trong 7 ngày
                .domain("")
                .build();

        // Set Cookie vào Response Header
        response.addHeader("Set-Cookie", cookie.toString());
        response.addHeader("Set-Cookie", cookie2.toString());

        //Xóa token đi
        authenticationResponse.setToken("");
        authenticationResponse.setRefreshToken("");

        return ApiResponse.<AuthenticationResponse>builder()
                .result(authenticationResponse)
                .build();
    }

    /**
     * API Đăng ký tài khoản app
     *
     * @param userAccountRequest yêu cầu đăng ký
     * @return token
     */
    @PostMapping("/registerapp")
    public ApiResponse<AuthenticationResponse> registerapp(@RequestBody @Valid UserAccountRequest userAccountRequest, HttpServletResponse response) {
        userAccountService.addUserAccount(userAccountRequest);

//        log.info("After");

        AuthenticationResponse authenticationResponse = authenticationService.authenticate(userAccountRequest);

        return ApiResponse.<AuthenticationResponse>builder()
                .result(authenticationResponse)
                .build();
    }

    /** TEMPT NOT USED
     * API lấy thông tin của mình
     *
     * @return API thông tin của mình
     */
    @GetMapping("/myInfo")
    public ApiResponse<UserAccountResponse> getMyInfo() {
        return ApiResponse.<UserAccountResponse>builder()
                .result(userAccountService.getMyInfo())
                .build();
    }

    /**
     * API đổi mật khẩu
     * @param changePwdRequest Yêu cầu đổi mật khẩu
     * @return Kết quả đổi mật khẩu
     */
    @PutMapping("/changePwd")
    public ApiResponse<Boolean> changePwd(@Valid @RequestBody ChangePwdRequest changePwdRequest){
        return ApiResponse.<Boolean>builder()
                .result(userAccountService.changePwd(changePwdRequest))
                .build();
    }

    @PostMapping("/create-password")
    ApiResponse<Boolean> createPassword(@RequestBody @Valid PasswordCreationRequest passwordCreationRequest) {
        return ApiResponse.<Boolean>builder()
                .result(userAccountService.createPassword(passwordCreationRequest))
                .build();
    }

    @PutMapping("/provide-info")
    ApiResponse<Boolean> provideInfo(@RequestBody @Valid CustomerProviderRequest providerRequest) {
        return ApiResponse.<Boolean>builder()
                .result(userAccountService.provideInfo(providerRequest))
                .build();
    }

}
