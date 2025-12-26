package poly.fptstore.Api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.fptstore.Entity.Product;
import poly.fptstore.Repository.FireBaseProductRepository;
import poly.fptstore.Service.ProductService;

import java.util.Map;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173")
public class ProductController {

    // Inject Service cho các tác vụ đọc (Read)
    private final ProductService productService;

    // Inject Repository cho các tác vụ ghi (Write) - Để sửa lỗi của bạn
    private final FireBaseProductRepository productRepo;

    // 1. Featured Products
    @GetMapping("/featured_products")
    public ResponseEntity<?> getFeaturedProducts() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Thành công",
                "data", productService.getFeaturedProducts()
        ));
    }

    // 2. Category Products
    @GetMapping("/category_products")
    public ResponseEntity<?> getCategoryProducts(@RequestParam String category) {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Thành công",
                "data", productService.getCategoryProducts(category)
        ));
    }

    // 3. All Products
    @GetMapping("/all_products")
    public ResponseEntity<?> getAllProducts() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Thành công",
                "data", productService.getProducts()
        ));
    }

    // 4. Product Detail
    @GetMapping("/detail")
    public ResponseEntity<?> getProductDetail(@RequestParam String id) {
        Product p = productService.getProductDetail(id);

        if (p == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Không tìm thấy sản phẩm"));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Lấy chi tiết thành công",
                "data", p
        ));
    }

    // 5. Save Product (Create / Update)
    @PostMapping("/save")
    public ResponseEntity<?> saveProduct(@RequestBody Product product) {
        try {
            productRepo.save(product);
            return ResponseEntity.ok(Map.of("success", true, "message", "Lưu sản phẩm thành công!"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 6. Delete Product
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteProduct(@RequestParam String id) {
        try {
            productRepo.delete(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa sản phẩm"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}