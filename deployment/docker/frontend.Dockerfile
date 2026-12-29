# Frontend Dockerfile for ALPS
# Multi-stage build: npm build + serve with nginx

# Stage 1: Build React app
FROM node:20-alpine AS builder

WORKDIR /app

# Copy package files
COPY frontend/package.json frontend/package-lock.json* ./

# Install dependencies
RUN npm install

# Copy source code
COPY frontend/ ./

# Build the app
RUN npm run build

# Stage 2: Serve with nginx
FROM nginx:alpine AS runtime

# Copy built assets from builder
COPY --from=builder /app/dist /usr/share/nginx/html

# Copy nginx config if needed
COPY deployment/docker/nginx.conf /etc/nginx/conf.d/default.conf

# Expose port
EXPOSE 80
