package poly.fptstore.Service;

import poly.fptstore.Entity.Product;

import java.util.List;

public interface ProductService {

    // lấy sản phẩm nổi bật
    List<Product> getFeaturedProducts();

    // lấy sản phẩm theo hãng điện thoại
    List<Product> getCategoryProducts(String category);

    // 3. Hàm lấy toàn bộ sản phẩm
    List<Product> getProducts();

    Product getProductDetail(String id);
}