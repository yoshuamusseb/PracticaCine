#!/bin/bash
cd "$(dirname "$0")"
clear
echo "=== SISTEMA DE CINE UNIROMANA ==="
echo ""
echo "Credenciales para probar:"
echo "  Admin:  usuario=admin    contrasena=admin"
echo "  Cajero: usuario=cajero1  contrasena=1234"
echo ""
echo "Sugerencia: en el menu escoge 2 para abrir la GUI"
echo "-----------------------------------"
echo ""
java -cp "out:libs/gson-2.10.1.jar" Main
