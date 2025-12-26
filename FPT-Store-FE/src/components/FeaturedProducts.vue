<script setup>
import { ref, onMounted } from 'vue';
import axios from "axios";
import CardItem from './Card.vue';

const products = ref([]);

const fetchFeaturedProducts = async () => {
    try {
        const res = await axios.get("http://localhost:8080/api/product/featured_products");

        if (res.data && res.data.data) {
            products.value = res.data.data;
        }
    } catch (error) {
        console.error("Lỗi khi tải sản phẩm nổi bật:", error);
    }
}

onMounted(() => {
    fetchFeaturedProducts();
});
</script>

<template>
    <div class="featured-section">
        <div class="container featured-wrapper">
            <h2 class="section-title">Sản Phẩm Nổi Bật</h2>

            <div class="product-grid">
                <CardItem v-for="p in products" :key="p.product_ID" :id="p.product_ID" :image="p.thumbnail"
                    :title="p.name" :price="p.price" :description="p.description" />
            </div>

            <div v-if="products.length === 0" class="empty-state">
                <div class="loader"></div>
                <p>Đang tải sản phẩm nổi bật...</p>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* 1. CONTAINER CHUNG */
.featured-section {
    padding: 20px 0;
    /* Nếu trang chủ của bạn nền xám, cái này sẽ trong suốt để hiện nền xám */
}

.featured-wrapper {
    max-width: 1200px;
    margin: 0 auto;
    background-color: #fff;
    /* Nền trắng làm nổi bật khối sản phẩm */
    border-radius: 12px;
    /* Bo góc mềm mại */
    padding: 20px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
    /* Bóng đổ nhẹ hiện đại */
}

/* 2. TIÊU ĐỀ */
.section-title {
    font-size: 22px;
    font-weight: 700;
    color: #333;
    text-transform: uppercase;
    margin-bottom: 20px;
    padding-left: 12px;
    border-left: 5px solid #d70018;
    /* Gạch đỏ bên trái tạo điểm nhấn FPT */
    line-height: 1.2;
}

/* 3. GRID LAYOUT */
.product-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    /* 4 cột */
    gap: 20px;
    /* Khoảng cách thoáng hơn (cũ là 16px) */
}

/* 4. LOADING STATE */
.empty-state {
    text-align: center;
    padding: 40px;
    color: #666;
    font-style: italic;
}

/* 5. RESPONSIVE */
@media (max-width: 992px) {
    .product-grid {
        grid-template-columns: repeat(3, 1fr);
        /* Tablet: 3 cột */
        gap: 15px;
    }
}

@media (max-width: 768px) {
    .featured-wrapper {
        padding: 15px;
        /* Giảm padding trên mobile */
    }

    .section-title {
        font-size: 18px;
        margin-bottom: 15px;
    }

    .product-grid {
        grid-template-columns: repeat(2, 1fr);
        /* Mobile: 2 cột */
        gap: 10px;
    }
}
</style>