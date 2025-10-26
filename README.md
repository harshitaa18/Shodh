# Shodh-a-Code Contest Platform

A comprehensive full-stack coding contest platform with live code execution and real-time leaderboard updates.

## Overview

This project is a live coding contest platform where participants can:
- Join contests using a contest ID
- View and solve coding problems
- Submit code solutions written in Java
- See real-time submission status updates
- View live leaderboard rankings

## Architecture

### Backend (Spring Boot)
- **Framework**: Spring Boot 3.2.0 with Java 17
- **Database**: PostgreSQL 15
- **Code Execution**: Docker-based isolated execution environment
- **Features**:
  - RESTful API for contest management
  - Asynchronous code execution with Docker
  - Real-time leaderboard calculations
  - Pre-populated sample data

### Frontend (Next.js)
- **Framework**: Next.js 14 with React 18
- **Styling**: Tailwind CSS
- **Features**:
  - Real-time submission status polling
  - Live leaderboard updates
  - Code editor with syntax highlighting
  - Responsive design

### DevOps
- **Containerization**: Docker & Docker Compose
- **Orchestration**: Single docker-compose.yml for all services
- **Docker Socket**: Backend communicates with host Docker daemon

## Setup Instructions

### Prerequisites
- Docker and Docker Compose installed
- Docker daemon running (for code execution)
- At least 4GB RAM available for Docker

### Quick Start

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd shodh
   ```

2. **Build and run all services**
   ```bash
   docker-compose up --build
   ```

   This will:
   - Build the judge execution environment image
   - Start PostgreSQL database
   - Build and start the Spring Boot backend
   - Build and start the Next.js frontend

3. **Access the application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080/api
   - Database: localhost:5432

4. **Join a contest**
   - Contest ID: `sample-contest-1`
   - Enter any username
   - Click "Join Contest"

### Sample Data

The application comes pre-populated with:
- **Contest**: `sample-contest-1`
- **Problems**: 
  - Two Sum (100 points)
  - Reverse String (50 points)
- **Test Cases**: Multiple test cases per problem (including hidden ones)

## API Design

### Endpoints

#### `GET /api/contests/{contestId}`
Fetches contest details including problems.

**Response:**
```json
{
  "contestId": "sample-contest-1",
  "title": "Sample Coding Contest",
  "name": "Sample Coding Contest",
  "description": "A sample contest to test the platform",
  "startTime": "2024-01-01T10:00:00",
  "endTime": "2024-01-01T13:00:00",
  "problems": [
    {
      "id": 1,
      "title": "Two Sum",
      "description": "Given an array...",
      "timeLimit": 2,
      "memoryLimit": 256,
      "points": 100,
      "difficulty": "MEDIUM"
    }
  ]
}
```

#### `POST /api/submissions`
Submits code for evaluation.

**Request:**
```json
{
  "contestId": "sample-contest-1",
  "problemId": 1,
  "username": "john_doe",
  "code": "public class Solution { ... }",
  "language": "java"
}
```

**Response:**
```json
{
  "submissionId": "uuid-string",
  "status": "PENDING"
}
```

#### `GET /api/submissions/{submissionId}`
Gets submission status and results.

**Response:**
```json
{
  "submissionId": "uuid-string",
  "status": "ACCEPTED",
  "executionTime": 150,
  "memoryUsed": 64,
  "testCasesPassed": 3,
  "totalTestCases": 3,
  "errorMessage": null
}
```

#### `GET /api/contests/{contestId}/leaderboard`
Gets the live leaderboard.

**Response:**
```json
[
  {
    "rank": 1,
    "username": "alice",
    "problemsSolved": 2,
    "totalScore": 150
  },
  {
    "rank": 2,
    "username": "bob",
    "problemsSolved": 1,
    "totalScore": 100
  }
]
```

## Design Choices & Justification

### Backend Architecture

**Service Layer Structure:**
- `ContestService`: Handles contest retrieval with eager loading of problems
- `SubmissionService`: Manages submission lifecycle with async processing
- `CodeExecutionService`: Orchestrates Docker-based code execution
- `LeaderboardService`: Calculates and caches leaderboard data

**Why this structure?**
- Separation of concerns: Each service has a single responsibility
- Async processing: Code execution runs asynchronously to avoid blocking requests
- Transactional boundaries: Database operations are properly scoped

### Docker Code Execution

**Implementation:**
- Uses Docker containers for isolated code execution
- Resource limits: 256MB memory, 1 CPU core
- Network isolation: Containers run with `--network none`
- Timeout handling: Process-level timeouts with cleanup

**Challenges & Trade-offs:**
- **Challenge**: Docker socket communication from Java container
  - **Solution**: Volume mount of Docker socket with proper permissions
- **Challenge**: Resource cleanup after execution
  - **Solution**: `--rm` flag with explicit cleanup in finally blocks
- **Trade-off**: Using host Docker socket vs Docker-in-Docker
  - **Choice**: Host socket for simplicity and resource efficiency

### Frontend State Management

**Approach**: React hooks with local state
- No Redux/Zustand: Application state is simple enough for local state
- Polling strategy: 
  - Submission status: Every 2 seconds
  - Leaderboard: Every 20 seconds
- Component-level state: Each component manages its own data

**Why polling over WebSockets?**
- Simpler implementation for MVP
- No need for WebSocket infrastructure
- Adequate for contest-scale traffic

### Database Design

**Entities:**
- `Contest`: Main contest entity
- `Problem`: Coding problems with test cases
- `TestCase`: Input/output pairs for validation
- `Submission`: User code submissions with results
- `User`: Participant information

**Lazy Loading Strategy:**
- Problems and test cases loaded eagerly when needed
- Prevents LazyInitializationException in async contexts
- Trade-off: Slightly higher memory usage for better reliability

## Development

### Running Locally (without Docker)

**Backend:**
```bash
cd backend
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

### Building Docker Images Separately

**Judge Environment:**
```bash
cd backend/src/main/resources/docker/judge
docker build -t judge-env:latest .
```

**Backend:**
```bash
cd backend
docker build -t contest-backend .
```

**Frontend:**
```bash
cd frontend
docker build -t contest-frontend .
```

## Troubleshooting

### Docker Socket Permission Issues
```bash
# Add user to docker group (Linux)
sudo usermod -aG docker $USER
# Log out and back in
```

### Frontend can't reach backend
- Check `NEXT_PUBLIC_API_URL` environment variable
- For Docker: Use `http://backend:8080/api`
- For local dev: Use `http://localhost:8080/api`

### Code execution not working
- Ensure Docker daemon is running
- Check Docker socket permissions
- Verify judge-env image is built: `docker images | grep judge-env`

### Database connection issues
- Ensure PostgreSQL container is healthy
- Check connection string in application.properties
- Verify network connectivity: `docker network inspect shodh_contest-network`

## Future Enhancements

- [ ] WebSocket support for real-time updates
- [ ] Multiple language support (Python, C++, etc.)
- [ ] Problem difficulty auto-detection
- [ ] User authentication and authorization
- [ ] Contest scheduling and management UI
- [ ] Code syntax highlighting in editor
- [ ] Submission history and code review
- [ ] Enhanced leaderboard with time penalties

## License

This project is part of a technical assessment.

