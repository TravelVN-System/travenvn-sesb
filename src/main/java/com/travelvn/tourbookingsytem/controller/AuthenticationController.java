package com.travelvn.tourbookingsytem.controller;

import com.mysql.cj.log.Log;
import com.nimbusds.jose.JOSEException;
import com.travelvn.tourbookingsytem.config.JwtAuthenticationFilter;
import com.travelvn.tourbookingsytem.dto.request.*;
import com.travelvn.tourbookingsytem.dto.response.ApiResponse;
import com.travelvn.tourbookingsytem.dto.response.AuthenticationResponse;
import com.travelvn.tourbookingsytem.dto.response.IntrospectResponse;
import com.travelvn.tourbookingsytem.dto.response.OAuthResponse;
import com.travelvn.tourbookingsytem.service.AuthenticationService;
import com.travelvn.tourbookingsytem.service.UserAccountService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;

import static com.travelvn.tourbookingsytem.config.JwtAuthenticationFilter.extractTokenFromCookie;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    AuthenticationService authenticationService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * API đăng nhập
     *
     * @param userAccountRequest Tài khoản đăng nhập
     * @return Kết quả đăng nhập có chứa token
     */
//    @PreAuthorize("isAuthenticated()")
    @PostMapping("/tokenapp")
    public ApiResponse<AuthenticationResponse> authenticateApp(@RequestBody UserAccountRequest userAccountRequest) {

        AuthenticationResponse authenticationResponse = authenticationService.authenticate(userAccountRequest);

        return ApiResponse.<AuthenticationResponse>builder()
                .result(authenticationResponse)
                .build();
    }

    /**
     * API đăng nhập
     *
     * @param userAccountRequest Tài khoản đăng nhập
     * @return Kết quả đăng nhập có chứa token
     */
    @PostMapping("/token")
    public ApiResponse<AuthenticationResponse> authenticate(@RequestBody UserAccountRequest userAccountRequest, HttpServletResponse response) {

        AuthenticationResponse authenticationResponse = authenticationService.authenticate(userAccountRequest);

        // Lấy token được tạo sau khi kiểm tra username & password
        String jwtToken = authenticationResponse.getToken();

        //log.info("JWT token: " + jwtToken);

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

        /*
        Cookie access = new Cookie("access_token", accessToken);
        access.setHttpOnly(true);
        access.setSecure(true);
        access.setPath("/");
        access.setMaxAge(15 * 60);

        Cookie refresh = new Cookie("refresh_token", refreshToken);
        refresh.setHttpOnly(true);
        refresh.setSecure(true);
        refresh.setPath("/");
        refresh.setMaxAge(7 * 24 * 60 * 60);

        response.addCookie(access);
        response.addCookie(refresh);
         */

        authenticationResponse.setToken("");//Đã lưu token vào cookie thì không trả token về
        authenticationResponse.setRefreshToken("");

        return ApiResponse.<AuthenticationResponse>builder()
                .result(authenticationResponse)
                .build();
    }

    /**
     * API xác nhận token có hợp lệ
     *
     * @param introspectRequest
     * @return
     */
//    @PostMapping("/introspect")
//    public ApiResponse<IntrospectResponse> authenticate(@RequestBody IntrospectRequest introspectRequest)
//            throws ParseException, JOSEException {
//
//        /*
//        //Lấy nội dung trong authen
//        var authentication = SecurityContextHolder.getContext().getAuthentication();
//
//        log.info("Username: {}", authentication.getName());
//        //getAuthorities() trả về danh sách các quyền
//        authentication.getAuthorities().forEach(grantedAuthority -> log.info("GrantedAuthority: {}", grantedAuthority));
//        */
//
//        return ApiResponse.<IntrospectResponse>builder()
//                .result(authenticationService.introspect(introspectRequest))
//                .build();
//    }

    /**
     * Kiểm tra token có hợp lệ không (Xử lý việc chuyển giữa các trang web)
     *
     * @param request  Token
     * @param response Dùng Setcookie
     * @return
     * @throws ParseException
     * @throws JOSEException
     */
    @PostMapping("/introspect")
    public ApiResponse<IntrospectResponse> introspect(HttpServletRequest request, HttpServletResponse response)
            throws ParseException, JOSEException {

        log.info("INTROSPECT CONTROLLER");

        String token = jwtAuthenticationFilter.resolve(request);

        //Nếu không nhận được token nào => token không hợp lệ
        if (token == null)
            return ApiResponse.<IntrospectResponse>builder()
                    .result(IntrospectResponse
                            .builder()
                            .valid(false)
                            .build())
                    .build();

        //Nếu có token => Kiểm tra token và trả về kết quả
        IntrospectResponse introspectResponse = authenticationService.introspect(IntrospectRequest.builder()
                .token(token)
                .build());
        boolean rs = introspectResponse.isValid();
        if (!rs) {
            ResponseCookie cookie = ResponseCookie.from("token", "")
                    .httpOnly(true)
                    .secure(true) //Dùng http
                    .sameSite("None")
                    .path("/")
                    .maxAge(0) // Xóa cookie
                    .domain("")
                    .build();
        }
        return ApiResponse.<IntrospectResponse>builder()
                .result(introspectResponse)
                .build();
    }

    /**
     * API đăng xuất
     * <p>
     * Token của người dùng
     *
     * @return
     */
//    @PostMapping("/logout")
//    public ApiResponse<Void> logout(@RequestBody LogoutRequest token, HttpServletResponse response)
//                    throws ParseException, JOSEException {
//        authenticationService.logOut(token);
//
//        ResponseCookie cookie = ResponseCookie.from("token", "")
//                .httpOnly(true)
//                .secure(true)
//                .sameSite("Strict")
//                .path("/")
//                .maxAge(0) // Xóa cookie
//                .build();
//
//        response.addHeader("Set-Cookie", cookie.toString()); // Cần HttpServletResponse để xóa cookie
//        return ApiResponse.<Void>builder().build();
//    }

//    @PreAuthorize("hasAnyRole('CUSTOMER','TOURGUIDE','TOUROPERATOR','ADMINISTRATOR')")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request, HttpServletResponse response)
            throws ParseException, JOSEException {

//        log.info("Received logout request...");

        // Log toàn bộ headers
        Collections.list(request.getHeaderNames()).forEach(header ->
                log.info("{}: {}", header, request.getHeader(header))
        );

        // Log toàn bộ cookie
//        if (request.getCookies() != null) {
//            for (Cookie cookie : request.getCookies()) {
//                log.info("Cookie received: {} = {}", cookie.getName(), cookie.getValue());
//            }
//        } else {
//            log.info("No cookies received.");
//        }

//        extractTokenFromCookie(request);
        String token = jwtAuthenticationFilter.resolve(request);

//        log.info("Token trước logout: {}",token);
//        if(token==null)
//            return ApiResponse.<Void>builder().build();
//
//        log.info("Token không null");

        LogoutRequest logoutRequest = new LogoutRequest(token);
        authenticationService.logOut(logoutRequest);

        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(true) //Dùng http
                .sameSite("None")
                .path("/")
                .maxAge(0) // Xóa cookie
                .domain("")
                .build();
        ResponseCookie cookie2 = ResponseCookie.from("refresh-token", "")
                .httpOnly(true)
                .secure(true) //Dùng http
                .sameSite("None")
                .path("/")
                .maxAge(0) // Xóa cookie
                .domain("")
                .build();

        response.addHeader("Set-Cookie", cookie.toString()); // Cần HttpServletResponse để xóa cookie
        response.addHeader("Set-Cookie", cookie2.toString()); // Cần HttpServletResponse để xóa cookie

        return ApiResponse.<Void>builder().build();
    }

    /**
     * Log out khỏi app
     *
     * @param request
     * @param response
     * @return
     * @throws ParseException
     * @throws JOSEException
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logoutapp")
    public ApiResponse<Void> logoutapp(HttpServletRequest request, HttpServletResponse response)
            throws ParseException, JOSEException {

        String token = jwtAuthenticationFilter.resolve(request);

        LogoutRequest logoutRequest = new LogoutRequest(token);
        authenticationService.logOut(logoutRequest);

        return ApiResponse.<Void>builder().build();
    }

    /**
     * Api refresh token ở app mobile
     *
     * @return
     * @throws JOSEException
     * @throws ParseException
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/refreshapp")
    public ApiResponse<AuthenticationResponse> authenticate()
            throws JOSEException, ParseException {
        return ApiResponse.<AuthenticationResponse>builder()
                .result(authenticationService.refreshToken())
                .build();
    }

    /**
     * Api refresh token ở web
     *
     * @param request token
     * @return
     * @throws JOSEException
     * @throws ParseException
     */
    @PostMapping("/refresh")
    public ApiResponse<AuthenticationResponse> authenticate(HttpServletRequest request, HttpServletResponse response)
            throws JOSEException, ParseException {

//        String token = jwtAuthenticationFilter.resolve(request);
        String refreshToken = "";

        // Kiểm tra cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
           refreshToken = Arrays.stream(cookies)
                    .filter(cookie -> "refresh-token".equals(cookie.getName()))
                    .findFirst()
                    .map(Cookie::getValue)
                    .orElse(null);
        }

        //Gọi hàm refresh token request
        AuthenticationResponse authenticationResponse = authenticationService.refreshToken(refreshToken);

//        // Lấy token được tạo sau khi kiểm tra username & password
//        String jwtToken = authenticationResponse.getToken();
//
//        log.info("JWT token: " + jwtToken);

        // Tạo HttpOnly Cookie
        ResponseCookie cookie = ResponseCookie.from("token", authenticationResponse.getToken())
                .httpOnly(true)   // Chặn truy cập từ JavaScript (chống XSS)
                .secure(true)     // Chỉ gửi qua HTTPS (tắt nếu đang test localhost)
                .sameSite("None")  // Chống CSRF (Chỉ gửi request từ cùng domain)
                .path("/")        // Cookie áp dụng cho toàn bộ trang
                .maxAge(Duration.ofDays(7))  // Token có hiệu lực trong 7 ngày
                .domain("")
                .build();

        // Set Cookie vào Response Header
        response.addHeader("Set-Cookie", cookie.toString());

        authenticationResponse.setToken("");//Đã lưu token vào cookie thì không trả token về
        authenticationResponse.setRefreshToken("");

        return ApiResponse.<AuthenticationResponse>builder()
                .result(authenticationResponse)
                .build();
    }

    //oauth2
//    @PostMapping("/outbound/authentication")
//    public ApiResponse<OAuthResponse> outboundAuthentication(
//            @RequestParam("code") String code
//    ) {
//        var result = authenticationService.outboundAuthenticate(code);
//        return ApiResponse.<OAuthResponse>builder()
//                .result(result)
//                .build();
//    }

    @PostMapping("/outbound/authentication")
    public ApiResponse<OAuthResponse> outboundAuthentication(
            @RequestBody OAuthRequest oAuthRequest, HttpServletResponse response
            ) {
        var result = authenticationService.outboundAuthenticate(oAuthRequest.code());

        // Tạo HttpOnly Cookie
        ResponseCookie cookie = ResponseCookie.from("token", result.getToken())
                .httpOnly(true)   // Chặn truy cập từ JavaScript (chống XSS)
                .secure(true)     // Chỉ gửi qua HTTPS (tắt nếu đang test localhost)
                .sameSite("None")  // Chống CSRF (Chỉ gửi request từ cùng domain)
                .path("/")        // Cookie áp dụng cho toàn bộ trang
                .maxAge(Duration.ofDays(7))  // Token có hiệu lực trong 7 ngày
                .domain("")
                .build();
        // Tạo HttpOnly Cookie
        ResponseCookie cookie2 = ResponseCookie.from("refresh-token", result.getRefreshToken())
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

        result.setToken("");//Đã lưu token vào cookie thì không trả token về
        result.setRefreshToken("");

        return ApiResponse.<OAuthResponse>builder()
                .result(result)
                .build();
    }
}
