FROM openjdk:17-slim

WORKDIR /app

# Set resource limits and security
ENV JAVA_TOOL_OPTIONS="-Xmx256m -Xms64m"

# Create a non-root user
RUN useradd -m -u 1000 coderunner && \
    chown -R coderunner:coderunner /app

USER coderunner

# Default command: compile and run
CMD ["sh", "-c", "javac Solution.java && timeout 5s java Solution"]