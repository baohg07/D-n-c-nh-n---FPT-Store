package poly.fptstore.Service;

import poly.fptstore.Entity.Order;
import poly.fptstore.Entity.OrderRequest;
import java.util.List;

public interface OrderService {
    String placeOrder(OrderRequest request);
    List<Order> getMyOrders(String username);
}