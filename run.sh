#!/bin/bash

# Fail on error
set -e

# Configuration
CLASS_DIR="EXE/CLASS"

# Parse command line arguments
MODE="gui"  # Default mode
if [ $# -gt 0 ]; then
    case "$1" in
        gui|terminal|console)
            MODE="$1"
            shift
            ;;
        -h|--help)
            echo "Usage: $0 [gui|terminal|console] [additional arguments]"
            echo ""
            echo "Modes:"
            echo "  gui       - Launch GUI mode (default) - runs presentation.Server"
            echo "  terminal  - Launch terminal/console mode - runs Main"
            echo "  console   - Alias for terminal mode"
            echo ""
            echo "Examples:"
            echo "  $0           # Launch in GUI mode"
            echo "  $0 gui       # Launch in GUI mode"
            echo "  $0 terminal  # Launch in terminal mode"
            exit 0
            ;;
    esac
fi

# Set main class and arguments based on mode
MAIN_CLASS="Main"
if [ "$MODE" = "gui" ]; then
    MODE_ARGS="--gui"
else
    MODE_ARGS=""
fi

echo "Starting application in $MODE mode..."
echo ""

# Check if classes directory exists
if [ ! -d "$CLASS_DIR" ]; then
    echo "ERROR: Classes directory $CLASS_DIR not found"
    echo "Please run compileNoDocs.sh first to compile the project"
    exit 1
fi

# Check if the main class exists
MAIN_CLASS_FILE=$(echo "$MAIN_CLASS" | sed 's/\./\//g')
if [ ! -f "$CLASS_DIR/${MAIN_CLASS_FILE}.class" ]; then
    echo "ERROR: Main class $MAIN_CLASS not found in $CLASS_DIR"
    echo "Looking for: $CLASS_DIR/${MAIN_CLASS_FILE}.class"
    exit 1
fi

# Find all JAR files in FONTS/lib
LIB_DIR="FONTS/lib"
if [ -d "$LIB_DIR" ]; then
    # Create classpath with all JAR files
    CLASSPATH="$CLASS_DIR"
    for jar in "$LIB_DIR"/*.jar; do
        if [ -f "$jar" ]; then
            CLASSPATH="$CLASSPATH:$jar"
        fi
    done
else
    CLASSPATH="$CLASS_DIR"
fi

echo "Classpath: $CLASSPATH"
echo "Main class: $MAIN_CLASS"
echo "Mode: $MODE"
echo ""

# Run the application
echo "Launching application..."
echo "========================================"

java -cp "$CLASSPATH" "$MAIN_CLASS" $MODE_ARGS "$@"