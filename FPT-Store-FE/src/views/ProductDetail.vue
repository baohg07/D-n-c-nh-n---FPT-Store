<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const router = useRouter();

// --- STATE ---
const product = ref(null);
const loading = ref(true);
const selectedOptionIndex = ref(0);
const selectedVariantIndex = ref(0);

// 🔥 STATE MỚI: KIỂM TRA ROLE
const isStaffOrAdmin = ref(false);

// --- COMPUTED ---
const currentOption = computed(() => {
    if (product.value && product.value.options && product.value.options.length > 0) {
        return product.value.options[selectedOptionIndex.value];
    }
    return null;
});

const currentVariant = computed(() => {
    if (currentOption.value && currentOption.value.variants && currentOption.value.variants.length > 0) {
        return currentOption.value.variants[selectedVariantIndex.value];
    }
    return null;
});

const displayPrice = computed(() => {
    return currentVariant.value ? currentVariant.value.price : product.value?.price;
});

const displayImage = computed(() => {
    return currentVariant.value?.image || product.value?.thumbnail;
});

// --- ACTIONS ---
const formatPrice = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0);
};

const fetchProductDetail = async () => {
    loading.value = true;
    try {
        const id = route.params.id;
        const res = await axios.get(`http://localhost:8080/api/product/detail?id=${id}`);

        if (res.data && res.data.data) {
            product.value = res.data.data;
            selectedOptionIndex.value = 0;
            selectedVariantIndex.value = 0;
        }
    } catch (error) {
        console.error("Lỗi:", error);
    } finally {
        loading.value = false;
    }
};

// 🔥 HÀM KIỂM TRA ROLE
const checkRole = () => {
    const userJson = localStorage.getItem('user');
    if (userJson) {
        const user = JSON.parse(userJson);
        // Nếu là R2(Admin) hoặc R3(Staff) -> Chặn mua
        isStaffOrAdmin.value = (user.role === 'R2' || user.role === 'R3');
    }
};

const selectOption = (index) => {
    selectedOptionIndex.value = index;
    selectedVariantIndex.value = 0;
}

const addToCart = async () => {
    const userJson = localStorage.getItem('user');
    if (!userJson) {
        if (confirm("Bạn cần đăng nhập để mua hàng. Đến trang đăng nhập ngay?")) {
            router.push('/login');
        }
        return;
    }

    // Check lại lần nữa cho chắc (dù UI đã ẩn)
    if (isStaffOrAdmin.value) {
        alert("Tài khoản quản trị không được phép mua hàng!");
        return;
    }

    if (!product.value || !currentOption.value || !currentVariant.value) {
        alert("Đang tải dữ liệu...");
        return;
    }

    const user = JSON.parse(userJson);
    const username = user.username;

    const cartItem = {
        productId: product.value.product_ID,
        name: product.value.name,
        image: currentVariant.value.image || product.value.thumbnail,
        price: currentVariant.value.price,
        quantity: 1,
        storage: currentOption.value.storage,
        color: currentVariant.value.color
    };

    try {
        await axios.post(`http://localhost:8080/api/cart/add?username=${username}`, cartItem);
        alert(`Đã thêm "${cartItem.name} - ${cartItem.color}" vào giỏ hàng!`);
        window.dispatchEvent(new Event('storage'));
    } catch (error) {
        console.error(error);
        alert("Lỗi khi thêm vào giỏ hàng!");
    }
};

onMounted(() => {
    fetchProductDetail();
    checkRole(); // 🔥 Gọi hàm check role khi vào trang
});
</script>

<template>
    <div class="product-detail-page">
        <div v-if="loading" class="loading-state">Đang tải dữ liệu...</div>

        <div class="container" v-if="product">
            <div class="breadcrumb">
                Trang chủ / {{ product.categories_ID }} / {{ product.name }}
            </div>

            <div class="product-main">
                <div class="product-gallery">
                    <div class="main-image">
                        <img :src="displayImage" :alt="product.name">
                    </div>
                    <div class="sub-images" v-if="product.gallery">
                        <div class="sub-item" v-for="(img, idx) in product.gallery" :key="idx">
                            <img :src="img">
                        </div>
                    </div>
                </div>

                <div class="product-info">
                    <h1 class="product-title">{{ product.name }}</h1>

                    <div class="price-box">
                        <span class="current-price">{{ formatPrice(displayPrice) }}</span>
                    </div>

                    <div class="options-group" v-if="product.options">
                        <p class="option-label">Chọn phiên bản bộ nhớ:</p>
                        <div class="option-list">
                            <button v-for="(opt, index) in product.options" :key="index"
                                :class="{ active: selectedOptionIndex === index }" @click="selectOption(index)"
                                class="option-btn">
                                {{ opt.storage }}
                            </button>
                        </div>
                    </div>

                    <div class="options-group" v-if="currentOption">
                        <p class="option-label">Chọn màu sắc:</p>
                        <div class="option-list">
                            <button v-for="(variant, index) in currentOption.variants" :key="index"
                                :class="{ active: selectedVariantIndex === index }"
                                @click="selectedVariantIndex = index" class="option-btn color-btn">
                                <span class="color-dot" :style="{ backgroundColor: variant.hex_code }"></span>
                                {{ variant.color }}
                                <span class="sub-price">{{ formatPrice(variant.price) }}</span>
                            </button>
                        </div>
                    </div>

                    <div class="stock-status" v-if="currentVariant">
                        <i class="bi bi-check-circle-fill"></i>
                        Còn lại: <strong>{{ currentVariant.stock }}</strong> sản phẩm
                    </div>

                    <div class="action-buttons">

                        <template v-if="!isStaffOrAdmin">
                            <button class="btn-buy-now">
                                <strong>MUA NGAY</strong>
                                <span>Giao nhanh từ 2 giờ hoặc nhận tại cửa hàng</span>
                            </button>

                            <button class="btn-add-cart" @click="addToCart">
                                <i class="bi bi-cart-plus"></i>
                                <strong>Thêm vào giỏ</strong>
                            </button>
                        </template>

                        <div v-else class="admin-warning">
                            <i class="bi bi-exclamation-triangle-fill"></i>
                            <span>Tài khoản Quản trị/Nhân viên không được phép đặt hàng.</span>
                        </div>

                    </div>

                    <div class="specs-preview" v-if="product.specs">
                        <ul>
                            <li><i class="bi bi-cpu"></i> {{ product.specs.cpu }}</li>
                            <li><i class="bi bi-phone"></i> {{ product.specs.screen }}</li>
                            <li><i class="bi bi-camera"></i> {{ product.specs.camera }}</li>
                            <li><i class="bi bi-battery-charging"></i> {{ product.specs.battery }}</li>
                        </ul>
                    </div>
                </div>
            </div>

            <div class="product-bottom">
                <div class="description-box">
                    <h3>Đặc điểm nổi bật</h3>
                    <p>{{ product.description }}</p>
                </div>

                <div class="specs-box" v-if="product.specs">
                    <h3>Thông số kỹ thuật</h3>
                    <table class="specs-table">
                        <tbody>
                            <tr>
                                <td>Màn hình</td>
                                <td>{{ product.specs.screen }}</td>
                            </tr>
                            <tr>
                                <td>Camera</td>
                                <td>{{ product.specs.camera }}</td>
                            </tr>
                            <tr>
                                <td>CPU</td>
                                <td>{{ product.specs.cpu }}</td>
                            </tr>
                            <tr>
                                <td>RAM</td>
                                <td>{{ product.specs.ram }}</td>
                            </tr>
                            <tr>
                                <td>Pin</td>
                                <td>{{ product.specs.battery }}</td>
                            </tr>
                            <tr>
                                <td>Trọng lượng</td>
                                <td>{{ product.specs.weight }}</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* GIỮ NGUYÊN CSS CŨ CỦA BẠN */
/* ... (Bạn copy lại đoạn CSS cũ vào đây nhé, mình lược bớt cho gọn) ... */

/* THÊM CSS MỚI CHO CẢNH BÁO ADMIN */
.admin-warning {
    background-color: #fff3cd;
    color: #856404;
    border: 1px solid #ffeeba;
    padding: 15px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;
    font-weight: 500;
    width: 100%;
}

.admin-warning i {
    font-size: 18px;
}

/* CSS BUTTONS (Nhắc lại để đảm bảo không mất) */
.action-buttons {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
}

.btn-buy-now {
    flex: 2;
    background: linear-gradient(#f52f32, #e11b1e);
    color: white;
    border: none;
    padding: 10px;
    border-radius: 8px;
    cursor: pointer;
    text-transform: uppercase;
    transition: 0.3s;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}

.btn-buy-now:hover {
    background: linear-gradient(#e11b1e, #c91619);
}

.btn-buy-now strong {
    display: block;
    font-size: 18px;
    margin-bottom: 2px;
}

.btn-buy-now span {
    font-size: 11px;
    text-transform: none;
    opacity: 0.9;
}

.btn-add-cart {
    flex: 1;
    background: #fff;
    color: #d70018;
    border: 2px solid #d70018;
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    transition: 0.2s;
}

.btn-add-cart:hover {
    background: #ffebeb;
}

.btn-add-cart i {
    font-size: 24px;
    margin-bottom: 2px;
}

.btn-add-cart strong {
    font-size: 13px;
    text-transform: capitalize;
}

/* Các class khác giữ nguyên */
.product-detail-page {
    background: #f4f6f8;
    min-height: 100vh;
    padding-bottom: 40px;
}

.container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 15px;
}

.breadcrumb {
    padding: 15px 0;
    color: #666;
    font-size: 14px;
}

.loading-state {
    text-align: center;
    padding: 50px;
    font-size: 18px;
    color: #666;
}

.product-main {
    display: grid;
    grid-template-columns: 5fr 7fr;
    gap: 30px;
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.main-image {
    width: 100%;
    height: 450px;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 10px;
    padding: 20px;
}

.main-image img {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
    transition: 0.3s;
}

.sub-images {
    display: flex;
    gap: 10px;
    overflow-x: auto;
}

.sub-item {
    width: 70px;
    height: 70px;
    border: 1px solid #ddd;
    border-radius: 4px;
    padding: 5px;
    cursor: pointer;
}

.sub-item img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.product-title {
    font-size: 26px;
    font-weight: 700;
    margin-bottom: 15px;
    line-height: 1.3;
}

.price-box {
    margin-bottom: 20px;
}

.current-price {
    font-size: 32px;
    font-weight: bold;
    color: #d70018;
}

.options-group {
    margin-bottom: 20px;
}

.option-label {
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 10px;
}

.option-list {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.option-btn {
    border: 1px solid #ddd;
    background: #fff;
    padding: 10px 20px;
    border-radius: 8px;
    cursor: pointer;
    font-size: 14px;
    transition: all 0.2s;
    min-width: 80px;
}

.option-btn:hover {
    border-color: #d70018;
}

.option-btn.active {
    border-color: #d70018;
    background: #fff2f2;
    color: #d70018;
    font-weight: 600;
    position: relative;
}

.option-btn.active::after {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 0;
    height: 0;
    border-style: solid;
    border-width: 0 20px 20px 0;
    border-color: transparent #d70018 transparent transparent;
}

.color-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    padding: 8px 15px;
}

.color-dot {
    width: 20px;
    height: 20px;
    border-radius: 50%;
    border: 1px solid #ccc;
    display: inline-block;
}

.sub-price {
    font-size: 11px;
    color: #666;
    font-weight: normal;
}

.stock-status {
    color: #28a745;
    font-size: 14px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 5px;
}

.specs-preview {
    background: #f9f9f9;
    padding: 15px;
    border-radius: 8px;
    margin-top: 20px;
}

.specs-preview ul {
    list-style: none;
    padding: 0;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 10px;
}

.specs-preview li {
    font-size: 13px;
    color: #555;
    display: flex;
    align-items: center;
    gap: 8px;
}

.product-bottom {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: 30px;
    margin-top: 30px;
}

.description-box,
.specs-box {
    background: #fff;
    padding: 25px;
    border-radius: 12px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

h3 {
    font-size: 20px;
    margin-bottom: 20px;
    border-bottom: 1px solid #eee;
    padding-bottom: 10px;
}

.specs-table {
    width: 100%;
    border-collapse: collapse;
}

.specs-table td {
    padding: 12px;
    border-bottom: 1px solid #f0f0f0;
    font-size: 14px;
}

.specs-table tr:nth-child(odd) {
    background: #fcfcfc;
}

.specs-table td:first-child {
    color: #666;
    font-weight: 500;
    width: 40%;
}

@media (max-width: 992px) {
    .product-main {
        grid-template-columns: 1fr;
    }

    .product-bottom {
        grid-template-columns: 1fr;
    }
}
</style>