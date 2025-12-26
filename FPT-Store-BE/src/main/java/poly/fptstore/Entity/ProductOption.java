package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductOption {
    private String storage; // VD: 256GB

    // Một bộ nhớ có nhiều màu sắc (variants)
    private List<ProductVariant> variants;
}