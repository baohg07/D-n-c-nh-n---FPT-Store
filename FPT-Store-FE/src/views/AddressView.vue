<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

// --- STATE QUẢN LÝ DỮ LIỆU ---
const addresses = ref([]);
const isLoading = ref(false);
const showModal = ref(false);
const isEditing = ref(false);

// State cho địa chính (API esgoo)
const locations = ref({
    provinces: [],
    districts: [],
    wards: []
});

// Loading state cho dropdown
const locLoading = ref({
    district: false,
    ward: false
});

// Form dữ liệu
const form = ref({
    address_id: '',
    phone: '',
    province: '', // Lưu Tên (VD: Thành phố Hà Nội)
    district: '', // Lưu Tên (VD: Quận Cầu Giấy)
    ward: '',     // Lưu Tên (VD: Phường Dịch Vọng)
    detail: '',
    is_default: false
});

// Lấy username từ bộ nhớ
const getUsername = () => {
    const userJson = localStorage.getItem('user');
    if (!userJson) return null;
    return JSON.parse(userJson).username;
};

// ==========================================
// 1. LOGIC API ĐỊA CHÍNH (VIỆT NAM)
// ==========================================

// Lấy danh sách Tỉnh/Thành
const fetchProvinces = async () => {
    try {
        const res = await axios.get('https://esgoo.net/api-tinhthanh/1/0.htm');
        if (res.data.error === 0) {
            locations.value.provinces = res.data.data;
        }
    } catch (error) {
        console.error("Lỗi tải tỉnh thành:", error);
    }
};

// Lấy Quận/Huyện theo ID Tỉnh
const fetchDistricts = async (provinceId) => {
    locLoading.value.district = true;
    locations.value.districts = []; // Reset trước
    try {
        const res = await axios.get(`https://esgoo.net/api-tinhthanh/2/${provinceId}.htm`);
        if (res.data.error === 0) {
            locations.value.districts = res.data.data;
        }
    } catch (error) {
        console.error("Lỗi tải quận huyện:", error);
    } finally {
        locLoading.value.district = false;
    }
};

// Lấy Phường/Xã theo ID Huyện
const fetchWards = async (districtId) => {
    locLoading.value.ward = true;
    locations.value.wards = []; // Reset trước
    try {
        const res = await axios.get(`https://esgoo.net/api-tinhthanh/3/${districtId}.htm`);
        if (res.data.error === 0) {
            locations.value.wards = res.data.data;
        }
    } catch (error) {
        console.error("Lỗi tải phường xã:", error);
    } finally {
        locLoading.value.ward = false;
    }
};

// --- SỰ KIỆN KHI NGƯỜI DÙNG CHỌN DROPDOWN ---

const onProvinceChange = () => {
    // 1. Reset dữ liệu con
    form.value.district = '';
    form.value.ward = '';
    locations.value.districts = [];
    locations.value.wards = [];

    // 2. Tìm ID của tỉnh vừa chọn để load Huyện
    const pObj = locations.value.provinces.find(p => p.full_name === form.value.province);
    if (pObj) fetchDistricts(pObj.id);
};

const onDistrictChange = () => {
    // 1. Reset dữ liệu con
    form.value.ward = '';
    locations.value.wards = [];

    // 2. Tìm ID của huyện vừa chọn để load Xã
    const dObj = locations.value.districts.find(d => d.full_name === form.value.district);
    if (dObj) fetchWards(dObj.id);
};

// ==========================================
// 2. LOGIC CRUD (BACKEND SPRING BOOT)
// ==========================================

// Load danh sách địa chỉ của User
const fetchAddresses = async () => {
    const username = getUsername();
    if (!username) return;

    isLoading.value = true;
    try {
        const res = await axios.get(`http://localhost:8080/api/address?username=${username}`);
        if (res.data && res.data.data) {
            addresses.value = res.data.data.sort((a, b) => b.is_default - a.is_default);
        }
    } catch (error) {
        console.error("Lỗi tải địa chỉ:", error);
    } finally {
        isLoading.value = false;
    }
};

// Mở Modal (Xử lý cả Thêm mới & Sửa)
const openModal = async (addr = null) => {
    // Đảm bảo đã có list Tỉnh
    if (locations.value.provinces.length === 0) await fetchProvinces();

    if (addr) {
        // --- CHẾ ĐỘ SỬA ---
        isEditing.value = true;
        form.value = { ...addr }; // Copy dữ liệu cũ vào form

        // Logic phục hồi Dropdown (Khó nhất):
        // 1. Tìm ID Tỉnh cũ -> Load list Huyện
        const pObj = locations.value.provinces.find(p => p.full_name === addr.province);
        if (pObj) {
            await fetchDistricts(pObj.id);

            // 2. Tìm ID Huyện cũ -> Load list Xã
            const dObj = locations.value.districts.find(d => d.full_name === addr.district);
            if (dObj) {
                await fetchWards(dObj.id);
            }
        }
    } else {
        // --- CHẾ ĐỘ THÊM MỚI ---
        isEditing.value = false;
        form.value = {
            address_id: '',
            phone: '',
            province: '',
            district: '',
            ward: '',
            detail: '',
            is_default: false
        };
        locations.value.districts = [];
        locations.value.wards = [];
    }
    showModal.value = true;
};

// Lưu xuống Server
const saveAddress = async () => {
    const username = getUsername();
    if (!username) return;

    try {
        if (isEditing.value) {
            await axios.put(`http://localhost:8080/api/address/update`, form.value, {
                params: { username: username, id: form.value.address_id }
            });
            alert("Cập nhật thành công!");
        } else {
            await axios.post(`http://localhost:8080/api/address/add?username=${username}`, form.value);
            alert("Thêm mới thành công!");
        }

        showModal.value = false;
        fetchAddresses(); // Reload list

    } catch (error) {
        console.error(error);
        alert("Có lỗi xảy ra khi lưu địa chỉ!");
    }
};

// Xóa địa chỉ
const deleteAddress = async (id) => {
    if (!confirm("Bạn muốn xóa địa chỉ này?")) return;
    const username = getUsername();
    try {
        await axios.delete(`http://localhost:8080/api/address/delete`, {
            params: { username: username, id: id }
        });
        fetchAddresses();
    } catch (error) {
        alert("Lỗi khi xóa!");
    }
};

// Set mặc định nhanh
const setDefault = async (addr) => {
    if (addr.is_default) return;
    addr.is_default = true; // Update UI ngay cho mượt

    try {
        const username = getUsername();
        await axios.put(`http://localhost:8080/api/address/update`, addr, {
            params: { username: username, id: addr.address_id }
        });
        fetchAddresses(); // Reload để backend sắp xếp lại
    } catch (error) {
        fetchAddresses(); // Revert nếu lỗi
    }
};

onMounted(() => {
    fetchAddresses();
});
</script>

<template>
    <div class="address-page">
        <div class="container">
            <div class="page-header">
                <h2 class="title">Sổ địa chỉ</h2>
                <button class="btn-add" @click="openModal(null)">
                    <i class="bi bi-plus-lg"></i> Thêm địa chỉ mới
                </button>
            </div>

            <div v-if="isLoading" class="loading">Đang tải dữ liệu...</div>
            <div v-else-if="addresses.length === 0" class="empty-state">
                <i class="bi bi-geo-alt"></i>
                <p>Bạn chưa lưu địa chỉ nào.</p>
            </div>

            <div v-else class="address-list">
                <div class="address-card" v-for="addr in addresses" :key="addr.address_id"
                    :class="{ 'default-card': addr.is_default }">
                    <div class="card-info">
                        <div class="row-top">
                            <span class="phone">{{ addr.phone }}</span>
                            <span v-if="addr.is_default" class="badge-default"> <i class="bi bi-check-circle-fill"></i>
                                Mặc định</span>
                        </div>
                        <p class="detail">{{ addr.detail }}</p>
                        <p class="location">{{ addr.ward }}, {{ addr.district }}, {{ addr.province }}</p>
                    </div>

                    <div class="card-actions">
                        <button class="btn-action edit" @click="openModal(addr)">Cập nhật</button>
                        <button class="btn-action delete" @click="deleteAddress(addr.address_id)"
                            v-if="!addr.is_default">Xóa</button>
                        <button class="btn-set-default" v-if="!addr.is_default" @click="setDefault(addr)">Thiết lập mặc
                            định</button>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal-overlay" v-if="showModal" @click.self="showModal = false">
            <div class="modal-content">
                <div class="modal-header">
                    <h3>{{ isEditing ? 'Cập nhật địa chỉ' : 'Địa chỉ mới' }}</h3>
                    <button class="btn-close" @click="showModal = false"><i class="bi bi-x-lg"></i></button>
                </div>

                <form @submit.prevent="saveAddress" class="address-form">
                    <div class="form-group">
                        <label>Số điện thoại</label>
                        <input type="text" v-model="form.phone" required placeholder="Nhập số điện thoại người nhận">
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label>Tỉnh / Thành phố</label>
                            <select v-model="form.province" class="form-select" @change="onProvinceChange" required>
                                <option value="" disabled>Chọn Tỉnh/Thành</option>
                                <option v-for="p in locations.provinces" :key="p.id" :value="p.full_name">
                                    {{ p.full_name }}
                                </option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Quận / Huyện</label>
                            <select v-model="form.district" class="form-select" @change="onDistrictChange" required
                                :disabled="!form.province">
                                <option value="" disabled>{{ locLoading.district ? 'Đang tải...' : 'Chọn Quận/Huyện' }}
                                </option>
                                <option v-for="d in locations.districts" :key="d.id" :value="d.full_name">
                                    {{ d.full_name }}
                                </option>
                            </select>
                        </div>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label>Phường / Xã</label>
                            <select v-model="form.ward" class="form-select" required :disabled="!form.district">
                                <option value="" disabled>{{ locLoading.ward ? 'Đang tải...' : 'Chọn Phường/Xã' }}
                                </option>
                                <option v-for="w in locations.wards" :key="w.id" :value="w.full_name">
                                    {{ w.full_name }}
                                </option>
                            </select>
                        </div>
                    </div>

                    <div class="form-group">
                        <label>Địa chỉ chi tiết</label>
                        <input type="text" v-model="form.detail" required placeholder="Số nhà, tên đường, tòa nhà...">
                    </div>

                    <div class="form-group checkbox-group">
                        <input type="checkbox" id="defaultCheck" v-model="form.is_default">
                        <label for="defaultCheck">Đặt làm địa chỉ mặc định</label>
                    </div>

                    <div class="modal-actions">
                        <button type="button" class="btn-cancel" @click="showModal = false">Trở lại</button>
                        <button type="submit" class="btn-save">Hoàn thành</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* GENERAL LAYOUT */
.address-page {
    background: #f4f6f8;
    min-height: 85vh;
    padding: 40px 0;
}

.container {
    max-width: 800px;
    margin: 0 auto;
    padding: 0 15px;
}

/* HEADER */
.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
}

.title {
    font-size: 24px;
    font-weight: 700;
    color: #333;
}

.btn-add {
    background: #d70018;
    color: white;
    border: none;
    padding: 10px 18px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 6px;
    transition: 0.2s;
    box-shadow: 0 2px 8px rgba(215, 0, 24, 0.2);
}

.btn-add:hover {
    background: #b30014;
}

/* STATES */
.loading {
    text-align: center;
    color: #666;
    margin-top: 50px;
}

.empty-state {
    text-align: center;
    padding: 50px;
    background: #fff;
    border-radius: 12px;
}

.empty-state i {
    font-size: 40px;
    color: #ddd;
    margin-bottom: 10px;
    display: block;
}

/* CARD LIST */
.address-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
}

.address-card {
    background: #fff;
    padding: 20px;
    border-radius: 12px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    border: 1px solid transparent;
    transition: 0.2s;
}

.address-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.default-card {
    border-color: #d70018;
    background-color: #fffdfd;
}

.card-info {
    flex: 1;
}

.row-top {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 6px;
}

.phone {
    font-weight: 700;
    font-size: 16px;
    color: #333;
}

.badge-default {
    font-size: 11px;
    color: #d70018;
    border: 1px solid #d70018;
    padding: 2px 8px;
    border-radius: 20px;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 4px;
    background: #fff0f0;
}

.detail {
    font-size: 15px;
    color: #333;
    margin-bottom: 4px;
    font-weight: 500;
}

.location {
    font-size: 14px;
    color: #666;
}

/* CARD ACTIONS */
.card-actions {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 10px;
}

.btn-action {
    background: none;
    border: none;
    cursor: pointer;
    font-size: 14px;
    font-weight: 500;
    transition: 0.2s;
}

.btn-action.edit {
    color: #007bff;
}

.btn-action.edit:hover {
    text-decoration: underline;
}

.btn-action.delete {
    color: #dc3545;
}

.btn-action.delete:hover {
    text-decoration: underline;
}

.btn-set-default {
    color: #555;
    border: 1px solid #ddd;
    padding: 5px 10px;
    border-radius: 6px;
    background: #fff;
    font-size: 13px;
    cursor: pointer;
    transition: 0.2s;
}

.btn-set-default:hover {
    border-color: #333;
    color: #000;
    background: #f9f9f9;
}

/* MODAL */
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 2000;
    backdrop-filter: blur(2px);
}

.modal-content {
    background: #fff;
    width: 500px;
    max-width: 90%;
    padding: 30px;
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
    animation: slideUp 0.3s ease;
}

@keyframes slideUp {
    from {
        transform: translateY(20px);
        opacity: 0;
    }

    to {
        transform: translateY(0);
        opacity: 1;
    }
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
    border-bottom: 1px solid #eee;
    padding-bottom: 15px;
}

.modal-header h3 {
    margin: 0;
    font-size: 20px;
    font-weight: 700;
    color: #333;
}

.btn-close {
    background: none;
    border: none;
    font-size: 24px;
    cursor: pointer;
    color: #999;
    transition: 0.2s;
}

.btn-close:hover {
    color: #333;
}

/* FORM STYLES */
.address-form {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.form-group {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.form-group label {
    font-size: 14px;
    font-weight: 600;
    color: #444;
}

.form-group input,
.form-select {
    padding: 12px;
    border: 1px solid #ddd;
    border-radius: 8px;
    outline: none;
    font-size: 14px;
    transition: 0.2s;
    width: 100%;
    background: #fff;
}

.form-group input:focus,
.form-select:focus {
    border-color: #d70018;
    box-shadow: 0 0 0 3px rgba(215, 0, 24, 0.1);
}

.form-select:disabled {
    background: #f5f5f5;
    color: #999;
    cursor: not-allowed;
}

.form-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 15px;
}

.checkbox-group {
    flex-direction: row;
    align-items: center;
    gap: 10px;
    margin-top: 5px;
}

.checkbox-group input {
    width: 18px;
    height: 18px;
    accent-color: #d70018;
    cursor: pointer;
}

.checkbox-group label {
    cursor: pointer;
    font-weight: 500;
}

.modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 15px;
}

.btn-cancel {
    background: #f0f0f0;
    border: none;
    padding: 12px 24px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
    color: #555;
    transition: 0.2s;
}

.btn-cancel:hover {
    background: #e0e0e0;
}

.btn-save {
    background: #d70018;
    color: white;
    border: none;
    padding: 12px 24px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
    transition: 0.2s;
    box-shadow: 0 4px 10px rgba(215, 0, 24, 0.2);
}

.btn-save:hover {
    background: #b30014;
    box-shadow: 0 6px 15px rgba(215, 0, 24, 0.3);
}

/* Responsive */
@media (max-width: 600px) {
    .form-row {
        grid-template-columns: 1fr;
    }
}
</style>