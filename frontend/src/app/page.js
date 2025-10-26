'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'

export default function Home() {
  const router = useRouter()
  const [contestId, setContestId] = useState('')
  const [username, setUsername] = useState('')
  const [error, setError] = useState('')

  const handleJoin = (e) => {
    e.preventDefault()
    
    if (!contestId.trim()) {
      setError('Please enter a Contest ID')
      return
    }
    
    if (!username.trim()) {
      setError('Please enter a Username')
      return
    }
    
    setError('')
    router.push(`/contest/${contestId}?username=${encodeURIComponent(username)}`)
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-xl p-8 max-w-md w-full">
        <div className="text-center mb-8">
          <h1 className="text-4xl font-bold text-gray-800 mb-2">Shodh-a-Code</h1>
          <p className="text-gray-600">Live Coding Contest Platform</p>
        </div>

        <form onSubmit={handleJoin} className="space-y-6">
          {error && (
            <div className="bg-red-50 border border-red-200 rounded-lg p-4">
              <p className="text-red-700 text-sm">{error}</p>
            </div>
          )}

          <div>
            <label htmlFor="contestId" className="block text-sm font-medium text-gray-700 mb-2">
              Contest ID
            </label>
            <input
              id="contestId"
              type="text"
              value={contestId}
              onChange={(e) => setContestId(e.target.value)}
              placeholder="e.g., sample-contest-1"
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              required
            />
          </div>

          <div>
            <label htmlFor="username" className="block text-sm font-medium text-gray-700 mb-2">
              Username
            </label>
            <input
              id="username"
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Enter your username"
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              required
            />
          </div>

          <button
            type="submit"
            className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-lg transition duration-200 shadow-lg hover:shadow-xl"
          >
            Join Contest
          </button>
        </form>

        <div className="mt-6 text-center text-sm text-gray-500">
          <p>Sample Contest ID: <code className="bg-gray-100 px-2 py-1 rounded">sample-contest-1</code></p>
        </div>
      </div>
    </div>
  )
}

