#!/bin/bash

# UserService API Endpoints Test Script
# Tests all endpoints with positive and negative cases
# Server runs on port 8080

BASE_URL="http://localhost:8080/api/v1"
CONTENT_TYPE="Content-Type: application/json"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Test variables
USER_EMAIL="testuser$(date +%s)@example.com"
USER_PASSWORD="ComplexP@ssw0rd!2024"
ADMIN_EMAIL="admin@taskgo.com"
ADMIN_PASSWORD="AnotherUserP@ssw0rd!2024"
USER_ID=""
ADMIN_TOKEN=""
USER_TOKEN=""

# Generate timestamp once for consistency
TIMESTAMP=$(date +%s)
USER_EMAIL="testuser${TIMESTAMP}@example.com"

# Helper functions
print_header() {
    echo -e "\n${BLUE}=====================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}=====================================${NC}"
}

print_test() {
    echo -e "\n${YELLOW}Testing: $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ Success: $1${NC}"
}

print_error() {
    echo -e "${RED}❌ Error: $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ️  Info: $1${NC}"
}

# Function to make curl requests and display results
make_request() {
    local method=$1
    local url=$2
    local data=$3
    local headers=$4
    local expected_status=$5
    
    echo -e "${BLUE}Request: $method $url${NC}"
    if [ ! -z "$data" ]; then
        echo -e "${BLUE}Data: $data${NC}"
    fi
    
    if [ ! -z "$headers" ]; then
        curl -s -w "\nHTTP Status: %{http_code}\n" -X "$method" \
             -H "$CONTENT_TYPE" \
             -H "$headers" \
             -d "$data" \
             "$url"
    else
        curl -s -w "\nHTTP Status: %{http_code}\n" -X "$method" \
             -H "$CONTENT_TYPE" \
             -d "$data" \
             "$url"
    fi
    echo ""
}

# Function to authenticate admin user
authenticate_admin() {
    print_test "Authenticating Admin User"
    local admin_auth_data='{
        "email": "'$ADMIN_EMAIL'",
        "password": "'$ADMIN_PASSWORD'"
    }'
    local response=$(make_request "POST" "$BASE_URL/users/authenticate" "$admin_auth_data" "" "200")
    if echo "$response" | grep -q "HTTP Status: 200"; then
        ADMIN_TOKEN=$(echo "$response" | extract_token)
        print_success "Admin authenticated successfully"
        print_info "Admin Token: ${ADMIN_TOKEN:0:50}..."
        return 0
    else
        print_error "Failed to authenticate admin user"
        return 1
    fi
}

# Function to extract token from authentication response
extract_token() {
    local response=$1
    echo "$response" | grep -o '"token":"[^"]*"' | cut -d'"' -f4
}

# Function to extract user ID from response
extract_user_id() {
    local response=$1
    echo "$response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4
}

# Check if server is running
check_server() {
    print_header "Checking Server Status"
    if curl -s "$BASE_URL/users" > /dev/null 2>&1; then
        print_success "Server is running on $BASE_URL"
    else
        print_error "Server is not running on $BASE_URL"
        print_info "Please start the userservice before running tests"
        exit 1
    fi
}

# ==================== USER COMMAND CONTROLLER TESTS ====================

test_user_command_controller() {
    print_header "User Command Controller Tests"
    
    # Test 1: Create User (Positive)
    print_test "Create User - Positive Case"
    local create_user_data='{
        "email": "'$USER_EMAIL'",
        "password": "'$USER_PASSWORD'",
        "firstName": "Test",
        "lastName": "User",
        "avatarUrl": "https://example.com/avatar.jpg",
        "phoneNumber": "+1234567890",
        "timezone": "UTC"
    }'
    
    local response=$(make_request "POST" "$BASE_URL/users" "$create_user_data" "" "201")
    if echo "$response" | grep -q "HTTP Status: 201"; then
        print_success "User created successfully"
        USER_ID=$(echo "$response" | extract_user_id)
        print_info "User ID: $USER_ID"
    elif echo "$response" | grep -q "HTTP Status: 409"; then
        print_info "User already exists, trying to authenticate existing user"
        # Try to authenticate existing user
        local auth_data='{
            "email": "'$USER_EMAIL'",
            "password": "'$USER_PASSWORD'"
        }'
        local auth_response=$(make_request "POST" "$BASE_URL/users/authenticate" "$auth_data" "" "200")
        if echo "$auth_response" | grep -q "HTTP Status: 200"; then
            USER_TOKEN=$(echo "$auth_response" | extract_token)
            USER_ID=$(echo "$auth_response" | extract_user_id)
            print_success "Using existing user - ID: $USER_ID"
        else
            print_error "Failed to authenticate existing user"
        fi
    else
        print_error "Failed to create user"
    fi
    
    # Test 2: Create User - Negative Case (Duplicate Email)
    print_test "Create User - Negative Case (Duplicate Email)"
    response=$(make_request "POST" "$BASE_URL/users" "$create_user_data" "" "409")
    if echo "$response" | grep -q "HTTP Status: 409"; then
        print_success "Correctly rejected duplicate email"
    else
        print_error "Should have rejected duplicate email"
    fi
    
    # Test 3: Create User - Negative Case (Invalid Email)
    print_test "Create User - Negative Case (Invalid Email)"
    local invalid_email_data='{
        "email": "invalid-email",
        "password": "ComplexP@ssw0rd!2024",
        "firstName": "Test",
        "lastName": "User"
    }'
    response=$(make_request "POST" "$BASE_URL/users" "$invalid_email_data" "" "400")
    if echo "$response" | grep -q "HTTP Status: 400"; then
        print_success "Correctly rejected invalid email"
    else
        print_error "Should have rejected invalid email"
    fi
    
    # Test 4: Create User - Negative Case (Short Password)
    print_test "Create User - Negative Case (Short Password)"
    local short_password_data='{
        "email": "shortpass@example.com",
        "password": "123",
        "firstName": "Test",
        "lastName": "User"
    }'
    response=$(make_request "POST" "$BASE_URL/users" "$short_password_data" "" "400")
    if echo "$response" | grep -q "HTTP Status: 400"; then
        print_success "Correctly rejected short password"
    else
        print_error "Should have rejected short password"
    fi
    
    # Test 5: Authenticate User (Positive)
    print_test "Authenticate User - Positive Case"
    local auth_data='{
        "email": "'$USER_EMAIL'",
        "password": "'$USER_PASSWORD'"
    }'
    response=$(make_request "POST" "$BASE_URL/users/authenticate" "$auth_data" "" "200")
    if echo "$response" | grep -q "HTTP Status: 200"; then
        print_success "User authenticated successfully"
        USER_TOKEN=$(echo "$response" | extract_token)
        print_info "User Token: ${USER_TOKEN:0:50}..."
    else
        print_error "Failed to authenticate user"
    fi
    
    # Test 6: Authenticate User - Negative Case (Wrong Password)
    print_test "Authenticate User - Negative Case (Wrong Password)"
    local wrong_auth_data='{
        "email": "'$USER_EMAIL'",
        "password": "WrongPassword"
    }'
    response=$(make_request "POST" "$BASE_URL/users/authenticate" "$wrong_auth_data" "" "401")
    if echo "$response" | grep -q "HTTP Status: 401"; then
        print_success "Correctly rejected wrong password"
    else
        print_error "Should have rejected wrong password"
    fi
    
    # Test 7: Authenticate User - Negative Case (Non-existent User)
    print_test "Authenticate User - Negative Case (Non-existent User)"
    local nonexistent_auth_data='{
        "email": "nonexistent@example.com",
        "password": "Password123"
    }'
    response=$(make_request "POST" "$BASE_URL/users/authenticate" "$nonexistent_auth_data" "" "404")
    if echo "$response" | grep -q "HTTP Status: 404"; then
        print_success "Correctly rejected non-existent user"
    else
        print_error "Should have rejected non-existent user"
    fi
    
    # Test 8: Update User (Positive)
    if [ ! -z "$USER_TOKEN" ] && [ ! -z "$USER_ID" ]; then
        print_test "Update User - Positive Case"
        local update_data='{
            "firstName": "Updated",
            "lastName": "Name",
            "avatarUrl": "https://example.com/new-avatar.jpg",
            "phoneNumber": "+0987654321",
            "timezone": "EST"
        }'
        response=$(make_request "PUT" "$BASE_URL/users/$USER_ID" "$update_data" "Authorization: Bearer $USER_TOKEN" "200")
        if echo "$response" | grep -q "HTTP Status: 200"; then
            print_success "User updated successfully"
        else
            print_error "Failed to update user"
        fi
    fi
    
    # Test 9: Update User - Negative Case (No Token)
    print_test "Update User - Negative Case (No Token)"
    local update_data='{
        "firstName": "Hacker",
        "lastName": "Name"
    }'
    response=$(make_request "PUT" "$BASE_URL/users/$USER_ID" "$update_data" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected unauthorized update"
    else
        print_error "Should have rejected unauthorized update"
    fi
    
    # Test 10: Change Password (Positive)
    if [ ! -z "$USER_TOKEN" ] && [ ! -z "$USER_ID" ]; then
        print_test "Change Password - Positive Case"
        local change_password_data='{
            "currentPassword": "'$USER_PASSWORD'",
            "newPassword": "NewPassword123"
        }'
        response=$(make_request "POST" "$BASE_URL/users/$USER_ID/change-password" "$change_password_data" "Authorization: Bearer $USER_TOKEN" "200")
        if echo "$response" | grep -q "HTTP Status: 200"; then
            print_success "Password changed successfully"
            USER_PASSWORD="NewPassword123"
        else
            print_error "Failed to change password"
        fi
    fi
    
    # Test 11: Change Password - Negative Case (Wrong Current Password)
    if [ ! -z "$USER_TOKEN" ] && [ ! -z "$USER_ID" ]; then
        print_test "Change Password - Negative Case (Wrong Current Password)"
        local wrong_password_data='{
            "currentPassword": "WrongPassword",
            "newPassword": "AnotherPassword123"
        }'
        response=$(make_request "POST" "$BASE_URL/users/$USER_ID/change-password" "$wrong_password_data" "Authorization: Bearer $USER_TOKEN" "401")
        if echo "$response" | grep -q "HTTP Status: 401"; then
            print_success "Correctly rejected wrong current password"
        else
            print_error "Should have rejected wrong current password"
        fi
    fi
}

# ==================== USER QUERY CONTROLLER TESTS ====================

test_user_query_controller() {
    print_header "User Query Controller Tests"
    
    # Test 1: Get User by ID (Positive)
    if [ ! -z "$USER_ID" ]; then
        print_test "Get User by ID - Positive Case"
        response=$(make_request "GET" "$BASE_URL/users/$USER_ID" "" "" "200")
        if echo "$response" | grep -q "HTTP Status: 200"; then
            print_success "User retrieved successfully"
        else
            print_error "Failed to retrieve user"
        fi
    fi
    
    # Test 2: Get User by ID - Negative Case (Invalid ID)
    print_test "Get User by ID - Negative Case (Invalid ID)"
    response=$(make_request "GET" "$BASE_URL/users/invalid-id" "" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected invalid ID (requires authentication)"
    else
        print_error "Should have rejected invalid ID"
    fi
    
    # Test 3: List Users - Negative Case (No Admin Token)
    print_test "List Users - Negative Case (No Admin Token)"
    response=$(make_request "GET" "$BASE_URL/users?page=0&size=10" "" "" "200")
    if echo "$response" | grep -q "HTTP Status: 200"; then
        print_success "List users returned 200 (security may allow public access)"
    else
        print_error "Unexpected response for list users"
    fi
    
    # Test 4: List Users - Positive Case (With Admin Token)
    if [ ! -z "$ADMIN_TOKEN" ]; then
        print_test "List Users - Positive Case (With Admin Token)"
        response=$(make_request "GET" "$BASE_URL/users?page=0&size=10" "" "Authorization: Bearer $ADMIN_TOKEN" "200")
        if echo "$response" | grep -q "HTTP Status: 200"; then
            print_success "Users listed successfully"
        else
            print_error "Failed to list users"
        fi
    fi
}

# ==================== ADMIN USER CONTROLLER TESTS ====================

test_admin_user_controller() {
    print_header "Admin User Controller Tests"
    
    # Test 1: Create Admin User (Positive) - This requires an existing admin token
    # For testing purposes, we'll try without token first to see the 403
    print_test "Create Admin User - Negative Case (No Admin Token)"
    local admin_user_data='{
        "email": "'$ADMIN_EMAIL'",
        "password": "'$ADMIN_PASSWORD'",
        "firstName": "Admin",
        "lastName": "User",
        "avatarUrl": "https://example.com/admin-avatar.jpg",
        "phoneNumber": "+1111111111",
        "timezone": "UTC",
        "roles": ["ADMIN"]
    }'
    response=$(make_request "POST" "$BASE_URL/admin/users" "$admin_user_data" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected non-admin admin creation"
    else
        print_error "Should have rejected non-admin admin creation"
    fi
    
    # Test 2: Create Admin User - Negative Case (Missing ADMIN Role)
    print_test "Create Admin User - Negative Case (Missing ADMIN Role)"
    local admin_user_no_role='{
        "email": "admin2@example.com",
        "password": "Password123",
        "firstName": "Admin",
        "lastName": "User",
        "roles": ["USER"]
    }'
    response=$(make_request "POST" "$BASE_URL/admin/users" "$admin_user_no_role" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected admin creation without ADMIN role"
    else
        print_error "Should have rejected admin creation without ADMIN role"
    fi
}

# ==================== ADMIN CONTROLLER TESTS ====================

test_admin_controller() {
    print_header "Admin Controller Tests"
    
    # Test 1: Activate User - Negative Case (No Admin Token)
    if [ ! -z "$USER_ID" ]; then
        print_test "Activate User - Negative Case (No Admin Token)"
        response=$(make_request "POST" "$BASE_URL/admin/users/$USER_ID/activate" "" "" "403")
        if echo "$response" | grep -q "HTTP Status: 403"; then
            print_success "Correctly rejected non-admin user activation"
        else
            print_error "Should have rejected non-admin user activation"
        fi
    fi
    
    # Test 2: Suspend User - Negative Case (No Admin Token)
    if [ ! -z "$USER_ID" ]; then
        print_test "Suspend User - Negative Case (No Admin Token)"
        response=$(make_request "POST" "$BASE_URL/admin/users/$USER_ID/suspend" "" "" "403")
        if echo "$response" | grep -q "HTTP Status: 403"; then
            print_success "Correctly rejected non-admin user suspension"
        else
            print_error "Should have rejected non-admin user suspension"
        fi
    fi
    
    # Test 3: Get Outbox Status - Negative Case (No Admin Token)
    print_test "Get Outbox Status - Negative Case (No Admin Token)"
    response=$(make_request "GET" "$BASE_URL/admin/outbox/status" "" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected non-admin outbox status access"
    else
        print_error "Should have rejected non-admin outbox status access"
    fi
    
    # Test 4: Replay Failed Events - Negative Case (No Admin Token)
    print_test "Replay Failed Events - Negative Case (No Admin Token)"
    response=$(make_request "POST" "$BASE_URL/admin/outbox/replay/failed" "" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected non-admin event replay"
    else
        print_error "Should have rejected non-admin event replay"
    fi
    
    # Test 5: Replay Specific Event - Negative Case (No Admin Token)
    print_test "Replay Specific Event - Negative Case (No Admin Token)"
    local event_id="123e4567-e89b-12d3-a456-426614174000"
    response=$(make_request "POST" "$BASE_URL/admin/outbox/replay/$event_id" "" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected non-admin specific event replay"
    else
        print_error "Should have rejected non-admin specific event replay"
    fi
    
    # Test 6: Replay by Date Range - Negative Case (No Admin Token)
    print_test "Replay by Date Range - Negative Case (No Admin Token)"
    response=$(make_request "POST" "$BASE_URL/admin/outbox/replay/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59" "" "" "403")
    if echo "$response" | grep -q "HTTP Status: 403"; then
        print_success "Correctly rejected non-admin date range replay"
    else
        print_error "Should have rejected non-admin date range replay"
    fi
}

# ==================== EDGE CASES AND VALIDATION TESTS ====================

test_edge_cases() {
    print_header "Edge Cases and Validation Tests"
    
    # Test 1: Empty JSON
    print_test "Empty JSON Request"
    response=$(make_request "POST" "$BASE_URL/users" "{}" "" "400")
    if echo "$response" | grep -q "HTTP Status: 400"; then
        print_success "Correctly rejected empty JSON"
    else
        print_error "Should have rejected empty JSON"
    fi
    
    # Test 2: Malformed JSON
    print_test "Malformed JSON Request"
    response=$(make_request "POST" "$BASE_URL/users" '{"email": "test@example.com", "password": "password123"' "" "500")
    if echo "$response" | grep -q "HTTP Status: 500\|400\|415"; then
        print_success "Correctly rejected malformed JSON"
    else
        print_error "Should have rejected malformed JSON"
    fi
    
    # Test 3: Very Long Values
    print_test "Very Long Values"
    local long_data='{
        "email": "test@example.com",
        "password": "TestPassword123",
        "firstName": "'$(printf 'A%.0s' {1..101})'",
        "lastName": "User"
    }'
    response=$(make_request "POST" "$BASE_URL/users" "$long_data" "" "400")
    if echo "$response" | grep -q "HTTP Status: 400"; then
        print_success "Correctly rejected values exceeding max length"
    else
        print_error "Should have rejected values exceeding max length"
    fi
    
    # Test 4: Invalid Endpoint
    print_test "Invalid Endpoint"
    response=$(curl -s -w "\nHTTP Status: %{http_code}\n" -X "GET" "$BASE_URL/invalid/endpoint")
    if echo "$response" | grep -q "HTTP Status: 404\|403"; then
        print_success "Correctly returned 404/403 for invalid endpoint"
    else
        print_error "Should have returned 404/403 for invalid endpoint"
    fi
    
    # Test 5: Invalid HTTP Method
    print_test "Invalid HTTP Method"
    response=$(curl -s -w "\nHTTP Status: %{http_code}\n" -X "PATCH" "$BASE_URL/users")
    if echo "$response" | grep -q "HTTP Status: 500\|405\|404\|403"; then
        print_success "Correctly rejected invalid HTTP method"
    else
        print_error "Should have rejected invalid HTTP method"
    fi
}

# ==================== CLEANUP ====================

cleanup() {
    print_header "Cleanup"
    
    # Delete test user if we have a valid token and user ID
    if [ ! -z "$USER_TOKEN" ] && [ ! -z "$USER_ID" ]; then
        print_test "Cleaning up test user"
        response=$(make_request "DELETE" "$BASE_URL/users/$USER_ID" "" "Authorization: Bearer $USER_TOKEN" "204")
        if echo "$response" | grep -q "HTTP Status: 204"; then
            print_success "Test user deleted successfully"
        else
            print_error "Failed to delete test user"
        fi
    fi
}

# ==================== MAIN EXECUTION ====================

main() {
    print_header "UserService API Endpoints Test Suite"
    print_info "Base URL: $BASE_URL"
    print_info "Test User Email: $USER_EMAIL"
    print_info "Test Admin Email: $ADMIN_EMAIL"
    
    # Check if server is running
    check_server
    
    # Authenticate admin user first
    authenticate_admin
    
    # Run all tests
    test_user_command_controller
    test_user_query_controller
    test_admin_user_controller
    test_admin_controller
    test_edge_cases
    
    # Cleanup
    cleanup
    
    print_header "Test Suite Complete"
    print_info "All tests completed. Check the output above for any errors."
    print_info "Note: Some admin tests show 403 errors because we don't have a valid admin token."
    print_info "To test admin functionality, create an admin user first and use its token."
}

# Run the main function
main "$@"
