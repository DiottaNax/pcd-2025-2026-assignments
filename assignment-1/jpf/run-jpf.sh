#!/usr/bin/env bash
set -euo pipefail

JPF_JAR="/opt/jpf/jpf-core/build/RunJPF.jar"
OUT_DIR="results"

mkdir -p build "$OUT_DIR"

echo "=== Compiling Java 11 sources ==="
javac -d build $(find src -name "*.java")

echo ""
echo "=== Running VerifyThreadPoolMultiTick ==="
java -jar "$JPF_JAR" VerifyThreadPoolMultiTick.jpf 2>&1 | tee "$OUT_DIR/multi-tick.log"

echo ""
echo "=== Running VerifyThreadPoolConcurrentStop ==="
java -jar "$JPF_JAR" VerifyThreadPoolConcurrentStop.jpf 2>&1 | tee "$OUT_DIR/concurrent-stop.log"

echo ""
echo "Saved JPF outputs to $OUT_DIR/multi-tick.log and $OUT_DIR/concurrent-stop.log"
