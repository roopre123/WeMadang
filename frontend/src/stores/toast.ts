import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ToastType = 'success' | 'error'

export const useToastStore = defineStore('toast', () => {

  const visible = ref(false)
  const message = ref('')
  const type = ref<ToastType>('success')
  const id = ref(0)

  function show(msg: string, toastType : ToastType = 'success'){
    message.value = msg
    type.value = toastType
    id.value++
    visible.value = true
  }

  function hide() {
    visible.value = false
  }

  return { visible, message, type, id, show, hide }
})
