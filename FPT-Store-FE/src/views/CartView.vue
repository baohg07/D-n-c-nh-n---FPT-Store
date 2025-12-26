<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const cartItems = ref([]);
const isLoading = ref(false);

// Hàm lấy username an toàn
const getUsername = () => {
    const userJson = localStorage.getItem('user');
    if (!userJson) return null;
    return JSON.parse(userJson).username;
};

// 1. LOAD GIỎ HÀNG
const loadCart = async () => {
    const username = getUsername();
    if (!username) {
        // Nếu chưa đăng nhập, chuyển hướng hoặc thông báo
        // router.push('/login'); 
        return;
    }

    isLoading.value = true;
    try {
        const res = await axios.get(`http://localhost:8080/api/cart?username=${username}`);
        if (res.data && res.data.data) {
            cartItems.value = res.data.data;
        } else {
            cartItems.value = [];
        }
    } catch (error) {
        console.error("Lỗi lấy giỏ hàng:", error);
    } finally {
        isLoading.value = false;
    }
};

// 2. TÍNH TỔNG TIỀN
const totalPrice = computed(() => {
    return cartItems.value.reduce((total, item) => total + (item.price * item.quantity), 0);
});

const formatPrice = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

// 3. CẬP NHẬT SỐ LƯỢNG (Gọi API PUT)
const updateCartItem = async (item, newQuantity) => {
    const username = getUsername();
    if (!username) return;

    try {
        // Tạm thời update trên UI trước cho mượt
        const oldQuantity = item.quantity;
        item.quantity = newQuantity;

        // Gọi API Backend
        await axios.put(`http://localhost:8080/api/cart/update?username=${username}`, {
            productId: item.productId,
            storage: item.storage,
            color: item.color,
            quantity: newQuantity
        });

        // Update Header
        window.dispatchEvent(new Event('storage'));

    } catch (error) {
        console.error("Lỗi cập nhật:", error);
        // Nếu lỗi (ví dụ: quá 3 sp, hết hàng), Backend trả về 400
        // Hiển thị thông báo lỗi từ Backend
        const msg = error.response?.data?.message || "Có lỗi xảy ra!";
        alert(msg);

        loadCart(); // Load lại dữ liệu cũ để đồng bộ
    }
};

const increaseQty = (index) => {
    const item = cartItems.value[index];
    updateCartItem(item, item.quantity + 1);
};

const decreaseQty = (index) => {
    const item = cartItems.value[index];
    if (item.quantity > 1) {
        updateCartItem(item, item.quantity - 1);
    } else {
        if (confirm("Bạn muốn xóa sản phẩm này?")) removeItem(index);
    }
};

// 4. XÓA SẢN PHẨM (Gọi API DELETE)
const removeItem = async (index) => {
    const username = getUsername();
    const item = cartItems.value[index];
    if (!username) return;

    if (!confirm("Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng?")) return;

    try {
        // Xóa trên UI
        cartItems.value.splice(index, 1);

        // Gọi API
        await axios.delete(`http://localhost:8080/api/cart/remove`, {
            params: {
                username: username,
                productId: item.productId,
                storage: item.storage,
                color: item.color
            }
        });

        window.dispatchEvent(new Event('storage')); // Update Header

    } catch (error) {
        console.error("Lỗi xóa sản phẩm:", error);
        alert("Không thể xóa sản phẩm!");
        loadCart(); // Revert
    }
};

onMounted(() => {
    loadCart();
});
</script>

<template>
    <div class="cart-page">
        <div class="container">
            <h1 class="page-title">Giỏ hàng của bạn</h1>

            <div v-if="isLoading" class="loading-state">
                <div class="spinner"></div> Đang tải giỏ hàng...
            </div>

            <div v-else-if="cartItems.length === 0" class="empty-cart">
                <i class="bi bi-cart-x"></i>
                <p>Giỏ hàng đang trống</p>
                <button @click="router.push('/')" class="btn-continue">Về trang chủ mua sắm</button>
            </div>

            <div v-else class="cart-layout">
                <div class="cart-list">
                    <div class="cart-item" v-for="(item, index) in cartItems" :key="index">

                        <div class="item-img">
                            <img :src="item.image" :alt="item.name">
                        </div>

                        <div class="item-info">
                            <h3 class="item-name">{{ item.name }}</h3>
                            <p class="item-variant">
                                <span>{{ item.storage }}</span> - <span>{{ item.color }}</span>
                            </p>
                            <p class="item-price">{{ formatPrice(item.price) }}</p>
                        </div>

                        <div class="item-actions">
                            <div class="quantity-control">
                                <button @click="decreaseQty(index)" :disabled="isLoading">-</button>
                                <input type="number" v-model="item.quantity" readonly>
                                <button @click="increaseQty(index)" :disabled="isLoading">+</button>
                            </div>

                            <button class="btn-remove" @click="removeItem(index)">
                                <i class="bi bi-trash"></i> Xóa
                            </button>
                        </div>
                    </div>
                </div>

                <div class="cart-summary">
                    <div class="summary-box">
                        <h3>Thông tin đơn hàng</h3>

                        <div class="summary-row">
                            <span>Tạm tính ({{ cartItems.length }} sản phẩm):</span>
                            <span>{{ formatPrice(totalPrice) }}</span>
                        </div>

                        <div class="summary-row discount">
                            <span>Giảm giá:</span>
                            <span>0 ₫</span>
                        </div>

                        <div class="divider"></div>

                        <div class="summary-row total">
                            <span>Tổng cộng:</span>
                            <span class="total-price">{{ formatPrice(totalPrice) }}</span>
                        </div>
                        <p class="vat-note">(Đã bao gồm VAT)</p>

                        <div class="cart-summary">
                            <div class="summary-box">
                                <router-link to="/checkout" class="btn-checkout">
                                    TIẾN HÀNH ĐẶT HÀNG
                                </router-link>

                                <button class="btn-continue-shop" @click="router.push('/')">Chọn thêm sản phẩm
                                    khác</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
.btn-checkout {
    display: block;
    /* Thêm dòng này để thẻ a full width */
    text-align: center;
    /* Thêm dòng này để căn giữa chữ */
    text-decoration: none;
    /* Bỏ gạch chân */

    width: 100%;
    background: linear-gradient(to right, #f02b2b, #d70018);
    color: white;
    border: none;
    padding: 14px;
    border-radius: 8px;
    font-weight: 700;
    font-size: 16px;
    cursor: pointer;
    text-transform: uppercase;
    margin-bottom: 12px;
    transition: 0.3s;
    box-shadow: 0 4px 10px rgba(215, 0, 24, 0.2);
}

/* GENERAL LAYOUT */
.cart-page {
    background: #ffffff;
    min-height: 80vh;
    padding: 30px 0;
}

.page-title {
    font-size: 24px;
    font-weight: 700;
    margin-bottom: 20px;
    color: #333;
}

/* LOADING & EMPTY */
.loading-state {
    text-align: center;
    padding: 50px;
    font-size: 16px;
    color: #666;
}

.empty-cart {
    background: #fff;
    border-radius: 12px;
    padding: 60px 20px;
    text-align: center;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
}

.empty-cart i {
    font-size: 60px;
    color: #ddd;
    margin-bottom: 15px;
    display: block;
}

.empty-cart p {
    font-size: 18px;
    color: #666;
    margin-bottom: 20px;
}

.btn-continue {
    background: #d70018;
    color: white;
    border: none;
    padding: 12px 24px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
    transition: 0.3s;
}

.btn-continue:hover {
    background: #b30014;
}

/* CART LIST */
.cart-layout {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: 20px;
}

.cart-list {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
}

.cart-item {
    display: flex;
    gap: 15px;
    padding-bottom: 20px;
    border-bottom: 1px solid #eee;
    margin-bottom: 20px;
}

.cart-item:last-child {
    border-bottom: none;
    margin-bottom: 0;
    padding-bottom: 0;
}

.item-img {
    width: 100px;
    height: 100px;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 5px;
}

.item-img img {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
}

.item-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
}

.item-name {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 6px;
    color: #333;
    line-height: 1.4;
}

.item-variant {
    font-size: 13px;
    color: #777;
    margin-bottom: 6px;
    background: #f5f5f5;
    width: fit-content;
    padding: 2px 8px;
    border-radius: 4px;
}

.item-price {
    color: #d70018;
    font-weight: 700;
    font-size: 16px;
}

/* QUANTITY & ACTIONS */
.item-actions {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    justify-content: space-between;
}

.quantity-control {
    display: flex;
    border: 1px solid #ddd;
    border-radius: 4px;
    height: 32px;
}

.quantity-control button {
    background: #fff;
    border: none;
    width: 30px;
    cursor: pointer;
    font-size: 16px;
    color: #333;
    transition: 0.2s;
}

.quantity-control button:hover {
    background: #f0f0f0;
}

.quantity-control input {
    width: 40px;
    border: none;
    border-left: 1px solid #ddd;
    border-right: 1px solid #ddd;
    text-align: center;
    font-size: 14px;
    font-weight: 600;
    outline: none;
}

.btn-remove {
    background: none;
    border: none;
    color: #999;
    cursor: pointer;
    font-size: 13px;
    display: flex;
    align-items: center;
    gap: 4px;
    transition: 0.2s;
}

.btn-remove:hover {
    color: #d70018;
}

/* SUMMARY BOX */
.summary-box {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
    position: sticky;
    top: 20px;
}

.summary-box h3 {
    font-size: 18px;
    margin-bottom: 20px;
    border-bottom: 1px solid #eee;
    padding-bottom: 10px;
}

.summary-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    font-size: 14px;
    color: #555;
}

.summary-row.total {
    font-size: 18px;
    font-weight: 700;
    color: #333;
    margin-top: 15px;
}

.total-price {
    color: #d70018;
    font-size: 20px;
}

.vat-note {
    text-align: right;
    font-size: 12px;
    color: #999;
    margin-top: -8px;
    margin-bottom: 20px;
}

.divider {
    border-top: 1px dashed #ddd;
    margin: 10px 0;
}

.btn-checkout {
    width: 100%;
    background: linear-gradient(to right, #f02b2b, #d70018);
    color: white;
    border: none;
    padding: 14px;
    border-radius: 8px;
    font-weight: 700;
    font-size: 16px;
    cursor: pointer;
    text-transform: uppercase;
    margin-bottom: 12px;
    transition: 0.3s;
    box-shadow: 0 4px 10px rgba(215, 0, 24, 0.2);
}

.btn-checkout:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(215, 0, 24, 0.3);
}

.btn-continue-shop {
    width: 100%;
    background: #fff;
    color: #d70018;
    border: 1px solid #d70018;
    padding: 12px;
    border-radius: 8px;
    font-weight: 600;
    cursor: pointer;
    text-transform: uppercase;
    font-size: 13px;
    transition: 0.3s;
}

.btn-continue-shop:hover {
    background: #fff5f5;
}

/* RESPONSIVE */
@media (max-width: 992px) {
    .cart-layout {
        grid-template-columns: 1fr;
    }

    .summary-box {
        position: static;
        margin-top: 20px;
    }
}
</style>