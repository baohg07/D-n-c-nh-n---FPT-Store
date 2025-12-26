<script setup>
</script>

<template>
  <footer class="footer">
    <div class="container footer-container">

      <div class="footer-col brand-col">
        <h2 class="logo">FPT Store</h2>
        <p class="desc">
          Hệ thống bán lẻ điện thoại – phụ kiện hàng đầu Việt Nam.
          Cam kết giá tốt – bảo hành nhanh – giao hàng tận nơi.
        </p>

        <div class="socials">
          <a href="#" class="social-btn facebook"><i class="bi bi-facebook"></i></a>
          <a href="#" class="social-btn youtube"><i class="bi bi-youtube"></i></a>
          <a href="#" class="social-btn tiktok"><i class="bi bi-tiktok"></i></a>
          <a href="#" class="social-btn instagram"><i class="bi bi-instagram"></i></a>
        </div>
      </div>

      <div class="footer-col">
        <h4>Sản Phẩm</h4>
        <nav class="footer-nav">
          <a href="#">Điện thoại iPhone</a>
          <a href="#">Điện thoại Samsung</a>
          <a href="#">Điện thoại Xiaomi</a>
          <a href="#">Điện thoại OPPO</a>
          <a href="#">Phụ kiện chính hãng</a>
        </nav>
      </div>

      <div class="footer-col">
        <h4>Hỗ trợ khách hàng</h4>
        <nav class="footer-nav">
          <a href="#">Chính sách bảo hành</a>
          <a href="#">Chính sách đổi trả</a>
          <a href="#">Hướng dẫn mua hàng</a>
          <a href="#">Thanh toán & Giao hàng</a>
          <a href="#">Tra cứu đơn hàng</a>
        </nav>
      </div>

      <div class="footer-col hotline-col">
        <h4>Tổng đài hỗ trợ</h4>
        <nav class="footer-nav">
          <div class="hotline-item">
            <span>Mua hàng:</span>
            <a href="tel:18001234">1800 1234</a>
          </div>
          <div class="hotline-item">
            <span>Bảo hành:</span>
            <a href="tel:18005678">1800 5678</a>
          </div>
          <div class="hotline-item">
            <span>Khiếu nại:</span>
            <a href="tel:19008888">1900 8888</a>
          </div>
        </nav>

        <div class="certification">
          <span class="cert-badge">Đã thông báo BCT</span>
        </div>
      </div>

    </div>

    <div class="footer-bottom">
      <div class="container bottom-content">
        <p>© 2025 FPT Store. All rights reserved.</p>
      </div>
    </div>
  </footer>
</template>

<style scoped>
/* --- BASE FOOTER --- */
.footer {
  background-color: #fff;
  color: #444;
  padding-top: 60px;
  font-family: 'Inter', sans-serif;
  /* Đã xóa dòng border-top màu đỏ */
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.05);
  /* Tăng bóng mờ nhẹ lên chút để tách biệt */
  margin-top: 40px;
}

.footer-container {
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 1fr;
  gap: 40px;
  padding-bottom: 40px;
}

/* --- COLUMN STYLES --- */
.footer-col h4 {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
  text-transform: uppercase;
}

/* --- LOGO & DESC --- */
.logo {
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(90deg, #d70018, #ff9f00);
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 15px;
  display: inline-block;
}

.desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 20px;
  max-width: 300px;
}

/* --- SOCIAL ICONS --- */
.socials {
  display: flex;
  gap: 12px;
}

.social-btn {
  width: 36px;
  height: 36px;
  background-color: #f0f0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #555;
  text-decoration: none;
  font-size: 16px;
  transition: all 0.3s ease;
}

.social-btn:hover {
  transform: translateY(-3px);
  color: white;
}

.social-btn.facebook:hover {
  background-color: #1877f2;
}

.social-btn.youtube:hover {
  background-color: #ff0000;
}

.social-btn.tiktok:hover {
  background-color: #000000;
}

.social-btn.instagram:hover {
  background: linear-gradient(45deg, #f09433, #e6683c, #dc2743, #cc2366, #bc1888);
}

/* --- NAV LINKS --- */
.footer-nav {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer-nav a {
  color: #555;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s ease;
  display: inline-block;
}

.footer-nav a:not(.hotline-item a):hover {
  color: #d70018;
  transform: translateX(5px);
}

/* --- HOTLINE --- */
.hotline-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  border-bottom: 1px dashed #eee;
  padding-bottom: 8px;
  margin-bottom: 8px;
}

.hotline-item span {
  color: #666;
}

.hotline-item a {
  font-weight: 700;
  font-size: 16px;
  color: #d70018;
}

.hotline-item a:hover {
  text-decoration: underline;
}

.cert-badge {
  display: inline-block;
  margin-top: 15px;
  padding: 5px 10px;
  border: 1px solid #d70018;
  color: #d70018;
  font-size: 12px;
  border-radius: 4px;
  font-weight: 600;
}

/* --- COPYRIGHT BAR (ĐÃ SỬA CĂN GIỮA) --- */
.footer-bottom {
  background-color: #f8f9fa;
  padding: 15px 0;
  border-top: 1px solid #eee;
  font-size: 13px;
  color: #777;
}

.bottom-content {
  display: flex;
  justify-content: center;
  /* ⭐ Căn giữa nội dung */
  align-items: center;
}

/* RESPONSIVE */
@media (max-width: 992px) {
  .footer-container {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 576px) {
  .footer-container {
    grid-template-columns: 1fr;
    gap: 30px;
    text-align: center;
  }

  .logo,
  .desc {
    margin-left: auto;
    margin-right: auto;
  }

  .socials {
    justify-content: center;
  }

  .hotline-item {
    justify-content: center;
    gap: 10px;
  }
}
</style>