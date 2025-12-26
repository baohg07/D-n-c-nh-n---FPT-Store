package poly.fptstore.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Spring sẽ tự động tìm và sử dụng UserDetailsService bean (UserDetailsServiceImpl)
    // và PasswordEncoder bean để tạo DaoAuthenticationProvider

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. BEAN QUAN TRỌNG: Tạo AuthenticationManager để AuthController dùng
    // (Thêm cái này sẽ hết lỗi đỏ bên AuthController)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll() // Cho phép Login/Register
                        // .requestMatchers("/api/admin/**").hasRole("ADMIN") // Ví dụ phân quyền sau này
                        .anyRequest().permitAll() // Hiện tại bạn đang để public hết để test
                )
                // Spring sẽ tự động tạo DaoAuthenticationProvider khi có UserDetailsService và PasswordEncoder beans
                .httpBasic(customizer -> customizer.disable())
                .formLogin(form -> form.disable());

        return http.build();
    }
}