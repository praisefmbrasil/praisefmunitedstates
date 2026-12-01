export default async function handler(req: any, res: any) {
  res.setHeader('Cache-Control', 'no-store')

  // Preview and production.
  if (!['preview', 'production'].includes(process.env.VERCEL_ENV)) {
    return res.status(403).json({ error: 'Environment not allowed' })
  }

  const action = req.query.action || 'list'

  const routes: Record<string, string> = {
    list: '',
    search: '/search',
    refresh: '/refresh',
  }

  if (typeof action !== 'string' ||
      !Object.prototype.hasOwnProperty.call(routes, action)) {
    return res.status(404).json({ error: 'Invalid endpoint' })
  }

  const method = action === 'refresh' ? 'POST' : 'GET'

  if (req.method !== method) {
    return res.status(405).json({ error: 'Method not allowed' })
  }

  try {
    const url = new URL(
      'https://praisefmnews.vercel.app/api/news' + routes[action]
    )

    if (action === 'search') {
      for (const [key, value] of Object.entries(req.query)) {
        if (key !== 'action' && typeof value === 'string') {
          url.searchParams.set(key, value)
        }
      }
    }

    const response = await fetch(url.toString(), {
      method,
      headers: { Accept: 'application/json' },
      redirect: 'error',
      signal: AbortSignal.timeout(25000),
    })

    const data = await response.json()
    return res.status(response.status).json(data)
  } catch {
    return res.status(502).json({
      error: 'Praise FM News temporarily unavailable'
    })
  }
}
