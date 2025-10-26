FROM openjdk:17-slim

WORKDIR /app

# Create a non-root user for security
RUN useradd -m -u 1000 coderunner && \
    chown -R coderunner:coderunner /app

USER coderunner

# Compile and run the Solution.java file
# List files first for debugging, then compile and run
CMD ["sh", "-c", "ls -la /app && javac Solution.java && java Solution < input.txt"]