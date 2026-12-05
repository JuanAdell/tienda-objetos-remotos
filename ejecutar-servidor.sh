#!/bin/sh
# Arranca el servidor RMI (puerto 1099, datos en proyecto-remoto/datos)
cd proyecto-remoto && java -cp out tienda.servidor.Servidor 1099 datos
