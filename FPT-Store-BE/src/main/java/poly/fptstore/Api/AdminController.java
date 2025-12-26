package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.Account;
import poly.fptstore.Service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class AdminController {

    private final UserService userService;

    // 1. Lấy danh sách nhân viên
    // URL: GET /api/admin/staffs
    @GetMapping("/staffs")
    public ResponseEntity<?> getStaffs() {
        List<Account> staffs = userService.getStaffAccounts();
        return ResponseEntity.ok(Map.of("success", true, "data", staffs));
    }

    // 2. Cập nhật trạng thái (Khóa/Mở khóa)
    // URL: PUT /api/admin/staff-status?username=nv1&status=false
    @PutMapping("/staff-status")
    public ResponseEntity<?> updateStaffStatus(
            @RequestParam String username,
            @RequestParam boolean status
    ) {
        try {
            userService.updateAccountStatus(username, status);
            return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật trạng thái thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}