'use client'

import { useEffect, useState } from 'react'
import { getLeaderboard } from '@/lib/api'

export default function Leaderboard({ contestId, currentUsername }) {
  const [leaderboard, setLeaderboard] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (!contestId) return

    const fetchLeaderboard = async () => {
      try {
        const data = await getLeaderboard(contestId)
        setLeaderboard(data)
        setError(null)
      } catch (err) {
        setError('Failed to load leaderboard')
        console.error(err)
      } finally {
        setLoading(false)
      }
    }

    // Initial fetch
    fetchLeaderboard()

    // Poll every 20 seconds
    const interval = setInterval(fetchLeaderboard, 20000)

    return () => clearInterval(interval)
  }, [contestId])

  if (loading) {
    return (
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-xl font-semibold text-gray-800 mb-4">Leaderboard</h3>
        <p className="text-gray-500">Loading...</p>
      </div>
    )
  }

  if (error) {
    return (
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-xl font-semibold text-gray-800 mb-4">Leaderboard</h3>
        <p className="text-red-600">{error}</p>
      </div>
    )
  }

  return (
    <div className="bg-white rounded-lg shadow p-6">
      <div className="flex justify-between items-center mb-4">
        <h3 className="text-xl font-semibold text-gray-800">Leaderboard</h3>
        <span className="text-sm text-gray-500">{leaderboard.length} participants</span>
      </div>

      {leaderboard.length === 0 ? (
        <p className="text-gray-500 text-center py-8">No submissions yet. Be the first!</p>
      ) : (
        <div className="overflow-x-auto">
          <table className="min-w-full">
            <thead className="bg-gray-50 border-b border-gray-200">
              <tr>
                <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">Rank</th>
                <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">Username</th>
                <th className="px-4 py-3 text-center text-xs font-semibold text-gray-600 uppercase">Solved</th>
                <th className="px-4 py-3 text-center text-xs font-semibold text-gray-600 uppercase">Score</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {leaderboard.map((entry) => (
                <tr 
                  key={entry.username}
                  className={entry.username === currentUsername ? 'bg-blue-50' : 'hover:bg-gray-50'}
                >
                  <td className="px-4 py-3 whitespace-nowrap">
                    <div className="flex items-center">
                      {entry.rank <= 3 ? (
                        <span className="text-xl">
                          {entry.rank === 1 ? '🥇' : entry.rank === 2 ? '🥈' : '🥉'}
                        </span>
                      ) : (
                        <span className="text-gray-700 font-semibold">{entry.rank}</span>
                      )}
                    </div>
                  </td>
                  <td className="px-4 py-3 whitespace-nowrap">
                    <div className="flex items-center">
                      <span className={`font-medium ${entry.username === currentUsername ? 'text-blue-700' : 'text-gray-900'}`}>
                        {entry.username}
                      </span>
                      {entry.username === currentUsername && (
                        <span className="ml-2 text-xs bg-blue-100 text-blue-700 px-2 py-1 rounded-full">You</span>
                      )}
                    </div>
                  </td>
                  <td className="px-4 py-3 text-center whitespace-nowrap">
                    <span className="font-semibold text-gray-700">{entry.problemsSolved}</span>
                  </td>
                  <td className="px-4 py-3 text-center whitespace-nowrap">
                    <span className="font-bold text-green-600">{entry.totalScore}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}