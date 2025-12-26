package poly.fptstore.Entity;

import lombok.Data;

@Data
public class OrderRequest {
    private String username;
    private Address shippingAddress; // Đối tượng địa chỉ khách chọn
    private String paymentMethod;    // "COD" hoặc "VNPAY"
    private String note;             // Ghi chú (nếu có)
}