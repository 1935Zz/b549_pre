# Development environment for Java project
FROM eclipse-temurin:17-jdk

# Install basic development tools
RUN apt-get update && apt-get install -y \
    curl \
    vim \
    git \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /workspace

# Copy project files
COPY . /workspace/

# Default to bash shell for development
CMD ["/bin/bash"]