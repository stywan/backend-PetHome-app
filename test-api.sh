#!/bin/bash

# Script para probar la API de PetHome Backend

BASE_URL="http://localhost:8080"

echo "==================================="
echo "PetHome API Testing Script"
echo "==================================="
echo ""

# Test 1: Login
echo "1. Testing Login..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "carla.rojas@gmail.com",
    "password": "123456"
  }')

echo "Login Response:"
echo "$LOGIN_RESPONSE" | jq .
echo ""

# Extract token
TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.token')

if [ "$TOKEN" == "null" ] || [ -z "$TOKEN" ]; then
    echo "❌ Login failed. Cannot continue with tests."
    exit 1
fi

echo "✅ Login successful! Token: ${TOKEN:0:20}..."
echo ""

# Test 2: Get all pets
echo "2. Testing Get All Pets..."
PETS_RESPONSE=$(curl -s -X GET "$BASE_URL/api/pets" \
  -H "Authorization: Bearer $TOKEN")

echo "Pets Response:"
echo "$PETS_RESPONSE" | jq .
echo ""

# Test 3: Create new pet
echo "3. Testing Create Pet..."
CREATE_RESPONSE=$(curl -s -X POST "$BASE_URL/api/pets" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "TestPet",
    "species": "Dog",
    "breed": "Beagle",
    "age": 2,
    "weight": 10.5,
    "gender": "Male",
    "color": "Brown"
  }')

echo "Create Pet Response:"
echo "$CREATE_RESPONSE" | jq .
echo ""

PET_ID=$(echo "$CREATE_RESPONSE" | jq -r '.id')

if [ "$PET_ID" != "null" ] && [ -n "$PET_ID" ]; then
    echo "✅ Pet created successfully! ID: $PET_ID"
    
    # Test 4: Get pet by ID
    echo ""
    echo "4. Testing Get Pet by ID..."
    GET_PET_RESPONSE=$(curl -s -X GET "$BASE_URL/api/pets/$PET_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    echo "Get Pet Response:"
    echo "$GET_PET_RESPONSE" | jq .
    echo ""
    
    # Test 5: Update pet
    echo "5. Testing Update Pet..."
    UPDATE_RESPONSE=$(curl -s -X PUT "$BASE_URL/api/pets/$PET_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "name": "TestPet Updated",
        "species": "Dog",
        "breed": "Beagle",
        "age": 3,
        "weight": 11.5,
        "gender": "Male",
        "color": "Brown and White"
      }')
    
    echo "Update Pet Response:"
    echo "$UPDATE_RESPONSE" | jq .
    echo ""
    
    # Test 6: Delete pet
    echo "6. Testing Delete Pet..."
    DELETE_RESPONSE=$(curl -s -w "\nHTTP Status: %{http_code}" -X DELETE "$BASE_URL/api/pets/$PET_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    echo "Delete Pet Response:"
    echo "$DELETE_RESPONSE"
    echo ""
    
    echo "✅ All tests completed!"
else
    echo "❌ Pet creation failed."
fi

echo ""
echo "==================================="
echo "Testing Complete"
echo "==================================="
