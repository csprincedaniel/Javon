#!/bin/bash
if [ $# -ne 1 ]; then
    echo "Usage: $0 <source-file>"
    exit 1
fi
SOURCE_FILE=$1

echo "Transpiling $SOURCE_FILE -> execute.java..."
javac Transpile.java || { echo "Transpile compile failed"; exit 2; }
java Transpile "$SOURCE_FILE" || { echo "Transpile failed"; exit 3; }

echo "Compiling execute.java..."
# Compile only execute.java - no runtime files needed
javac execute.java || { echo "Compilation failed"; exit 4; }

echo "Running execute..."
java execute || { echo "Runtime error"; exit 5; }