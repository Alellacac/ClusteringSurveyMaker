#!/bin/bash

# Fail on error
set -e

# Find all .java files inside FONTS
echo "Searching Java sources..."
JAVA_FILES=$(find FONTS -type f -name "*.java")

if [ -z "$JAVA_FILES" ]; then
    echo "ERROR: No Java files found under FONTS/"
    exit 1
fi

echo "Found Java files:"
echo "$JAVA_FILES"
echo ""

# Ensure output directory exists
OUTPUT_DIR="EXE/CLASS"
if [ ! -d "$OUTPUT_DIR" ]; then
    echo "Creating directory $OUTPUT_DIR..."
    mkdir -p "$OUTPUT_DIR"
fi

# Compile
echo "Compiling..."
javac -cp "FONTS/lib/*" -d "$OUTPUT_DIR" $JAVA_FILES

echo "✔ Compilation done! Classes generated in $OUTPUT_DIR/"
echo ""

echo "Build process completed successfully!"
echo "Classes: $OUTPUT_DIR/"