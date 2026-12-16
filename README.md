# Sistema de Gestión - Panaderia y Pasteleria

Sistema para ordenador desarollado en Java y JavaFX para el gestionamiento de productos para una tienda de Panaderia y pasteleria.

El objetivo es: Desarrollar un sistema que permita mantener organizada la información de los productos de la panaderia, para asi facilitar la gestion del inventario y consultar rápidamente la disponibilidad de cada producto.

![showcase.png](docs/showcase.png)

## Prerequisitos

- JDK 21 instalado.
- IntelliJ IDEA o un entorno compatible con Maven.
- Maven instalado o Maven integrado en IntelliJ IDEA.
- Oracle Database instalado o ejecutándose mediante Docker.
- Una instancia Oracle accesible desde la aplicación.

## Instalación y ejecución

Una vez descargado el proyecto:

1. Seleccionar la carpeta del proyecto.
2. Esperar a que Maven reconozca y descargue las dependencias.
3. Comprobar que el proyecto esté utilizando JDK 21.

### Dependencias
```
- javafx-controls
- javafx-fxml
- controlsfx
- com.oracle.database.jdbc
```

Se encuentran en el archivo ```pom.xml```

### Ejecutar la aplicacion

Antes de iniciar, comprueba que:

- Oracle Database esté funcionando.
- La tabla `productos` exista (Utiliza la funcion **crearTabla** dentro de ```PanaderiaDatabase.java```).
- La conexión esté configurada correctamente.
- Maven haya descargado las dependencias.

Desde la terminal, en la raíz del proyecto, ejecuta:

```bash
mvn clean javafx:run
```