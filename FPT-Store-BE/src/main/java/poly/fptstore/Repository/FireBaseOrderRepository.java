package poly.fptstore.Repository;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import poly.fptstore.Entity.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class FireBaseOrderRepository {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "https://fpt-store-default-rtdb.asia-southeast1.firebasedatabase.app";

    // 1. TẠO ĐƠN HÀNG MỚI
    public String save(Order order) {
        String url = BASE_URL + "/Orders.json";

        // Sử dụng POST để Firebase tự sinh ra một Key ngẫu nhiên (Order ID)
        // Kết quả trả về dạng: { "name": "-Nka8..." }
        Map<String, String> response = restTemplate.postForObject(url, order, Map.class);

        if (response != null && response.containsKey("name")) {
            return response.get("name"); // Trả về Order ID vừa tạo
        }
        return null;
    }

    // 2. LẤY DANH SÁCH ĐƠN HÀNG (Của 1 User)
    public List<Order> findByUsername(String username) {
        try {
            // Lọc theo username (Cần đánh Index bên Firebase Rules)
            String url = BASE_URL + "/Orders.json?orderBy=\"username\"&equalTo=\"" + username + "\"";

            ResponseEntity<Map<String, Order>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<Map<String, Order>>() {}
            );

            Map<String, Order> mapData = response.getBody();
            List<Order> orders = new ArrayList<>();

            if (mapData != null) {
                for (Map.Entry<String, Order> entry : mapData.entrySet()) {
                    Order order = entry.getValue();
                    order.setOrderId(entry.getKey()); // Gán lại ID thực từ Key
                    orders.add(order);
                }
            }
            return orders;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 3. LẤY CHI TIẾT 1 ĐƠN HÀNG
    public Order findById(String orderId) {
        try {
            String url = BASE_URL + "/Orders/" + orderId + ".json";
            Order order = restTemplate.getForObject(url, Order.class);
            if (order != null) {
                order.setOrderId(orderId);
            }
            return order;
        } catch (Exception e) {
            return null;
        }
    }
}