<template>
    <div class="dashboard">
        <h2>Tổng quan</h2>
        <div class="stats-grid">
            <div class="stat-card blue">
                <h3>Đơn mới</h3>
                <p class="number">12</p>
            </div>
            <div class="stat-card green">
                <h3>Doanh thu</h3>
                <p class="number">150.000.000 ₫</p>
            </div>
            <div class="stat-card red">
                <h3>Hết hàng</h3>
                <p class="number">3</p>
            </div>
            <div class="stat-card orange">
                <h3>Khách hàng</h3>
                <p class="number">45</p>
            </div>
        </div>

        <div class="recent-orders">
            <h3>Đơn hàng chờ xử lý</h3>
            <p>Chưa có đơn hàng nào.</p>
        </div>
    </div>
</template>

<style scoped>
.stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-top: 20px;
}

.stat-card {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
}

.stat-card h3 {
    font-size: 14px;
    color: #666;
    margin: 0;
}

.stat-card .number {
    font-size: 28px;
    font-weight: bold;
    margin: 10px 0 0 0;
}

.blue .number {
    color: #3b82f6;
}

.green .number {
    color: #10b981;
}

.red .number {
    color: #ef4444;
}

.orange .number {
    color: #f59e0b;
}

.recent-orders {
    margin-top: 30px;
    background: white;
    padding: 20px;
    border-radius: 8px;
    min-height: 200px;
}
</style>