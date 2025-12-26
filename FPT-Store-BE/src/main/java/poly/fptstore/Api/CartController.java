package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.CartItem;
import poly.fptstore.Service.CartService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(
            @RequestParam String username, // Username của người đang đăng nhập
            @RequestBody CartItem cartItem // Dữ liệu sản phẩm gửi lên
    ) {
        try {
            cartService.addToCart(username, cartItem);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đã thêm vào giỏ hàng thành công!"
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Lỗi: " + e.getMessage()
            ));
        }
    }
    @GetMapping("")
    public ResponseEntity<?> getCart(@RequestParam String username) {
        List<CartItem> cartItems = cartService.getCart(username);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Lấy giỏ hàng thành công",
                "data", cartItems
        ));
    }

    // API CẬP NHẬT SỐ LƯỢNG
    @PutMapping("/update")
    public ResponseEntity<?> updateCart(
            @RequestParam String username,
            @RequestBody CartItem item // FE gửi lên: { productId, storage, color, quantity: MỚI }
    ) {
        try {
            // Service sẽ lo việc check Max 3 và Check tồn kho
            cartService.updateCartQuantity(username, item, item.getQuantity());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Cập nhật giỏ hàng thành công!"
            ));
        } catch (Exception e) {
            // Trả về lỗi 400 để FE hiện thông báo (VD: "Kho chỉ còn 2 sp")
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // API XÓA SẢN PHẨM
    @DeleteMapping("/remove")
    public ResponseEntity<?> removeFromCart(
            @RequestParam String username,
            @RequestParam String productId,
            @RequestParam String storage,
            @RequestParam String color
    ) {
        try {
            cartService.removeFromCart(username, productId, storage, color);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa sản phẩm"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}