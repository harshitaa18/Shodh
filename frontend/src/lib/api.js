import axios from 'axios';

// For browser requests, always use localhost (browser needs to reach host)
// The docker-compose sets NEXT_PUBLIC_API_URL appropriately
const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// GET /api/contests/{contestId}
export async function getContest(contestId) {
  try {
    console.log('Fetching contest:', contestId, 'from', API_URL);
    const response = await api.get(`/contests/${contestId}`);
    console.log('Contest data received:', response.data);
    return response.data;
  } catch (error) {
    console.error('Error fetching contest:', error);
    console.error('Error details:', {
      message: error.message,
      response: error.response?.data,
      status: error.response?.status,
      url: error.config?.url
    });
    const errorMessage = error.response?.data?.message || error.message || 'Failed to fetch contest';
    throw new Error(errorMessage);
  }
}

// POST /api/submissions
export async function submitCode(submissionData) {
  try {
    const response = await api.post('/submissions', {
      contestId: submissionData.contestId,
      problemId: submissionData.problemId,
      username: submissionData.username,
      code: submissionData.code,
      language: submissionData.language || 'java',
    });
    return response.data;
  } catch (error) {
    console.error('Error submitting code:', error);
    throw new Error(error.response?.data?.message || 'Failed to submit code');
  }
}

// GET /api/submissions/{submissionId}
export async function getSubmissionStatus(submissionId) {
  try {
    const response = await api.get(`/submissions/${submissionId}`);
    return response.data;
  } catch (error) {
    console.error('Error fetching submission status:', error);
    throw new Error(error.response?.data?.message || 'Failed to fetch submission status');
  }
}

// GET /api/contests/{contestId}/leaderboard
export async function getLeaderboard(contestId) {
  try {
    const response = await api.get(`/contests/${contestId}/leaderboard`);
    return response.data;
  } catch (error) {
    console.error('Error fetching leaderboard:', error);
    throw new Error(error.response?.data?.message || 'Failed to fetch leaderboard');
  }
}

export default api;

