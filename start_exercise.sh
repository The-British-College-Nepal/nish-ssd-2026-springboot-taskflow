#!/usr/bin/env bash
set -e
echo "============================================================"
echo "🚀 Welcome to TaskFlow — Spring Boot + Java 25 + AI Bootcamp!"
echo "============================================================"
CURRENT_STEP=$(cat .github/current_step.txt 2>/dev/null | tr -d '[:space:]' || echo "0")
if [ "$CURRENT_STEP" = "0" ]; then
  git checkout main 2>/dev/null || true
  git commit --allow-empty -m "chore: start Spring Boot TaskFlow interactive lab"
  git push origin main
  echo "✅ Pushed! Check your GitHub Issues tab in ~20 seconds, then run 'git pull origin main'."
else
  echo "ℹ️  Lab is already at Step $CURRENT_STEP. Check your GitHub Issues tab!"
fi
