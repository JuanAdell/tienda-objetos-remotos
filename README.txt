UD6 - Gestion de una tienda virtual (Java RMI)
Programacion concurrente y distribuida - Universidad Isabel I

Contenido
  proyecto-remoto/   objetos remotos + conexion con los JSON (servidor)
  proyecto-pruebas/  menu por linea de comandos y prueba de concurrencia
  Informe_UD6_Tienda_Virtual_RMI.pdf
  compilar.sh, ejecutar-servidor.sh, ejecutar-cliente.sh

Requisitos: JDK 11 o superior (probado con JDK 21). Sin librerias externas.

Ejecucion (desde esta carpeta)
  1) ./compilar.sh
  2) Terminal 1: ./ejecutar-servidor.sh
  3) Terminal 2: ./ejecutar-cliente.sh
  Prueba de concurrencia (con el servidor en marcha):
     java -cp proyecto-remoto/out:proyecto-pruebas/out tienda.cliente.PruebaConcurrencia 20 10

Los datos se guardan en proyecto-remoto/datos/usuarios.json y productos.json.
Enlace al video de defensa: [pegar aqui]
