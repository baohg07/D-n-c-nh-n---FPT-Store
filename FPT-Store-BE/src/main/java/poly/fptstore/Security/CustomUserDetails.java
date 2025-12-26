package poly.fptstore.Security;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import poly.fptstore.Entity.UserResp;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class CustomUserDetails implements UserDetails {

    // --- CÁC FIELD CƠ BẢN ---
    private String username;
    private String password;
    private String role;     // VD: "R1", "R2", "STAFF"
    private boolean isActive;

    // --- LIST QUYỀN (Dành cho Staff) ---
    private List<String> permissions;

    // --- CÁI BALO CHỨA INFO (Customer/Staff) ---
    private UserResp userProfile;

    // --- CONSTRUCTOR ---
    public CustomUserDetails(String username, String password, String role, boolean isActive,
                             List<String> permissions, UserResp userProfile) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
        this.permissions = permissions;
        this.userProfile = userProfile;
    }

    // --- LOGIC GỘP ROLE VÀ PERMISSIONS CHO SPRING HIỂU ---
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 1. Tạo list quyền từ permissions (nếu có)
        List<SimpleGrantedAuthority> authorities = (permissions != null) ?
                permissions.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList())
                : new java.util.ArrayList<>();

        // 2. Thêm Role vào (Spring Security thường cần prefix ROLE_)
        // Nếu role trong DB của bạn là "R1", "R2" thì cứ để nguyên hoặc thêm prefix tùy ý
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.role));

        return authorities;
    }

    // --- CÁC HÀM BẮT BUỘC KHÁC ---
    @Override
    public boolean isEnabled() { return isActive; }
    @Override
    public boolean isAccountNonExpired() { return true; }
    @Override
    public boolean isAccountNonLocked() { return true; }
    @Override
    public boolean isCredentialsNonExpired() { return true; }
}