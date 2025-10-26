'use client'

import { useState } from 'react'

export default function CodeEditor({ onSubmit, selectedProblem }) {
  const [code, setCode] = useState(getDefaultCode(selectedProblem))
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSubmit = async () => {
    if (!code.trim()) {
      alert('Please write some code before submitting')
      return
    }

    setIsSubmitting(true)
    try {
      await onSubmit(code)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="bg-white rounded-lg shadow p-6">
      <div className="flex justify-between items-center mb-4">
        <h3 className="text-xl font-semibold text-gray-800">Code Editor</h3>
        <span className="text-sm text-gray-600">Language: Java</span>
      </div>

      <textarea
        value={code}
        onChange={(e) => setCode(e.target.value)}
        className="w-full h-96 p-4 border border-gray-300 rounded-lg font-mono text-sm focus:ring-2 focus:ring-blue-500 focus:border-transparent code-editor"
        placeholder="Write your code here..."
        spellCheck="false"
      />

      <div className="mt-4 flex justify-between items-center">
        <button
          onClick={() => setCode(getDefaultCode(selectedProblem))}
          className="px-4 py-2 text-gray-600 hover:text-gray-800 font-medium"
        >
          Reset Code
        </button>
        
        <button
          onClick={handleSubmit}
          disabled={isSubmitting || !selectedProblem}
          className={`px-6 py-2 rounded-lg font-semibold transition duration-200 ${
            isSubmitting || !selectedProblem
              ? 'bg-gray-300 text-gray-500 cursor-not-allowed'
              : 'bg-green-600 hover:bg-green-700 text-white'
          }`}
        >
          {isSubmitting ? 'Submitting...' : 'Submit Code'}
        </button>
      </div>
    </div>
  )
}

function getDefaultCode(problem) {
  if (!problem) {
    return '// Select a problem to start coding'
  }

  if (problem.title === 'Two Sum') {
    return `public class Solution {
    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        int n = sc.nextInt();
        int target = sc.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) {
            nums[i] = sc.nextInt();
        }
        
        // Your code here
        
        sc.close();
    }
}`
  } else if (problem.title === 'Reverse String') {
    return `public class Solution {
    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        String s = sc.nextLine();
        
        // Your code here
        
        sc.close();
    }
}`
  } else if (problem.title === 'Fibonacci Number') {
    return `public class Solution {
    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        int n = sc.nextInt();
        
        // Your code here
        
        sc.close();
    }
}`
  }

  return `public class Solution {
    public static void main(String[] args) {
        // Write your code here
    }
}`
}