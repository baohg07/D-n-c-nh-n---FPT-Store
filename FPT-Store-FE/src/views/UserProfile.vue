<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router'; // Import router để chuyển trang

const router = useRouter();

// --- STATE ---
const isLoading = ref(false);
const profile = ref({
    username: '',
    email: '',
    fullname: '',
    // Đã xóa phone
    gender: 'Khác',
    birthday: null
});

// Biến phụ để binding ngày sinh
const birthdayString = ref('');

const getUsername = () => {
    const userJson = localStorage.getItem('user');
    if (!userJson) return null;
    return JSON.parse(userJson).username;
};

// --- 1. LOAD DỮ LIỆU ---
const fetchProfile = async () => {
    const username = getUsername();
    if (!username) {
        router.push('/login'); // Chưa đăng nhập thì đá về login
        return;
    }

    isLoading.value = true;
    try {
        const res = await axios.get(`http://localhost:8080/api/user/profile?username=${username}`);

        if (res.data && res.data.data) {
            profile.value = res.data.data;

            if (profile.value.birthday) {
                const date = new Date(profile.value.birthday);
                birthdayString.value = date.toISOString().split('T')[0];
            }
        }
    } catch (error) {
        console.error("Lỗi tải hồ sơ:", error);
    } finally {
        isLoading.value = false;
    }
};

// --- 2. CẬP NHẬT DỮ LIỆU ---
const updateProfile = async () => {
    try {
        if (birthdayString.value) {
            const date = new Date(birthdayString.value);
            profile.value.birthday = date.getTime();
        }

        await axios.put(`http://localhost:8080/api/user/update`, profile.value);
        alert("Cập nhật thông tin thành công!");

    } catch (error) {
        console.error(error);
        alert("Có lỗi xảy ra khi cập nhật!");
    }
};

// --- 3. ĐĂNG XUẤT ---
const handleLogout = () => {
    if (confirm("Bạn có chắc chắn muốn đăng xuất?")) {
        // 1. Xóa thông tin user trong LocalStorage
        localStorage.removeItem('user');
        localStorage.removeItem('cart'); // Xóa luôn giỏ hàng tạm (tùy chọn)

        // 2. Bắn sự kiện để Header cập nhật lại giao diện (ẩn icon user, hiện nút login)
        window.dispatchEvent(new Event('user-login-changed'));
        window.dispatchEvent(new Event('storage'));

        // 3. Chuyển hướng về trang đăng nhập
        router.push('/login');
    }
};

onMounted(() => {
    fetchProfile();
});
</script>

<template>
    <div class="profile-page">
        <div class="container">
            <h1 class="page-title">Thông tin tài khoản</h1>

            <div class="profile-layout">

                <aside class="sidebar">
                    <div class="user-brief">
                        <div class="avatar-circle">
                            {{ profile.username ? profile.username.charAt(0).toUpperCase() : 'U' }}
                        </div>
                        <div class="info">
                            <strong>{{ profile.fullname || profile.username }}</strong>
                            <span class="edit-profile"><i class="bi bi-pencil"></i> Sửa hồ sơ</span>
                        </div>
                    </div>

                    <nav class="side-nav">
                        <router-link to="/user/profile" class="nav-item active">
                            <i class="bi bi-person"></i> Hồ sơ của tôi
                        </router-link>
                        <router-link to="/user/address" class="nav-item">
                            <i class="bi bi-geo-alt"></i> Sổ địa chỉ
                        </router-link>
                        <router-link to="/cart" class="nav-item">
                            <i class="bi bi-cart"></i> Giỏ hàng
                        </router-link>

                        <button class="nav-item logout-btn" @click="handleLogout">
                            <i class="bi bi-box-arrow-right"></i> Đăng xuất
                        </button>
                    </nav>
                </aside>

                <main class="main-content">
                    <div class="content-header">
                        <h3>Hồ Sơ Của Tôi</h3>
                        <p>Quản lý thông tin hồ sơ để bảo mật tài khoản</p>
                    </div>

                    <div v-if="isLoading" class="loading-state">Đang tải thông tin...</div>

                    <form v-else @submit.prevent="updateProfile" class="profile-form">

                        <div class="form-group">
                            <label>Tên đăng nhập</label>
                            <div class="static-text">{{ profile.username }}</div>
                        </div>

                        <div class="form-group">
                            <label>Email</label>
                            <div class="static-text">
                                {{ profile.email }}
                                <span class="verified"><i class="bi bi-check-circle-fill"></i> Đã xác thực</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <label>Họ và tên</label>
                            <input type="text" v-model="profile.fullname" placeholder="Nhập họ tên đầy đủ">
                        </div>

                        <div class="form-group">
                            <label>Giới tính</label>
                            <div class="radio-group">
                                <label><input type="radio" value="Nam" v-model="profile.gender"> Nam</label>
                                <label><input type="radio" value="Nữ" v-model="profile.gender"> Nữ</label>
                                <label><input type="radio" value="Khác" v-model="profile.gender"> Khác</label>
                            </div>
                        </div>

                        <div class="form-group">
                            <label>Ngày sinh</label>
                            <input type="date" v-model="birthdayString" class="input-date">
                        </div>

                        <div class="form-group">
                            <label></label> <button type="submit" class="btn-save">Lưu Thay Đổi</button>
                        </div>

                    </form>
                </main>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* CSS CŨ GIỮ NGUYÊN - CHỈ THÊM STYLE CHO NÚT LOGOUT */

.profile-page {
    background: #f5f5f5;
    min-height: 85vh;
    padding: 30px 0;
}

.container {
    max-width: 1100px;
    margin: 0 auto;
    padding: 0 15px;
}

.page-title {
    font-size: 20px;
    margin-bottom: 20px;
    color: #333;
    font-weight: 500;
}

.profile-layout {
    display: grid;
    grid-template-columns: 250px 1fr;
    gap: 20px;
}

/* SIDEBAR */
.sidebar {
    background: transparent;
}

.user-brief {
    display: flex;
    align-items: center;
    gap: 12px;
    padding-bottom: 20px;
    border-bottom: 1px solid #e0e0e0;
    margin-bottom: 15px;
}

.avatar-circle {
    width: 50px;
    height: 50px;
    background: #e0e0e0;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    font-weight: 600;
    color: #555;
    border: 2px solid #fff;
}

.info strong {
    display: block;
    font-size: 14px;
    margin-bottom: 2px;
    color: #333;
}

.edit-profile {
    font-size: 12px;
    color: #888;
    cursor: pointer;
}

.side-nav {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.nav-item {
    padding: 10px;
    color: #333;
    text-decoration: none;
    font-size: 14px;
    display: flex;
    align-items: center;
    gap: 10px;
    border-radius: 4px;
    transition: 0.2s;
    border: none;
    background: none;
    width: 100%;
    text-align: left;
    cursor: pointer;
}

.nav-item:hover {
    background: #eaeaea;
    color: #d70018;
}

.nav-item.active {
    color: #d70018;
    font-weight: 600;
}

/* Style riêng cho nút logout khi hover */
.logout-btn:hover {
    background: #ffe6e6;
    color: #d70018;
}

/* MAIN CONTENT */
.main-content {
    background: #fff;
    padding: 30px;
    border-radius: 4px;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.content-header {
    border-bottom: 1px solid #efefef;
    padding-bottom: 15px;
    margin-bottom: 25px;
}

.content-header h3 {
    margin: 0 0 5px 0;
    font-size: 18px;
    font-weight: 500;
}

.content-header p {
    margin: 0;
    font-size: 14px;
    color: #555;
}

/* FORM STYLE */
.profile-form {
    max-width: 700px;
}

.form-group {
    display: grid;
    grid-template-columns: 150px 1fr;
    align-items: center;
    margin-bottom: 25px;
}

.form-group label {
    text-align: right;
    margin-right: 25px;
    color: #555555;
    font-size: 14px;
}

.form-group input[type="text"],
.form-group input[type="date"] {
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #e0e0e0;
    border-radius: 2px;
    outline: none;
    transition: 0.2s;
    font-size: 14px;
}

.form-group input:focus {
    border-color: #777;
    box-shadow: 0 0 4px rgba(0, 0, 0, 0.05);
}

.static-text {
    font-size: 14px;
    color: #333;
    display: flex;
    align-items: center;
    gap: 10px;
}

.verified {
    color: #28a745;
    font-size: 12px;
    display: flex;
    align-items: center;
    gap: 4px;
}

.radio-group {
    display: flex;
    gap: 20px;
}

.radio-group label {
    display: flex;
    align-items: center;
    gap: 5px;
    font-size: 14px;
    cursor: pointer;
}

.radio-group input {
    accent-color: #d70018;
}

.btn-save {
    background: #d70018;
    color: white;
    border: none;
    padding: 10px 25px;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    transition: 0.2s;
}

.btn-save:hover {
    background: #c40016;
}

.loading-state {
    text-align: center;
    padding: 50px;
    color: #666;
}

@media (max-width: 768px) {
    .profile-layout {
        grid-template-columns: 1fr;
    }

    .form-group {
        grid-template-columns: 1fr;
        gap: 8px;
    }

    .form-group label {
        text-align: left;
    }
}
</style>