import { createApp } from 'vue'
// Element Plus 组件与样式由 unplugin-vue-components 按需引入；
// ElMessage / ElMessageBox 是函数式调用，需要手动引入对应样式
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import App from './App.vue'
import router from './router'
import './style.css'
import './dark-mode.css'

// 登录页不在 Layout 内，需要在应用启动时就恢复已保存的夜间主题
if (localStorage.getItem('theme') === 'dark') {
  document.documentElement.classList.add('theme-dark')
}

const app = createApp(App)

app.use(router)

let difyScriptPromise = null
let difyPrewarmDone = false

// Dify 部署地址与嵌入 token 通过构建期环境变量配置，不写入源码
const DIFY_BASE_URL = (import.meta.env.VITE_DIFY_BASE_URL || 'http://localhost').replace(/\/+$/, '')
const DIFY_TOKEN = (import.meta.env.VITE_DIFY_TOKEN || '').trim()

const waitForBubbleButton = (timeoutMs = 2500) =>
  new Promise((resolve) => {
    const start = performance.now()
    const tick = () => {
      const button = document.getElementById('dify-chatbot-bubble-button')
      if (button) {
        resolve(button)
        return
      }
      if (performance.now() - start >= timeoutMs) {
        resolve(null)
        return
      }
      requestAnimationFrame(tick)
    }
    tick()
  })

const loadDifyScript = (force = false) => {
  if (!DIFY_TOKEN) return Promise.resolve(false)
  const scriptId = 'QOSenMxQIADMi8vl'
  if (force) {
    const existing = document.getElementById(scriptId)
    if (existing) existing.remove()
    const bubble = document.getElementById('dify-chatbot-bubble-window')
    if (bubble) bubble.remove()
    const bubbleButton = document.getElementById('dify-chatbot-bubble-button')
    if (bubbleButton) bubbleButton.remove()
    difyScriptPromise = null
  }
  if (document.getElementById(scriptId)) {
    if (!difyScriptPromise) difyScriptPromise = Promise.resolve(true)
    return difyScriptPromise
  }
  window.difyChatbotConfig = {
    token: DIFY_TOKEN,
    baseUrl: DIFY_BASE_URL,
    // 脚本由本文件动态注入，页面 load 事件已经结束，需让 embed 立即初始化
    dynamicScript: true,
    title: '智测助手',
    inputs: {},
    systemVariables: {},
    userVariables: {}
  }
  difyScriptPromise = new Promise((resolve) => {
    const scriptEl = document.createElement('script')
    scriptEl.src = `${DIFY_BASE_URL}/embed.min.js`
    scriptEl.id = scriptId
    scriptEl.defer = true
    scriptEl.onload = () => resolve(true)
    scriptEl.onerror = () => resolve(false)
    document.body.appendChild(scriptEl)
  })
  return difyScriptPromise
}

const ensureDifyChatbot = () => {
  if (!DIFY_TOKEN || !localStorage.getItem('token')) return Promise.resolve(false)
  return loadDifyScript(false)
}

const openDifyBubble = () =>
  ensureDifyChatbot().then(() =>
    waitForBubbleButton().then((readyButton) => {
      if (readyButton) {
        readyButton.click()
        return true
      }
      return loadDifyScript(true).then(() =>
        waitForBubbleButton().then((retryButton) => {
          if (retryButton) {
            retryButton.click()
            return true
          }
          return false
        })
      )
    })
  )

const prewarmDify = () => {
  if (difyPrewarmDone || !localStorage.getItem('token')) return
  difyPrewarmDone = true
  ensureDifyChatbot()
    .then(() => waitForBubbleButton(3500))
    .then((readyButton) => {
      if (readyButton) return
      return loadDifyScript(true).then(() => waitForBubbleButton(3500))
    })
    .then((retryButton) => {
      if (!retryButton) difyPrewarmDone = false
    })
}

const ensureDifyDragButton = () => {
  const buttonId = 'dify-drag-button'
  const existing = document.getElementById(buttonId)
  if (!DIFY_TOKEN || existing || !localStorage.getItem('token')) return
  const btn = document.createElement('button')
  btn.id = buttonId
  btn.type = 'button'
  btn.setAttribute('aria-label', '打开智能体')
  btn.innerHTML =
    '<span class="ai-entry-icon" aria-hidden="true"></span>' +
    '<span class="ai-entry-label">智测助手</span>'
  const saved = localStorage.getItem('difyDragPos')
  let startLeft = null
  let startTop = null
  if (saved) {
    try {
      const parsed = JSON.parse(saved)
      if (typeof parsed.left === 'number') startLeft = parsed.left
      if (typeof parsed.top === 'number') startTop = parsed.top
    } catch {
      // ignore invalid storage
    }
  }
  if (startLeft !== null) btn.style.left = `${startLeft}px`
  if (startTop !== null) btn.style.top = `${startTop}px`
  let dragging = false
  let moved = false
  let originX = 0
  let originY = 0
  let originLeft = 0
  let originTop = 0

  const clamp = (value, min, max) => Math.max(min, Math.min(max, value))

  let positionFrame = null
  const schedulePosition = () => {
    if (positionFrame) return
    positionFrame = requestAnimationFrame(() => {
      positionFrame = null
      positionBubbleWindow()
    })
  }

  const positionBubbleWindow = () => {
    const bubble = document.getElementById('dify-chatbot-bubble-window')
    if (!bubble) return
    const rect = btn.getBoundingClientRect()
    const bubbleRect = bubble.getBoundingClientRect()
    const viewportWidth = window.innerWidth
    const viewportHeight = window.innerHeight
    const clamp = (value, min, max) => Math.max(min, Math.min(max, value))
    let left = rect.left - bubbleRect.width - 12
    if (left < 8) {
      left = rect.right + 12
    }
    left = clamp(left, 8, viewportWidth - bubbleRect.width - 8)
    let top = rect.top - bubbleRect.height - 12
    if (top < 8) {
      top = rect.bottom + 12
    }
    top = clamp(top, 8, viewportHeight - bubbleRect.height - 8)
    const nextLeft = `${left}px`
    const nextTop = `${top}px`
    if (bubble.style.left !== nextLeft) bubble.style.left = nextLeft
    if (bubble.style.top !== nextTop) bubble.style.top = nextTop
    bubble.style.position = 'fixed'
    bubble.style.right = 'auto'
    bubble.style.bottom = 'auto'
  }


  const onPointerMove = (event) => {
    if (!dragging) return
    const dx = event.clientX - originX
    const dy = event.clientY - originY
    if (Math.abs(dx) > 3 || Math.abs(dy) > 3) moved = true
    const nextLeft = clamp(originLeft + dx, 8, window.innerWidth - btn.offsetWidth - 8)
    const nextTop = clamp(originTop + dy, 8, window.innerHeight - btn.offsetHeight - 8)
    btn.style.left = `${nextLeft}px`
    btn.style.top = `${nextTop}px`
    schedulePosition()
  }

  const onPointerUp = () => {
    if (!dragging) return
    dragging = false
    btn.releasePointerCapture?.(1)
    const left = parseFloat(btn.style.left || '0')
    const top = parseFloat(btn.style.top || '0')
    localStorage.setItem('difyDragPos', JSON.stringify({ left, top }))
    if (!moved) {
      const root = document.documentElement
      root.classList.add('dify-window-pending')
      const bubble = document.getElementById('dify-chatbot-bubble-window')
      if (bubble) bubble.classList.add('dify-window-hidden')
      openDifyBubble()
      let retries = 0
      const tryPosition = () => {
        schedulePosition()
        retries += 1
        if (retries < 6) {
          requestAnimationFrame(tryPosition)
        } else {
          if (bubble) bubble.classList.remove('dify-window-hidden')
          root.classList.remove('dify-window-pending')
        }
      }
      requestAnimationFrame(tryPosition)
    }
    moved = false
    window.removeEventListener('pointermove', onPointerMove)
    window.removeEventListener('pointerup', onPointerUp)
  }

  btn.addEventListener('pointerdown', (event) => {
    dragging = true
    moved = false
    originX = event.clientX
    originY = event.clientY
    originLeft = parseFloat(btn.style.left || '0')
    originTop = parseFloat(btn.style.top || '0')
    btn.setPointerCapture?.(1)
    window.addEventListener('pointermove', onPointerMove)
    window.addEventListener('pointerup', onPointerUp)
  })

  document.body.appendChild(btn)

  // 按钮宽度由文本决定，挂载后才能准确测量；默认贴右下角并保证完整可见
  const buttonWidth = btn.offsetWidth || 96
  const buttonHeight = btn.offsetHeight || 44
  const initialLeft = startLeft ?? window.innerWidth - buttonWidth - 16
  const initialTop = startTop ?? window.innerHeight - buttonHeight - 16
  btn.style.left = `${clamp(initialLeft, 8, window.innerWidth - buttonWidth - 8)}px`
  btn.style.top = `${clamp(initialTop, 8, window.innerHeight - buttonHeight - 8)}px`

  let resizeObserver = null
  let revealTimer = null
  const attachBubbleObservers = () => {
    const bubble = document.getElementById('dify-chatbot-bubble-window')
    if (!bubble) return
    if (resizeObserver) resizeObserver.disconnect()
    
    // 修改聊天窗口标题
    const updateChatbotTitle = () => {
      const titleElement = bubble.querySelector('.truncate, .h-full-full .truncate, [style*="color: white"]')
      if (titleElement && titleElement.textContent.includes('Yang专属测试助手')) {
        titleElement.textContent = '智测助手'
      }
    }
    updateChatbotTitle()
    
    // 监听DOM变化，确保标题被正确修改
    const titleObserver = new MutationObserver(updateChatbotTitle)
    titleObserver.observe(bubble, { childList: true, subtree: true, characterData: true })
    
    if (window.ResizeObserver) {
      resizeObserver = new ResizeObserver(() => {
        bubble.classList.add('dify-window-hidden')
        schedulePosition()
        if (revealTimer) clearTimeout(revealTimer)
        revealTimer = setTimeout(() => {
          bubble.classList.remove('dify-window-hidden')
        }, 140)
      })
      resizeObserver.observe(bubble)
    }
    window.addEventListener('resize', schedulePosition)
    schedulePosition()
  }

  const bodyObserver = new MutationObserver(() => {
    const bubble = document.getElementById('dify-chatbot-bubble-window')
    if (bubble) {
      attachBubbleObservers()
      bodyObserver.disconnect()
    }
  })
  bodyObserver.observe(document.body, { childList: true, subtree: true })
}

const removeDifyDragButton = () => {
  const btn = document.getElementById('dify-drag-button')
  if (btn) btn.remove()
  difyPrewarmDone = false
}

router.afterEach(() => {
  if (localStorage.getItem('token')) {
    ensureDifyChatbot()
    ensureDifyDragButton()
    prewarmDify()
  } else {
    removeDifyDragButton()
  }
})

app.mount('#app')