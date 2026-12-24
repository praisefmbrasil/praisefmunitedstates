// Read metadata independently of audio, without creating a listener session.
export function subscribeNowPlaying(
  onTitle: (title: string) => void,
  onStatus?: (online: boolean) => void,
): () => void {
  let disposed = false
  let active: AbortController | null = null
  let lastTitle = ''

  const refresh = async () => {
    if (disposed || active || document.visibilityState === 'hidden') return
    const controller = new AbortController()
    active = controller
    const timeout = window.setTimeout(() => controller.abort(), 9000)
    try {
      const response = await fetch('/api/now-playing', { signal: controller.signal })
      if (!response.ok) return
      const data = await response.json()
      if (!disposed && typeof data.streamOnline === 'boolean') {
        onStatus?.(data.streamOnline)
        if (!data.streamOnline) lastTitle = ''
      }
      const title = typeof data.streamTitle === 'string' ? data.streamTitle.trim() : ''
      if (!disposed && title && title !== lastTitle) {
        lastTitle = title
        onTitle(title)
      }
    } catch {
      // Keep the last known title; the next poll retries.
    } finally {
      window.clearTimeout(timeout)
      if (active === controller) active = null
    }
  }

  const onVisible = () => { void refresh() }
  const timer = window.setInterval(onVisible, 20000)
  document.addEventListener('visibilitychange', onVisible)
  window.addEventListener('focus', onVisible)
  void refresh()
  return () => {
    disposed = true
    active?.abort()
    window.clearInterval(timer)
    document.removeEventListener('visibilitychange', onVisible)
    window.removeEventListener('focus', onVisible)
  }
}
