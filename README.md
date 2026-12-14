Evaluación Final Transversal - DSY1102 Programación Orientada a Objetos



integrantes:



\-Ricardo montero

\-ethan ramirez



caso de negocio:



tostaduria y tienda de café de especialidad "bruma austral" , aplicación de escritorio java fx y MySQL, para registrar los pedidos de sus clientes, conocer su estado de preparación y calcular el precio total de cada encargo.





elemento principal: pedido de café (grano, molido o capsulas).



entidad relacionada: cliente (un cliente puede tener varios pedidos).



identificador: código caf- seguido de 4 dígitos ( ej: CAF-1001) unico y no modificable



estados: recibido, en preparación, listo y entregado (todo pedido nuevo parte en recibido).



variantes sorteadas:



regla R2 - Limite por entidad relacionada: un mismo cliente puede tener como máximo 3 pedidos.

interfaz I1 - tema acorde al contexto, diseño simple con colores y tonalidades café.



tecnologías:



JDK 21 y Maven (el compilador quedo en source y target 9)



java fx 21 con fxml y una hoja de estilo css



MySQL con XAMPP y el conector MySQL-connector-j



estructura del proyecto:



\-model: las clases Pedido (abstracta), PedidoGrano, PedidoMolido, PedidoCapsulas, Cliente y la interfaz IPreparable.

\-dao: la interfaz ICrudable y las clases PedidoDAO y ClienteDAO que hacen las consultas a la base de datos.

\-repository: PedidoRepository, que junta todas las operaciones y aplica la regla R2.

\-config: Conexion (datos para conectarse a MySQL) y TestConexion para probar la conexión.

\-controller: MainController (ventana principal) y PedidoFormController (formulario del pedido).

\-database: el script bruma\_austral.sql y la imagen del modelo entidad relación MER\_BrumaAustral.png.



para ejecutarlo:



primero hay que encender MySQL en xampp, luego importar el archivo bruma\_austral.sql que está en la carpeta database usando phpmyadmin. después se ejecuta la clase Launcher y se abre la ventana con los pedidos. la conexión usa root sin clave, si no es así se cambia en Conexion.java.

