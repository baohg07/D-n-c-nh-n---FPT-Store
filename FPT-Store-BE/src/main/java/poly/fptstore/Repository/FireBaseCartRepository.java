package poly.fptstore.Repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import poly.fptstore.Entity.CartItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;

@Repository
@RequiredArgsConstructor
public class FireBaseCartRepository {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "https://fpt-store-default-rtdb.asia-southeast1.firebasedatabase.app";

    public void addToCart(String username, CartItem newItem) {
        try {
            // 1. TẠO COMPOSITE KEY (ID + Storage + Color)
            // Ví dụ: -OfihGrgv..._256GB_XanhDuong
            String rawKey = newItem.getProductId() + "_" + newItem.getStorage() + "_" + newItem.getColor();

            // Xử lý chuỗi key để tránh lỗi Firebase (Firebase cấm ký tự ., #, $, [, ])
            // Chỉ giữ lại chữ, số và dấu gạch dưới
            String compositeKey = rawKey.replaceAll("[^a-zA-Z0-9_\\-]", "");

            // 2. TẠO ĐƯỜNG DẪN FIREBASE
            // Cart -> Username -> CompositeKey
            String url = BASE_URL + "/Cart/" + username + "/" + compositeKey + ".json";

            // 3. KIỂM TRA SẢN PHẨM ĐÃ CÓ CHƯA (GET)
            CartItem existingItem = restTemplate.getForObject(url, CartItem.class);

            if (existingItem != null) {
                // TRƯỜNG HỢP 1: Đã có -> Cộng dồn số lượng
                int newQuantity = existingItem.getQuantity() + newItem.getQuantity();
                newItem.setQuantity(newQuantity);
            }
            // TRƯỜNG HỢP 2: Chưa có -> Giữ nguyên số lượng gửi lên (thường là 1)

            // 4. LƯU HOẶC GHI ĐÈ (PUT)
            restTemplate.put(url, newItem);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi thêm vào giỏ hàng Firebase: " + e.getMessage());
        }
    }

    public List<CartItem> getCartByUsername(String username) {
        try {
            String url = BASE_URL + "/Cart/" + username + ".json";

            // Gọi Firebase lấy về Map<String, CartItem>
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<Map<String, CartItem>>() {}
            );

            Map<String, CartItem> mapData = response.getBody();

            if (mapData == null) {
                return new ArrayList<>(); // Trả về list rỗng nếu chưa có gì
            }

            // Chuyển từ Map values sang List
            return new ArrayList<>(mapData.values());

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void updateQuantity(String username, CartItem item, int newQuantity) {
        try {
            // 1. Tạo lại Composite Key để tìm đúng đường dẫn
            String rawKey = item.getProductId() + "_" + item.getStorage() + "_" + item.getColor();
            String compositeKey = rawKey.replaceAll("[^a-zA-Z0-9_\\-]", "");

            // 2. Đường dẫn update thẳng vào biến quantity
            // URL: .../Cart/{username}/{key}/quantity.json
            String url = BASE_URL + "/Cart/" + username + "/" + compositeKey + "/quantity.json";

            // 3. Gửi lệnh PUT để ghi đè số lượng
            restTemplate.put(url, newQuantity);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi cập nhật số lượng: " + e.getMessage());
        }
    }

    // Thêm hàm xóa luôn cho tiện
    public void removeItem(String username, String productId, String storage, String color) {
        try {
            String rawKey = productId + "_" + storage + "_" + color;
            String compositeKey = rawKey.replaceAll("[^a-zA-Z0-9_\\-]", "");
            String url = BASE_URL + "/Cart/" + username + "/" + compositeKey + ".json";

            restTemplate.delete(url);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi xóa sản phẩm");
        }
    }

    // Xóa toàn bộ giỏ hàng của User (Dùng sau khi Checkout thành công)
    public void clearCart(String username) {
        try {
            String url = BASE_URL + "/Cart/" + username + ".json";
            restTemplate.delete(url);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}