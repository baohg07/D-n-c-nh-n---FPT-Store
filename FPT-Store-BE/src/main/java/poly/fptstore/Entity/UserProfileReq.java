package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileReq {
    private String username;
    private String email;      // Lấy từ Accounts
    private String fullname;   // Lấy từ Customers
    private String gender;     // "Nam", "Nu", "Khac"
    private Long birthday;     // Lưu timestamp (miliseconds)
}