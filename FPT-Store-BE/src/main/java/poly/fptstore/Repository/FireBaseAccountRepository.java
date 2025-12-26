package poly.fptstore.Repository;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import poly.fptstore.Entity.Account;
import poly.fptstore.Entity.Customer;
import poly.fptstore.Entity.Staff;
import poly.fptstore.Entity.UserProfileReq;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class FireBaseAccountRepository {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String BASE_URL = "https://fpt-store-default-rtdb.asia-southeast1.firebasedatabase.app";

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // --- CÁC HÀM CŨ (GIỮ NGUYÊN) ---

    public Account findByUsername(String username) {
        String url = BASE_URL + "/Accounts/" + username + ".json";
        Account acc = restTemplate.getForObject(url, Account.class);
        if (acc != null) {
            acc.setUsername(username);
        }
        return acc;
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }

    public void register(Account acc) {
        String url = BASE_URL + "/Accounts/" + acc.getUsername() + ".json";
        restTemplate.put(url, acc);
    }

    public Customer findByUsernameCustomer(String username) {
        String url = BASE_URL + "/Customers/" + username + ".json";
        Customer cus = restTemplate.getForObject(url, Customer.class);
        if (cus != null) cus.setUsername(username);
        return cus;
    }

    public Staff findByUsernameStaff(String username) {
        String url = BASE_URL + "/Staffs/" + username + ".json";
        Staff staff = restTemplate.getForObject(url, Staff.class);
        if (staff != null) staff.setUsername(username);
        return staff;
    }

    public UserProfileReq getProfile(String username) {
        Account acc = findByUsername(username);
        String urlCust = BASE_URL + "/Customers/" + username + ".json";
        Customer cust = restTemplate.getForObject(urlCust, Customer.class);

        UserProfileReq profile = new UserProfileReq();
        profile.setUsername(username);
        if (acc != null) profile.setEmail(acc.getRecovery_email());
        if (cust != null) {
            profile.setFullname(cust.getFullname());
            profile.setGender(cust.getGender());
            profile.setBirthday(cust.getBirthday());
        }
        return profile;
    }

    public void updateProfile(UserProfileReq req) {
        String username = req.getUsername();
        String urlCust = BASE_URL + "/Customers/" + username + ".json";
        Customer cust = new Customer();
        cust.setFullname(req.getFullname());
        cust.setGender(req.getGender());
        cust.setBirthday(req.getBirthday());
        restTemplate.patchForObject(urlCust, cust, String.class);
    }

    public void createCustomer(Customer customer) {
        String url = BASE_URL + "/Customers/" + customer.getUsername() + ".json";
        restTemplate.put(url, customer);
    }

    public void createStaff(Staff staff) {
        String url = BASE_URL + "/Staffs/" + staff.getUsername() + ".json";
        restTemplate.put(url, staff);
    }

    // --- CÁC HÀM MỚI CHO ADMIN (ĐÃ FIX IMPORT) ---

    // Lấy danh sách Account theo Role (VD: R3)
    public List<Account> getAccountsByRole(String roleId) {
        try {
            // URL Query: Lọc theo role_ID
            String url = BASE_URL + "/Accounts.json?orderBy=\"role_ID\"&equalTo=\"" + roleId + "\"";

            // Gọi API lấy về Map
            var response = restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<Map<String, Account>>() {});
            Map<String, Account> mapData = response.getBody();

            List<Account> accounts = new ArrayList<>();
            if (mapData != null) {
                for (Map.Entry<String, Account> entry : mapData.entrySet()) {
                    Account acc = entry.getValue();
                    acc.setUsername(entry.getKey());
                    accounts.add(acc);
                }
            }
            return accounts;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Cập nhật trạng thái Active/Inactive
    public void updateStatus(String username, boolean isActive) {
        // Chỉ update đúng trường is_active
        String url = BASE_URL + "/Accounts/" + username + "/is_active.json";
        restTemplate.put(url, isActive);
    }
}