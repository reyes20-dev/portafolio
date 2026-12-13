# AgroControl — versión Java (POO)

Implementación en **Java 17** del prototipo funcional de gestión de pedidos e inventario para **Agroinsumos del Llano S.A.S.** (Cabuyaro, Meta). Transcribe al paradigma orientado a objetos el prototipo web de la Actividad 4, con los mismos módulos, perfiles y reglas de negocio.

Proyecto de Software — Corporación Universitaria Iberoamericana
Estudiante: David Julián Reyes Cruz · Profesora: Ana Mosquera · 2026

## Ejecución rápida

Requisito: Java 17 o superior (OpenJDK o Oracle JDK).

```bash
java -jar AgroControl.jar
```

En Windows también se puede abrir con doble clic sobre `AgroControl.jar`.

## Compilar desde el código

Con Maven:

```bash
mvn clean package        # compila, ejecuta las pruebas y genera target/AgroControl.jar
java -jar target/AgroControl.jar
```

Sin Maven (solo JDK):

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out co.agroinsumos.agrocontrol.vista.AgroControlApp
```

También se puede abrir la carpeta como proyecto Maven en IntelliJ IDEA, NetBeans, Eclipse o VS Code.

## Usuarios de prueba

| Usuario  | Contraseña | Perfil        |
|----------|------------|---------------|
| admin    | admin123   | Administrador |
| vendedor | vend123    | Vendedor      |
| bodega   | bod123     | Bodeguero     |

## Arquitectura

```
src/main/java/co/agroinsumos/agrocontrol/
├── modelo/     Entidades del dominio (Producto, Cliente, Pedido, Movimiento...) y enumeraciones
├── datos/      BaseDatos, interfaz Persistencia y su implementación en archivo; datos de demostración
├── servicio/   Reglas de negocio (inventario, pedidos, productos, clientes, reportes) y fachada Sistema
└── vista/      Interfaz gráfica Swing: ventana, paneles por módulo y diálogos
src/test/java/  25 pruebas unitarias (JUnit 4) de las reglas de negocio
```

Los datos se guardan en `agrocontrol.dat`, en la carpeta personal del usuario. El administrador puede usar **Restablecer datos demo** para volver al estado inicial.

## Tecnologías

Java 17 (Swing, incluido en el JDK) y JUnit 4. Sin dependencias de ejecución ni licencias, en línea con la restricción de licenciamiento libre del proyecto.
