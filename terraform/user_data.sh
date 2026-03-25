#!/bin/bash
set -e

# Update system
apt-get update
apt-get upgrade -y

# Install Docker
apt-get install -y docker.io

# Start Docker daemon
systemctl start docker
systemctl enable docker

# Add ubuntu user to docker group
usermod -aG docker ubuntu

# Install Docker Compose
apt-get install -y docker-compose

# Create application directory
mkdir -p /opt/ims-app

# Create docker-compose.yml
cat > /opt/ims-app/docker-compose.yml <<EOF
version: '3.8'

services:
  ims-app:
    image: ${docker_image}
    container_name: ims-spring-boot-app
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s
EOF

# Change to application directory
cd /opt/ims-app

# Start the application
docker-compose up -d

# Install CloudWatch agent
wget https://s3.amazonaws.com/amazoncloudwatch-agent/ubuntu/amd64/latest/amazon-cloudwatch-agent.deb
dpkg -i -E ./amazon-cloudwatch-agent.deb

# Log completion
echo "IMS Application deployment completed successfully" > /var/log/user-data.log
