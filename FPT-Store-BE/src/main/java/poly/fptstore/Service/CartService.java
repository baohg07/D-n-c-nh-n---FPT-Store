package poly.fptstore.Service;

import poly.fptstore.Entity.CartItem;

import java.util.List;

public interface CartService {
    void addToCart(String username, CartItem item);

    List<CartItem> getCart(String username);

    // Thêm 2 hàm mới này
    void updateCartQuantity(String username, CartItem item, int newQuantity);
    void removeFromCart(String username, String productId, String storage, String color);
}