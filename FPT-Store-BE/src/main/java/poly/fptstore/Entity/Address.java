package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {

    // Key của Firebase (VD: -Nka8s7d9f87sfd)
    // Khi gửi lên Firebase thì không gửi trường này (dùng logic code để xử lý)

    private String address_id;

    private String phone;         // SĐT liên hệ
    private String province;      // Tỉnh/Thành
    private String district;      // Quận/Huyện
    private String detail;        // Số nhà, tên đường
    private Boolean is_default;   // Có phải mặc định không?
}