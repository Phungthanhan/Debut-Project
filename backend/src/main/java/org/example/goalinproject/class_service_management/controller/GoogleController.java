package org.example.goalinproject.class_service_management.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/google")
@RequiredArgsConstructor
public class GoogleController {
    private final GoogleMeetService googleOAuthService;

    // 1. Admin gọi API này để lấy link đăng nhập Google
    @GetMapping("/connect")
    public ApiResponse<String> connectGoogle() {
        try {
            // Lấy email người đang đăng nhập
            String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

            // Truyền email vào hàm này
            return ApiResponse.<String>builder()
                    .result(googleOAuthService.getAuthorizationUrl(currentEmail))
                    .build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 2. API Callback: Nhận 'code' và 'state' (chính là email)
    @GetMapping("/callback")
    @ResponseBody
    public String callback(
            @RequestParam("code") String code,
            @RequestParam(value = "state", required = false) String state,
            HttpServletResponse response
    ) {
        try {
            String emailUser = state;
            if (emailUser == null || emailUser.isEmpty()) {
                return "Lỗi: Không xác định được người dùng (Thiếu state).";
            }

            googleOAuthService.saveTokenFromCode(code, emailUser);

            return "<html>" +
                    "<head><title>Kết nối thành công</title></head>" +
                    "<body>" +
                    "<h3 style='text-align:center; font-family: sans-serif; color: #16a34a;'>Kết nối thành công! Đang đóng cửa sổ...</h3>" +
                    "<script>" +
                    "  try {" +
                    "      if (window.opener) {" +
                    "          window.opener.postMessage('GOOGLE_CONNECT_SUCCESS', '*');" +
                    "      } else {" +
                    "          alert('Không tìm thấy cửa sổ gốc. Vui lòng đóng cửa sổ này thủ công.');" +
                    "      }" +
                    "  } catch (err) { console.error(err); }" +
                    "  " +
                    "  setTimeout(function() {" +
                    "      window.open('','_self').close();" +
                    "  }, 1000);" +
                    "</script>" +
                    "</body>" +
                    "</html>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><h3 style='color:red;'>Lỗi kết nối: " + e.getMessage() + "</h3></body></html>";
        }
    }
}
