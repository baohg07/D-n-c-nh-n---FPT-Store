import { createRouter, createWebHistory } from 'vue-router'

// --- 1. IMPORT CÁC TRANG USER ---
import HomeView from '../views/HomeView.vue'
import ProductsView from '../views/ProductsView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import ProductDetail from '../views/ProductDetail.vue'
import CartView from '../views/CartView.vue'
import AddressView from '../views/AddressView.vue'
import UserProfile from '../views/UserProfile.vue'
import CheckoutView from '../views/CheckoutView.vue'

// --- 2. IMPORT CÁC TRANG ADMIN ---
import AdminLayout from '../layouts/AdminLayout.vue'
import AdminDashboard from '../views/admin/DashboardView.vue'
import AdminProducts from '../views/admin/ProductManager.vue'
import AdminStaffCreate from '../views/admin/StaffCreate.vue'

const routes = [
  // ========== USER ROUTES ==========
  { path: '/', name: 'home', component: HomeView },
  { path: '/products', name: 'products', component: ProductsView },
  { path: '/login', name: 'login', component: LoginView },
  { path: '/register', name: 'register', component: RegisterView },
  { path: '/product/:id', name: 'product-detail', component: ProductDetail },
  { path: '/cart', name: 'cart', component: CartView },
  
  // Các route User cần đăng nhập
  { 
    path: '/user/address', 
    name: 'address', 
    component: AddressView,
    meta: { requiresAuth: true } 
  },
  { 
    path: '/user/profile', 
    name: 'user-profile', 
    component: UserProfile,
    meta: { requiresAuth: true }
  },
  { 
    path: '/checkout', 
    name: 'checkout', 
    component: CheckoutView,
    meta: { requiresAuth: true }
  },

  // ========== ADMIN ROUTES ==========
  {
    path: '/admin',
    component: AdminLayout,
    // Meta ở cha: Mặc định cho phép cả R2 (Admin) và R3 (Staff)
    meta: { requiresAuth: true, requiredRole: ['R2', 'R3'] },
    children: [
      {
        path: 'dashboard',
        name: 'admin-dashboard',
        component: AdminDashboard
      },
      {
        path: 'products',
        name: 'admin-products',
        component: AdminProducts
      },
      // --- ROUTE ĐẶC BIỆT: CHỈ CHO R2 (ADMIN) ---
      {
        path: 'staff-create',
        name: 'admin-staff-create',
        component: AdminStaffCreate,
        // Ghi đè meta: Chỉ R2 mới được vào
        // Lưu ý: Ta thêm requiresAuth: true vào đây luôn cho chắc chắn
        meta: { requiresAuth: true, requiredRole: ['R2'] } 
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// --- 3. NAVIGATION GUARD (BẢO VỆ ROUTER CHUẨN) ---
router.beforeEach((to, from, next) => {
  // 1. Lấy thông tin user từ localStorage
  const userJson = localStorage.getItem('user');
  const user = userJson ? JSON.parse(userJson) : null;

  // 2. Kiểm tra xem route này (hoặc cha của nó) có yêu cầu đăng nhập không
  // to.matched.some: Quét từ Route cha -> Route con, nếu bất kỳ cái nào requireAuth thì trả về true
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth);

  if (requiresAuth) {
    // Nếu chưa đăng nhập -> Đá về Login
    if (!user) {
      alert("Vui lòng đăng nhập để tiếp tục!");
      return next('/login');
    }

    // 3. Kiểm tra Quyền (Role)
    // Lấy requiredRole từ route con nhất (nếu có), nếu không thì lấy của cha
    const requiredRole = to.meta.requiredRole;

    if (requiredRole) {
      // Nếu Role của user không nằm trong danh sách cho phép
      if (!requiredRole.includes(user.role)) {
        alert("Bạn không có quyền truy cập trang này!");
        // Nếu là Staff (R3) cố vào trang Admin -> Về Dashboard của Staff
        // Nếu là User thường (R1) -> Về trang chủ
        return next('/'); 
      }
    }
  }

  // Cho phép đi tiếp
  next();
});

export default router