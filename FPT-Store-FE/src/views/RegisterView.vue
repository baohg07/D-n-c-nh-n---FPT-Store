<script setup>
import { ref } from "vue";
import axios from "axios";
import { useRouter } from "vue-router"; // Import router
import { showToast } from "../plugins/toast.js"; // Import toast nếu có

const router = useRouter();

// State
const username = ref("");
const password = ref("");
const confirmPassword = ref("");
const recovery_email = ref("");
const errorMessage = ref("");

// State cho 2 con mắt riêng biệt
const showPassword = ref(false);
const showConfirm = ref(false);

const register = async () => {
    // Validate cơ bản
    if (password.value !== confirmPassword.value) {
        // Nếu có toast dùng toast, không thì alert
        alert("Mật khẩu nhập lại không khớp!");
        return;
    }

    try {
        const res = await axios.post("http://localhost:8080/api/auth/register", {
            username: username.value,
            password: password.value,
            recovery_email: recovery_email.value
        });

        alert("Đăng ký thành công!");
        router.push("/login"); // Dùng router chuyển trang mượt hơn

    } catch (err) {
        if (err.response && err.response.data) {
            errorMessage.value = err.response.data.message;
        } else {
            errorMessage.value = "Lỗi kết nối server!";
        }
        console.error(err);
        alert(errorMessage.value);
    }
};
</script>

<template>
    <div class="container RegisterView">
        <h1>FPT Store</h1>

        <form class="register-form" @submit.prevent="register">
            <h2>Đăng Ký Tài Khoản</h2>

            <div class="form-group">
                <div class="group">
                    <input type="text" placeholder="Tên đăng nhập" v-model="username" autocomplete="new-username"
                        required>
                </div>

                <div class="group">
                    <input type="email" placeholder="Email khôi phục" v-model="recovery_email" required>
                </div>

                <div class="group password-group">
                    <input :type="showPassword ? 'text' : 'password'" placeholder="Mật khẩu" v-model="password"
                        autocomplete="new-password" required>
                    <span class="toggle-password" @click="showPassword = !showPassword">
                        <i v-if="showPassword" class="bi bi-eye"></i>
                        <i v-else class="bi bi-eye-slash"></i>
                    </span>
                </div>

                <div class="group password-group">
                    <input :type="showConfirm ? 'text' : 'password'" placeholder="Nhập lại mật khẩu"
                        v-model="confirmPassword" autocomplete="new-password" required>
                    <span class="toggle-password" @click="showConfirm = !showConfirm">
                        <i v-if="showConfirm" class="bi bi-eye"></i>
                        <i v-else class="bi bi-eye-slash"></i>
                    </span>
                </div>
            </div>

            <button type="submit">Đăng Ký</button>

            <div class="google-btn">
                <img src="https://www.svgrepo.com/show/475656/google-color.svg" alt="Google">
                <span>Đăng ký bằng Google</span>
            </div>

            <div class="login-link">
                <span>Bạn đã có tài khoản?</span>
                <router-link to="/login">Đăng nhập ngay</router-link>
            </div>
        </form>
    </div>
</template>

<style scoped>
/* GIỮ NGUYÊN CÁC STYLE CŨ CỦA BẠN */
/* ... */

/* THÊM PHẦN STYLE CHO ICON MẮT */
.group {
    position: relative;
    /* Để neo icon */
}

.group input {
    width: 100%;
    padding: 14px 16px;
    padding-right: 45px;
    /* ⭐ Chừa chỗ cho icon không đè chữ */
    font-size: 15px;
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    outline: none;
    transition: all 0.3s ease;
    background-color: #f9f9f9;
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
    z-index: 10;
    /* Đảm bảo nằm trên input */
}

.toggle-password:hover {
    color: #d70018;
    /* Hover đổi màu đỏ FPT */
}

/* Copy lại các style khác bên dưới để đảm bảo giao diện đẹp */
.RegisterView {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 90vh;
    background-color: #f4f6f8;
    padding: 20px;
}

.RegisterView h1 {
    font-size: 36px;
    font-weight: 800;
    margin-bottom: 30px;
    background: linear-gradient(90deg, #d70018, #ff9f00);
    -webkit-background-clip: text;
    color: transparent;
    letter-spacing: -1px;
}

.register-form {
    background: #ffffff;
    width: 100%;
    max-width: 450px;
    padding: 40px;
    border-radius: 16px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
    display: flex;
    flex-direction: column;
}

input[type="password"]::-ms-reveal,
input[type="password"]::-ms-clear {
    display: none;
}

.register-form h2 {
    text-align: center;
    margin-bottom: 30px;
    font-size: 24px;
    font-weight: 700;
    color: #333;
}

.form-group {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.group input:focus {
    border-color: #d70018;
    background-color: #fff;
    box-shadow: 0 0 0 4px rgba(215, 0, 24, 0.1);
}

.register-form button[type="submit"] {
    width: 100%;
    margin-top: 30px;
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

.register-form button[type="submit"]:hover {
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

.login-link {
    margin-top: 25px;
    text-align: center;
    font-size: 14px;
    color: #666;
}

.login-link a {
    color: #d70018;
    font-weight: 600;
    margin-left: 5px;
    text-decoration: none;
    transition: 0.2s;
}

.login-link a:hover {
    text-decoration: underline;
}
</style>