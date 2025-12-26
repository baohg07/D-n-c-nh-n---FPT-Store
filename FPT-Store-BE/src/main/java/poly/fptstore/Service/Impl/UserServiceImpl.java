package poly.fptstore.Service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.UserProfileReq;
import poly.fptstore.Repository.FireBaseAccountRepository;
import poly.fptstore.Service.UserService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final FireBaseAccountRepository accountRepo;

    @Override
    public UserProfileReq getUserProfile(String username) {
        return accountRepo.getProfile(username);
    }

    @Override
    public void updateUserProfile(UserProfileReq req) {
        accountRepo.updateProfile(req);
    }

    // --- TRIỂN KHAI LOGIC ADMIN ---
    @Override
    public List<Account> getStaffAccounts() {
        return accountRepo.getAccountsByRole("R3"); // Lấy tất cả nhân viên
    }

    @Override
    public void updateAccountStatus(String username, boolean isActive) {
        accountRepo.updateStatus(username, isActive);
    }
}