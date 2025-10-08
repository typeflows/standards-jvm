#!/bin/bash

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to validate semver
validate_semver() {
    local version=$1
    if [[ ! $version =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z-]+(\.[0-9A-Za-z-]+)*)?(\+[0-9A-Za-z-]+(\.[0-9A-Za-z-]+)*)?$ ]]; then
        return 1
    fi
    return 0
}

# Function to check if git is clean
check_git_clean() {
    if [[ -n $(git status --porcelain) ]]; then
        print_error "Git working directory is not clean. Please commit or stash your changes."
        git status --short
        exit 1
    fi
}

# Function to check if on main branch
check_main_branch() {
    local current_branch=$(git branch --show-current)
    if [[ "$current_branch" != "main" ]]; then
        print_error "You must be on the 'main' branch to create a release. Current branch: $current_branch"
        exit 1
    fi
}

# Function to check if tag already exists
check_tag_exists() {
    local tag=$1
    if git tag -l | grep -q "^$tag$"; then
        print_error "Tag '$tag' already exists. Please choose a different version."
        exit 1
    fi
    
    if git ls-remote --tags origin | grep -q "refs/tags/$tag$"; then
        print_error "Tag '$tag' already exists on remote. Please choose a different version."
        exit 1
    fi
}

# Main script
main() {
    print_info "Standards Repository Release Script"
    echo
    
    # Check for version argument
    if [[ $# -ne 1 ]]; then
        print_error "Usage: $0 <version>"
        echo "Example: $0 1.2.3"
        echo "Example: $0 2.0.0-beta.1"
        exit 1
    fi
    
    local version=$1
    local tag="$version"
    
    # Validate semver
    print_info "Validating version: $version"
    if ! validate_semver "$version"; then
        print_error "Invalid semver format: $version"
        echo "Please use semantic versioning format: MAJOR.MINOR.PATCH"
        echo "Examples: 1.0.0, 1.2.3, 2.0.0-beta.1, 1.0.0+build.1"
        exit 1
    fi
    
    # Check git status
    print_info "Checking git status..."
    check_git_clean
    check_main_branch
    check_tag_exists "$tag"
    
    # Pull latest changes
    print_info "Pulling latest changes from origin..."
    git pull origin main
    
    # Show what will happen
    echo
    print_warn "This will:"
    echo "  1. Create and push tag: $tag"
    echo "  2. Trigger GitHub Actions workflow"
    echo "  3. Publish package to GitHub Packages"
    echo "  4. Create GitHub release"
    echo
    
    # Confirm with user
    read -p "Do you want to proceed? (y/N): " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        print_info "Release cancelled."
        exit 0
    fi
    
    # Create and push tag
    print_info "Creating tag: $tag"
    git tag -a "$tag" -m "Release $version"
    
    print_info "Pushing tag to origin..."
    git push origin "$tag"
    
    print_info "✅ Release $version initiated!"
    echo
    print_info "The GitHub Actions workflow will now:"
    echo "  - Build the project"
    echo "  - Publish to GitHub Packages"
    echo "  - Create a GitHub release"
    echo
    print_info "Monitor the progress at:"
    echo "  https://github.com/$(git config --get remote.origin.url | sed 's|.*github.com[:/]||' | sed 's|\.git||')/actions"
    echo
    print_info "Package will be available at:"
    echo "  https://github.com/$(git config --get remote.origin.url | sed 's|.*github.com[:/]||' | sed 's|\.git||')/packages"
}

# Run main function
main "$@"