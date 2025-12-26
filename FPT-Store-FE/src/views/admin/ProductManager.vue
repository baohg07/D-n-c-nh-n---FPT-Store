<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const products = ref([]);
const showModal = ref(false);
const isEditing = ref(false);

// Form Model đầy đủ
const form = ref({
    product_ID: '',
    name: '',
    categories_ID: 'iPhone',
    price: 0,
    thumbnail: '',
    description: '',
    is_featured: false,
    is_active: true,
    specs: { screen: '', cpu: '', ram: '', battery: '', camera: '', weight: '' },
    options: []
});

// --- API ---
const fetchProducts = async () => {
    try {
        const res = await axios.get('http://localhost:8080/api/product/all_products');
        if (res.data && res.data.data) {
            products.value = res.data.data;
        }
    } catch (error) {
        console.error(error);
    }
};

const openModal = async (item = null) => {
    if (item) {
        isEditing.value = true;
        // Gọi API Detail để lấy full option về sửa
        try {
            const res = await axios.get(`http://localhost:8080/api/product/detail?id=${item.product_ID}`);
            form.value = res.data.data;
            if (!form.value.specs) form.value.specs = { screen: '', cpu: '', ram: '', battery: '', camera: '', weight: '' };
            if (!form.value.options) form.value.options = [];
        } catch (e) {
            alert("Lỗi tải chi tiết!");
        }
    } else {
        isEditing.value = false;
        form.value = {
            product_ID: '', name: '', categories_ID: 'iPhone', price: 0, thumbnail: '', description: '',
            is_featured: false, is_active: true,
            specs: { screen: '', cpu: '', ram: '', battery: '', camera: '', weight: '' },
            options: []
        };
    }
    showModal.value = true;
};

const saveProduct = async () => {
    try {
        await axios.post('http://localhost:8080/api/product/save', form.value);
        alert(isEditing.value ? "Cập nhật thành công!" : "Thêm mới thành công!");
        showModal.value = false;
        fetchProducts();
    } catch (error) {
        alert("Lỗi khi lưu!");
        console.error(error);
    }
};

const deleteProduct = async (id) => {
    if (!confirm("Bạn chắc chắn muốn xóa?")) return;
    try {
        await axios.delete(`http://localhost:8080/api/product/delete?id=${id}`);
        fetchProducts();
    } catch (error) {
        alert("Lỗi xóa sản phẩm");
    }
};

// --- LOGIC BIẾN THỂ ---
const addOption = () => {
    if (!form.value.options) form.value.options = [];
    form.value.options.push({ storage: '', variants: [] });
};
const removeOption = (index) => form.value.options.splice(index, 1);

const addVariant = (optIndex) => {
    if (!form.value.options[optIndex].variants) form.value.options[optIndex].variants = [];
    form.value.options[optIndex].variants.push({ color: '', hex_code: '#000000', price: 0, stock: 0, image: '' });
};
const removeVariant = (optIndex, varIndex) => form.value.options[optIndex].variants.splice(varIndex, 1);

const formatPrice = (v) => new Intl.NumberFormat('vi-VN').format(v);

onMounted(() => fetchProducts());
</script>

<template>
    <div class="product-manager">
        <div class="pm-header">
            <h2>Quản lý sản phẩm</h2>
            <button class="btn-add" @click="openModal(null)">
                <i class="bi bi-plus-lg"></i> Thêm mới
            </button>
        </div>

        <div class="table-wrapper">
            <table class="pm-table">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Ảnh</th>
                        <th>Tên sản phẩm</th>
                        <th>Giá (Min)</th>
                        <th class="text-center">Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="(p, index) in products" :key="p.product_ID">
                        <td>{{ index + 1 }}</td>
                        <td><img :src="p.thumbnail" class="thumb-img"></td>
                        <td>
                            <div class="p-name">{{ p.name }}</div>
                            <span class="badge">{{ p.categories_ID }}</span>
                        </td>
                        <td class="p-price">{{ formatPrice(p.price) }} ₫</td>
                        <td class="text-center">
                            <button class="btn-icon edit" @click="openModal(p)"><i
                                    class="bi bi-pencil-square"></i></button>
                            <button class="btn-icon delete" @click="deleteProduct(p.product_ID)"><i
                                    class="bi bi-trash"></i></button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <div class="modal-overlay" v-if="showModal" @click.self="showModal = false">
            <div class="modal-content large-modal">
                <div class="modal-header">
                    <h3>{{ isEditing ? 'Cập nhật sản phẩm' : 'Thêm sản phẩm mới' }}</h3>
                    <button class="btn-close" @click="showModal = false"><i class="bi bi-x-lg"></i></button>
                </div>

                <div class="modal-body">
                    <form @submit.prevent="saveProduct">

                        <div class="form-section">
                            <h4 class="section-title">1. Thông tin chung</h4>
                            <div class="grid-2">
                                <div class="form-group">
                                    <label>Tên sản phẩm</label>
                                    <input type="text" v-model="form.name" required class="form-control">
                                </div>
                                <div class="form-group">
                                    <label>Danh mục</label>
                                    <select v-model="form.categories_ID" class="form-control">
                                        <option value="iPhone">iPhone</option>
                                        <option value="Samsung">Samsung</option>
                                        <option value="Xiaomi">Xiaomi</option>
                                        <option value="Oppo">Oppo</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label>Giá hiển thị (VNĐ)</label>
                                    <input type="number" v-model="form.price" required class="form-control">
                                </div>
                                <div class="form-group">
                                    <label>Ảnh đại diện (URL)</label>
                                    <input type="text" v-model="form.thumbnail" class="form-control">
                                </div>
                            </div>
                            <div class="form-group mt-2">
                                <label>Mô tả ngắn</label>
                                <textarea v-model="form.description" rows="2" class="form-control"></textarea>
                            </div>
                            <div class="form-check mt-2">
                                <input type="checkbox" v-model="form.is_featured" id="chkFeatured">
                                <label for="chkFeatured">Sản phẩm nổi bật (Hot)</label>
                            </div>
                        </div>

                        <div class="form-section">
                            <h4 class="section-title">2. Cấu hình (Specs)</h4>
                            <div class="grid-3">
                                <input type="text" v-model="form.specs.screen" placeholder="Màn hình"
                                    class="form-control">
                                <input type="text" v-model="form.specs.cpu" placeholder="Chip CPU" class="form-control">
                                <input type="text" v-model="form.specs.ram" placeholder="RAM" class="form-control">
                                <input type="text" v-model="form.specs.battery" placeholder="Pin" class="form-control">
                                <input type="text" v-model="form.specs.camera" placeholder="Camera"
                                    class="form-control">
                                <input type="text" v-model="form.specs.weight" placeholder="Trọng lượng"
                                    class="form-control">
                            </div>
                        </div>

                        <div class="form-section">
                            <div class="flex-between mb-2">
                                <h4 class="section-title mb-0">3. Phiên bản & Giá</h4>
                                <button type="button" class="btn-sm btn-primary" @click="addOption">+ Thêm Bộ
                                    nhớ</button>
                            </div>

                            <div v-for="(opt, oIdx) in form.options" :key="oIdx" class="option-card">
                                <div class="option-header">
                                    <input type="text" v-model="opt.storage" placeholder="Tên bộ nhớ (VD: 128GB)"
                                        class="input-storage">
                                    <button type="button" class="text-danger btn-none"
                                        @click="removeOption(oIdx)">Xóa</button>
                                </div>

                                <div class="variant-list">
                                    <div v-for="(v, vIdx) in opt.variants" :key="vIdx" class="variant-row">
                                        <input type="text" v-model="v.color" placeholder="Màu" style="width: 80px;">
                                        <input type="text" v-model="v.hex_code" placeholder="#Code"
                                            style="width: 70px;">
                                        <input type="number" v-model="v.price" placeholder="Giá bán" style="flex: 1;">
                                        <input type="number" v-model="v.stock" placeholder="Kho" style="width: 60px;">
                                        <input type="text" v-model="v.image" placeholder="URL Ảnh" style="flex: 1;">
                                        <button type="button" class="btn-icon-sm delete"
                                            @click="removeVariant(oIdx, vIdx)">×</button>
                                    </div>
                                </div>
                                <button type="button" class="btn-add-var" @click="addVariant(oIdx)">+ Thêm màu</button>
                            </div>
                        </div>

                        <div class="modal-footer">
                            <button type="button" class="btn-secondary" @click="showModal = false">Đóng</button>
                            <button type="submit" class="btn-primary">Lưu Sản Phẩm</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* BASE */
.product-manager {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.pm-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20px;
    align-items: center;
}

.btn-add {
    background: #10b981;
    color: white;
    padding: 10px 15px;
    border-radius: 6px;
    font-weight: 600;
    border: none;
    cursor: pointer;
    display: flex;
    gap: 5px;
    align-items: center;
}

/* TABLE */
.pm-table {
    width: 100%;
    border-collapse: collapse;
    margin-bottom: 20px;
}

.pm-table th {
    background: #f8fafc;
    padding: 12px;
    text-align: left;
    font-weight: 600;
    border-bottom: 2px solid #e2e8f0;
    color: #475569;
}

.pm-table td {
    padding: 12px;
    border-bottom: 1px solid #f1f5f9;
    vertical-align: middle;
}

.thumb-img {
    width: 50px;
    height: 50px;
    object-fit: contain;
    border: 1px solid #eee;
    border-radius: 4px;
}

.p-name {
    font-weight: 600;
    color: #334155;
}

.badge {
    background: #e0f2fe;
    color: #0284c7;
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 600;
}

.p-price {
    color: #d70018;
    font-weight: 700;
}

.text-center {
    text-align: center;
}

.btn-icon {
    width: 32px;
    height: 32px;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    margin: 0 2px;
}

.btn-icon.edit {
    background: #eff6ff;
    color: #3b82f6;
}

.btn-icon.delete {
    background: #fef2f2;
    color: #ef4444;
}

/* MODAL */
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    z-index: 1000;
    display: flex;
    justify-content: center;
    align-items: center;
}

.large-modal {
    width: 800px;
    max-width: 95%;
    background: white;
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    max-height: 90vh;
}

.modal-header {
    padding: 15px 20px;
    border-bottom: 1px solid #eee;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.modal-body {
    padding: 20px;
    overflow-y: auto;
    flex: 1;
}

.modal-footer {
    padding: 15px 20px;
    border-top: 1px solid #eee;
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    background: #fff;
    border-radius: 0 0 8px 8px;
}

/* FORM ELEMENTS */
.form-section {
    background: #f8fafc;
    padding: 15px;
    border-radius: 8px;
    border: 1px solid #e2e8f0;
    margin-bottom: 15px;
}

.section-title {
    font-size: 14px;
    font-weight: 700;
    color: #334155;
    text-transform: uppercase;
    margin-bottom: 10px;
    border-bottom: 1px dashed #cbd5e1;
    padding-bottom: 5px;
}

.form-group label {
    display: block;
    font-size: 13px;
    font-weight: 500;
    margin-bottom: 4px;
    color: #64748b;
}

.form-control {
    width: 100%;
    padding: 8px 10px;
    border: 1px solid #cbd5e1;
    border-radius: 4px;
    outline: none;
    font-size: 14px;
}

.form-control:focus {
    border-color: #3b82f6;
    box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

.grid-2 {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 15px;
}

.grid-3 {
    display: grid;
    grid-template-columns: 1fr 1fr 1fr;
    gap: 10px;
}

.mt-2 {
    margin-top: 10px;
}

.mb-2 {
    margin-bottom: 10px;
}

.flex-between {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

/* OPTIONS */
.option-card {
    background: white;
    border: 1px solid #e2e8f0;
    padding: 10px;
    border-radius: 6px;
    margin-bottom: 10px;
}

.option-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 8px;
}

.input-storage {
    font-weight: 700;
    color: #d70018;
    border: none;
    border-bottom: 1px solid #ddd;
    outline: none;
    width: 150px;
}

.variant-list {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.variant-row {
    display: flex;
    gap: 5px;
}

.variant-row input {
    padding: 5px;
    border: 1px solid #ddd;
    border-radius: 3px;
    font-size: 13px;
    outline: none;
}

.btn-add-var {
    width: 100%;
    border: 1px dashed #3b82f6;
    background: #eff6ff;
    color: #3b82f6;
    padding: 5px;
    margin-top: 5px;
    cursor: pointer;
    border-radius: 4px;
    font-size: 12px;
}

.btn-icon-sm {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    border: none;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: bold;
}

.btn-icon-sm.delete {
    background: #fee2e2;
    color: #ef4444;
}

/* BUTTONS */
.btn-primary {
    background: #d70018;
    color: white;
    border: none;
    padding: 8px 20px;
    border-radius: 4px;
    cursor: pointer;
    font-weight: 600;
}

.btn-secondary {
    background: #e2e8f0;
    color: #475569;
    border: none;
    padding: 8px 20px;
    border-radius: 4px;
    cursor: pointer;
    font-weight: 600;
}

.btn-sm {
    font-size: 12px;
    padding: 4px 10px;
}

.btn-none {
    background: none;
    border: none;
    cursor: pointer;
    font-size: 12px;
    text-decoration: underline;
}

.text-danger {
    color: #ef4444;
}
</style>