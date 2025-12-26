package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductVariant {

    private String color;
    private String hex_code; // Mã màu (#000000)
    private Long price;      // Giá riêng của màu này
    private Integer stock;   // Tồn kho riêng
    private String image;    // Ảnh riêng của màu này

}