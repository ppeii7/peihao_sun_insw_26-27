# Proyecto Java Maven - Proyecto Ingeniería del Software

Este proyecto es una aplicación de escritorio desarrollada en **Java** con interfaz gráfica **Swing** bajo el patrón de arquitectura **MVC (Modelo-Vista-Controlador)** y gestionada con **Maven**. Permite consultar, crear, editar y eliminar pedidos en tiempo real con conversión de divisas en vivo.

## Tabla de Contenidos

- [Introducción](#introducción)
- [Requisitos](#requisitos)
- [Configuración del Entorno](#configuración-del-entorno)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Compilación y Ejecución](#compilación-y-ejecución)
- [Soluciones Implementadas e Innovaciones Técnicas](#soluciones-implementadas-e-innovaciones-técnicas)
- [Contribución](#contribución)
- [Licencia](#licencia)

---

## Introducción

Este sistema permite gestionar pedidos y calcular importes brutos, descuentos e impuestos tanto en Euros (`EUR`) como en Dólares (`USD`), manteniendo una base de datos persistente en formato JSON.

## Requisitos

Antes de comenzar, asegúrate de tener instalado lo siguiente en tu sistema:

- **Java 17+** (JDK) - Puedes descargarlo desde [Oracle](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html) o [OpenJDK](https://openjdk.java.net/)
- **Maven** - Puedes instalar Maven siguiendo las instrucciones en su sitio oficial: [https://maven.apache.org/install.html](https://maven.apache.org/install.html)
- **IDE recomendada:** Visual Studio Code o cualquier editor de tu preferencia con soporte para Java.

## Configuración del Entorno

### 1. Instalar Java
Asegúrate de que tienes **Java 17** o una versión superior instalada. Puedes verificarlo con el siguiente comando:

```bash
java -version
```

### 2. Instalar Maven
Una vez que tengas Java instalado, puedes proceder con la instalación de Maven. Para verificar que Maven esté instalado correctamente, ejecuta el siguiente comando:

```bash
mvn -version
```

### 3. Configurar el IDE
Para trabajar con este proyecto, puedes usar cualquier IDE que soporte Java, como Visual Studio Code, IntelliJ IDEA, Eclipse, etc. Si estás usando Visual Studio Code, asegúrate de instalar las siguientes extensiones:

- Java Extension Pack (de Microsoft)
- Maven for Java

## Estructura del proyecto

```plaintext
peihaosun/
├── .github/
│   └── workflows/
│       └── ci.yml
├── .vscode/
│   └── settings.json
├── logs/
│   └── application.log
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── uem/
│   │   │           ├── control/
│   │   │           │   └── OrderController.java
│   │   │           ├── model/
│   │   │           │   ├── Article.java
│   │   │           │   ├── Calculator.java
│   │   │           │   ├── ExchangeRateService.java
│   │   │           │   ├── Order.java
│   │   │           │   ├── OrderRepository.java
│   │   │           │   └── Searcher.java
│   │   │           ├── view/
│   │   │           │   ├── EditOrderDialog.java
│   │   │           │   ├── NewOrderDialog.java
│   │   │           │   └── OrderView.java
│   │   │           └── Main.java
│   │   └── resources/
│   │       ├── logback.xml
│   │       ├── orders.json
│   │       └── pedido.png
│   └── test/
│       └── java/
│           ├── ArticleTest.java
│           ├── CalculatorTest.java
│           ├── OrderTest.java
│           └── SearcherTestCase.java
├── target/
│   ├── classes/
│   └── test-classes/
├── .gitignore
├── pom.xml
└── README.md
```

## Compilación y ejecución

Para compilar y ejecutar el proyecto, sigue estos pasos:

Abre una terminal en la raíz del proyecto.

Ejecuta el siguiente comando para compilar y empaquetar el proyecto:
```bash
mvn clean package
```
Para ejecutar la aplicación, usa el siguiente comando:
```bash
mvn exec:java
```

## Soluciones Implementadas e Innovaciones Técnicas

En esta sección se documenta el desarrollo y la arquitectura de las funcionalidades implementadas en el sistema de gestión de pedidos.

### 1. Interfaz Gráfica y Gestión de Recursos (`OrderView`)
Para mejorar la experiencia de usuario se estructuró la ventana principal (`JFrame`) maximizada a pantalla completa utilizando `BorderLayout` y paneles diferenciados:
* **Carga de Recursos en Maven:** Se utilizó `getClass().getResource("/pedido.png")` apuntando a la raíz del *classpath* (`src/main/resources`) para asignar el icono corporativo mediante `setIconImage(imageIcon.getImage())`, garantizando su portabilidad al empaquetar el `.jar`.
* **Panel Lateral de IDs:** Se integró una vista lateral permanente (`Pedidos disponibles`) que lista en tiempo real todos los identificadores de pedidos existentes en memoria, permitiendo al usuario conocer al instante qué pedidos puede consultar.

### 2. Consumo de API y Expresiones Regulares (`ExchangeRateService`)
Se integró la consulta en vivo de la divisa EUR/USD para permitir la visualización de los pedidos en dólares estadounidenses.
* **Cliente HTTP Nativo:** Se emplearon las clases modernas `HttpClient`, `HttpRequest` y `HttpResponse` para realizar peticiones `GET` síncronas a la API pública de *Frankfurter* (`/v1/latest?base=EUR&symbols=USD`), verificando el código de estado HTTP `200`.
* **Extracción con Regex (`Pattern` y `Matcher`):** Se implementó una expresión regular (`"USD"\s*:\s*([0-9]+(?:\.[0-9]+)?)`) que localiza y captura con precisión el valor numérico decimal dentro de la respuesta JSON.
* **Tolerancia a Fallos:** Mediante un bloque `try-catch` y validaciones de estado, el servicio captura posibles caídas de red y devuelve un valor seguro por defecto (`1.0`).

### 3. Sincronización Reactiva en Patrón MVC (`OrderController`)
Para permitir al usuario alternar entre Euros (`EUR (€)`) y Dólares (`USD ($)`) mediante un `JComboBox` sin penalizar el rendimiento:
* **Caché en Memoria:** La consulta a internet se realiza **únicamente al pulsar el botón "Search"**. El tipo de cambio obtenido se almacena en el atributo de clase `euroDolarChange` junto con el pedido recuperado (`orderEncontrada`).
* **Cambio Instantáneo:** Al interactuar con el menú desplegable, su *ActionListener* invoca el método local `actualizarPantalla()`, reutilizando los datos en memoria para recalcular los importes sin latencias de red.

### 4. Persistencia Real en JSON y Operaciones CRUD (`OrderRepository`)
Dado que los recursos empaquetados dentro de un archivo `.jar` son de solo lectura, se diseñó una capa de persistencia externa:
* **Inicialización Automática:** Al arrancar, `OrderRepository` verifica si existe un archivo `orders.json` externo en el directorio de ejecución. Si no existe, copia la plantilla inicial desde `/orders.json` mediante `Files.copy()`.
* **Serialización Segura (`transient`):** Se marcaron las instancias auxiliares de `Calculator` como `transient` en `Order` y `Article` (con inicialización perezosa `getCalc()`), evitando errores de serialización y `NullPointerException` al reconstruir objetos con **Gson**.
* **Creación con ID Único (`NewOrderDialog`):** Formulario modal que permite añadir múltiples artículos a un pedido nuevo, validando previamente con `Searcher` que el ID introducido no exista ya en el sistema antes de sobrescribir el JSON.
* **Borrado y Edición Selectiva (`EditOrderDialog`):** Permite eliminar pedidos tras confirmar mediante `JOptionPane`, así como editar exclusivamente las cantidades y descuentos de los artículos de un pedido existente, persistiendo cada cambio al instante en disco.

## Contribución

Si deseas contribuir a este proyecto, por favor sigue estos pasos:
- Haz un fork del repositorio.
- Crea una nueva rama (git checkout -b feature-nueva-funcionalidad).
- Realiza tus cambios y haz commit (git commit -am 'Agregué nueva funcionalidad').
- Empuja los cambios a tu fork (git push origin feature-nueva-funcionalidad).
- Crea un pull request.

## Licencia

Este proyecto está bajo la Licencia MIT - consulta el archivo LICENSE para más detalles.
