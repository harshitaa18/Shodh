'use client'

export default function ProblemView({ problem }) {
  if (!problem) {
    return (
      <div className="bg-white rounded-lg shadow p-6">
        <p className="text-gray-500">Select a problem to view details</p>
      </div>
    )
  }

  return (
    <div className="bg-white rounded-lg shadow p-6 overflow-y-auto" style={{ maxHeight: '70vh' }}>
      <div className="mb-4">
        <h2 className="text-2xl font-bold text-gray-800">{problem.title}</h2>
        {problem.difficulty && (
          <span className={`inline-block px-3 py-1 rounded-full text-sm font-semibold mt-2 ${
            problem.difficulty === 'EASY' ? 'bg-green-100 text-green-800' :
            problem.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-800' :
            'bg-red-100 text-red-800'
          }`}>
            {problem.difficulty}
          </span>
        )}
        <span className="ml-2 text-sm text-gray-600">Points: {problem.points}</span>
      </div>

      <div className="space-y-4">
        <div>
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Description</h3>
          <p className="text-gray-600 whitespace-pre-wrap">{problem.description}</p>
        </div>

        <div>
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Input Format</h3>
          <p className="text-gray-600 whitespace-pre-wrap">{problem.inputFormat}</p>
        </div>

        <div>
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Output Format</h3>
          <p className="text-gray-600 whitespace-pre-wrap">{problem.outputFormat}</p>
        </div>

        <div>
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Constraints</h3>
          <p className="text-gray-600 whitespace-pre-wrap font-mono text-sm">{problem.constraints}</p>
        </div>

        <div>
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Sample Test Cases</h3>
          {problem.testCases && problem.testCases.length > 0 ? (
            problem.testCases
              .filter(tc => !tc.isHidden)
              .slice(0, 2)
              .map((tc, idx) => (
                <div key={idx} className="bg-gray-50 p-4 rounded-lg mb-2">
                  <div className="mb-2">
                    <span className="font-semibold text-gray-700">Input:</span>
                    <pre className="bg-white p-2 rounded mt-1 text-sm overflow-x-auto whitespace-pre-wrap">{tc.inputData || tc.input}</pre>
                  </div>
                  <div>
                    <span className="font-semibold text-gray-700">Output:</span>
                    <pre className="bg-white p-2 rounded mt-1 text-sm overflow-x-auto whitespace-pre-wrap">{tc.expectedOutput}</pre>
                  </div>
                </div>
              ))
          ) : (
            <p className="text-gray-500 text-sm">No sample test cases available</p>
          )}
        </div>

        <div className="bg-blue-50 p-4 rounded-lg">
          <p className="text-sm text-blue-800">
            <strong>Time Limit:</strong> {problem.timeLimit}s | <strong>Memory Limit:</strong> {problem.memoryLimit}MB
          </p>
        </div>
      </div>
    </div>
  )
}