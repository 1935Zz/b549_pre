#!/bin/bash
NAMESPACE="${1:-codebase_b549_app}"
docker build -t "$NAMESPACE" .