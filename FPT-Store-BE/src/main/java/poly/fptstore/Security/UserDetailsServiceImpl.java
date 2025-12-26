package poly.fptstore.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.Customer;
import poly.fptstore.Entity.Staff;
import poly.fptstore.Entity.UserResp;
import poly.fptstore.Repository.FireBaseAccountRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private FireBaseAccountRepository accountRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            // 1. LẤY ACCOUNT (Query 1)
            Account account = accountRepo.findByUsername(username);
            if (account == null) {
                throw new UsernameNotFoundException("User not found: " + username);
            }

            // 2. CHUẨN BỊ DỮ LIỆU
            List<String> permissions = new ArrayList<>();
            UserResp userProfile = new UserResp();

            // Set thông tin chung từ Account
            userProfile.setUsername(account.getUsername());
            userProfile.setEmail(account.getRecovery_email());

            // 3. PHÂN LOẠI VÀ LẤY CHI TIẾT (Query 2)
            String role = account.getRole_ID(); // VD: "R1" là Customer, "R2" là Staff

            // --- TRƯỜNG HỢP LÀ STAFF ---
            if ("R2".equals(role) || "STAFF".equalsIgnoreCase(role)) {
                Staff staff = accountRepo.findByUsernameStaff(username);
                if (staff != null) {
                    // Lấy Permission
                    permissions = staff.getPermissions();

                    // Nhét vào Balo
                    userProfile.setFullName(staff.getFullname());
                    userProfile.setPhone(staff.getPhone());
                    userProfile.setGender(staff.getGender());
                    // Staff không có birthday trong ảnh bạn gửi nên để null
                }
            }
            // --- TRƯỜNG HỢP LÀ CUSTOMER ---
            else if ("R1".equals(role) || "CUSTOMER".equalsIgnoreCase(role)) {
                Customer customer = accountRepo.findByUsernameCustomer(username);
                if (customer != null) {
                    // Nhét vào Balo
                    userProfile.setFullName(customer.getFullname());
                    userProfile.setBirthday(customer.getBirthday());
                    userProfile.setGender(customer.getGender());
                    // Customer không có phone trong ảnh bạn gửi nên để null
                }
            }

            // 4. TRẢ VỀ CUSTOM USER DETAILS ĐÃ GÓI GÉM ĐẦY ĐỦ
            return new CustomUserDetails(
                    account.getUsername(),
                    account.getPassword(),
                    role,
                    account.getIs_active() != null && account.getIs_active(), // Check null safe
                    permissions,
                    userProfile // <--- Balo info nằm ở đây
            );

        } catch (Exception e) {
            e.printStackTrace();
            throw new UsernameNotFoundException("Error retrieving user", e);
        }
    }
}