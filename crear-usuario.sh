#!/bin/bash

echo "==================================="
echo "Crear Usuario en PetHome Backend"
echo "==================================="
echo ""

read -p "Nombre: " nombre
read -p "Email: " email
read -sp "Password: " password
echo ""
echo ""

echo "Creando usuario..."

response=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"$nombre\",\"email\":\"$email\",\"password\":\"$password\"}")

if echo "$response" | grep -q "token"; then
    echo "✅ Usuario creado exitosamente!"
    echo ""
    echo "📧 Email: $email"
    echo "🔑 Password: $password"
    echo ""
    echo "Respuesta completa:"
    echo "$response" | jq .
else
    echo "❌ Error al crear usuario:"
    echo "$response" | jq .
fi
