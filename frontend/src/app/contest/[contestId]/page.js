'use client'

import { useEffect, useState } from 'react'
import { useSearchParams } from 'next/navigation'
import { getContest, submitCode } from '@/lib/api'
import ProblemView from '@/components/ProblemView'
import CodeEditor from '@/components/CodeEditor'
import Leaderboard from '@/components/Leaderboard'
import SubmissionStatus from '@/components/SubmissionStatus'

export default function ContestPage({ params }) {
  const searchParams = useSearchParams()
  const contestId = params.contestId
  const username = searchParams.get('username')

  const [contest, setContest] = useState(null)
  const [selectedProblem, setSelectedProblem] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [currentSubmissionId, setCurrentSubmissionId] = useState(null)
  const [submissionHistory, setSubmissionHistory] = useState([])

  useEffect(() => {
    const fetchContest = async () => {
      try {
        const data = await getContest(contestId)
        // API returns the contest object directly
        setContest(data)
        if (data.problems && data.problems.length > 0) {
          setSelectedProblem(data.problems[0])
        }
        setError(null)
      } catch (err) {
        const errorMsg = err.message || 'Contest not found or failed to load'
        setError(errorMsg)
        console.error('Error loading contest:', err)
      } finally {
        setLoading(false)
      }
    }

    fetchContest()
  }, [contestId])

  const handleSubmit = async (code) => {
    if (!selectedProblem) {
      alert('Please select a problem first')
      return
    }

    try {
      const response = await submitCode({
        contestId: contestId,
        problemId: selectedProblem.id,
        username: username,
        code: code,
        language: 'java'
      })

      setCurrentSubmissionId(response.submissionId)
      
      // Add to history
      setSubmissionHistory(prev => [{
        submissionId: response.submissionId,
        problemTitle: selectedProblem.title,
        timestamp: new Date()
      }, ...prev])

    } catch (err) {
      alert('Failed to submit code: ' + err.message)
      console.error(err)
    }
  }

  const handleSubmissionComplete = (result) => {
    // Refresh leaderboard after completion
    console.log('Submission completed:', result)
  }

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading contest...</p>
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="bg-red-50 border border-red-200 rounded-lg p-6 text-center">
          <p className="text-red-700 text-lg">{error}</p>
          <a href="/" className="mt-4 inline-block text-blue-600 hover:underline">
            Go back to home
          </a>
        </div>
      </div>
    )
  }

  return (
    <div className="container mx-auto px-4 py-6">
      {/* Header */}
      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold text-gray-800">{contest.name}</h1>
            <p className="text-gray-600 mt-1">{contest.description}</p>
          </div>
          <div className="text-right">
            <p className="text-sm text-gray-600">Logged in as:</p>
            <p className="text-lg font-semibold text-blue-600">{username}</p>
          </div>
        </div>
      </div>

      {/* Problem Selector */}
      <div className="bg-white rounded-lg shadow p-4 mb-6">
        <h3 className="text-lg font-semibold text-gray-800 mb-3">Problems</h3>
        <div className="flex flex-wrap gap-2">
          {contest.problems.map((problem) => (
            <button
              key={problem.id}
              onClick={() => setSelectedProblem(problem)}
              className={`px-4 py-2 rounded-lg font-medium transition duration-200 ${
                selectedProblem?.id === problem.id
                  ? 'bg-blue-600 text-white'
                  : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
              }`}
            >
              {problem.title}
              <span className={`ml-2 text-xs px-2 py-1 rounded ${
                problem.difficulty === 'EASY' ? 'bg-green-200 text-green-800' :
                problem.difficulty === 'MEDIUM' ? 'bg-yellow-200 text-yellow-800' :
                'bg-red-200 text-red-800'
              }`}>
                {problem.difficulty}
              </span>
            </button>
          ))}
        </div>
      </div>

      {/* Main Content Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left Column - Problem Description */}
        <div className="lg:col-span-2 space-y-6">
          <ProblemView problem={selectedProblem} />
          
          <CodeEditor 
            onSubmit={handleSubmit}
            selectedProblem={selectedProblem}
          />

          {/* Submission Status */}
          {currentSubmissionId && (
            <div>
              <h3 className="text-xl font-semibold text-gray-800 mb-3">Current Submission</h3>
              <SubmissionStatus 
                submissionId={currentSubmissionId}
                onComplete={handleSubmissionComplete}
              />
            </div>
          )}

          {/* Submission History */}
          {submissionHistory.length > 0 && (
            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-semibold text-gray-800 mb-4">Recent Submissions</h3>
              <div className="space-y-2">
                {submissionHistory.slice(0, 5).map((sub, idx) => (
                  <div 
                    key={idx}
                    className="flex justify-between items-center p-3 bg-gray-50 rounded-lg hover:bg-gray-100 cursor-pointer"
                    onClick={() => setCurrentSubmissionId(sub.submissionId)}
                  >
                    <div>
                      <p className="font-medium text-gray-800">{sub.problemTitle}</p>
                      <p className="text-sm text-gray-500">
                        {sub.timestamp.toLocaleTimeString()}
                      </p>
                    </div>
                    <button className="text-blue-600 hover:text-blue-700 text-sm font-medium">
                      View Status
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Right Column - Leaderboard */}
        <div className="lg:col-span-1">
          <div className="sticky top-6">
            <Leaderboard contestId={contestId} currentUsername={username} />
          </div>
        </div>
      </div>
    </div>
  )
}