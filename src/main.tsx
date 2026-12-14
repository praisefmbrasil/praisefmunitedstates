import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.tsx'
import './index.css'
import { isNativeRadio } from './nativeRadio'

// Native builds use the production API rather than a local Vercel server.
if (isNativeRadio) {
  const originalFetch = window.fetch.bind(window)
  window.fetch = (input, init) => {
    if (typeof input === 'string' && /^\/(api\/|praise-news-api(?:\/|\?|$))/.test(input)) {
      return originalFetch('https://www.praisefmradio.com' + input, init)
    }
    return originalFetch(input, init)
  }
}

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
)