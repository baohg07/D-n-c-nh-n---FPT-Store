<template>
    <div class="toast-container">
      <div
        v-for="(item, index) in toast.list"
        :key="index"
        class="toast"
        :class="item.type"
      >
        <div class="icon">
          <i v-if="item.type === 'success'" class="fa-solid fa-circle-check"></i>
          <i v-if="item.type === 'error'" class="fa-solid fa-circle-xmark"></i>
          <i v-if="item.type === 'warning'" class="fa-solid fa-triangle-exclamation"></i>
          <i v-if="item.type === 'info'" class="fa-solid fa-circle-info"></i>
        </div>
  
        <div class="content">
          <p class="title">{{ item.type.toUpperCase() }}</p>
          <p class="message">{{ item.message }}</p>
        </div>
  
        <div class="close" @click="removeToast(index)">✖</div>
  
        <div class="progress" :style="{ animationDuration: item.duration + 'ms' }"></div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { toast, removeToast } from "../plugins/toast.js";
  </script>
  
  <style scoped>
  .toast-container {
    position: fixed;
    top: 20px;
    right: 20px;
    display: flex;
    flex-direction: column;
    gap: 12px;
    z-index: 9999;
  }
  
  /* Toast box */
  .toast {
    width: 300px;
    padding: 12px 15px;
    border-radius: 8px;
    display: flex;
    align-items: flex-start;
    gap: 12px;
    color: #fff;
    animation: slideIn 0.4s ease;
    position: relative;
    overflow: hidden;
  }
  
  .icon {
    font-size: 22px;
    margin-top: 2px;
  }
  
  .content {
    flex: 1;
  }
  
  .title {
    font-weight: bold;
    font-size: 15px;
    margin: 0;
  }
  
  .message {
    margin: 3px 0 0 0;
    font-size: 14px;
  }
  
  /* Close button */
  .close {
    cursor: pointer;
    font-size: 14px;
    opacity: 0.8;
  }
  
  .close:hover {
    opacity: 1;
  }
  
  /* Progress bar */
  .progress {
    position: absolute;
    bottom: 0;
    left: 0;
    height: 4px;
    width: 100%;
    animation: progressBar linear forwards;
  }
  
  /* COLORS */
  .success { background: #4caf50; }
  .error { background: #f44336; }
  .warning { background: #ff9800; }
  .info { background: #2196f3; }
  
  .success .progress { background: #2e7d32; }
  .error .progress { background: #b71c1c; }
  .warning .progress { background: #e65100; }
  .info .progress { background: #0d47a1; }
  
  /* Animations */
  @keyframes slideIn {
    from {
      transform: translateX(120%);
      opacity: 0;
    }
    to {
      transform: translateX(0%);
      opacity: 1;
    }
  }
  
  @keyframes progressBar {
    from { width: 100%; }
    to { width: 0%; }
  }
  </style>
  