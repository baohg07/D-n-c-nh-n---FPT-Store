<script setup>
import { ref } from "vue"
import axios from "axios"
import { useRouter } from "vue-router"
import { showToast } from "../plugins/toast.js"; // Đảm bảo đường dẫn đúng

const router = useRouter()

// State
const username = ref("")
const password = ref("")
const showPassword = ref(false); // 1️⃣ Biến để bật tắt hiển thị mật khẩu

const doLogin = async () => {
    try {
        const res = await axios.post("http://localhost:8080/api/auth/login", {
            username: username.value,
            password: password.value
        });

        localStorage.setItem("user", JSON.stringify(res.data))
        window.dispatchEvent(new Event('user-login-changed'));
        showToast(res.data.message, "success");

        setTimeout(() => {
            router.push("/")
        }, 500)
    } catch (err) {
        const errorMsg = err.response?.data?.message || "Lỗi đăng nhập!";
        showToast(errorMsg, "error");
    }
}
</script>

<template>
    <div class="container LoginView">
        <h1>FPT Store</h1>
        <form class="login-form" @submit.prevent="doLogin">
            <h2>Đăng Nhập</h2>

            <div class="form-group">
                <div class="group">
                    <input type="text" placeholder="Tên đăng nhập" v-model="username" required>
                </div>

                <div class="group password-group">
                    <input :type="showPassword ? 'text' : 'password'" placeholder="Mật khẩu" v-model="password"
                        required>

                    <span class="toggle-password" @click="showPassword = !showPassword">
                        <i v-if="showPassword" class="bi bi-eye"></i>
                        <i v-else class="bi bi-eye-slash"></i>
                    </span>
                </div>
            </div>

            <div class="remember-forgot">
                <label><input type="checkbox"> Ghi nhớ đăng nhập</label>
                <a href="#">Quên mật khẩu?</a>
            </div>

            <button type="submit">Đăng Nhập</button>

            <div class="google-btn">
                <img src="https://www.svgrepo.com/show/475656/google-color.svg" alt="Google">
                <span>Đăng nhập bằng Google</span>
            </div>

            <div class="register">
                <span>Bạn chưa có tài khoản?</span>
                <router-link to="/register">Đăng ký ngay</router-link>
            </div>
        </form>
    </div>
</template>

<style scoped>
/* ... (Giữ nguyên các CSS cũ của Wrapper, Title, Form Container...) */

/* ===========================
   INPUT FIELDS & PASSWORD EYE
=========================== */
.form-group {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.group {
    position: relative;
    /* Quan trọng để định vị icon con mắt */
}

.group input {
    width: 100%;
    padding: 14px 16px;
    padding-right: 45px;
    /* ⭐ Chừa chỗ bên phải để icon không đè lên chữ */
    font-size: 15px;
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    outline: none;
    transition: all 0.3s ease;
    background-color: #f9f9f9;
}

.group input:focus {
    border-color: #d70018;
    background-color: #fff;
    box-shadow: 0 0 0 4px rgba(215, 0, 24, 0.1);
}

/* Ẩn con mắt mặc định của trình duyệt (Edge/Chrome) */
input[type="password"]::-ms-reveal,
input[type="password"]::-ms-clear {
    display: none;
}

/* Style cho con mắt */
.toggle-password {
    position: absolute;
    right: 15px;
    top: 50%;
    transform: translateY(-50%);
    cursor: pointer;
    color: #888;
    font-size: 18px;
    display: flex;
    align-items: center;
    transition: 0.2s;
}

.toggle-password:hover {
    color: #d70018;
    /* Hover vào đổi màu đỏ cho đẹp */
}

/* ... (Giữ nguyên CSS cũ của Button, Google, Register...) */

/* Đảm bảo copy lại các style cũ ở dưới đây để không bị mất giao diện đẹp */
.LoginView {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 80vh;
    background-color: #f4f6f8;
    padding: 20px;
}

.LoginView h1 {
    font-size: 36px;
    font-weight: 800;
    margin-bottom: 30px;
    background: linear-gradient(90deg, #d70018, #ff9f00);
    -webkit-background-clip: text;
    color: transparent;
    letter-spacing: -1px;
}

.login-form {
    background: #ffffff;
    width: 100%;
    max-width: 420px;
    padding: 40px;
    border-radius: 16px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
    display: flex;
    flex-direction: column;
}

.login-form h2 {
    text-align: center;
    margin-bottom: 30px;
    font-size: 24px;
    font-weight: 700;
    color: #333;
}

.remember-forgot {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin: 20px 0 30px;
    font-size: 14px;
    color: #666;
}

.remember-forgot input[type="checkbox"] {
    accent-color: #d70018;
    margin-right: 6px;
}

.login-form a {
    color: #d70018;
    font-weight: 500;
    text-decoration: none;
    transition: 0.2s;
}

.login-form button[type="submit"] {
    width: 100%;
    padding: 14px;
    font-size: 16px;
    font-weight: 700;
    color: white;
    background: linear-gradient(90deg, #d70018, #ff4d4f);
    border: none;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 4px 15px rgba(215, 0, 24, 0.3);
    text-transform: uppercase;
}

.login-form button[type="submit"]:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(215, 0, 24, 0.4);
}

.google-btn {
    margin-top: 15px;
    width: 100%;
    padding: 12px;
    border: 1px solid #ddd;
    border-radius: 8px;
    background: #fff;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    transition: all 0.2s ease;
    color: #555;
    font-weight: 500;
}

.google-btn:hover {
    background-color: #f8f8f8;
    border-color: #ccc;
}

.google-btn img {
    width: 20px;
    height: 20px;
}

.register {
    margin-top: 25px;
    text-align: center;
    font-size: 14px;
    color: #666;
}

.register a {
    color: #d70018;
    font-weight: 600;
    margin-left: 5px;
}
</style>