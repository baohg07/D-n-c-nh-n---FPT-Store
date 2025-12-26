package poly.fptstore.Repository;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import poly.fptstore.Entity.Address;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class FireBaseAddressRepository {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "https://fpt-store-default-rtdb.asia-southeast1.firebasedatabase.app";

    // 1. Lấy danh sách địa chỉ của User
    public List<Address> getList(String username) {
        try {
            String url = BASE_URL + "/Addresses/" + username + ".json";

            var response = restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<Map<String, Address>>() {});
            Map<String, Address> mapData = response.getBody();

            List<Address> list = new ArrayList<>();
            if (mapData != null) {
                for (Map.Entry<String, Address> entry : mapData.entrySet()) {
                    Address addr = entry.getValue();
                    addr.setAddress_id(entry.getKey()); // Gán Key vào ID để FE dùng
                    list.add(addr);
                }
            }
            return list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // 2. Thêm mới (Create)
    public void save(String username, Address address) {
        // Nếu địa chỉ này là mặc định -> Reset các cái cũ trước
        if (Boolean.TRUE.equals(address.getIs_default())) {
            resetDefault(username);
        }

        String url = BASE_URL + "/Addresses/" + username + ".json";
        // Dùng POST để Firebase tự sinh Key ngẫu nhiên (-Nka...)
        restTemplate.postForObject(url, address, String.class);
    }

    // 3. Cập nhật (Update)
    public void update(String username, String addressId, Address address) {
        if (Boolean.TRUE.equals(address.getIs_default())) {
            resetDefault(username);
        }

        String url = BASE_URL + "/Addresses/" + username + "/" + addressId + ".json";
        // Dùng PUT để ghi đè vào Key cũ
        restTemplate.put(url, address);
    }

    // 4. Xóa (Delete)
    public void delete(String username, String addressId) {
        String url = BASE_URL + "/Addresses/" + username + "/" + addressId + ".json";
        restTemplate.delete(url);
    }

    // --- HÀM PHỤ: ĐẶT TẤT CẢ VỀ FALSE ---
    private void resetDefault(String username) {
        List<Address> list = getList(username);
        for (Address addr : list) {
            if (Boolean.TRUE.equals(addr.getIs_default())) {
                // Update lại cái này thành false
                // Chỉ update đúng trường is_default để tiết kiệm băng thông
                String url = BASE_URL + "/Addresses/" + username + "/" + addr.getAddress_id() + "/is_default.json";
                restTemplate.put(url, false);
            }
        }
    }
}