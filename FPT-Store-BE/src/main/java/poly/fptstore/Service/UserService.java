package poly.fptstore.Service;

import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.UserProfileReq;
import java.util.List;

public interface UserService {
    UserProfileReq getUserProfile(String username);
    void updateUserProfile(UserProfileReq req);

    // Thêm 2 hàm này cho Admin
    List<Account> getStaffAccounts();
    void updateAccountStatus(String username, boolean isActive);
}