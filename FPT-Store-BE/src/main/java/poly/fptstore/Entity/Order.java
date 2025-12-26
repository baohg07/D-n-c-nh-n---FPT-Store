package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {

    @JsonIgnore
    private String orderId; // Key Firebase

    private String username;
    private Long createdAt; // Ngày tạo
    private String status;  // PENDING, COMPLETED...
    private String paymentMethod; // COD, VNPAY
    private Long totalAmount;

    // Lưu object con lồng nhau
    private Address shippingAddress;
    private List<CartItem> orderItems;
}