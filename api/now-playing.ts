// Public now-playing data from the station's SHOUTcast server.
// Audio goes directly to the streaming host; this endpoint never opens the audio stream.
const METADATA_URL = 'https://server21.srvsh.com.br:8892/stats?sid=1&json=1'

export default async function handler(req: any, res: any) {
  if (req.method !== 'GET') return res.status(405).json({ error: 'Method not allowed' })
  const controller = new AbortController()
  const timeout = setTimeout(() => controller.abort(), 7000)
  try {
    const response = await fetch(METADATA_URL, {
      headers: { Accept: 'application/json' },
      signal: controller.signal,
    })
    if (!response.ok) throw new Error('Streaming metadata unavailable')
    const data = await response.json() as { songtitle?: unknown; streamstatus?: unknown }
    const status = data.streamstatus
    const streamOnline = status === 1 || status === '1' ? true
      : status === 0 || status === '0' ? false : null
    const streamTitle = streamOnline === true && typeof data.songtitle === 'string'
      ? data.songtitle.trim().slice(0, 512) : ''
    res.setHeader('Cache-Control', 'public, max-age=0, s-maxage=10, stale-while-revalidate=20')
    return res.status(200).json({ streamTitle, streamOnline })
  } catch {
    res.setHeader('Cache-Control', 'no-store')
    return res.status(502).json({ error: 'Streaming metadata unavailable' })
  } finally {
    clearTimeout(timeout)
  }
}
