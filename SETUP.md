# Quick Setup Guide

## Issues Fixed

1. ✅ Added Lombok dependency to pom.xml
2. ✅ Implemented CodeExecutionService with Docker integration
3. ✅ Created frontend API client (api.js)
4. ✅ Fixed application.properties for PostgreSQL
5. ✅ Updated Docker Compose configuration
6. ✅ Fixed frontend components (ProblemView, CodeEditor, etc.)
7. ✅ Added Lombok annotations to models
8. ✅ Fixed CORS configuration
9. ✅ Created home page and layout components
10. ✅ Fixed leaderboard service bugs

## To Run the Application

### Using Docker Compose (Recommended)

```bash
# Make sure Docker Desktop is running

# Build and start all services
docker-compose up --build

# Or run in detached mode
docker-compose up --build -d
```

### Access the Application

- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **Sample Contest ID**: `sample-contest-1`

### Verify Setup

1. Open http://localhost:3000
2. Enter Contest ID: `sample-contest-1`
3. Enter any username
4. Click "Join Contest"
5. You should see the contest page with problems

### Troubleshooting

**If backend fails to start:**
- Check Docker daemon is running
- Verify PostgreSQL container is healthy: `docker ps`
- Check logs: `docker-compose logs backend`

**If code execution fails:**
- Ensure Docker socket is accessible
- Check judge-env image is built: `docker images | grep judge-env`
- Verify temp directory exists: `./backend/temp`

**If frontend can't reach backend:**
- Check CORS configuration
- Verify NEXT_PUBLIC_API_URL environment variable
- Check browser console for errors

### Build Judge Environment Separately

If the judge environment fails to build, run:

```bash
cd backend/src/main/resources/docker/judge
docker build -t judge-env:latest .
```

### Stop All Services

```bash
docker-compose down
```

### Clean Up Everything

```bash
docker-compose down -v
docker system prune -f
```

## Testing the Code Execution

1. Join contest `sample-contest-1`
2. Select "Two Sum" problem
3. Write code:
```java
public class Solution {
    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        int n = sc.nextInt();
        int target = sc.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) {
            nums[i] = sc.nextInt();
        }
        
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (nums[i] + nums[j] == target) {
                    System.out.println(i + " " + j);
                    sc.close();
                    return;
                }
            }
        }
        sc.close();
    }
}
```
4. Click "Submit Code"
5. Watch the submission status update

## Project Structure

```
shodh/
├── backend/           # Spring Boot application
│   ├── src/
│   │   └── main/
│   │       ├── java/  # Java source code
│   │       └── resources/
│   │           ├── application.properties
│   │           └── docker/judge/  # Judge Dockerfile
│   └── pom.xml
├── frontend/          # Next.js application
│   ├── src/
│   │   ├── app/       # Next.js pages
│   │   ├── components/
│   │   └── lib/       # API client
│   └── package.json
├── docker-compose.yml # Main orchestration file
└── README.md          # Full documentation
```

