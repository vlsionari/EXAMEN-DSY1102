# EXAMEN-DSY1102

# SelloCraft

Aplicación de escritorio para gestionar las solicitudes de fabricación de sellos personalizados de la empresa **SelloCraft**. Proyecto de la Evaluación Final Transversal (EFT) de la asignatura **DSY1102 – Desarrollo Orientado a Objetos**.

## Tabla de contenidos

1. [Descripción general](#1-descripción-general)
2. [Tecnologías utilizadas](#2-tecnologías-utilizadas)
3. [Arquitectura y estructura del proyecto](#3-arquitectura-y-estructura-del-proyecto)
4. [Instalación, configuración y ejecución](#4-instalación-configuración-y-ejecución)
5. [Modelo Entidad-Relación (MER)](#5-modelo-entidad-relación-mer)
6. [Script de creación de la base de datos](#6-script-de-creación-de-la-base-de-datos)
7. [Funcionalidades implementadas](#7-funcionalidades-implementadas)
8. [Reglas de negocio y validaciones](#8-reglas-de-negocio-y-validaciones)
9. [Autores](#9-autores)

---

## 1. Descripción general

SelloCraft recibe solicitudes de sellos de dos tipos y las registra en una base de datos MySQL:

- **Sello manual:** se arma con caracteres sueltos; el material puede ser goma o polímero.
- **Sello automático:** de tamaño pequeño o grande, con tinta negra o de color.

Cada solicitud pertenece a un **comprador** (empresa o persona), tiene un código, una descripción, una cantidad de unidades y un **estado** (Pendiente, En proceso o Finalizada). La aplicación calcula el valor de cada solicitud según su tipo y permite registrar, listar, buscar, editar y eliminar solicitudes desde una interfaz gráfica.

**Variantes asignadas al equipo**

| Variante | Descripción |
|---|---|
| **R3** | Límite de solicitudes activas: máximo **10** sellos manuales y **8** sellos automáticos con estado distinto de *Finalizada*. |
| **I2** | Cada fila de la tabla se muestra con un estilo distinto según el estado de la solicitud. |

## 2. Tecnologías utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Java (JDK) | 21 | Lenguaje de programación |
| JavaFX (controls y fxml) | 21.0.5 | Interfaz gráfica |
| CSS | – | Estilos de la interfaz (paleta otoñal) |
| MySQL | 8.x | Base de datos relacional |
| MySQL Connector/J | 9.1.0 | Conexión JDBC |
| Maven | 3.x | Gestión de dependencias y ejecución |
| Git / GitHub | – | Control de versiones y trabajo en equipo |
| IntelliJ IDEA | – | Entorno de desarrollo |

## 3. Arquitectura y estructura del proyecto

El proyecto separa responsabilidades en capas: la interfaz no habla con la base de datos directamente.

```
Controladores (JavaFX)  ->  Repositorio  ->  DAO (interfaces)  ->  DAO MySQL (JDBC)  ->  MySQL
```

```
EXAMEN-DSY1102/
├── pom.xml
├── README.md
├── sql/
│   ├── script_sellocraft.sql        # Creación de la base de datos y datos de ejemplo
│   └── mer_sellocraft.png           # Diagrama MER
└── src/main/
    ├── java/cl/sellocraft/
    │   ├── App.java                 # Clase principal JavaFX
    │   ├── Lanzador.java            # Arranque alternativo desde IntelliJ
    │   ├── modelos/                 # OrdenSello (abstracta), SelloManual, SelloAutomatico,
    │   │                            # Comprador, EstadoSolicitud, Resumible (interfaz)
    │   ├── dao/                     # CompradorDAO, OrdenSelloDAO y sus implementaciones JDBC
    │   ├── repositorio/             # SelloRepositorio: reglas de negocio (códigos únicos, R3)
    │   ├── persistencia/            # ConexionDB
    │   ├── excepciones/             # PersistenciaException, CodigoDuplicadoException,
    │   │                            # LimiteActivasExcedidoException
    │   └── controladores/           # ControladorPrincipal y ControladorFormulario
    └── resources/
        ├── vistas/                  # VistaPrincipal.fxml y VistaFormulario.fxml
        └── css/sellocraft.css       # Hoja de estilos
```

**Conceptos de POO aplicados:** clase abstracta (`OrdenSello`), herencia (`SelloManual` y `SelloAutomatico`), polimorfismo (`calcularValor()` y `obtenerResumen()`), interfaz (`Resumible`), encapsulamiento con validación en los *setters*, excepciones propias y patrones DAO y Repository.

## 4. Instalación, configuración y ejecución

### 4.1 Requisitos previos

- JDK 21 o superior.
- Maven 3.x (o el Maven integrado de IntelliJ IDEA).
- MySQL Server 8.x en ejecución en `localhost:3306`.
- Git.

### 4.2 Clonar el repositorio

```bash
git clone https://github.com/vlsionari/EXAMEN-DSY1102.git
cd EXAMEN-DSY1102
```

### 4.3 Crear la base de datos

El usuario administrador de MySQL (por ejemplo `root`) debe ejecutar el script:

```bash
mysql -u root -p < sql/script_sellocraft.sql
```

O bien, abrir `sql/script_sellocraft.sql` en MySQL Workbench y ejecutarlo completo. El script crea la base `sellocraft_db`, las cuatro tablas y tres solicitudes de ejemplo.

> El script comienza con `DROP DATABASE IF EXISTS sellocraft_db;`, por lo que **borra la base existente con ese nombre** antes de crearla.

### 4.4 Crear el usuario de la aplicación

La aplicación se conecta con las credenciales definidas en `persistencia/ConexionDB.java`. Cree ese usuario en MySQL:

```sql
CREATE USER IF NOT EXISTS 'admin_sellocraft'@'localhost' IDENTIFIED BY 'duoc2026';
GRANT ALL PRIVILEGES ON sellocraft_db.* TO 'admin_sellocraft'@'localhost';
FLUSH PRIVILEGES;
```

Si desea usar otro usuario, contraseña o puerto, modifique las constantes de `ConexionDB.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/sellocraft_db?allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
private static final String USER = "admin_sellocraft";
private static final String PASSWORD = "duoc2026";
```

### 4.5 Ejecutar la aplicación

**Opción A – Maven (terminal):**

```bash
mvn clean javafx:run
```

**Opción B – IntelliJ IDEA:**

1. Abrir el proyecto como proyecto Maven y esperar a que descargue las dependencias.
2. Ejecutar la clase `cl.sellocraft.Lanzador` (botón verde junto a su método `main`).

## 5. Modelo Entidad-Relación (MER)

![Modelo Entidad-Relación de SelloCraft](sql/mer_sellocraft.png)

Versión en texto del mismo modelo (se visualiza en GitHub):

```mermaid
erDiagram
    COMPRADOR ||--o{ ORDEN_SELLO : "realiza"
    ORDEN_SELLO ||--o| SELLO_MANUAL : "es"
    ORDEN_SELLO ||--o| SELLO_AUTOMATICO : "es"

    COMPRADOR {
        varchar8 codigo_comprador PK "ENT-0001"
        varchar100 nombre
        varchar120 correo UK
    }
    ORDEN_SELLO {
        varchar8 codigo_orden PK "SEL-0001"
        varchar255 descripcion
        int cantidad "1 a 100"
        enum estado "Pendiente, En proceso, Finalizada"
        enum tipo_sello "MANUAL, AUTOMATICO"
        varchar8 codigo_comprador FK
    }
    SELLO_MANUAL {
        varchar8 codigo_orden PK, FK
        int cantidad_caracteres "1 a 500"
        enum material "goma, polímero"
    }
    SELLO_AUTOMATICO {
        varchar8 codigo_orden PK, FK
        enum tamano "pequeño, grande"
        enum tinta "negra, color"
    }
```

**Decisiones de diseño**

- La jerarquía `OrdenSello` -> `SelloManual` / `SelloAutomatico` se modela con una tabla general (`orden_sello`) y una tabla por subtipo cuya clave primaria es también clave foránea de la general. El campo `tipo_sello` indica en cuál buscar.
- Un comprador puede tener muchas solicitudes. No se puede eliminar un comprador que tenga solicitudes (`ON DELETE RESTRICT`).
- Al eliminar una solicitud se elimina automáticamente su fila de detalle (`ON DELETE CASCADE`).
- Los formatos de código (`ENT-0000`, `SEL-0000`) y los rangos de cantidad y caracteres también se validan en la base con `CHECK`.

## 6. Script de creación de la base de datos

Archivo: [`sql/script_sellocraft.sql`](sql/script_sellocraft.sql)

```sql
DROP DATABASE IF EXISTS sellocraft_db;
CREATE DATABASE sellocraft_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE sellocraft_db;

CREATE TABLE comprador (
                           codigo_comprador VARCHAR(8) PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           correo VARCHAR(120) NOT NULL UNIQUE,
                           CONSTRAINT chk_codigo_comprador CHECK (codigo_comprador REGEXP '^ENT-[0-9]{4}$')
    ) ENGINE=InnoDB;

CREATE TABLE orden_sello (
                             codigo_orden VARCHAR(8) PRIMARY KEY,
                             descripcion VARCHAR(255) NOT NULL,
                             cantidad INT NOT NULL,
                             estado ENUM('Pendiente', 'En proceso', 'Finalizada') NOT NULL DEFAULT 'Pendiente',
                             tipo_sello ENUM('MANUAL', 'AUTOMATICO') NOT NULL,
                             codigo_comprador VARCHAR(8) NOT NULL,
                             CONSTRAINT chk_codigo_orden CHECK (codigo_orden REGEXP '^SEL-[0-9]{4}$'),
    CONSTRAINT chk_cantidad CHECK (cantidad BETWEEN 1 AND 100),
    CONSTRAINT fk_orden_comprador FOREIGN KEY (codigo_comprador)
        REFERENCES comprador(codigo_comprador)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE sello_manual (
                              codigo_orden VARCHAR(8) PRIMARY KEY,
                              cantidad_caracteres INT NOT NULL,
                              material ENUM('goma', 'polímero') NOT NULL,
                              CONSTRAINT chk_caracteres CHECK (cantidad_caracteres BETWEEN 1 AND 500),
                              CONSTRAINT fk_manual_orden FOREIGN KEY (codigo_orden)
                                  REFERENCES orden_sello(codigo_orden)
                                  ON UPDATE CASCADE
                                  ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE sello_automatico (
                                  codigo_orden VARCHAR(8) PRIMARY KEY,
                                  tamano ENUM('pequeño', 'grande') NOT NULL,
                                  tinta ENUM('negra', 'color') NOT NULL,
                                  CONSTRAINT fk_automatico_orden FOREIGN KEY (codigo_orden)
                                      REFERENCES orden_sello(codigo_orden)
                                      ON UPDATE CASCADE
                                      ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO comprador (codigo_comprador, nombre, correo) VALUES
                                                             ('ENT-0001', 'Estudio Jurídico Valdivia Ltda.', 'contacto@estudiovaldivia.cl'),
                                                             ('ENT-0002', 'Clínica Veterinaria Huellas', 'recepcion@vet-huellas.cl'),
                                                             ('ENT-0003', 'Librería y Papelería El Tintero', 'ventas@eltintero.cl');

INSERT INTO orden_sello (codigo_orden, descripcion, cantidad, estado, tipo_sello, codigo_comprador)
VALUES ('SEL-0001', 'Timbre firma abogado titular', 2, 'Pendiente', 'MANUAL', 'ENT-0001');
INSERT INTO sello_manual (codigo_orden, cantidad_caracteres, material)
VALUES ('SEL-0001', 10, 'polímero');

INSERT INTO orden_sello (codigo_orden, descripcion, cantidad, estado, tipo_sello, codigo_comprador)
VALUES ('SEL-0002', 'Timbre logotipo consulta médica', 3, 'En proceso', 'AUTOMATICO', 'ENT-0002');
INSERT INTO sello_automatico (codigo_orden, tamano, tinta)
VALUES ('SEL-0002', 'grande', 'color');

INSERT INTO orden_sello (codigo_orden, descripcion, cantidad, estado, tipo_sello, codigo_comprador)
VALUES ('SEL-0003', 'Timbre pagado y despachado', 5, 'Finalizada', 'MANUAL', 'ENT-0003');
INSERT INTO sello_manual (codigo_orden, cantidad_caracteres, material)
VALUES ('SEL-0003', 8, 'goma');
```

## 7. Funcionalidades implementadas

| Requisito | Funcionalidad |
|---|---|
| **RF1** | **Registrar solicitud** desde un formulario modal: código, descripción, cantidad, comprador y datos específicos del tipo de sello. Se puede elegir un comprador existente o registrar uno nuevo en el mismo formulario. |
| **RF2** | **Listar solicitudes** en una tabla con código, tipo, comprador, estado y valor calculado. |
| **RF3** | **Buscar** por código o por nombre del comprador mediante un campo de texto que filtra la tabla mientras se escribe. |
| **RF4** | **Editar** la solicitud seleccionada, incluido el cambio de estado. El código y el tipo no se pueden modificar. |
| **RF5** | **Eliminar** la solicitud seleccionada, con cuadro de confirmación. |
| **RF6** | **Cálculo del valor** de cada solicitud mediante polimorfismo (ver tarifas abajo). |
| **RF7** | **Interfaz con estilo propio** en CSS con paleta otoñal, cargada desde los archivos FXML. |
| **RF8** | **Persistencia en MySQL** mediante JDBC, con `PreparedStatement`, `try-with-resources` y transacciones con `commit` y `rollback` al guardar una solicitud y su detalle. |
| **R3** | **Límite de solicitudes activas:** al registrar o editar, se rechaza la operación si ya hay 10 sellos manuales o 8 automáticos con estado distinto de *Finalizada*. |
| **I2** | **Color de fila según estado:** mostaza para *Pendiente*, terracota para *En proceso* y oliva para *Finalizada*. |

**Tarifas**

| Tipo | Cálculo |
|---|---|
| Sello manual | cantidad × caracteres × tarifa por carácter (**$50** goma, **$150** polímero) |
| Sello automático | cantidad × (precio por tamaño + recargo de tinta). Pequeño **$2.000**, grande **$3.500**; tinta de color **+$500** |

Ejemplos con los datos de prueba: `SEL-0001` = 2 × 10 × 150 = **$3.000**; `SEL-0002` = 3 × (3.500 + 500) = **$12.000**.

## 8. Reglas de negocio y validaciones

- **Código de solicitud:** formato `SEL-0000`. **Código de comprador:** formato `ENT-0000`. Ambos únicos.
- **Cantidad de unidades:** entre 1 y 100. **Caracteres de un sello manual:** entre 1 y 500.
- **Descripción y nombre del comprador:** no pueden estar vacíos. El correo debe tener formato válido y ser único.
- **Material:** Goma o Polimero. **Tamaño:** pequeño o Grande. **Tinta:** Negra o Color.
- Los errores de datos se informan en el formulario con `IllegalArgumentException`; los códigos repetidos con `CodigoDuplicadoException`; superar el límite R3 con `LimiteActivasExcedidoException`; y los fallos de base de datos con `PersistenciaException`.
- **Cómo se cuenta el límite R3:** solo cuentan las solicitudes con estado *Pendiente* o *En proceso*. Si una solicitud pasa a *Finalizada*, libera un cupo, por lo que pueden existir más de 10 sellos manuales en total siempre que no haya más de 10 activos a la vez.

## 9. Autores

| Integrante | Usuario GitHub |
|---|---|
| Integrante 1 | [@vlsionari](https://github.com/vlsionari) |
| Integrante 2 | [@alolondra](https://github.com/alolondra) |