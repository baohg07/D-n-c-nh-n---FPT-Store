package poly.fptstore.Repository;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import poly.fptstore.Entity.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class FireBaseProductRepository {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "https://fpt-store-default-rtdb.asia-southeast1.firebasedatabase.app";

    // ==========================================
    // 1. CÁC HÀM ĐỌC DỮ LIỆU (READ)
    // ==========================================

    public List<Product> getFeaturedList() {
        String url = BASE_URL + "/Products.json?orderBy=\"is_featured\"&equalTo=true&limitToLast=4";
        return fetchFromUrl(url);
    }

    public List<Product> getCategoryList(String category) {
        String url = BASE_URL + "/Products.json?orderBy=\"categories_ID\"&equalTo=\"" + category + "\"";
        return fetchFromUrl(url);
    }

    public List<Product> getProductList() {
        String url = BASE_URL + "/Products.json";
        return fetchFromUrl(url);
    }

    public Product getProductById(String productId) {
        try {
            String url = BASE_URL + "/Products/" + productId + ".json";
            Product p = restTemplate.getForObject(url, Product.class);
            if (p != null) {
                p.setProduct_ID(productId);
            }
            return p;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ==========================================
    // 2. CÁC HÀM QUẢN LÝ SẢN PHẨM (ADMIN CRUD)
    // ==========================================

    public void save(Product product) {
        String url = BASE_URL + "/Products.json";
        if (product.getProduct_ID() == null || product.getProduct_ID().isEmpty()) {
            // Thêm mới
            Map<String, String> response = restTemplate.postForObject(url, product, Map.class);
            if (response != null) {
                String newKey = response.get("name");
                product.setProduct_ID(newKey);
                update(product);
            }
        } else {
            // Cập nhật
            update(product);
        }
    }

    public void update(Product product) {
        String url = BASE_URL + "/Products/" + product.getProduct_ID() + ".json";
        restTemplate.put(url, product);
    }

    public void delete(String id) {
        try {
            String url = BASE_URL + "/Products/" + id + ".json";
            restTemplate.delete(url);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi xóa sản phẩm: " + e.getMessage());
        }
    }

    // ==========================================
    // 3. HÀM CẬP NHẬT KHO (DÙNG CHO ORDER SERVICE)
    // ==========================================
    // Đây là hàm bị thiếu lúc nãy
    public void updateStock(String productId, int optionIndex, int variantIndex, int newStock) {
        try {
            // Đường dẫn chọc thẳng vào biến stock của variant cụ thể
            // VD: Products/-Ofih.../options/0/variants/1/stock.json
            String url = BASE_URL + "/Products/" + productId
                    + "/options/" + optionIndex
                    + "/variants/" + variantIndex
                    + "/stock.json";

            // Dùng PUT để ghi đè số lượng mới
            restTemplate.put(url, newStock);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi cập nhật kho hàng cho sản phẩm ID: " + productId);
        }
    }

    // ==========================================
    // 4. HÀM CHUNG PRIVATE
    // ==========================================
    private List<Product> fetchFromUrl(String url) {
        try {
            var response = restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<Map<String, Product>>() {});
            Map<String, Product> mapData = response.getBody();

            if (mapData == null) return new ArrayList<>();

            return mapData.entrySet().stream()
                    .map(entry -> {
                        Product p = entry.getValue();
                        p.setProduct_ID(entry.getKey());
                        return p;
                    })
                    .filter(p -> Boolean.TRUE.equals(p.getIs_active()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }


}