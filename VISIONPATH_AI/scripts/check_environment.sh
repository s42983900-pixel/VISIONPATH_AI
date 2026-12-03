#!/bin/sh
echo "===== VisionPath AI - environment check (Step 1B) ====="
for c in "python3 --version" "node --version" "npm --version" "git --version" "java -version" "mysql --version"; do
  echo "[$c]"; sh -c "$c" 2>&1 | head -1 || echo "  not found"
done
echo "Android Studio: open it and check Help > About."
