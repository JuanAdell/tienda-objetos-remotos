#!/bin/sh
# Compila los dos proyectos. Requiere JDK 11 o superior.
set -e
mkdir -p proyecto-remoto/out proyecto-pruebas/out
javac -d proyecto-remoto/out $(find proyecto-remoto/src -name '*.java')
javac -cp proyecto-remoto/out -d proyecto-pruebas/out $(find proyecto-pruebas/src -name '*.java')
echo "Compilacion correcta"
