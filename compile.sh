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

# Generate Doxygen documentation
echo "Generating Doxygen documentation..."
DOXYGEN_OUTPUT="DOCS/Doxygen"
DOXYFILE_PATH="doxygen/Doxyfile"

# Check if Doxyfile exists
if [ ! -f "$DOXYFILE_PATH" ]; then
    echo "ERROR: Doxyfile not found at $DOXYFILE_PATH"
    echo "Please make sure Doxyfile exists in the doxygen/ directory"
    exit 1
fi

# Create Doxygen output directory if it doesn't exist
if [ ! -d "$DOXYGEN_OUTPUT" ]; then
    echo "Creating directory $DOXYGEN_OUTPUT..."
    mkdir -p "$DOXYGEN_OUTPUT"
fi

# Generate documentation using the Doxyfile from doxygen/ directory
doxygen "$DOXYFILE_PATH"

echo "✔ Doxygen documentation generated in $DOXYGEN_OUTPUT/"
echo ""

echo "Build process completed successfully!"
echo "Documentation: $DOXYGEN_OUTPUT/html/index.html"
echo "Classes: $OUTPUT_DIR/"