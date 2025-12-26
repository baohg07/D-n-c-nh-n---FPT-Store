package poly.fptstore.Service;

import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.Customer;

public interface AuthService {
    // hàm register Service
    Account register(Account acc);

    // hàm lấy thông tin Customer Service
    Customer getCustomer(String username);

    Account createStaff(Account acc);
}
