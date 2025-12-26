package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.Order;
import poly.fptstore.Entity.OrderRequest;
import poly.fptstore.Service.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class OrderController {

    private final OrderService orderService;

    // 1. ĐẶT HÀNG (CHECKOUT)
    // POST /api/order/checkout
    @PostMapping("/checkout")
    public ResponseEntity<?> placeOrder(@RequestBody OrderRequest request) {
        try {
            String orderId = orderService.placeOrder(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đặt hàng thành công!",
                    "orderId", orderId
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // 2. XEM LỊCH SỬ ĐƠN HÀNG
    // GET /api/order/history?username=baohg1
    @GetMapping("/history")
    public ResponseEntity<?> getMyOrders(@RequestParam String username) {
        List<Order> orders = orderService.getMyOrders(username);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", orders
        ));
    }
}