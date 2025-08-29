# Webhook Solver Spring Boot Application

This Spring Boot application automatically sends a webhook request, receives a response with webhook URL and access token, and submits a SQL query solution.

## 🚀 What it does on startup

1. **Generate Webhook**: Sends POST request to `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA` with user details
2. **Receive Response**: Gets webhook URL and access token from the response
3. **Submit SQL Query**: Posts the MySQL query solution to the received webhook URL (or fallback URL)
4. **Complete**: Logs success/failure and exits

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Internet connection for API calls

## 🔧 Build Instructions

### Step 1: Create Project Directory
```bash
mkdir webhook-solver
cd webhook-solver
