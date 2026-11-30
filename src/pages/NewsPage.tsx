import React from 'react'

const NEWS_URL = 'https://praisefmnews.vercel.app/'

export default function NewsPage() {
  return (
    <section className="mx-auto w-full max-w-7xl px-3 py-4 md:px-6 md:py-6">
      <div className="mb-4 flex flex-wrap items-center justify-between gap-3 text-white">
        <h1 className="text-2xl font-bold">Praise FM News</h1>
        <a
          href={NEWS_URL}
          target="_blank"
          rel="noopener noreferrer"
          className="rounded-md border border-white/30 px-3 py-2 text-sm hover:bg-white/10 focus-visible:outline focus-visible:outline-2"
        >
          Open news in a new tab
        </a>
      </div>
      <iframe
        title="Praise FM News"
        src={NEWS_URL}
        referrerPolicy="strict-origin-when-cross-origin"
        className="block w-full rounded-lg border-0 bg-white"
        style={{ height: '75dvh', minHeight: 420 }}
      />
    </section>
  )
}
