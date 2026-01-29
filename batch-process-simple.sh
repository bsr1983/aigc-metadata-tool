#!/bin/bash

# Simple batch processing script for AIGC Metadata Tool
# Usage: ./batch-process-simple.sh <directory>

# Check arguments
if [ $# -eq 0 ]; then
    echo "Usage: $0 <directory>"
    echo "Example: $0 /path/to/images"
    exit 1
fi

DIRECTORY="$1"
JAR_FILE="target/aigc-metadata-tool.jar"

# Check directory
if [ ! -d "$DIRECTORY" ]; then
    echo "Error: Directory not found: $DIRECTORY"
    exit 1
fi

# Check JAR file
if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR file not found: $JAR_FILE"
    exit 1
fi

echo "Processing images in: $DIRECTORY"
echo ""

# Counter
count=0
success=0
failed=0

# Process all jpg, jpeg, and png files
for file in "$DIRECTORY"/*.{jpg,jpeg,png,JPG,JPEG,PNG}; do
    # Skip if no files found
    [ -e "$file" ] || continue
    
    count=$((count + 1))
    filename=$(basename "$file")
    
    echo -n "[$count] Processing: $filename ... "
    
    if java -jar "$JAR_FILE" "$file" > /dev/null 2>&1; then
        echo "✓ Success"
        success=$((success + 1))
    else
        echo "✗ Failed"
        failed=$((failed + 1))
    fi
done

# Summary
echo ""
echo "===================================="
echo "Processing completed!"
echo "===================================="
echo "Total processed: $count"
echo "Success: $success"
echo "Failed: $failed"
echo "===================================="
