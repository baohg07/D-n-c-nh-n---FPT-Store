package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.Address;
import poly.fptstore.Service.AddressService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class AddressController {

    private final AddressService addressService;

    // 1. Lấy danh sách địa chỉ của User
    // GET /api/address?username=baohg1
    @GetMapping("")
    public ResponseEntity<?> getAddresses(@RequestParam String username) {
        List<Address> list = addressService.getMyAddresses(username);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", list
        ));
    }

    // 2. Thêm địa chỉ mới
    // POST /api/address/add?username=baohg1
    @PostMapping("/add")
    public ResponseEntity<?> addAddress(
            @RequestParam String username,
            @RequestBody Address address
    ) {
        try {
            addressService.addAddress(username, address);
            return ResponseEntity.ok(Map.of("success", true, "message", "Thêm địa chỉ thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 3. Sửa địa chỉ
    // PUT /api/address/update?username=baohg1&id=-Nka...
    @PutMapping("/update")
    public ResponseEntity<?> updateAddress(
            @RequestParam String username,
            @RequestParam String id,
            @RequestBody Address address
    ) {
        try {
            addressService.updateAddress(username, id, address);
            return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 4. Xóa địa chỉ
    // DELETE /api/address/delete?username=baohg1&id=-Nka...
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteAddress(
            @RequestParam String username,
            @RequestParam String id
    ) {
        try {
            addressService.deleteAddress(username, id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa địa chỉ"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}