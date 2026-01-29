#!/bin/bash

# AIGC Metadata Tool - Batch Processing Script
# Version: 1.0.0
# Description: Batch process images in a directory to add AIGC metadata

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Default values
RECURSIVE=false
VERBOSE=false
RESIZE=false
RESIZE_WIDTH=720
RESIZE_HEIGHT=1280
JAR_FILE="target/aigc-metadata-tool.jar"
SUPPORTED_FORMATS=("jpg" "jpeg" "png" "JPG" "JPEG" "PNG")

# Statistics
total_files=0
processed_files=0
failed_files=0
skipped_files=0
resized_files=0

# Print banner
print_banner() {
    echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║    AIGC Metadata Tool - Batch Processing Script v1.0.0    ║${NC}"
    echo -e "${BLUE}║              GB 45438-2025 Compliance Tool                 ║${NC}"
    echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
}

# Print usage
print_usage() {
    echo "Usage: $0 [OPTIONS] <directory>"
    echo ""
    echo "Options:"
    echo "  -r, --recursive        Process subdirectories recursively"
    echo "  -v, --verbose          Show detailed error messages"
    echo "  --resize               Resize images to 720x1280 pixels before processing"
    echo "  --width WIDTH          Custom resize width (default: 720, requires --resize)"
    echo "  --height HEIGHT        Custom resize height (default: 1280, requires --resize)"
    echo "  -j, --jar PATH         Path to aigc-metadata-tool.jar (default: target/aigc-metadata-tool.jar)"
    echo "  -h, --help             Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 /path/to/images                         # Process images in directory"
    echo "  $0 -r /path/to/images                      # Process images recursively"
    echo "  $0 --resize /path/to/images                # Resize to 720x1280 and process"
    echo "  $0 --resize --width 1080 --height 1920 /path/to/images  # Custom size"
    echo "  $0 -v /path/to/images                      # Show detailed errors"
    echo "  $0 -j /opt/tool.jar /path/to/images       # Use custom JAR path"
    echo ""
    echo "Supported formats: ${SUPPORTED_FORMATS[*]}"
    echo ""
    echo "Note: Resize requires ImageMagick or sips (macOS built-in)"
}

# Check if file is supported
is_supported_format() {
    local file="$1"
    local ext="${file##*.}"
    
    for format in "${SUPPORTED_FORMATS[@]}"; do
        if [[ "$ext" == "$format" ]]; then
            return 0
        fi
    done
    return 1
}

# Detect available resize tool
detect_resize_tool() {
    if command -v convert &> /dev/null; then
        echo "imagemagick"
    elif command -v sips &> /dev/null; then
        echo "sips"
    else
        echo "none"
    fi
}

# Resize image
resize_image() {
    local file="$1"
    local width="$2"
    local height="$3"
    local tool=$(detect_resize_tool)
    
    if [[ "$tool" == "none" ]]; then
        logger.error "No resize tool available (ImageMagick or sips required)"
        return 1
    fi
    
    # Create backup
    local backup="${file}.backup"
    cp "$file" "$backup"
    
    if [[ "$tool" == "imagemagick" ]]; then
        # Use ImageMagick (convert)
        if convert "$file" -resize "${width}x${height}!" "$file" 2>/dev/null; then
            rm "$backup"
            return 0
        else
            mv "$backup" "$file"
            return 1
        fi
    elif [[ "$tool" == "sips" ]]; then
        # Use macOS sips
        if sips -z "$height" "$width" "$file" &>/dev/null; then
            rm "$backup"
            return 0
        else
            mv "$backup" "$file"
            return 1
        fi
    fi
    
    return 1
}

# Process single file
process_file() {
    local file="$1"
    local filename=$(basename "$file")
    
    echo -ne "${BLUE}[$(date +'%H:%M:%S')]${NC} Processing: ${filename}..."
    
    # Resize if requested
    if [[ "$RESIZE" == true ]]; then
        echo -ne " [Resizing to ${RESIZE_WIDTH}x${RESIZE_HEIGHT}]..."
        if resize_image "$file" "$RESIZE_WIDTH" "$RESIZE_HEIGHT"; then
            ((resized_files++))
        else
            echo -e " ${YELLOW}⚠ Resize failed, continuing...${NC}"
        fi
    fi
    
    # Run the AIGC metadata tool
    local error_output
    error_output=$(java -jar "$JAR_FILE" "$file" 2>&1)
    local exit_code=$?
    
    if [[ $exit_code -eq 0 ]]; then
        echo -e " ${GREEN}✓ Success${NC}"
        ((processed_files++))
        return 0
    else
        echo -e " ${RED}✗ Failed${NC}"
        if [[ "$VERBOSE" == true ]]; then
            echo "$error_output" | grep -E "ERROR|Exception" | head -3 | sed 's/^/    /'
        fi
        ((failed_files++))
        return 1
    fi
}

# Find and process files
process_directory() {
    local dir="$1"
    local find_options=""
    
    if [[ "$RECURSIVE" == false ]]; then
        find_options="-maxdepth 1"
    fi
    
    echo -e "${YELLOW}Scanning directory: ${dir}${NC}"
    echo ""
    
    # Build find command with format filters
    local format_conditions=""
    for i in "${!SUPPORTED_FORMATS[@]}"; do
        if [[ $i -eq 0 ]]; then
            format_conditions="-name \"*.${SUPPORTED_FORMATS[$i]}\""
        else
            format_conditions="$format_conditions -o -name \"*.${SUPPORTED_FORMATS[$i]}\""
        fi
    done
    
    # Count total files
    total_files=$(eval "find \"$dir\" $find_options -type f \( $format_conditions \)" | wc -l)
    
    if [[ $total_files -eq 0 ]]; then
        echo -e "${YELLOW}No supported image files found.${NC}"
        exit 0
    fi
    
    echo -e "${BLUE}Found ${total_files} image(s) to process${NC}"
    echo ""
    
    # Process each file
    local count=0
    while IFS= read -r -d '' file; do
        ((count++))
        echo -ne "${YELLOW}[${count}/${total_files}]${NC} "
        process_file "$file"
    done < <(eval "find \"$dir\" $find_options -type f \( $format_conditions \) -print0")
}

# Print statistics
print_statistics() {
    echo ""
    echo -e "${BLUE}════════════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}Processing Statistics${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════════════${NC}"
    echo -e "Total files found:      ${total_files}"
    if [[ "$RESIZE" == true ]]; then
        echo -e "Images resized:         ${BLUE}${resized_files}${NC}"
    fi
    echo -e "Successfully processed: ${GREEN}${processed_files}${NC}"
    echo -e "Failed:                 ${RED}${failed_files}${NC}"
    echo -e "Skipped:                ${YELLOW}${skipped_files}${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════════════${NC}"
    
    if [[ $failed_files -eq 0 ]]; then
        echo -e "${GREEN}✓ All files processed successfully!${NC}"
    else
        echo -e "${YELLOW}⚠ Some files failed to process. Check the output above for details.${NC}"
    fi
}

# Main function
main() {
    print_banner
    
    # Parse arguments
    DIRECTORY=""
    while [[ $# -gt 0 ]]; do
        case $1 in
            -r|--recursive)
                RECURSIVE=true
                shift
                ;;
            -v|--verbose)
                VERBOSE=true
                shift
                ;;
            --resize)
                RESIZE=true
                shift
                ;;
            --width)
                RESIZE_WIDTH="$2"
                shift 2
                ;;
            --height)
                RESIZE_HEIGHT="$2"
                shift 2
                ;;
            -j|--jar)
                JAR_FILE="$2"
                shift 2
                ;;
            -h|--help)
                print_usage
                exit 0
                ;;
            -*)
                echo -e "${RED}Error: Unknown option $1${NC}"
                echo ""
                print_usage
                exit 1
                ;;
            *)
                DIRECTORY="$1"
                shift
                ;;
        esac
    done
    
    # Validate directory
    if [[ -z "$DIRECTORY" ]]; then
        echo -e "${RED}Error: No directory specified${NC}"
        echo ""
        print_usage
        exit 1
    fi
    
    if [[ ! -d "$DIRECTORY" ]]; then
        echo -e "${RED}Error: Directory does not exist: ${DIRECTORY}${NC}"
        exit 1
    fi
    
    # Validate JAR file
    if [[ ! -f "$JAR_FILE" ]]; then
        echo -e "${RED}Error: JAR file not found: ${JAR_FILE}${NC}"
        echo -e "${YELLOW}Hint: Use -j option to specify the JAR file path${NC}"
        exit 1
    fi
    
    # Check Java
    if ! command -v java &> /dev/null; then
        echo -e "${RED}Error: Java not found. Please install Java 8 or higher.${NC}"
        exit 1
    fi
    
    # Check resize tool if resize is enabled
    if [[ "$RESIZE" == true ]]; then
        local resize_tool=$(detect_resize_tool)
        if [[ "$resize_tool" == "none" ]]; then
            echo -e "${RED}Error: Resize requested but no tool available.${NC}"
            echo -e "${YELLOW}Please install ImageMagick (brew install imagemagick) or use macOS sips.${NC}"
            exit 1
        fi
        echo -e "${GREEN}Resize tool detected: ${resize_tool}${NC}"
        echo ""
    fi
    
    # Show configuration
    echo -e "${BLUE}Configuration:${NC}"
    echo -e "  Directory:     ${DIRECTORY}"
    echo -e "  Recursive:     ${RECURSIVE}"
    if [[ "$RESIZE" == true ]]; then
        echo -e "  Resize:        ${GREEN}Enabled${NC} (${RESIZE_WIDTH}x${RESIZE_HEIGHT})"
    else
        echo -e "  Resize:        Disabled"
    fi
    echo -e "  JAR file:      ${JAR_FILE}"
    echo ""
    
    # Start processing
    start_time=$(date +%s)
    process_directory "$DIRECTORY"
    end_time=$(date +%s)
    
    # Calculate elapsed time
    elapsed=$((end_time - start_time))
    
    # Print statistics
    print_statistics
    echo ""
    echo -e "${BLUE}Time elapsed: ${elapsed} seconds${NC}"
}

# Run main function
main "$@"
