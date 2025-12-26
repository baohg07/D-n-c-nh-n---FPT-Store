package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {

    @JsonIgnore
    private String product_ID;

    private String name;
    private String categories_ID;
    private String description;
    private String thumbnail;
    private Boolean is_active;
    private Boolean is_featured;

    // Thông tin để lọc
    private long price;

    // --- CÁC OBJECT LỒNG NHAU ---

    // 1. Thông số kỹ thuật của sản phẩm (Object đơn)
    private ProductSpecs specs;

    // 2. Các tùy chọn (List Object)
    private List<ProductOption> options;

    // 3. Album ảnh (List String đơn giản)
    private List<String> gallery;
}
