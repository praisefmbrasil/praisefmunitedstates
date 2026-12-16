// Generate per-route HTML after Vite has resolved the JS and CSS assets.
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs'
import { dirname } from 'node:path'

const site = 'https://praisefmradio.com'
const pages = JSON.parse(readFileSync('src/seo-pages.json', 'utf8'))
const template = readFileSync('dist/index.html', 'utf8')
const escape = text => text.replaceAll('&', '&amp;').replaceAll('"', '&quot;')
  .replaceAll('<', '&lt;').replaceAll('>', '&gt;')

for (const [path, page] of Object.entries(pages)) {
  const url = site + path
  const title = escape(page.title)
  const description = escape(page.description)
  const heading = path === '/' ? 'Praise FM USA – Live Christian Radio, Gospel &amp; Worship'
    : title.split(' | ')[0]

  let html = template
    .replace(/<title>[^<]*<\/title>/, () => '<title>' + title + '</title>')
    .replace(/(<h1\b[^>]*id="initial-page-heading"[^>]*>)[^<]*/, (_, start) => start + heading)
    .replace(/(<link\s+rel="(?:canonical|alternate)"[^>]*?href=")[^"]*"/g,
      (_, start) => start + url + '"')

  const values = { title, description, url }
  html = html.replace(/(<meta\s+(?:name|property)="(?:og:|twitter:)?(title|description|url)"\s+content=")[^"]*"/g,
    (_, start, key) => start + values[key] + '"')

  if (!html.includes('rel="canonical"') || !html.includes('href="' + url + '"') ||
      !html.includes('<title>' + title + '</title>') || !html.includes('content="' + description + '"')) {
    throw new Error('Check metadata template for ' + path)
  }
  const file = path === '/' ? 'dist/index.html' : 'dist/seo' + path + '.html'
  mkdirSync(dirname(file), { recursive: true })
  writeFileSync(file, html)
}
console.log('Generated HTML for ' + Object.keys(pages).length + ' routes')
