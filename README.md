Guía de instalación y ejecución de VetCare
Requisitos de software
Para instalar y ejecutar correctamente el sistema VetCare, se requieren las siguientes herramientas:
Herramienta 	Versión 
Java Development Kit (JDK)	28.0.2
Versión de Java configurada en el proyecto	17
Apache NetBeans	28
Apache Tomcat 	9.0.122
MySQL Server 	8.0.32
MySQL Workbench 	8.0 CE
MySQL Connector/J	8.4.0
Dependencias adicionales:
El proyecto utiliza Maven para administrar sus dependencias. Estas se encuentran declaradas en el archivo pom.xml y se descargan automáticamente al abrir o compilar el proyecto.
Las principales dependencias utilizadas son:
•	javax.servlet-api 4.0.1: permite implementar los servlets.
•	jstl 1.2: permite utilizar etiquetas JSTL en las páginas JSP.
•	mysql-connector-j 8.4.0: permite establecer la conexión entre Java y MySQL.
•	jbcrypt 0.4: permite realizar el cifrado y la verificación de contraseñas.
Descargar o clonar el repositorio
Para obtener el código fuente del proyecto, se debe ingresar al repositorio de VetCare en GitHub.
Se puede descargar el proyecto en formato ZIP o clonarlo utilizando Git.
Para clonarlo, abrir una terminal y ejecutar el siguiente comando: git clone URL_DEL_REPOSITORIO
Crear la base de datos
El proyecto incluye un script SQL con la estructura de la base de datos y los datos de prueba necesarios para ejecutar VetCare.
El archivo se encuentra en la siguiente ruta:
ProyectoFinalVeterinaria/
└── bd/
    └── vetcare.sql
Para crear la base de datos, seguir estos pasos:
1.	Abrir MySQL Workbench.
2.	Conectarse al servidor MySQL local.
3.	Seleccionar la opción File → Open SQL Script.
4.	Buscar y abrir el archivo bd/vetcare.sql.
5.	Ejecutar el contenido del script mediante el botón de ejecución.
6.	Verificar que la base de datos vetcare se haya creado correctamente y que contenga sus tablas, procedimientos, vistas y datos de prueba.
Configurar la conexión con la base de datos
La conexión entre el proyecto Java y MySQL se configura en la siguiente clase:
src/main/java/com/vetCare/config/Conexion.java
En esta clase se establecen los datos necesarios para conectarse a la base de datos.
Parámetro 	Valor 
Host 	localhost
Puerto 	3306
Nombre de la base de datos 	vetcare
Usuario 	root
Contraseña 	La configurada localmente en MySQL
La dirección de conexión utilizada por el proyecto es: jdbc:mysql://localhost:3306/vetcare
La contraseña debe corresponder a la configurada para el usuario de MySQL en el equipo donde se ejecute el proyecto. No se debe utilizar una contraseña real compartida públicamente.
Abrir, compilar y ejecutar el proyecto
Para ejecutar VetCare utilizando Apache NetBeans, seguir estos pasos:
1.	Abrir Apache NetBeans.
2.	Seleccionar File → Open Project.
3.	Buscar la carpeta ProyectoFinalVeterinaria y abrirla.
4.	Esperar a que Maven descargue las dependencias declaradas en el archivo pom.xml.
5.	Verificar que Apache Tomcat 9.0.122 esté configurado en NetBeans.
6.	Hacer clic derecho sobre el proyecto y seleccionar Clean and Build para limpiar y compilar el proyecto.
7.	Una vez finalizada la compilación correctamente, hacer clic derecho sobre el proyecto y seleccionar Run.
8.	NetBeans desplegará la aplicación en el servidor Apache Tomcat y abrirá el navegador.
URL de acceso
Una vez que el proyecto se encuentre ejecutándose correctamente en Apache Tomcat, se puede acceder al sistema mediante la siguiente dirección:
Dirección de VetCare: http://localhost:8080/ProyectoFinalVeterinaria/
La dirección puede variar si se modifica el puerto de Tomcat o el nombre con el que se despliega la aplicación.
Usuarios y contraseñas de prueba
El sistema cuenta con tres roles de usuario, cada uno con diferentes permisos y funcionalidades.
Para comprobar el funcionamiento de VetCare, se proporcionan las siguientes cuentas de prueba:

Rol 	        Usuario 	               Contraseña 
Administrador 	Administrador
Correo: admin@vetcare.com	   VetCareAdmin2026

Veterinario /colaborador 	Laura Rojas
Correo: laura.rojas@vetcare.com     LauraVet2026
Carlos Vargas
Correo: carlos.rojas@vetcare.com     CarlosVet2026
Pamela Méndez 
Correo: pamela.mendez@vetcare.com   PamelaVet2026

Cliente 	Raquel Jara
Correo: raquel.jara@email.com       Raquel95
Ana Solís                           AnaVet2026
Correo: ana.solis@emali.com 
José Méndez                      JoseVet2026
Correo: jose.mendez@email.com 
María Fernández                  MariaVet2026
Correo: maría.fernandez@email.com 

Solución a problemas comunes
Durante la instalación o ejecución del proyecto pueden presentarse algunos inconvenientes. A continuación, se describen posibles soluciones.
Problema 	Posible solución 
Puerto 8080 ocupado	Verificar que otra aplicación no esté utilizando el puerto 8080. Si está ocupado, cambiar el puerto de Apache Tomcat desde su configuración.
Error de conexión con MySQL	Comprobar que MySQL Server esté iniciado y verificar el host, puerto, nombre de la base de datos, usuario y contraseña configurados en Conexion.java.
No se encuentra el driver de MySQ	Verificar que la dependencia MySQL Connector/J esté declarada correctamente en pom.xml. Actualizar las dependencias de Maven y volver a compilar el proyecto
No se puede acceder a la aplicación	Comprobar que Apache Tomcat esté iniciado y que se esté utilizando la URL y el puerto correcto.
Error durante la compilación	Revisar los mensajes de error de NetBeans, verificar la configuración de Java 17 del proyecto y comprobar que Maven haya descargado las dependencias.
No se encuentra la base de datos vetcare	Verificar que el script bd/vetcare.sql se haya ejecutado correctamente en MySQL Workbench.







