package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Account {

    @JsonIgnore
    private String username;      // tự set bằng key trong Firebase

    private String password;      // bcrypt
    private String role_ID;
    private Boolean is_active;

    private Long created_at;
    private Long last_login_at;

    private String recovery_email;
}
