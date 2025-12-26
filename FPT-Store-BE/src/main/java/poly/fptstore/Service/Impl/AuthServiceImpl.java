package poly.fptstore.Service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.Customer;
import poly.fptstore.Entity.Staff;
import poly.fptstore.Repository.FireBaseAccountRepository;
import poly.fptstore.Service.AuthService;

import java.util.ArrayList; // <--- Đừng quên import cái này
import java.util.List;      // <--- Đừng quên import cái này

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final FireBaseAccountRepository accountRepo;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Account register(Account acc) {
        // ... (Giữ nguyên logic đăng ký User)
        if (accountRepo.existsByUsername(acc.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }
        if (!acc.getPassword().matches("^(?=.*[A-Z])(?=.*\\d).{6,10}$")) {
            throw new RuntimeException("Mật khẩu phải 6–10 ký tự, chứa ít nhất 1 chữ hoa và 1 số");
        }
        if (!acc.getRecovery_email().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
            throw new RuntimeException("Email không hợp lệ");
        }

        acc.setPassword(passwordEncoder.encode(acc.getPassword()));
        acc.setRole_ID("R1");
        acc.setIs_active(true);
        acc.setCreated_at(System.currentTimeMillis());
        acc.setLast_login_at(0L);

        accountRepo.register(acc);

        Customer newCustomer = new Customer();
        newCustomer.setUsername(acc.getUsername());
        newCustomer.setFullname(acc.getUsername());
        newCustomer.setGender("Khác");
        newCustomer.setBirthday(System.currentTimeMillis());

        accountRepo.createCustomer(newCustomer);

        return acc;
    }

    @Override
    public Customer getCustomer(String username) {
        return accountRepo.findByUsernameCustomer(username);
    }

    // --- HÀM TẠO STAFF (ĐÃ SỬA GỌN) ---
    @Override
    public Account createStaff(Account acc) {
        // 1. Validate
        if (accountRepo.existsByUsername(acc.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }

        // 2. Tạo Account
        acc.setPassword(passwordEncoder.encode(acc.getPassword()));
        acc.setRole_ID("R3"); // R3 = Nhân viên
        acc.setIs_active(true);
        acc.setCreated_at(System.currentTimeMillis());

        accountRepo.register(acc);

        // 3. Tạo Staff Info
        Staff newStaff = new Staff();
        newStaff.setUsername(acc.getUsername());
        newStaff.setFullname("Nhân viên " + acc.getUsername());
        newStaff.setPhone("");
        newStaff.setGender("unknown");

        // --- CẤP QUYỀN (Đơn giản 3 quyền như ảnh DB) ---
        List<String> permissions = new ArrayList<>();
        permissions.add("PRODUCT_CREATE");
        permissions.add("BANNER_EDIT");
        permissions.add("ORDER_VIEW");

        // Gán vào object (Đảm bảo Class Staff đã có field List<String> permissions)
        newStaff.setPermissions(permissions);

        // 4. Lưu xuống Firebase
        accountRepo.createStaff(newStaff);

        return acc;
    }
}