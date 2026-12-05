# tienda-objetos-remotos Java RMI

Desarrollo de una aplicación distribuida para la gestión de una tienda virtual.
El servidor ofrece, mediante objetos remotos, el registro y la autenticación de usuarios,
así como el alta, la consulta y la eliminación de productos. Los datos se almacenan en formato JSON.
Un cliente de consola permite ejecutar cada operación y comprobar su resultado.


El dueño de un comercio dedicado a la venta de artículos diversos, ha observado que el
número de clientes tradicionales ha disminuido, sin embargo, las operaciones a través de la red han ido
creciendo significativamente en los últimos años. En este escenario, y para poder recuperar la salud del
negocio, decide crear una réplica virtual de su tienda de manera online. Para poder facilitar la tarea del
servicio web de gestión, nos pide que creemos tantos objetos remotos como sean necesarios para
implementar la lógica básica de la tienda.
A continuación, se detallan los requisitos de las funcionales se nuestro software remoto:
Interfaz del objeto remoto:
1. doUserLogin:
   a. Los usuarios que tienen permiso para acceder al sistema estarán almacenamos en un
   archivo JSON (formato clave-valor) al que tendrá que conectarse el objeto remoto.
2. registerNewUser:
   a. Si un usuario no está registrado podrá registrarse. Para poder realizar el alta de un nuevo
   usuario se solicitará:
   b. Nombre de usuario. Debe ser alfanumérico (solo letras y dígitos)
   c. Password. Mínimo 8 caracteres, al menos una mayúscula, mínimo un dígito y algún
   carácter especial: *,& ó %.
   d. Email.
   e. Confirmación de email. Debe ser igual que email. En caso de ser diferentes e informará
   con un mensaje.
   f. Teléfono. Al menos con 9 dígitos.
3. insertProductInShop:
   a. Se pueden crear nuevos productos en la tienda. Cada producto dispondrá de un nombre y
   un precio que habrá que almacenar en el archivo JSON.
4. showProductsInShop:
   a. Se pueden mostrar todos los productos de la tienda, contenidos en el archivo JSON.
5. deleteProductoInShop:
   a. Se puede borrar un determinado producto de la tienda, indicando su identificador.

   Esta práctica se realizará en dos partes:
1. Proyecto de objetos remotos que implementan toda la lógica especificada anteriormente,
   incluyendo la conexión con el archivo JSON.
2. Proyecto de pruebas:
   a. Tendrá un menú por línea de comandos que permitirá invocar a cada una de las
   tareas que permite el objeto remoto.
   b. Los resultados se mostrarán también por línea de comandos.



