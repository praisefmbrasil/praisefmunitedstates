import { defineConfig, mergeConfig } from 'vite'
import radioConfig from './vite.config'

// Local development only: preserve the original radio Vite config.
export default defineConfig(async (env) => {
  const base = await (typeof radioConfig === 'function' ? radioConfig(env) : radioConfig)
  return mergeConfig(base, {
    server: {
      proxy: {
        '^/praise-news-api(?:/|\\?|$)': {
          target: 'https://praisefmnews.vercel.app',
          changeOrigin: true,
          rewrite: (path: string) => path.replace(/^\/praise-news-api/, '/api/news'),
          configure: (proxy) => {
            proxy.on('proxyReq', (req) => {
              req.removeHeader('cookie')
              req.removeHeader('authorization')
            })
          },
        },
      },
    },
  })
})
