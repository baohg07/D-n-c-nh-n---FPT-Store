package poly.fptstore.Service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.Product;
import poly.fptstore.Repository.FireBaseProductRepository;
import poly.fptstore.Service.ProductService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final FireBaseProductRepository productRepo;

    // --- CÁC HÀM LẤY DANH SÁCH (SẼ BỊ CẮT BỚT DỮ LIỆU) ---

    @Override
    public List<Product> getFeaturedProducts() {
        List<Product> list = productRepo.getFeaturedList();
        return stripHeavyData(list); // Gọi hàm làm nhẹ
    }

    @Override
    public List<Product> getCategoryProducts(String category) {
        List<Product> list = productRepo.getCategoryList(category);
        return stripHeavyData(list); // Gọi hàm làm nhẹ
    }

    @Override
    public List<Product> getProducts() {
        List<Product> list = productRepo.getProductList();
        return stripHeavyData(list); // Gọi hàm làm nhẹ
    }

    // --- HÀM LẤY CHI TIẾT (LẤY FULL KHÔNG CHE) ---
    // Bạn nhớ thêm hàm này vào Interface ProductService trước nhé
    @Override
    public Product getProductDetail(String id) {
        return productRepo.getProductById(id);
        // Hàm này trả về nguyên gốc có cả specs, options...
    }

    // ==============================================================
    // HÀM PHỤ: CẮT BỎ DỮ LIỆU NẶNG (PRIVATE)
    // ==============================================================
    private List<Product> stripHeavyData(List<Product> list) {
        // Duyệt qua từng sản phẩm và set null các trường nặng
        list.forEach(p -> {
            p.setSpecs(null);       // Xóa cấu hình
            p.setOptions(null);     // Xóa biến thể, màu sắc
            p.setGallery(null);     // Xóa album ảnh
            p.setDescription(null); // Xóa mô tả dài dòng (chỉ giữ lại tên, giá, ảnh bìa)
        });
        return list;
    }
}