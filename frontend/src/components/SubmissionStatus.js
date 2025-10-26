// ========== frontend/src/components/SubmissionStatus.js ==========
'use client'

import { useEffect, useState } from 'react'
import { getSubmissionStatus } from '@/lib/api'

export default function SubmissionStatus({ submissionId, onComplete }) {
  const [status, setStatus] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (!submissionId) return

    const pollStatus = async () => {
      try {
        const data = await getSubmissionStatus(submissionId)
        setStatus(data)

        // Check if terminal state
        const terminalStates = ['ACCEPTED', 'WRONG_ANSWER', 'TIME_LIMIT_EXCEEDED', 'RUNTIME_ERROR', 'COMPILATION_ERROR']
        if (terminalStates.includes(data.status)) {
          if (onComplete) onComplete(data)
        }
      } catch (err) {
        setError('Failed to fetch submission status')
        console.error(err)
      }
    }

    // Initial fetch
    pollStatus()

    // Poll every 2 seconds
    const interval = setInterval(pollStatus, 2000)

    return () => clearInterval(interval)
  }, [submissionId, onComplete])

  if (!submissionId) return null

  if (error) {
    return (
      <div className="bg-red-50 border border-red-200 rounded-lg p-4">
        <p className="text-red-700">{error}</p>
      </div>
    )
  }

  if (!status) {
    return (
      <div className="bg-gray-50 border border-gray-200 rounded-lg p-4">
        <p className="text-gray-600">Loading submission status...</p>
      </div>
    )
  }

  const getStatusColor = () => {
    switch (status.status) {
      case 'ACCEPTED': return 'bg-green-50 border-green-200'
      case 'WRONG_ANSWER': return 'bg-red-50 border-red-200'
      case 'TIME_LIMIT_EXCEEDED': return 'bg-orange-50 border-orange-200'
      case 'RUNTIME_ERROR': return 'bg-red-50 border-red-200'
      case 'COMPILATION_ERROR': return 'bg-red-50 border-red-200'
      case 'RUNNING': return 'bg-blue-50 border-blue-200'
      default: return 'bg-gray-50 border-gray-200'
    }
  }

  const getStatusText = () => {
    switch (status.status) {
      case 'ACCEPTED': return 'text-green-700'
      case 'WRONG_ANSWER': return 'text-red-700'
      case 'TIME_LIMIT_EXCEEDED': return 'text-orange-700'
      case 'RUNTIME_ERROR': return 'text-red-700'
      case 'COMPILATION_ERROR': return 'text-red-700'
      case 'RUNNING': return 'text-blue-700'
      default: return 'text-gray-700'
    }
  }

  const getStatusIcon = () => {
    switch (status.status) {
      case 'ACCEPTED': return '✓'
      case 'WRONG_ANSWER': return '✗'
      case 'TIME_LIMIT_EXCEEDED': return '⏱'
      case 'RUNTIME_ERROR': return '⚠'
      case 'COMPILATION_ERROR': return '⚠'
      case 'RUNNING': return '⟳'
      case 'PENDING': return '○'
      default: return '○'
    }
  }

  return (
    <div className={`border rounded-lg p-4 ${getStatusColor()}`}>
      <div className="flex items-center justify-between mb-2">
        <div className="flex items-center space-x-2">
          <span className="text-2xl">{getStatusIcon()}</span>
          <h4 className={`font-semibold text-lg ${getStatusText()}`}>
            {status.status.replace(/_/g, ' ')}
          </h4>
        </div>
        {status.status === 'RUNNING' && (
          <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-blue-600"></div>
        )}
      </div>

      <div className="space-y-1 text-sm">
        {status.executionTime !== null && (
          <p className="text-gray-700">Execution Time: {status.executionTime}ms</p>
        )}
        {status.testCasesPassed !== null && (
          <p className="text-gray-700">
            Test Cases: {status.testCasesPassed}/{status.totalTestCases} passed
          </p>
        )}
        {status.errorMessage && (
          <div className="mt-2 p-2 bg-white rounded border border-gray-200">
            <p className="font-semibold text-gray-700 mb-1">Error:</p>
            <pre className="text-xs text-gray-600 whitespace-pre-wrap">{status.errorMessage}</pre>
          </div>
        )}
      </div>
    </div>
  )
}