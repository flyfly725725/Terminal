import { ElMessage, ElMessageBox } from 'element-plus'
import nprogress from 'nprogress'

export const showMessage = (message = '提示内容', type: 'success' | 'error' | 'warning' | 'info' = 'success') => {
  ElMessage({ type, message })
}

export const showModel = (content = '提示内容', type: 'warning' = 'warning', title = '') => {
  return ElMessageBox.confirm(content, title, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type
  })
}

export const showPageLoading = () => {
  nprogress.start()
}

export const hidePageLoading = () => {
  nprogress.done()
}
