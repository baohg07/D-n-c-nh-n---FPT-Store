<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

// --- STATE ---
const staffList = ref([]);
const isLoading = ref(false);

const form = ref({
    username: '',
    password: '',
    recovery_email: ''
});

// --- API ACTIONS ---

// 1. Lấy danh sách nhân viên
const fetchStaffs = async () => {
    isLoading.value = true;
    try {
        const res = await axios.get('http://localhost:8080/api/admin/staffs');
        if (res.data && res.data.data) {
            staffList.value = res.data.data;
        }
    } catch (error) {
        console.error("Lỗi tải danh sách:", error);
    } finally {
        isLoading.value = false;
    }
};

// 2. Tạo nhân viên mới
const createStaff = async () => {
    try {
        await axios.post('http://localhost:8080/api/auth/create-staff', form.value);
        alert("Tạo tài khoản nhân viên thành công!");

        // Reset form và load lại danh sách
        form.value = { username: '', password: '', recovery_email: '' };
        fetchStaffs();
    } catch (error) {
        const msg = error.response?.data?.message || "Lỗi tạo tài khoản";
        alert(msg);
    }
};

// 3. Đổi trạng thái Hoạt động / Khóa
const toggleStatus = async (staff) => {
    // Lưu trạng thái cũ để revert nếu lỗi
    const oldStatus = staff.is_active;
    const newStatus = !oldStatus;

    // Update UI ngay lập tức cho mượt
    staff.is_active = newStatus;

    try {
        await axios.put(`http://localhost:8080/api/admin/staff-status`, null, {
            params: { username: staff.username, status: newStatus }
        });
        // Thành công (không cần làm gì thêm)
    } catch (error) {
        // Lỗi -> Quay về trạng thái cũ
        staff.is_active = oldStatus;
        alert("Lỗi cập nhật trạng thái!");
    }
};

// --- HELPER ---
const formatDate = (timestamp) => {
    if (!timestamp) return '---';
    return new Date(timestamp).toLocaleDateString('vi-VN');
};

onMounted(() => {
    fetchStaffs();
});
</script>

<template>
    <div class="staff-manage-page">
        <h2 class="page-title">Quản lý Nhân Viên</h2>

        <div class="layout-grid">

            <div class="col-left">
                <div class="card create-card">
                    <h3><i class="bi bi-person-plus-fill"></i> Tạo mới</h3>
                    <form @submit.prevent="createStaff">
                        <div class="form-group">
                            <label>Tên đăng nhập</label>
                            <input type="text" v-model="form.username" required placeholder="VD: nv_banhang01">
                        </div>

                        <div class="form-group">
                            <label>Email nhân viên</label>
                            <input type="email" v-model="form.recovery_email" required placeholder="VD: staff@fpt.vn">
                        </div>

                        <div class="form-group">
                            <label>Mật khẩu cấp</label>
                            <input type="text" v-model="form.password" required placeholder="Mật khẩu mặc định">
                        </div>

                        <div class="note">
                            <i class="bi bi-info-circle"></i> Tài khoản này có quyền truy cập Admin nhưng không được mua
                            hàng.
                        </div>

                        <button type="submit" class="btn-create">Xác nhận tạo</button>
                    </form>
                </div>
            </div>

            <div class="col-right">
                <div class="card list-card">
                    <h3><i class="bi bi-people-fill"></i> Danh sách nhân viên ({{ staffList.length }})</h3>

                    <div class="table-container">
                        <table class="staff-table">
                            <thead>
                                <tr>
                                    <th>Username</th>
                                    <th>Email</th>
                                    <th>Ngày tạo</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="staff in staffList" :key="staff.username">
                                    <td><strong>{{ staff.username }}</strong></td>
                                    <td>{{ staff.recovery_email }}</td>
                                    <td>{{ formatDate(staff.created_at) }}</td>
                                    <td>
                                        <div class="toggle-switch" :class="{ active: staff.is_active }"
                                            @click="toggleStatus(staff)"
                                            :title="staff.is_active ? 'Đang hoạt động' : 'Đã khóa'">
                                            <div class="toggle-knob"></div>
                                        </div>
                                        <span class="status-text"
                                            :class="{ 'text-green': staff.is_active, 'text-red': !staff.is_active }">
                                            {{ staff.is_active ? 'Active' : 'Locked' }}
                                        </span>
                                    </td>
                                </tr>
                                <tr v-if="staffList.length === 0">
                                    <td colspan="4" class="text-center">Chưa có nhân viên nào.</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

        </div>
    </div>
</template>

<style scoped>
.staff-manage-page {
    padding: 20px;
}

.page-title {
    margin-bottom: 20px;
    font-size: 24px;
    color: #333;
}

.layout-grid {
    display: grid;
    grid-template-columns: 350px 1fr;
    /* Form cố định 350px, Bảng tự giãn */
    gap: 20px;
}

.card {
    background: #fff;
    padding: 25px;
    border-radius: 12px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.card h3 {
    font-size: 18px;
    margin-bottom: 20px;
    color: #444;
    border-bottom: 1px solid #eee;
    padding-bottom: 10px;
}

/* FORM STYLES */
.form-group {
    margin-bottom: 15px;
}

.form-group label {
    display: block;
    margin-bottom: 6px;
    font-weight: 600;
    font-size: 13px;
    color: #555;
}

.form-group input {
    width: 100%;
    padding: 10px;
    border: 1px solid #ddd;
    border-radius: 6px;
    outline: none;
    font-size: 14px;
}

.form-group input:focus {
    border-color: #d70018;
    box-shadow: 0 0 0 3px rgba(215, 0, 24, 0.1);
}

.note {
    background: #e3f2fd;
    color: #0d47a1;
    padding: 10px;
    border-radius: 6px;
    font-size: 12px;
    margin-bottom: 20px;
    line-height: 1.4;
}

.btn-create {
    background: #d70018;
    color: white;
    border: none;
    width: 100%;
    padding: 12px;
    border-radius: 6px;
    font-weight: 700;
    cursor: pointer;
    transition: 0.2s;
}

.btn-create:hover {
    background: #b30014;
}

/* TABLE STYLES */
.table-container {
    overflow-x: auto;
}

.staff-table {
    width: 100%;
    border-collapse: collapse;
    min-width: 500px;
}

.staff-table th {
    text-align: left;
    padding: 12px;
    background: #f8fafc;
    color: #64748b;
    font-size: 13px;
    font-weight: 600;
    border-bottom: 2px solid #e2e8f0;
}

.staff-table td {
    padding: 12px;
    border-bottom: 1px solid #f1f5f9;
    font-size: 14px;
    color: #333;
    vertical-align: middle;
}

.text-center {
    text-align: center;
    color: #888;
    font-style: italic;
}

/* TOGGLE SWITCH */
.toggle-switch {
    width: 40px;
    height: 22px;
    background: #cbd5e1;
    border-radius: 20px;
    position: relative;
    cursor: pointer;
    transition: 0.3s;
    display: inline-block;
    vertical-align: middle;
    margin-right: 8px;
}

.toggle-switch.active {
    background: #10b981;
}

.toggle-knob {
    width: 18px;
    height: 18px;
    background: white;
    border-radius: 50%;
    position: absolute;
    top: 2px;
    left: 2px;
    transition: 0.3s;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

.toggle-switch.active .toggle-knob {
    left: 20px;
}

.status-text {
    font-size: 12px;
    font-weight: 600;
}

.text-green {
    color: #10b981;
}

.text-red {
    color: #ef4444;
}

/* RESPONSIVE */
@media (max-width: 992px) {
    .layout-grid {
        grid-template-columns: 1fr;
    }

    /* Mobile xếp dọc */
}
</style>