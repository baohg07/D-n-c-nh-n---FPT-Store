<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();

// --- STATE ---
const cartItems = ref([]);
const addresses = ref([]);
const isLoading = ref(false);
const isProcessing = ref(false); // Loading khi bấm nút đặt hàng

// Dữ liệu form đặt hàng
const selectedAddressId = ref(null); // ID của địa chỉ đang chọn
const paymentMethod = ref('COD');    // Mặc định thanh toán khi nhận hàng
const note = ref('');

// Lấy username
const getUsername = () => {
    const userJson = localStorage.getItem('user');
    if (!userJson) return null;
    return JSON.parse(userJson).username;
};

// --- 1. LOAD DỮ LIỆU ---
const initData = async () => {
    const username = getUsername();
    if (!username) {
        router.push('/login');
        return;
    }

    isLoading.value = true;
    try {
        // Gọi song song 2 API cho nhanh
        const [cartRes, addrRes] = await Promise.all([
            axios.get(`http://localhost:8080/api/cart?username=${username}`),
            axios.get(`http://localhost:8080/api/address?username=${username}`)
        ]);

        // 1. Xử lý Giỏ hàng
        if (cartRes.data && cartRes.data.data) {
            cartItems.value = cartRes.data.data;
            if (cartItems.value.length === 0) {
                alert("Giỏ hàng trống!");
                router.push('/');
            }
        }

        // 2. Xử lý Địa chỉ
        if (addrRes.data && addrRes.data.data) {
            addresses.value = addrRes.data.data;

            // Tự động chọn địa chỉ mặc định
            const defaultAddr = addresses.value.find(a => a.is_default);
            if (defaultAddr) {
                selectedAddressId.value = defaultAddr.address_id;
            } else if (addresses.value.length > 0) {
                selectedAddressId.value = addresses.value[0].address_id;
            }
        }

    } catch (error) {
        console.error(error);
        alert("Lỗi tải dữ liệu!");
    } finally {
        isLoading.value = false;
    }
};

// --- COMPUTED ---
const totalPrice = computed(() => {
    return cartItems.value.reduce((total, item) => total + (item.price * item.quantity), 0);
});

// Phí ship giả định (Có thể nâng cấp logic tính theo tỉnh thành sau này)
const shippingFee = computed(() => {
    return totalPrice.value > 5000000 ? 0 : 30000; // Miễn phí nếu > 5 triệu
});

const finalTotal = computed(() => totalPrice.value + shippingFee.value);

const formatPrice = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

// --- 2. XỬ LÝ ĐẶT HÀNG ---
const placeOrder = async () => {
    // Validate
    if (!selectedAddressId.value) {
        alert("Vui lòng chọn địa chỉ giao hàng!");
        return;
    }
    if (cartItems.value.length === 0) {
        alert("Giỏ hàng trống!");
        return;
    }

    const username = getUsername();

    // Tìm ra object Address đầy đủ từ ID đang chọn
    const selectedAddrObj = addresses.value.find(a => a.address_id === selectedAddressId.value);

    // Chuẩn bị payload gửi xuống Backend
    const orderRequest = {
        username: username,
        shippingAddress: selectedAddrObj, // Gửi cả object địa chỉ để lưu snapshot
        paymentMethod: paymentMethod.value,
        note: note.value
    };

    if (!confirm("Xác nhận đặt hàng?")) return;

    isProcessing.value = true;
    try {
        const res = await axios.post(`http://localhost:8080/api/order/checkout`, orderRequest);

        // Thành công
        alert("Đặt hàng thành công! Mã đơn: " + res.data.orderId);

        // Update lại Header (Giỏ hàng về 0)
        window.dispatchEvent(new Event('storage'));

        // Chuyển hướng sang trang lịch sử đơn hàng (Làm sau) hoặc về trang chủ
        router.push('/');

    } catch (error) {
        console.error(error);
        // Hiển thị lỗi từ Backend (VD: Hết hàng, Quá số lượng...)
        const msg = error.response?.data?.message || "Lỗi khi đặt hàng!";
        alert(msg);
    } finally {
        isProcessing.value = false;
    }
};

onMounted(() => {
    initData();
});
</script>

<template>
    <div class="checkout-page">
        <div class="container">
            <h1 class="page-title">Thanh Toán</h1>

            <div v-if="isLoading" class="loading">Đang tải dữ liệu...</div>

            <div v-else class="checkout-layout">

                <div class="left-col">

                    <div class="section-box address-section">
                        <div class="section-header">
                            <h3><i class="bi bi-geo-alt-fill"></i> Địa chỉ nhận hàng</h3>
                            <router-link to="/user/address" class="btn-manage">Quản lý địa chỉ</router-link>
                        </div>

                        <div v-if="addresses.length === 0" class="empty-address">
                            <p>Bạn chưa có địa chỉ nào.</p>
                            <router-link to="/user/address">Thêm địa chỉ ngay</router-link>
                        </div>

                        <div class="address-list" v-else>
                            <label class="address-item" v-for="addr in addresses" :key="addr.address_id"
                                :class="{ active: selectedAddressId === addr.address_id }">
                                <input type="radio" :value="addr.address_id" v-model="selectedAddressId">
                                <div class="addr-info">
                                    <p><strong>{{ addr.recipientName || 'Người nhận' }} ({{ addr.phone }})</strong></p>
                                    <p>{{ addr.detail }}</p>
                                    <p>{{ addr.ward }}, {{ addr.district }}, {{ addr.province }}</p>
                                </div>
                            </label>
                        </div>
                    </div>

                    <div class="section-box payment-section">
                        <h3><i class="bi bi-credit-card-2-front-fill"></i> Phương thức thanh toán</h3>
                        <div class="payment-options">
                            <label class="payment-item" :class="{ active: paymentMethod === 'COD' }">
                                <input type="radio" value="COD" v-model="paymentMethod">
                                <div class="pay-icon"><i class="bi bi-cash-coin"></i></div>
                                <span>Thanh toán khi nhận hàng (COD)</span>
                            </label>

                            <label class="payment-item" :class="{ active: paymentMethod === 'BANKING' }">
                                <input type="radio" value="BANKING" v-model="paymentMethod">
                                <div class="pay-icon"><i class="bi bi-qr-code"></i></div>
                                <span>Chuyển khoản ngân hàng (QR Code)</span>
                            </label>
                        </div>
                    </div>

                    <div class="section-box note-section">
                        <h3><i class="bi bi-pencil-square"></i> Ghi chú đơn hàng</h3>
                        <textarea v-model="note" placeholder="Nhập ghi chú cho người bán (nếu có)..."></textarea>
                    </div>

                </div>

                <div class="right-col">
                    <div class="order-summary">
                        <h3>Đơn hàng ({{ cartItems.length }} sản phẩm)</h3>

                        <div class="order-items-scroll">
                            <div class="mini-item" v-for="item in cartItems" :key="item.productId + item.color">
                                <img :src="item.image">
                                <div class="mini-info">
                                    <div class="name">{{ item.name }}</div>
                                    <div class="variant">{{ item.storage }} - {{ item.color }}</div>
                                    <div class="qty-price">
                                        x{{ item.quantity }} &nbsp; <strong>{{ formatPrice(item.price) }}</strong>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="divider"></div>

                        <div class="summary-row">
                            <span>Tạm tính:</span>
                            <span>{{ formatPrice(totalPrice) }}</span>
                        </div>
                        <div class="summary-row">
                            <span>Phí vận chuyển:</span>
                            <span>{{ shippingFee === 0 ? 'Miễn phí' : formatPrice(shippingFee) }}</span>
                        </div>

                        <div class="divider"></div>

                        <div class="summary-row total">
                            <span>Tổng cộng:</span>
                            <span class="final-price">{{ formatPrice(finalTotal) }}</span>
                        </div>

                        <button class="btn-submit-order" @click="placeOrder" :disabled="isProcessing">
                            {{ isProcessing ? 'ĐANG XỬ LÝ...' : 'ĐẶT HÀNG' }}
                        </button>
                    </div>
                </div>

            </div>
        </div>
    </div>
</template>

<style scoped>
.checkout-page {
    background: #f4f6f8;
    min-height: 90vh;
    padding: 30px 0;
}

.container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 15px;
}

.page-title {
    font-size: 22px;
    font-weight: 700;
    margin-bottom: 20px;
    color: #333;
}

.loading {
    text-align: center;
    margin-top: 50px;
    color: #666;
}

.checkout-layout {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: 20px;
}

/* LEFT COLUMN STYLES */
.section-box {
    background: #fff;
    padding: 20px;
    border-radius: 10px;
    margin-bottom: 20px;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.03);
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
}

.section-box h3 {
    font-size: 16px;
    font-weight: 700;
    color: #333;
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
}

.section-box h3 i {
    color: #d70018;
}

.btn-manage {
    font-size: 13px;
    color: #007bff;
    text-decoration: none;
}

/* ADDRESS LIST */
.address-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.address-item {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    border: 1px solid #ddd;
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
    transition: 0.2s;
}

.address-item:hover {
    border-color: #aaa;
}

.address-item.active {
    border-color: #d70018;
    background-color: #fff9f9;
}

.address-item input {
    margin-top: 4px;
    accent-color: #d70018;
}

.addr-info p {
    margin: 0 0 4px;
    font-size: 14px;
    color: #555;
}

.addr-info p:first-child {
    color: #333;
    font-size: 15px;
}

/* PAYMENT */
.payment-options {
    display: flex;
    flex-direction: column;
    gap: 10px;
    margin-top: 15px;
}

.payment-item {
    display: flex;
    align-items: center;
    gap: 12px;
    border: 1px solid #ddd;
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
}

.payment-item.active {
    border-color: #d70018;
    background-color: #fff9f9;
}

.payment-item input {
    accent-color: #d70018;
}

.pay-icon {
    font-size: 20px;
    color: #555;
}

/* NOTE */
textarea {
    width: 100%;
    border: 1px solid #ddd;
    border-radius: 6px;
    padding: 10px;
    outline: none;
    margin-top: 10px;
    min-height: 80px;
    font-family: inherit;
}

textarea:focus {
    border-color: #d70018;
}

/* RIGHT COLUMN (SUMMARY) */
.order-summary {
    background: #fff;
    padding: 20px;
    border-radius: 10px;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.03);
    position: sticky;
    top: 20px;
}

.order-summary h3 {
    font-size: 16px;
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
}

.order-items-scroll {
    max-height: 300px;
    overflow-y: auto;
    margin-bottom: 15px;
    padding-right: 5px;
}

.mini-item {
    display: flex;
    gap: 10px;
    margin-bottom: 12px;
}

.mini-item img {
    width: 50px;
    height: 50px;
    object-fit: contain;
    border: 1px solid #eee;
    border-radius: 4px;
}

.mini-info {
    flex: 1;
    font-size: 13px;
}

.mini-info .name {
    font-weight: 600;
    color: #333;
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.mini-info .variant {
    color: #777;
    margin: 2px 0;
    font-size: 12px;
}

.mini-info .qty-price {
    color: #333;
}

.divider {
    border-top: 1px dashed #ddd;
    margin: 15px 0;
}

.summary-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    font-size: 14px;
    color: #555;
}

.summary-row.total {
    font-size: 16px;
    font-weight: 700;
    color: #333;
    margin-top: 5px;
}

.final-price {
    color: #d70018;
    font-size: 20px;
}

.btn-submit-order {
    width: 100%;
    background: linear-gradient(to right, #f02b2b, #d70018);
    color: white;
    border: none;
    padding: 14px;
    border-radius: 8px;
    font-weight: 700;
    font-size: 16px;
    cursor: pointer;
    margin-top: 20px;
    transition: 0.3s;
}

.btn-submit-order:hover {
    box-shadow: 0 4px 12px rgba(215, 0, 24, 0.3);
    transform: translateY(-1px);
}

.btn-submit-order:disabled {
    background: #ccc;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
}

/* RESPONSIVE */
@media (max-width: 992px) {
    .checkout-layout {
        grid-template-columns: 1fr;
    }
}
</style>