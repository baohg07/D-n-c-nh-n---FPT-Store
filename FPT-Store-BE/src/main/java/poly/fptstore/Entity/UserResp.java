package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResp {
    private String username;
    private String fullName;
    private Long birthday; // Customer có cái này
    private String phone;  // Staff có cái này
    private String gender; // Cả 2 đều có
    private String email;  // Lấy từ Account (recovery_email)
}