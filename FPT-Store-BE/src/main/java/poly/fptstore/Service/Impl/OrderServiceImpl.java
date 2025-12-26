package poly.fptstore.Service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.*;
import poly.fptstore.Repository.FireBaseCartRepository;
import poly.fptstore.Repository.FireBaseOrderRepository;
import poly.fptstore.Repository.FireBaseProductRepository;
import poly.fptstore.Service.OrderService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final FireBaseOrderRepository orderRepo;
    private final FireBaseCartRepository cartRepo;
    private final FireBaseProductRepository productRepo;

    @Override
    public String placeOrder(OrderRequest request) {
        String username = request.getUsername();

        // 1. LẤY GIỎ HÀNG
        List<CartItem> cartItems = cartRepo.getCartByUsername(username);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống!");
        }

        // 2. TÍNH TỔNG TIỀN & KIỂM TRA TỒN KHO (VALIDATE)
        long totalAmount = 0;

        for (CartItem item : cartItems) {
            // Tính tiền
            totalAmount += (item.getPrice() * item.getQuantity());

            // --- CHECK TỒN KHO ---
            // Phải lấy Product gốc từ DB để check stock thực tế
            Product product = productRepo.getProductById(item.getProductId());
            if (product == null) throw new RuntimeException("Sản phẩm " + item.getName() + " không còn tồn tại!");

            // Tìm đúng phiên bản (Option/Variant) để check stock
            int stockAvailable = getStock(product, item.getStorage(), item.getColor());

            if (stockAvailable < item.getQuantity()) {
                throw new RuntimeException("Sản phẩm " + item.getName() + " (" + item.getColor() + ") chỉ còn " + stockAvailable + " cái. Không đủ giao!");
            }
        }

        // 3. TẠO ORDER OBJECT
        Order order = new Order();
        order.setUsername(username);
        order.setCreatedAt(System.currentTimeMillis());
        order.setStatus("PENDING"); // Mới đặt là Chờ xác nhận
        order.setPaymentMethod(request.getPaymentMethod());
        order.setShippingAddress(request.getShippingAddress());
        order.setOrderItems(cartItems); // Snapshot giỏ hàng vào đơn hàng
        order.setTotalAmount(totalAmount);

        // 4. LƯU ORDER
        String orderId = orderRepo.save(order);

        // 5. TRỪ TỒN KHO & XÓA GIỎ HÀNG
        // (Lúc này mới thực sự trừ, vì bước 2 check đã ok hết rồi)
        for (CartItem item : cartItems) {
            Product product = productRepo.getProductById(item.getProductId());

            // Hàm tìm Index này hơi dài dòng vì cấu trúc lồng nhau
            updateProductStock(product, item);
        }

        // 6. XÓA GIỎ HÀNG
        cartRepo.clearCart(username);

        return orderId;
    }

    @Override
    public List<Order> getMyOrders(String username) {
        return orderRepo.findByUsername(username);
    }

    // ========================================================
    // HÀM PHỤ TRỢ (HELPER METHODS)
    // ========================================================

    // Hàm tìm số lượng tồn kho của 1 phiên bản cụ thể
    private int getStock(Product p, String storage, String color) {
        if (p.getOptions() == null) return 0;

        for (ProductOption opt : p.getOptions()) {
            if (opt.getStorage().equals(storage)) {
                for (ProductVariant var : opt.getVariants()) {
                    if (var.getColor().equals(color)) {
                        return var.getStock();
                    }
                }
            }
        }
        return 0; // Không tìm thấy variant -> coi như hết hàng
    }

    // Hàm trừ kho (Tìm index và gọi Repo)
    private void updateProductStock(Product p, CartItem item) {
        if (p.getOptions() == null) return;

        for (int i = 0; i < p.getOptions().size(); i++) {
            ProductOption opt = p.getOptions().get(i);

            if (opt.getStorage().equals(item.getStorage())) {
                for (int j = 0; j < opt.getVariants().size(); j++) {
                    ProductVariant var = opt.getVariants().get(j);

                    if (var.getColor().equals(item.getColor())) {
                        // Tính tồn kho mới
                        int newStock = var.getStock() - item.getQuantity();
                        if (newStock < 0) newStock = 0;

                        // Gọi Repo update
                        productRepo.updateStock(p.getProduct_ID(), i, j, newStock);
                        return;
                    }
                }
            }
        }
    }
}