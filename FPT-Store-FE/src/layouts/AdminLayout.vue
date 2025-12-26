<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const isAdmin = ref(false); // Biến để ẩn/hiện menu "Tạo nhân viên"
const fullname = ref('Quản trị viên');

// Hàm kiểm tra quyền và lấy tên
const getUserInfo = () => {
    const userJson = localStorage.getItem('user');
    if (userJson) {
        const user = JSON.parse(userJson);
        // Kiểm tra: Chỉ R2 mới là Admin xịn (được tạo nhân viên)
        isAdmin.value = (user.role === 'R2');

        // Lấy tên hiển thị (nếu có userInfo thì lấy fullname, ko thì lấy username)
        if (user.userInfo && user.userInfo.fullName) {
            fullname.value = user.userInfo.fullName;
        } else {
            fullname.value = user.username;
        }
    }
};

// Hàm Đăng xuất
const handleLogout = () => {
    if (confirm("Bạn muốn đăng xuất khỏi trang quản trị?")) {
        // 1. Xóa sạch
        localStorage.clear();

        // 2. Bắn sự kiện để App cập nhật lại
        window.dispatchEvent(new Event('user-login-changed'));
        window.dispatchEvent(new Event('storage'));

        // 3. Về trang login
        router.push('/login');
    }
}

onMounted(() => {
    getUserInfo();
});
</script>

<template>
    <div class="admin-layout">

        <aside class="admin-sidebar">
            <div class="sidebar-header">
                <h2>FPT Store</h2>
            </div>

            <nav class="sidebar-menu">
                <router-link to="/admin/dashboard" class="menu-item">
                    <i class="bi bi-speedometer2"></i> Dashboard
                </router-link>

                <router-link to="/admin/products" class="menu-item">
                    <i class="bi bi-phone"></i> Quản lý Sản phẩm
                </router-link>

                <router-link v-if="isAdmin" to="/admin/staff-create" class="menu-item">
                    <i class="bi bi-person-plus-fill"></i> Tạo Nhân viên
                </router-link>
            </nav>

            <div class="sidebar-footer">
                <button @click="handleLogout" class="btn-logout">
                    <i class="bi bi-box-arrow-left"></i> Đăng xuất
                </button>
            </div>
        </aside>

        <div class="admin-main">
            <header class="admin-header">
                <div class="user-info">
                    <span>Xin chào, <strong>{{ fullname }}</strong></span>
                    <div class="avatar">{{ fullname.charAt(0).toUpperCase() }}</div>
                </div>
            </header>

            <div class="admin-content">
                <router-view></router-view>
            </div>
        </div>
    </div>
</template>

<style scoped>
.admin-layout {
    display: flex;
    min-height: 100vh;
    background-color: #f0f2f5;
    font-family: 'Inter', sans-serif;
}

/* --- SIDEBAR --- */
.admin-sidebar {
    width: 260px;
    background-color: #1e293b;
    /* Màu nền tối */
    color: white;
    display: flex;
    flex-direction: column;
    /* Xếp dọc */
    position: fixed;
    height: 100%;
    left: 0;
    top: 0;
    z-index: 1000;
}

.sidebar-header {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid #334155;
}

.sidebar-header h2 {
    margin: 0;
    font-size: 20px;
    color: #d70018;
    /* Màu đỏ FPT */
    font-weight: 800;
    letter-spacing: 1px;
}

.sidebar-menu {
    flex: 1;
    /* Chiếm hết khoảng trống giữa */
    padding: 20px 10px;
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.menu-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 15px;
    color: #94a3b8;
    text-decoration: none;
    border-radius: 8px;
    transition: 0.2s;
    font-weight: 500;
}

.menu-item:hover {
    background-color: #334155;
    color: #fff;
}

.menu-item.router-link-active {
    background-color: #d70018;
    /* Active màu đỏ */
    color: #fff;
}

.menu-item i {
    font-size: 18px;
}

/* FOOTER LOGOUT */
.sidebar-footer {
    padding: 20px;
    border-top: 1px solid #334155;
}

.btn-logout {
    width: 100%;
    padding: 12px;
    background: rgba(239, 68, 68, 0.1);
    border: 1px solid #ef4444;
    color: #ef4444;
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    font-weight: 600;
    transition: 0.2s;
}

.btn-logout:hover {
    background: #ef4444;
    color: white;
}

/* --- MAIN CONTENT --- */
.admin-main {
    flex: 1;
    margin-left: 260px;
    /* Đẩy sang phải bằng width sidebar */
    display: flex;
    flex-direction: column;
}

.admin-header {
    height: 64px;
    background: #fff;
    border-bottom: 1px solid #e2e8f0;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    /* Căn phải */
    padding: 0 30px;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.03);
}

.user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;
    color: #333;
}

.avatar {
    width: 36px;
    height: 36px;
    background-color: #d70018;
    color: white;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: bold;
}

.admin-content {
    padding: 30px;
    flex: 1;
    overflow-y: auto;
}
</style>