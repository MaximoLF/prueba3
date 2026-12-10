# Sistema de Gestión de Arriendo de Bicicletas

Aplicación de escritorio desarrollada en **Java 17+ / JavaFX** bajo arquitectura **MVC + Repository + DAO**, conectada a **Oracle Database** mediante JDBC para la administración de inventario y tarifas de arriendo de bicicletas.

---

## 1. Contexto de Negocio
El sistema resuelve el control operativo de una empresa de arriendo de bicicletas, permitiendo registrar, consultar, actualizar, filtrar y dar de baja unidades de distintas categorías:
- **Bicicletas de Montaña (`BicicletaMontana`)**: Cross Country, Enduro o Downhill, con control de suspensión.
- **Bicicletas de Ruta (`BicicletaRuta`)**: Ruta, Gravel o Urbana, con indicador de asistencia eléctrica.
- **Bicicletas Eléctricas (`BicicletaElectrica`)**: Motor Central o Trasero, autonomía en kilómetros, capacidad de batería en Wh y control de cargador.

Adicionalmente, el modelo calcula automáticamente la tarifa semanal aplicando un **10% de descuento** cuando la bicicleta es usada.

---

## 2. Arquitectura del Proyecto
```text
src/main/java/com/duoc/arriendobicicletas/
├── controller/   # Controlador JavaFX (eventos UI, validaciones visuales, filtros)
├── dao/          # Interfaz DAO, implementación JDBC y excepciones personalizadas
├── database/     # Gestión de conexión JDBC y scripts DDL para Oracle DB
├── model/        # Jerarquía POO: clase abstracta Bicicleta y subclases concretas
├── repository/   # Capa de abstracción entre controlador y acceso a datos
├── BicicletasApplication.java
└── Launcher.java