package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.UserProfileReq;
import poly.fptstore.Service.UserService;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class UserController {

    // SỬA: Gọi Service thay vì Repository
    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestParam String username) {
        // Gọi qua Service
        UserProfileReq profile = userService.getUserProfile(username);
        return ResponseEntity.ok(Map.of("success", true, "data", profile));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody UserProfileReq req) {
        try {
            // Gọi qua Service
            userService.updateUserProfile(req);
            return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}