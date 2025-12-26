package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    // 1. Thông tin định danh (để tạo Key)
    private String productId;
    private String storage;
    private String color;

    // 2. Thông tin hiển thị & Tính toán
    private String name;
    private String image;
    private Long price;     // Giá của phiên bản này
    private Integer quantity; // Số lượng khách mua

    // 3. Tổng tiền (Optional - có thể tính ở FE hoặc BE)
    // public Long getTotalPrice() {
    //     return price * quantity;
    // }
}