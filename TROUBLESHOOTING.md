# Troubleshooting Guide

## "Contest not found or failed to load" Error

If you're seeing this error when trying to join a contest, check the following:

### 1. Check Backend is Running

```bash
# Check if backend container is running
docker ps | grep backend

# Check backend logs
docker-compose logs backend

# If backend is not running, start it
docker-compose up backend
```

### 2. Check Database Initialization

The sample contest (`sample-contest-1`) should be created automatically when the backend starts. 

**Check backend logs for:**
```
Initializing sample data...
Created contest: sample-contest-1
Sample data initialization completed!
```

**If data isn't initialized:**

```bash
# Restart backend to trigger DataInitializer
docker-compose restart backend

# Or rebuild
docker-compose up --build backend
```

### 3. Check API Endpoint

Test the API directly:

```bash
# From your host machine
curl http://localhost:8080/api/contests/sample-contest-1

# Or from browser
# Open: http://localhost:8080/api/contests/sample-contest-1
```

**Expected response:**
```json
{
  "contestId": "sample-contest-1",
  "title": "Sample Coding Contest",
  "name": "Sample Coding Contest",
  "description": "A sample contest to test the platform",
  "problems": [...]
}
```

### 4. Check CORS Configuration

Open browser developer console (F12) and check for CORS errors:

```
Access to XMLHttpRequest at 'http://localhost:8080/api/contests/...' 
from origin 'http://localhost:3000' has been blocked by CORS policy
```

**Fix:** Ensure backend CORS config allows `http://localhost:3000`

### 5. Check Frontend API URL

**In browser console, check:**
```javascript
// Should log the API URL being used
console.log(process.env.NEXT_PUBLIC_API_URL)
```

**If wrong URL:**
- Check `docker-compose.yml` has correct `NEXT_PUBLIC_API_URL`
- Rebuild frontend: `docker-compose up --build frontend`

### 6. Database Connection Issues

**Check PostgreSQL:**
```bash
# Check if PostgreSQL is running
docker ps | grep postgres

# Check PostgreSQL logs
docker-compose logs postgres

# Test connection
docker exec -it contest-db psql -U contestuser -d contestdb -c "SELECT * FROM contests;"
```

**If no data in database:**
```bash
# Restart backend to reinitialize
docker-compose restart backend
```

### 7. Verify Contest ID

Make sure you're using the correct contest ID:
- **Correct:** `sample-contest-1`
- Common mistakes: `sample-contest`, `Sample-Contest-1`, extra spaces

### 8. Check Network Connectivity

**From frontend container:**
```bash
docker exec -it contest-frontend wget -O- http://backend:8080/api/contests/sample-contest-1
```

**From your browser:**
- Open Developer Tools → Network tab
- Try to join contest
- Check if request reaches backend (should see request to `/api/contests/sample-contest-1`)

### 9. Full Reset

If nothing works, do a full reset:

```bash
# Stop all containers
docker-compose down

# Remove volumes (this deletes database data)
docker-compose down -v

# Remove old images
docker rmi judge-env:latest contest-backend contest-frontend

# Rebuild everything
docker-compose up --build
```

### 10. Check Logs

**Backend logs:**
```bash
docker-compose logs -f backend
```

Look for:
- Database connection errors
- Errors during data initialization
- API request logs: `GET /api/contests/sample-contest-1`

**Frontend logs:**
```bash
docker-compose logs -f frontend
```

Look for:
- Build errors
- Runtime errors
- API call failures

## Common Issues

### Issue: "Cannot connect to backend"
**Solution:** Ensure backend container is running and port 8080 is accessible

### Issue: "Database connection failed"
**Solution:** Check PostgreSQL container is healthy, wait for it to fully start

### Issue: "CORS error"
**Solution:** Verify `CorsConfig.java` allows frontend origin

### Issue: "DataInitializer not running"
**Solution:** Check `@Component` annotation on DataInitializer class

### Issue: "Contest exists but no problems"
**Solution:** Check backend logs for DataInitializer errors, verify test cases are created

## Debug Steps

1. **Open browser console** (F12) → Check for JavaScript errors
2. **Check Network tab** → See if API calls are made and their responses
3. **Check backend logs** → `docker-compose logs backend`
4. **Test API directly** → `curl http://localhost:8080/api/contests/sample-contest-1`
5. **Verify database** → Check if contest exists in PostgreSQL

## Getting Help

If you're still stuck:
1. Check all logs: `docker-compose logs`
2. Verify containers are running: `docker ps`
3. Test API endpoint directly in browser
4. Check browser console for detailed error messages

