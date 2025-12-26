package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.UserResp;
import poly.fptstore.Security.CustomUserDetails;
import poly.fptstore.Service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class AuthController {

    private final AuthService authService; // Dùng cho Register
    private final AuthenticationManager authenticationManager; // Dùng cho Login

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            // 1. Kích hoạt quy trình xác thực chuẩn của Spring
            // Nó sẽ tự gọi UserDetailsServiceImpl -> loadUserByUsername
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(body.get("username"), body.get("password"))
            );

            // 2. Lưu vào Context (Quan trọng để các request sau được thông qua)
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 3. Lấy lại cục CustomUserDetails đã gói ở bước Service
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            // 4. Lấy cái Balo ra
            UserResp profileInfo = userDetails.getUserProfile();

            // 5. Trả về FE
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đăng nhập thành công",
                    "username", userDetails.getUsername(),
                    "role", userDetails.getRole(),
                    "permissions", userDetails.getPermissions() != null ? userDetails.getPermissions() : new String[]{},
                    "userInfo", profileInfo // FE sẽ nhận được cục JSON chứa fullname, phone, birthday...
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "success", false,
                    "message", "Sai tài khoản hoặc mật khẩu!"
            ));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Account acc) {
        try {
            authService.register(acc);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đăng ký thành công! Vui lòng đăng nhập."
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // POST /api/auth/create-staff
    @PostMapping("/create-staff")
    public ResponseEntity<?> createStaff(@RequestBody Account acc) {
        try {
            authService.createStaff(acc);
            return ResponseEntity.ok(Map.of("success", true, "message", "Tạo tài khoản nhân viên thành công!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}