<script setup>
import { ref, onMounted, onUnmounted } from 'vue';

// --- 1. STATE CHO HEADER & MENU ---
const isSticky = ref(false);
const isMobileMenuOpen = ref(false);

// --- 2. STATE CHO GIỎ HÀNG & USER ---
const cartCount = ref(0);
const isLoggedIn = ref(false);
const isStaffOrAdmin = ref(false); // Biến để check quyền Admin/Staff

// --- CÁC HÀM XỬ LÝ ---

const handleScroll = () => {
  isSticky.value = window.scrollY > 50;
};

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value;
};

// Hàm kiểm tra LocalStorage để đếm số lượng giỏ hàng
const checkCart = () => {
  const cart = JSON.parse(localStorage.getItem('cart') || '[]');
  cartCount.value = cart.length;
};

// Hàm kiểm tra trạng thái đăng nhập và quyền
const checkLoginStatus = () => {
  const userJson = localStorage.getItem('user');
  if (userJson) {
    const user = JSON.parse(userJson);
    isLoggedIn.value = true;
    // Kiểm tra: Nếu là R2 (Admin) hoặc R3 (Staff) -> True
    isStaffOrAdmin.value = (user.role === 'R2' || user.role === 'R3');
  } else {
    isLoggedIn.value = false;
    isStaffOrAdmin.value = false;
  }
};

// --- LIFECYCLE HOOKS ---
onMounted(() => {
  window.addEventListener('scroll', handleScroll);

  // Kiểm tra ban đầu
  checkCart();
  checkLoginStatus();

  // Lắng nghe sự kiện storage (khi thay đổi tab)
  window.addEventListener('storage', () => {
    checkCart();
    checkLoginStatus();
  });

  // Lắng nghe sự kiện custom nội bộ
  window.addEventListener('cart-localstorage-changed', checkCart);
  window.addEventListener('user-login-changed', checkLoginStatus);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  window.removeEventListener('storage', checkCart);
  window.removeEventListener('cart-localstorage-changed', checkCart);
  window.removeEventListener('user-login-changed', checkLoginStatus);
});
</script>

<template>
  <header :class="{ 'header': true, 'sticky': isSticky }">
    <div class="container header-container">

      <div class="header-inner">
        <button class="hamburger-btn" @click="toggleMobileMenu">
          <span class="material-symbols-outlined">menu</span>
        </button>

        <div class="header-logo">
          <router-link to="/">FPT Store</router-link>
        </div>

        <div class="header-menu desktop-only">
          <nav>
            <router-link to="/products">Sản phẩm</router-link>
            <router-link to="/">Tin Tức</router-link>
            <router-link to="/">Khuyến Mãi</router-link>
          </nav>
        </div>
      </div>

      <div class="header-action">
        <div class="header-search">
          <input type="text" placeholder="Bạn tìm gì...">
          <button>
            <span class="material-symbols-outlined">search</span>
          </button>
        </div>

        <div class="header-business">

          <router-link v-if="!isStaffOrAdmin" to="/cart" class="header-business-cart">
            <span class="material-symbols-outlined">shopping_cart</span>
            <span v-if="cartCount > 0" class="cart-dot"></span>
          </router-link>

          <div class="header-business-user">
            <router-link :to="isStaffOrAdmin ? '/admin/dashboard' : (isLoggedIn ? '/user/profile' : '/login')">
              <span class="material-symbols-outlined">person</span>
            </router-link>
          </div>

        </div>
      </div>
    </div>

    <transition name="slide-fade">
      <div v-if="isMobileMenuOpen" class="mobile-menu-overlay" @click.self="toggleMobileMenu">
        <nav class="mobile-nav">
          <div class="mobile-nav-header">
            <h3>Menu</h3>
            <button @click="toggleMobileMenu"><span class="material-symbols-outlined">close</span></button>
          </div>

          <router-link to="/products" @click="toggleMobileMenu">Sản phẩm</router-link>
          <router-link to="/" @click="toggleMobileMenu">Tin Tức</router-link>
          <router-link to="/" @click="toggleMobileMenu">Khuyến Mãi</router-link>

          <router-link :to="isLoggedIn ? '/user/profile' : '/login'" @click="toggleMobileMenu"
            class="mobile-login-link">
            {{ isLoggedIn ? 'Tài khoản của tôi' : 'Đăng nhập' }}
          </router-link>

          <router-link v-if="isStaffOrAdmin" to="/admin/dashboard" @click="toggleMobileMenu" style="color: red;">
            Trang Quản Trị
          </router-link>
        </nav>
      </div>
    </transition>
  </header>
</template>

<style scoped>
/* --- BASE STYLES --- */
header {
  background-color: var(--background-gray, #fff);
  padding: 12px 0;
  width: 100%;
  z-index: 1000;
  transition: all 0.3s ease-in-out;
  position: relative;
}

/* --- STICKY EFFECT --- */
header.sticky {
  position: fixed;
  top: 0;
  left: 0;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 8px 0;
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from {
    transform: translateY(-100%);
  }

  to {
    transform: translateY(0);
  }
}

.header-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* --- LOGO --- */
.header-logo a {
  font-size: 26px;
  font-weight: 700;
  text-decoration: none;
  background: linear-gradient(90deg, #d70018, #ff9f00);
  -webkit-background-clip: text;
  color: transparent;
  letter-spacing: -0.5px;
  transition: transform 0.3s;
  display: block;
}

.header-logo a:hover {
  transform: scale(1.05);
}

/* --- DESKTOP MENU --- */
.header-menu nav {
  display: flex;
  gap: 24px;
}

.header-menu nav a {
  text-decoration: none;
  color: #333;
  font-weight: 500;
  font-size: 15px;
  position: relative;
  transition: color 0.3s;
}

.header-menu nav a::after {
  content: '';
  position: absolute;
  width: 0;
  height: 2px;
  bottom: -4px;
  left: 50%;
  background-color: #d70018;
  transition: all 0.3s ease;
  transform: translateX(-50%);
}

.header-menu nav a:hover {
  color: #d70018;
}

.header-menu nav a:hover::after {
  width: 100%;
}

/* --- ACTION AREA --- */
.header-action {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* SEARCH BOX */
.header-search {
  display: flex;
  align-items: center;
  background: #f3f4f6;
  padding: 6px 16px;
  border-radius: 50px;
  width: 250px;
  border: 1px solid transparent;
  transition: all 0.3s ease;
}

.header-search:focus-within {
  background: #fff;
  border-color: #d70018;
  box-shadow: 0 0 0 4px rgba(215, 0, 24, 0.1);
  width: 300px;
}

.header-search input {
  border: none;
  background: transparent;
  outline: none;
  flex: 1;
  font-size: 14px;
  color: #333;
}

.header-search button {
  background: none;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #777;
}

.header-search button:hover span {
  color: #d70018;
  transform: scale(1.1);
}

/* --- ICONS & BADGE --- */
.header-business {
  display: flex;
  align-items: center;
  gap: 18px;
}

/* Router Link styles */
.header-business a {
  text-decoration: none;
  color: inherit;
  display: flex;
  align-items: center;
}

.header-business a:hover span {
  color: #d70018;
  transform: translateY(-2px);
}

.header-business span {
  font-size: 26px;
  color: #333;
  transition: 0.3s;
}

/* Cart Icon Wrapper */
.header-business-cart {
  position: relative;
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
}

/* DOT BADGE */
.cart-dot {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 10px;
  height: 10px;
  background-color: #d70018;
  border-radius: 50%;
  border: 2px solid #fff;
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.05);
  z-index: 10;
}

/* --- HAMBURGER --- */
.hamburger-btn {
  display: none;
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
  color: #333;
}

/* RESPONSIVE */
@media (max-width: 992px) {
  .desktop-only {
    display: none;
  }

  .hamburger-btn {
    display: block;
  }

  .header-search {
    width: 40px;
    padding: 8px;
    justify-content: center;
    background: transparent;
  }

  .header-search input {
    display: none;
  }

  .header-search:focus-within {
    width: 40px;
    box-shadow: none;
    border-color: transparent;
  }

  .header-search button {
    padding: 0;
  }

  .header-inner {
    gap: 10px;
  }
}

@media (max-width: 480px) {
  .header-logo a {
    font-size: 20px;
  }

  .header-business {
    gap: 12px;
  }

  .header-business span {
    font-size: 24px;
  }
}

/* MOBILE MENU ANIMATION */
.mobile-menu-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.5);
  z-index: 2000;
  display: flex;
}

.mobile-nav {
  background: white;
  width: 70%;
  max-width: 300px;
  height: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
}

.mobile-nav-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}

.mobile-nav-header h3 {
  margin: 0;
  color: #d70018;
}

.mobile-nav-header button {
  background: none;
  border: none;
  cursor: pointer;
}

.mobile-nav a {
  text-decoration: none;
  color: #333;
  font-size: 16px;
  font-weight: 500;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}

.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: opacity 0.3s ease;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
}

.slide-fade-enter-active .mobile-nav {
  animation: slideInLeft 0.3s ease-out;
}

.slide-fade-leave-active .mobile-nav {
  animation: slideInLeft 0.3s ease-in reverse;
}

@keyframes slideInLeft {
  from {
    transform: translateX(-100%);
  }

  to {
    transform: translateX(0);
  }
}
</style>