<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import axios from 'axios';
import Card from '../components/Card.vue';

// 1. STATE
const products = ref([]);
const loading = ref(false);

// Chỉ còn lại Brand, Price và Sort
const selectedFilters = ref({
    brand: '',
    priceRange: '',
    sort: 'newest'
});

// Thêm logic tính tiêu đề
const pageTitle = computed(() => {
    const brand = selectedFilters.value.brand;

    switch (brand) {
        case 'iPhone':
            return 'Điện thoại Apple (iPhone)';
        case 'Samsung':
            return 'Điện thoại Samsung';
        case 'Xiaomi':
            return 'Điện thoại Xiaomi';
        case 'Oppo':
            return 'Điện thoại OPPO';
        default:
            return 'Tất cả điện thoại'; // Khi không chọn hãng nào
    }
});

// 2. CALL API
const fetchProducts = async (brandName = '') => {
    loading.value = true;
    try {
        let url = '';
        if (brandName === '') {
            // API lấy tất cả
            url = "http://localhost:8080/api/product/all_products";
        } else {
            // API lấy theo hãng
            url = `http://localhost:8080/api/product/category_products?category=${brandName}`;
        }

        const res = await axios.get(url);

        if (res.data && res.data.data) {
            products.value = res.data.data;
        } else {
            products.value = [];
        }
    } catch (error) {
        console.error("Lỗi tải sản phẩm:", error);
        products.value = []; // Reset nếu lỗi
    } finally {
        loading.value = false;
    }
};

// 3. WATCHER: Theo dõi hãng để gọi API
watch(() => selectedFilters.value.brand, (newBrand) => {
    fetchProducts(newBrand);
});

// 4. COMPUTED: Lọc Giá & Sắp xếp (Client-side)
const filteredProducts = computed(() => {
    let result = [...products.value];

    // --- LỌC THEO GIÁ ---
    if (selectedFilters.value.priceRange) {
        const p = selectedFilters.value.priceRange;
        result = result.filter(item => {
            // QUAN TRỌNG: Cần có trường price trong DB
            const price = item.price || 0;

            if (p === 'under5') return price < 5000000;
            if (p === '5to10') return price >= 5000000 && price <= 10000000;
            if (p === '10to20') return price > 10000000 && price <= 20000000;
            if (p === 'over20') return price > 20000000;
            return true;
        });
    }

    // --- SẮP XẾP ---
    const sortType = selectedFilters.value.sort;
    if (sortType === 'priceAsc') {
        result.sort((a, b) => (a.price || 0) - (b.price || 0));
    } else if (sortType === 'priceDesc') {
        result.sort((a, b) => (b.price || 0) - (a.price || 0));
    }

    return result;
});

// Load dữ liệu khi vào trang
onMounted(() => {
    fetchProducts('');
});
</script>

<template>
    <div class="products-page">
        <div class="container products-view">
            <h1 class="products-view_title">{{ pageTitle }}</h1>

            <div class="Products">
                <aside class="Products_Filter">
                    <h3>Bộ lọc</h3>

                    <div class="filter-group">
                        <h4>Hãng sản xuất</h4>
                        <label><input type="radio" value="" v-model="selectedFilters.brand"> Tất cả</label>
                        <label><input type="radio" value="iPhone" v-model="selectedFilters.brand"> Apple
                            (iPhone)</label>
                        <label><input type="radio" value="Samsung" v-model="selectedFilters.brand"> Samsung</label>
                        <label><input type="radio" value="Xiaomi" v-model="selectedFilters.brand"> Xiaomi</label>
                        <label><input type="radio" value="Oppo" v-model="selectedFilters.brand"> Oppo</label>
                    </div>

                    <div class="filter-group">
                        <h4>Mức giá</h4>
                        <label><input type="radio" value="" v-model="selectedFilters.priceRange"> Tất cả mức giá</label>
                        <label><input type="radio" value="under5" v-model="selectedFilters.priceRange"> Dưới 5
                            triệu</label>
                        <label><input type="radio" value="5to10" v-model="selectedFilters.priceRange"> 5 - 10
                            triệu</label>
                        <label><input type="radio" value="10to20" v-model="selectedFilters.priceRange"> 10 - 20
                            triệu</label>
                        <label><input type="radio" value="over20" v-model="selectedFilters.priceRange"> Trên 20
                            triệu</label>
                    </div>

                    <button class="btn_Submit" @click="selectedFilters = { brand: '', priceRange: '', sort: 'newest' }">
                        Xóa bộ lọc
                    </button>
                </aside>

                <div class="Products_List" style="flex: 1;">
                    <div class="Products_List_Menu">
                        <p>Sắp xếp theo: </p>
                        <button :class="{ active: selectedFilters.sort === 'newest' }"
                            @click="selectedFilters.sort = 'newest'">Mới nhất</button>
                        <button :class="{ active: selectedFilters.sort === 'priceAsc' }"
                            @click="selectedFilters.sort = 'priceAsc'">Giá tăng dần</button>
                        <button :class="{ active: selectedFilters.sort === 'priceDesc' }"
                            @click="selectedFilters.sort = 'priceDesc'">Giá giảm dần</button>
                    </div>

                    <div class="Products_List_Items" v-if="!loading && filteredProducts.length > 0">
                        <Card v-for="p in filteredProducts" :key="p.product_ID" :id="p.product_ID" :image="p.thumbnail"
                            :title="p.name" :description="p.description" :price="p.price" />
                    </div>

                    <div v-if="loading" style="text-align: center; padding: 50px;">Đang tải dữ liệu...</div>
                    <div v-if="!loading && filteredProducts.length === 0"
                        style="text-align: center; padding: 50px; font-style: italic; color: gray;">
                        Không tìm thấy sản phẩm nào phù hợp.
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Giữ nguyên CSS cũ của bạn */
.products-page {
    overflow: visible !important;
}

.products-view {
    padding: 16px;
    background-color: var(--background-gray);
    border-radius: 16px;
    box-shadow: 0 5px 5px rgba(0, 0, 0, 0.1);
}

.products-view_title {
    font-size: 24px;
    font-weight: 700;
    margin-bottom: 20px;
}

.Products {
    display: flex;
    gap: 20px;
}

/* Filter Styles */
.Products_Filter {
    width: 230px;
    background: var(--background-gray);
    padding: 20px;
    border: none;
    position: sticky;
    top: 16px;
    height: max-content;
}

h3 {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 15px;
    padding-bottom: 15px;
    border-bottom: 1px solid #2727278d;
}

.filter-group {
    margin-bottom: 20px;
}

.filter-group h4 {
    font-size: 15px;
    font-weight: 600;
    margin-bottom: 8px;
}

label {
    display: block;
    margin-bottom: 6px;
    cursor: pointer;
    transition: color 0.3s;
}

label:hover {
    color: #d70018;
    transform: translateY(-1px);
}

/* Option Box */
.option-box {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
}

.option-box button {
    padding: 8px 0;
    border-radius: 8px;
    border: 1px solid #ccc;
    background: #fff;
    cursor: pointer;
    width: 100%;
    transition: 0.2s;
}

.option-box button.active {
    background: #d70018;
    color: #fff;
    border-color: #d70018;
}

/* Sửa màu đỏ cứng cho đẹp */

.btn_Submit {
    width: 100%;
    padding: 10px 0;
    background: #d70018;
    color: white;
    border: none;
    border-radius: 8px;
    font-size: 16px;
    font-weight: 600;
    cursor: pointer;
}

.btn_Submit:hover {
    background-color: #bb0000;
}

/* List Styles */
.Products_List {
    display: flex;
    flex-direction: column;
    padding: 20px 0;
    gap: 20px;
}

.Products_List_Menu {
    display: flex;
    align-items: center;
    gap: 12px;
}

.Products_List_Menu button {
    border: none;
    background-color: transparent;
    padding: 6px 12px;
    cursor: pointer;
    border-radius: 8px;
    border: 1px solid transparent;
}

.Products_List_Menu button.active {
    background-color: #f6cdcd;
    color: #ef4b4b;
    border-color: #ef4b4b;
    font-weight: bold;
}

.Products_List_Items {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
}

/* Responsive */
@media (max-width: 992px) {
    .Products_List_Items {
        grid-template-columns: repeat(3, 1fr);
    }

    .Products {
        flex-direction: column;
    }

    /* Mobile thì đẩy filter lên trên */
    .Products_Filter {
        width: 100%;
        position: relative;
        top: 0;
    }

    .option-box {
        grid-template-columns: repeat(4, 1fr);
    }
}
</style>