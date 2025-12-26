import { reactive } from "vue";

export const toast = reactive({
  list: []
});

export function showToast(message, type = "success", duration = 3000) {
  const item = { message, type, duration };
  toast.list.push(item);

  setTimeout(() => {
    toast.list.shift();
  }, duration);
}

export function removeToast(index) {
  toast.list.splice(index, 1);
}
