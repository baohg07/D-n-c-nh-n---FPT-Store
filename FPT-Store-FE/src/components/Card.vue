<script setup>
import { useRouter } from 'vue-router';

const props = defineProps({
    id: String, // <--- 1. THÊM PROP ID
    image: String,
    title: String,
    description: String,
    price: Number
})

const router = useRouter();

// 2. Hàm chuyển hướng
const goToDetail = () => {
    if (props.id) {
        router.push(`/product/${props.id}`);
    }
}

const formatPrice = (value) => {
    if (!value) return 'Liên hệ';
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}
</script>

<template>
    <div class="card-item" @click="goToDetail">
        <div class="card-item-image">
            <img :src="image" :alt="title">
        </div>

        <div class="card-item-content">
            <h3 class="card-item-title">{{ title }}</h3>
            <p class="card-item-price">{{ formatPrice(price) }}</p>
            <p class="card-item-description">{{ description }}</p>
        </div>

        <div class="card-item-actions">
            <button class="detail-btn" @click.stop="goToDetail">Chi tiết</button>
        </div>
    </div>
</template>

<style scoped>
.card-item {
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    height: 100%;
    gap: 12px;
    background: #fff;
    padding: 16px;
    border-radius: 12px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
    transition: all 0.25s ease;
    cursor: pointer;
    border: 1px solid transparent;
    /* Tránh giật layout khi hover */
}

.card-item:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
    border-color: #e0e0e0;
}

.card-item-image {
    width: 100%;
    height: 180px;
    overflow: hidden;
    border-radius: 8px;
    background: #fff;
    /* Đổi nền trắng cho sạch */
    display: flex;
    justify-content: center;
    align-items: center;
    margin-bottom: 8px;
}

.card-item-image img {
    max-width: 90%;
    max-height: 90%;
    object-fit: contain;
    transition: 0.25s ease;
}

.card-item:hover .card-item-image img {
    transform: scale(1.05);
}

.card-item-content {
    display: flex;
    flex-direction: column;
    gap: 4px;
    flex-grow: 1;
}

.card-item-title {
    font-size: 15px;
    font-weight: 600;
    color: #333;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    line-height: 1.4;
    min-height: 42px;
    /* Giữ khung luôn cao bằng 2 dòng chữ để đều nhau */
}

/* ⭐ STYLE GIÁ TIỀN ⭐ */
.card-item-price {
    font-size: 16px;
    font-weight: 700;
    color: #d70018;
    /* Màu đỏ đặc trưng */
    margin: 4px 0;
}

.card-item-description {
    font-size: 12px;
    color: #777;
    background: #f3f4f6;
    padding: 4px 8px;
    border-radius: 4px;
    width: fit-content;
    /* Chỉ rộng bằng nội dung */

    display: -webkit-box;
    -webkit-line-clamp: 1;
    /* Chỉ hiện 1 dòng mô tả cho gọn */
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.card-item-actions {
    margin-top: 12px;
}

.detail-btn {
    background: #d70018;
    color: #fff;
    border: none;
    padding: 8px 12px;
    font-size: 14px;
    border-radius: 8px;
    cursor: pointer;
    transition: 0.2s ease;
    width: 100%;
    text-align: center;
    font-weight: 600;
}

.detail-btn:hover {
    background: #bb0000;
    box-shadow: 0 4px 8px rgba(215, 0, 24, 0.3);
}
</style>