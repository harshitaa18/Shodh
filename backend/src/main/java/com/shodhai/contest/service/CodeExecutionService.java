package com.shodhai.contest.service;

import com.shodhai.contest.model.Problem;
import com.shodhai.contest.model.TestCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CodeExecutionService {
    
    private static final String DOCKER_IMAGE = "contest-judge-java";
    private static final String TEMP_DIR = "/tmp/submissions";
    private static final int MAX_EXECUTION_TIME_SECONDS = 10;
    
    public ExecutionResult executeCode(String code, Problem problem) {
        String submissionId = UUID.randomUUID().toString();
        Path codeFilePath = null;
        Path inputFilePath = null;
        
        try {
            // Create temp directory for this submission
            Path submissionDir = Paths.get(TEMP_DIR, submissionId);
            Files.createDirectories(submissionDir);
            
            // Write code to file
            codeFilePath = submissionDir.resolve("Solution.java");
            
            // Ensure code is not null or empty
            if (code == null || code.trim().isEmpty()) {
                return ExecutionResult.failure("Code is empty or null");
            }
            
            // Write code with UTF-8 encoding to handle special characters
            Files.write(codeFilePath, code.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            
            // Verify file was written
            if (!Files.exists(codeFilePath)) {
                return ExecutionResult.failure("Failed to write code file");
            }
            
            // Log file path for debugging
            log.info("Code file written to: {}", codeFilePath);
            log.info("Code file exists: {}", Files.exists(codeFilePath));
            log.info("Code file size: {} bytes", Files.size(codeFilePath));
            
            // Log the code being executed for debugging
            log.info("Executing code for submission: {}", submissionId);
            log.info("Code length: {} bytes", code.length());
            
            // Get test cases
            List<TestCase> testCases = problem.getTestCases();
            if (testCases == null || testCases.isEmpty()) {
                return ExecutionResult.failure("No test cases found for this problem");
            }
            
            int passed = 0;
            long totalExecutionTime = 0;
            String errorMessage = null;
            boolean timeLimitExceeded = false;
            boolean runtimeError = false;
            boolean wrongAnswer = false;
            
            // Execute against each test case
            for (TestCase testCase : testCases) {
                // Write input to file
                inputFilePath = submissionDir.resolve("input.txt");
                Files.write(inputFilePath, testCase.getInputData().getBytes());
                
                // Execute code
                SingleTestResult result = executeSingleTest(codeFilePath, inputFilePath, submissionDir, submissionId, problem.getTimeLimit());
                
                totalExecutionTime += result.executionTime;
                
                if (result.error != null) {
                    if (result.timeLimitExceeded) {
                        timeLimitExceeded = true;
                        errorMessage = "Time Limit Exceeded: " + result.error;
                        break;
                    } else {
                        runtimeError = true;
                        errorMessage = "Runtime Error: " + result.error;
                        break;
                    }
                }
                
                // Compare output
                String expectedOutput = normalizeOutput(testCase.getExpectedOutput());
                String actualOutput = normalizeOutput(result.output);
                
                log.info("Test case input: {}", testCase.getInputData());
                log.info("Expected output: '{}', Actual output: '{}'", expectedOutput, actualOutput);
                log.info("Code file written to: {}", codeFilePath);
log.info("Parent directory (mountPath): {}", codeFilePath.getParent());
log.info("Does mountPath exist? {}", Files.exists(codeFilePath.getParent()));

                if (expectedOutput.equals(actualOutput)) {
                    passed++;
                } else {
                    wrongAnswer = true;
                    errorMessage = String.format("Wrong Answer. Expected: '%s', Got: '%s' (Input: %s)", 
                        expectedOutput, actualOutput, testCase.getInputData().replace("\n", " | "));
                    break;
                }
            }
            
            // Determine final status
            boolean allPassed = passed == testCases.size();
            
            return ExecutionResult.builder()
                    .passed(allPassed)
                    .testCasesPassed(passed)
                    .totalTestCases(testCases.size())
                    .executionTime(totalExecutionTime)
                    .timeLimitExceeded(timeLimitExceeded)
                    .runtimeError(runtimeError)
                    .wrongAnswer(wrongAnswer)
                    .errorMessage(errorMessage)
                    .build();
                    
        } catch (Exception e) {
            log.error("Error executing code: ", e);
            return ExecutionResult.failure("System error: " + e.getMessage());
        } finally {
            // Cleanup
            cleanup(submissionId);
        }
    }
    
    private SingleTestResult executeSingleTest(Path codeFilePath, Path inputFilePath, Path submissionDir, String submissionId, Integer timeLimitSeconds) {
        String containerName = "judge-" + UUID.randomUUID().toString().substring(0, 8);
        Process process = null;
        
        try {
            // Verify files exist
            if (!Files.exists(codeFilePath)) {
                log.error("Solution.java does not exist at: {}", codeFilePath);
                return SingleTestResult.builder()
                        .runtimeError(true)
                        .error("Code file not found: " + codeFilePath)
                        .build();
            }
            
            if (!Files.exists(inputFilePath)) {
                log.error("input.txt does not exist at: {}", inputFilePath);
                return SingleTestResult.builder()
                        .runtimeError(true)
                        .error("Input file not found: " + inputFilePath)
                        .build();
            }
            
            // The backend container writes to /tmp/submissions/uuid
            // This is mounted from host's ./backend/temp:/tmp/submissions  
            // When running Docker from inside backend container, we need the HOST path
            // Docker-in-Docker requires the path as seen from the Docker daemon (host)
            
            // Since docker-compose mounts ./backend/temp:/tmp/submissions
            // The host path is backend/temp/{submissionId} relative to compose file location
            // But we need absolute path for Docker mount
            
            // Try to get the actual host path
            // On Windows with Docker Desktop, the mount works differently
            // Let's try reading from the host path directly
            String hostRelativePath = "backend/temp/" + submissionId;
            java.io.File hostDir = new java.io.File(hostRelativePath);
            
            // If we're in Docker, this won't exist from container's perspective
            // So we need to construct the absolute path that Docker will understand
            // Get the current working directory and construct path
            String currentDir = System.getProperty("user.dir");
            String hostPath = currentDir + "/backend/temp/" + submissionId;
            
            // Normalize for Docker (Windows paths)
            hostPath = hostPath.replace("\\", "/");
            if (hostPath.length() > 0 && hostPath.charAt(0) != '/') {
                hostPath = "/" + hostPath;
            }
            
            log.info("Container path: {}", codeFilePath.getParent());
            log.info("Submission ID: {}", submissionId);
            log.info("Host relative path: {}", hostRelativePath);
            log.info("Host absolute path: {}", hostPath);
            log.info("Code file exists in container: {}", Files.exists(codeFilePath));
            
            // The problem: Docker-in-Docker on Windows
            // The backend container has /tmp/submissions mounted from host's ./backend/temp
            // But when we run docker from inside container, Docker looks for paths on the HOST
            // We need to use the HOST path, not the container path
            
            // Since docker-compose mounts ./backend/temp:/tmp/submissions
            // And we're running from project root, the host path is backend/temp/{submissionId}
            // But we need to figure out the actual absolute path on Windows
            
            // Try using the hostPath we calculated
            String mountPath = hostPath;
            
            log.info("Using mount path: {}", mountPath);
            
            // Build Docker run command
            int timeLimit = (timeLimitSeconds != null ? timeLimitSeconds : 5) + 2;
            
            List<String> command = new ArrayList<>();
            command.add("docker");
            command.add("run");
            command.add("--rm");
            command.add("--name");
            command.add(containerName);
            command.add("--network");
            command.add("none");
            command.add("--memory");
            command.add("256m");
            command.add("--cpus");
            command.add("1");
            command.add("-v");
            command.add(mountPath + ":/app");
            command.add("-w");
            command.add("/app");
            command.add(DOCKER_IMAGE);
            
            log.info("Docker command: docker run -v {}:/app:ro -w /app {}", mountPath, DOCKER_IMAGE);
            
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            
            // Redirect input from file - but file is in the mounted directory
            // So we need to reference it relative to the mount point
            File inputFile = inputFilePath.toFile();
            pb.redirectInput(inputFile);
            
            log.info("Using input file: {} (exists: {})", inputFilePath, Files.exists(inputFilePath));
            
            long startTime = System.currentTimeMillis();
            process = pb.start();
            
            // Create final reference for lambda
            final Process finalProcess = process;
            
            // Read output
            StringBuilder output = new StringBuilder();
            Thread outputReader = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(finalProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                    }
                } catch (IOException e) {
                    log.error("Error reading output", e);
                }
            });
            outputReader.start();
            
            // Wait for process with timeout
            boolean finished = process.waitFor(timeLimit, TimeUnit.SECONDS);
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Wait for output reader to finish
            try {
                outputReader.join(2000);
            } catch (InterruptedException e) {
                // Ignore
            }
            
            if (!finished) {
                process.destroyForcibly();
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                return SingleTestResult.builder()
                        .executionTime(executionTime)
                        .timeLimitExceeded(true)
                        .error("Execution exceeded time limit")
                        .build();
            }
            
            int exitCode = process.exitValue();
            String fullOutput = output.toString().trim();
            
            log.debug("Exit code: {}, Output: '{}'", exitCode, fullOutput);
            
            if (exitCode != 0) {
                String detailedError = "Process exited with code: " + exitCode;
                if (!fullOutput.isEmpty()) {
                    detailedError += "\nError Details: " + fullOutput;
                }
                log.error("Code execution failed: {}", detailedError);
                return SingleTestResult.builder()
                        .executionTime(executionTime)
                        .runtimeError(true)
                        .error(detailedError)
                        .output(fullOutput)
                        .build();
            }
            
            return SingleTestResult.builder()
                    .executionTime(executionTime)
                    .output(fullOutput)
                    .build();
                    
        } catch (Exception e) {
            log.error("Error executing test: ", e);
            return SingleTestResult.builder()
                    .runtimeError(true)
                    .error("Execution error: " + e.getMessage())
                    .build();
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            try {
                Process cleanupProcess = new ProcessBuilder("docker", "rm", "-f", containerName).start();
                cleanupProcess.waitFor(2, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }
    
    private String normalizeOutput(String output) {
        if (output == null) return "";
        return output.trim().replaceAll("\\r\\n", "\n").replaceAll("\\r", "\n");
    }
    
    private void cleanup(String submissionId) {
        try {
            Path submissionDir = Paths.get(TEMP_DIR, submissionId);
            if (Files.exists(submissionDir)) {
                Files.walk(submissionDir)
                    .sorted((a, b) -> -a.compareTo(b))
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            log.warn("Failed to delete: " + path, e);
                        }
                    });
            }
        } catch (Exception e) {
            log.warn("Error cleaning up submission directory: " + submissionId, e);
        }
    }
    
    public static class ExecutionResult {
        private boolean passed;
        private int testCasesPassed;
        private int totalTestCases;
        private long executionTime;
        private boolean timeLimitExceeded;
        private boolean runtimeError;
        private boolean wrongAnswer;
        private String errorMessage;
        
        public boolean isPassed() { return passed; }
        public int getTestCasesPassed() { return testCasesPassed; }
        public int getTotalTestCases() { return totalTestCases; }
        public long getExecutionTime() { return executionTime; }
        public boolean isTimeLimitExceeded() { return timeLimitExceeded; }
        public boolean isRuntimeError() { return runtimeError; }
        public boolean isWrongAnswer() { return wrongAnswer; }
        public String getErrorMessage() { return errorMessage; }
        
        public static Builder builder() {
            return new Builder();
        }
        
        public static class Builder {
            private boolean passed;
            private int testCasesPassed;
            private int totalTestCases;
            private long executionTime;
            private boolean timeLimitExceeded;
            private boolean runtimeError;
            private boolean wrongAnswer;
            private String errorMessage;
            
            public Builder passed(boolean passed) { this.passed = passed; return this; }
            public Builder testCasesPassed(int testCasesPassed) { this.testCasesPassed = testCasesPassed; return this; }
            public Builder totalTestCases(int totalTestCases) { this.totalTestCases = totalTestCases; return this; }
            public Builder executionTime(long executionTime) { this.executionTime = executionTime; return this; }
            public Builder timeLimitExceeded(boolean timeLimitExceeded) { this.timeLimitExceeded = timeLimitExceeded; return this; }
            public Builder runtimeError(boolean runtimeError) { this.runtimeError = runtimeError; return this; }
            public Builder wrongAnswer(boolean wrongAnswer) { this.wrongAnswer = wrongAnswer; return this; }
            public Builder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
            
            public ExecutionResult build() {
                ExecutionResult result = new ExecutionResult();
                result.passed = this.passed;
                result.testCasesPassed = this.testCasesPassed;
                result.totalTestCases = this.totalTestCases;
                result.executionTime = this.executionTime;
                result.timeLimitExceeded = this.timeLimitExceeded;
                result.runtimeError = this.runtimeError;
                result.wrongAnswer = this.wrongAnswer;
                result.errorMessage = this.errorMessage;
                return result;
            }
        }
        
        public static ExecutionResult failure(String error) {
            return ExecutionResult.builder()
                    .passed(false)
                    .runtimeError(true)
                    .errorMessage(error)
                    .build();
        }
    }
    
    private static class SingleTestResult {
        private String output;
        private long executionTime;
        private boolean timeLimitExceeded;
        private boolean runtimeError;
        private String error;
        
        public static Builder builder() {
            return new Builder();
        }
        
        public static class Builder {
            private String output;
            private long executionTime;
            private boolean timeLimitExceeded;
            private boolean runtimeError;
            private String error;
            
            public Builder output(String output) { this.output = output; return this; }
            public Builder executionTime(long executionTime) { this.executionTime = executionTime; return this; }
            public Builder timeLimitExceeded(boolean timeLimitExceeded) { this.timeLimitExceeded = timeLimitExceeded; return this; }
            public Builder runtimeError(boolean runtimeError) { this.runtimeError = runtimeError; return this; }
            public Builder error(String error) { this.error = error; return this; }
            
            public SingleTestResult build() {
                SingleTestResult result = new SingleTestResult();
                result.output = this.output;
                result.executionTime = this.executionTime;
                result.timeLimitExceeded = this.timeLimitExceeded;
                result.runtimeError = this.runtimeError;
                result.error = this.error;
                return result;
            }
        }
    }
}