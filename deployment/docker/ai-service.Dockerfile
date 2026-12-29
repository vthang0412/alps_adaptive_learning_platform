# AI Service Dockerfile for ALPS
# Python FastAPI with Uvicorn

FROM python:3.11-slim AS builder

WORKDIR /app

# Copy requirements and install dependencies
COPY ai-service/requirements.txt ./
RUN pip install --no-cache-dir -r requirements.txt

# Copy source code
COPY ai-service/app ./app

# Stage 2: Run with uvicorn
FROM python:3.11-slim AS runtime

WORKDIR /app

# Copy installed packages and source from builder
COPY --from=builder /usr/local/lib/python3.11/site-packages /usr/local/lib/python3.11/site-packages
COPY --from=builder /app/app ./app

# Expose port
EXPOSE 8000

# Set entrypoint
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
