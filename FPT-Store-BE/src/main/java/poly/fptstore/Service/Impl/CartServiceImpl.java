package poly.fptstore.Service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.CartItem;
import poly.fptstore.Entity.Product;
import poly.fptstore.Repository.FireBaseCartRepository;
import poly.fptstore.Repository.FireBaseProductRepository;
import poly.fptstore.Service.CartService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final FireBaseCartRepository cartRepo;
    private final FireBaseProductRepository productRepo;

    @Override
    public void addToCart(String username, CartItem item) {
        // Có thể thêm validate ở đây (VD: quantity > 0)
        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            item.setQuantity(1);
        }

        cartRepo.addToCart(username, item);
    }

    @Override
    public List<CartItem> getCart(String username) {
        return cartRepo.getCartByUsername(username);
    }

    @Override
    public void updateCartQuantity(String username, CartItem item, int newQuantity) {

        // 1. KIỂM TRA NGHIỆP VỤ: KHÔNG ĐƯỢC MUA QUÁ 3 SẢN PHẨM
        if (newQuantity > 3) {
            throw new RuntimeException("Mỗi khách hàng chỉ được mua tối đa 3 sản phẩm này!");
        }

        if (newQuantity < 1) {
            throw new RuntimeException("Số lượng không hợp lệ!");
        }

        // 2. KIỂM TRA NGHIỆP VỤ: TỒN KHO CÓ ĐỦ KHÔNG?
        // Lấy thông tin sản phẩm gốc từ Database
        Product product = productRepo.getProductById(item.getProductId());
        if (product == null) {
            throw new RuntimeException("Sản phẩm không còn tồn tại!");
        }

        // Tìm đúng phiên bản (Variant) khách đang chọn để check stock
        int currentStock = 0;
        boolean foundVariant = false;

        if (product.getOptions() != null) {
            for (var option : product.getOptions()) {
                // Tìm đúng bộ nhớ (Storage)
                if (option.getStorage().equals(item.getStorage())) {
                    for (var variant : option.getVariants()) {
                        // Tìm đúng màu (Color)
                        if (variant.getColor().equals(item.getColor())) {
                            currentStock = variant.getStock();
                            foundVariant = true;
                            break;
                        }
                    }
                }
                if (foundVariant) break;
            }
        }

        if (!foundVariant) {
            throw new RuntimeException("Phiên bản này không còn tồn tại!");
        }

        // So sánh số lượng khách muốn mua vs Tồn kho
        if (newQuantity > currentStock) {
            throw new RuntimeException("Kho chỉ còn " + currentStock + " sản phẩm! Bạn không thể mua thêm.");
        }

        // 3. NẾU THỎA MÃN HẾT -> GỌI REPO CẬP NHẬT
        cartRepo.updateQuantity(username, item, newQuantity);
    }

    @Override
    public void removeFromCart(String username, String productId, String storage, String color) {
        cartRepo.removeItem(username, productId, storage, color);
    }
}