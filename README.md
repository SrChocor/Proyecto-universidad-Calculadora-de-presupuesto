# Cartera del Cangrejo

Aplicación de escritorio en **Java Swing** para la gestión de presupuesto personal diario, con almacenamiento persistente en **SQLite**. Permite registrar gastos por categoría, definir presupuestos y visualizar en tiempo real cuánto puede gastarse cada día.

> Proyecto final de la asignatura **Programación Orientada a Objetos (POO E-193)**.

---

## Tabla de contenido

- [Características](#características)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Base de datos](#base-de-datos)
- [Cómo ejecutar](#cómo-ejecutar)
- [Cómo generar el ejecutable](#cómo-generar-el-ejecutable)
- [Usuarios de ejemplo](#usuarios-de-ejemplo)
- [Operaciones CRUD](#operaciones-crud)
- [Pilares de la POO](#pilares-de-la-poo)
- [Autor](#autor)

---

## Características

- **Sesión por usuario**: cada usuario tiene sus propias categorías, gastos y resumen, totalmente independientes.
- **Registro de gastos** categorizados (valor, fecha, lugar, descripción).
- **Resumen en tiempo real**: saldo actual, presupuesto disponible por día, porcentaje restante y alertas visuales cuando el presupuesto es crítico.
- **Categorías personalizables**: 4 por defecto (Comida, Transporte, Ocio, Salud) y hasta 4 personalizadas (máximo 8 en total).
- **Barras de progreso de color propio** por categoría, con el porcentaje siempre legible (componente `BarraCategoriaUI` personalizado).
- **Edición**: renombrar categorías y modificar sus presupuestos.
- **Importación de extractos bancarios** en `.xlsx` y `.csv`, con previsualización y mapeo de columnas.
- **Cerrar sesión** y volver al login.
- Ventanas centradas y de tamaño fijo.

---

## Tecnologías

| Componente | Detalle |
|---|---|
| Lenguaje | Java (JDK 17+) |
| Interfaz | Java Swing |
| Base de datos | SQLite |
| Driver JDBC | `sqlite-jdbc-3.51.0.0.jar` |
| IDE | Apache NetBeans (proyecto Ant) |
| Control de versiones | Git / GitHub |

> La lectura de archivos `.xlsx`/`.csv` se implementó sin dependencias externas (un `.xlsx` se procesa como un ZIP de XML).

---

## Arquitectura

El proyecto sigue una **arquitectura en capas** (estilo MVC). Cada capa solo se comunica con la contigua: la vista nunca ejecuta SQL directamente.

```
VISTA (Swing)  -->  CONTROLADOR (lógica)  -->  DAO (SQL)  -->  Base de datos (SQLite)
                          |
                       MODELO (POJOs)
```

- **Modelo**: objetos de datos (POJOs).
- **DAO** (*Data Access Object*): única capa que escribe SQL.
- **Controlador**: lógica de negocio y cálculos, sin nada de interfaz.
- **Vista**: interfaz gráfica con Swing.
- **Util**: utilidades auxiliares.

---

## Estructura del proyecto

```
src/
├── model/                     # Capa de datos (POJOs)
│   ├── Usuario.java           # id, nombre, password
│   ├── Categoria.java         # nombre, color, presupuesto + getColor()
│   └── Gasto.java             # valor, fecha, lugar, descripción, categoría
│
├── dao/                       # Acceso a base de datos (SQL)
│   ├── ConexionDB.java        # Conexión y creación de tablas
│   ├── UsuarioDAO.java        # Login, crear usuario, categorías por defecto
│   ├── CategoriaDAO.java      # CRUD de categorías
│   └── GastoDAO.java          # CRUD de gastos + sumas por mes/categoría
│
├── controller/                # Lógica de negocio
│   ├── LoginController.java   # Validación de login y registro
│   └── HomeController.java    # Cálculos de saldo, disponible diario y %
│
├── util/
│   └── LectorArchivos.java    # Lector de .xlsx y .csv sin dependencias
│
└── view/                      # Interfaz gráfica (Swing)
    ├── login.java             # Pantalla de inicio de sesión
    ├── home_app.java          # Ventana principal (pestañas y lógica de UI)
    ├── PanelRound.java        # JPanel con esquinas redondeadas (herencia)
    ├── BarraCategoriaUI.java  # Barra de progreso con color por categoría
    └── ImportarGastosDialog.java  # Ventana de importación de extractos
```

---

## Base de datos

Archivo: `cartera_cangrejo.db` (se crea automáticamente al primer arranque).

```sql
usuarios(  id, nombre (único, sin distinción may/min), password )

categorias( id, nombre, color_hex, presupuesto_planeado, usuario_id -> usuarios )

gastos(    id, valor, fecha, lugar, descripcion,
           categoria_id -> categorias, usuario_id -> usuarios )
```

Relación: `Usuario (1) --< (N) Categoria --< (N) Gasto`, con `ON DELETE CASCADE`.

### Archivos de base de datos en el repositorio

| Archivo | Para qué sirve |
|---|---|
| `cartera_cangrejo.db` | Base de datos ya lista con los usuarios de ejemplo. Si se abre con la app, se entra directo con Ana/Carlos/Sofia. |
| `cartera_cangrejo.sql` | Script con la estructura (`CREATE TABLE`) y los datos de ejemplo, por si se quiere recrear la base desde cero. |

### ¿Es necesario ejecutar el script?

No es obligatorio. **La base de datos se crea automáticamente al iniciar la aplicación.** Al arrancar, `ConexionDB.inicializar()` ejecuta `CREATE TABLE IF NOT EXISTS` y genera `cartera_cangrejo.db` con sus tablas si no existe. Es decir, la app funciona sin tocar el script: basta ejecutarla y crear un usuario desde el login.

El script `cartera_cangrejo.sql` es opcional y está pensado para quien quiera partir de los datos de ejemplo (los usuarios Ana, Carlos y Sofia con sus gastos) o revisar la estructura de la base de datos en SQL.

### Cómo usar `cartera_cangrejo.sql`

**Opción A — Por línea de comandos** (recrea la base con los datos de ejemplo):
```bash
sqlite3 cartera_cangrejo.db < cartera_cangrejo.sql
```
El script incluye `DROP TABLE IF EXISTS`, por lo que reemplaza el contenido por los datos de ejemplo. Debe ejecutarse solo si se desea empezar con esos datos.

**Opción B — Con DB Browser for SQLite** (interfaz gráfica):
1. Abrir *DB Browser for SQLite*.
2. Menú **Archivo -> Ejecutar SQL** (o pestaña *Execute SQL*).
3. Pegar el contenido de `cartera_cangrejo.sql` y pulsar **Ejecutar**.
4. **Archivo -> Guardar (Write Changes)**.

Una vez cargado, iniciar sesión con cualquiera de los [usuarios de ejemplo](#usuarios-de-ejemplo) (contraseña `1234`).

---

## Cómo ejecutar

### Desde NetBeans (recomendado)
1. Abrir el proyecto en Apache NetBeans.
2. Verificar que la librería `sqlite-jdbc-3.51.0.0.jar` esté en el classpath.
3. Ejecutar con **F6** (clase principal: `view.login`).

### Desde línea de comandos
```bash
# Compilar
javac -cp "ruta/sqlite-jdbc-3.51.0.0.jar" -d build/classes src/**/*.java

# Ejecutar
java -cp "build/classes:ruta/sqlite-jdbc-3.51.0.0.jar" view.login
```

---

## Cómo generar el ejecutable

### JAR (requiere Java instalado)
En NetBeans: **clic derecho en el proyecto -> Clean and Build**. Genera:
```
dist/Final_Project_POO.jar   +   dist/lib/   (dependencias)
```
Ejecutar: `java -jar Final_Project_POO.jar`

### Ejecutable portable (no requiere Java)
Con `jpackage` (incluido en el JDK):
```bash
jpackage --type app-image --name CarteraCangrejo --input dist \
  --main-jar Final_Project_POO.jar --main-class view.login --dest instalador
```

---

## Usuarios de ejemplo

La base de datos incluye datos de prueba. Todos usan la contraseña `1234`:

| Usuario | Categorías extra | Transacciones |
|---|---|---|
| Ana | Zapatos | 16 |
| Carlos | Alcohol, Impresiones | 16 |
| Sofia | Mascotas, Suscripciones, Gimnasio, Regalos | 18 |

---

## Operaciones CRUD

| Entidad | Create | Read | Update | Delete |
|---|:---:|:---:|:---:|:---:|
| Gasto | Sí | Sí | Sí | Sí (en DAO) |
| Categoría | Sí | Sí | Sí | No |
| Usuario | Sí | Sí | No | No |

Cada entidad tiene su propio DAO independiente (no comparten una clase base de CRUD); lo que comparten es la conexión `ConexionDB` y las relaciones por claves foráneas.

---

## Pilares de la POO

- **Encapsulamiento**: modelos con atributos `private` y getters/setters.
- **Herencia**: `PanelRound extends JPanel`, `BarraCategoriaUI extends BasicProgressBarUI` y las ventanas `extends JFrame`.
- **Polimorfismo**: sobrescritura de `paintComponent` y `paintDeterminate`; Swing invoca la versión personalizada.

---

## Autor

**Julian Andres Duarte Vargas**
Correo: Julianandresduarte@uts.edu.co
Institución: Unidades Tecnológicas de Santander (UTS)

Repositorio: https://github.com/SrChocor/Proyecto-universidad-Calculadora-de-presupuesto
