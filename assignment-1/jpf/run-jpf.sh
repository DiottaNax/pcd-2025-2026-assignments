#!/usr/bin/env bash
set -euo pipefail

JPF_JAR="/opt/jpf/jpf-core/build/RunJPF.jar"
OUT_DIR="results"

mkdir -p build "$OUT_DIR"

echo "=== Compiling Java 11 sources ==="
javac -d build $(find src -name "*.java")

echo ""
echo "=== Running VerifyThreadPoolMultiBatch ==="
java -jar "$JPF_JAR" VerifyThreadPoolMultiBatch.jpf 2>&1 | tee "$OUT_DIR/multi-batch.log"

echo ""
echo "=== Running VerifyThreadPoolConcurrentStop ==="
java -jar "$JPF_JAR" VerifyThreadPoolConcurrentStop.jpf 2>&1 | tee "$OUT_DIR/concurrent-stop.log"

echo ""
echo "Saved JPF outputs to $OUT_DIR/multi-batch.log and $OUT_DIR/concurrent-stop.log"
