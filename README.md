# Refaccionaria

Aplicación de escritorio para el punto de venta de una refaccionaria: registro y autenticación de usuarios, productos, proveedores, inventario por ubicación y ventas. Está construida con **JavaFX** para la interfaz y **Hibernate/JPA sobre SQLite** para la persistencia.

> Proyecto en desarrollo activo: la pantalla de bienvenida y el registro/login ya están conectados a la base de datos; el resto de las vistas del punto de venta están pendientes.

## Tecnologías

| Tecnología | Versión | Uso |
| --- | --- | --- |
| Java | 25 | Lenguaje y plataforma (módulo JPMS `com.poo.refaccionaria`) |
| JavaFX | 21.0.3 | Interfaz de usuario declarada en FXML |
| Hibernate ORM | 7.4.17.Final | Mapeo JPA y acceso a datos |
| SQLite JDBC (Xerial) | 3.53.4.0 | Motor de base de datos embebido |
| Maven | 3.9+ | Gestión de dependencias y ejecución |
| JUnit 5 | 5.11.0 | Pruebas unitarias/de integración |

## Requisitos previos

- JDK 25 (el `pom.xml` usa `maven.compiler.release=25`).
- Maven 3.9 o superior.
- No se necesita instalar SQLite por separado: el driver JDBC incluye los binarios nativos.

## Puesta en marcha

```bash
git clone <url-del-repositorio>
cd refaccionaria

# Ejecutar las pruebas (también crea el esquema en refaccionaria.db)
mvn test

# Iniciar la aplicación de escritorio
mvn javafx:run
```

La ventana se abre maximizada con la pantalla principal (`main-view.fxml`); el botón **Iniciar** navega a la vista de login (`login.fxml`).

Para compilar sin ejecutar:

```bash
mvn compile
```

## Configuración de la base de datos

La configuración está en `src/main/resources/hibernate.properties`:

```properties
hibernate.connection.url=jdbc:sqlite:refaccionaria.db
hibernate.connection.driver_class=org.sqlite.JDBC
hibernate.dialect=org.hibernate.community.dialect.SQLiteDialect
hibernate.hbm2ddl.auto=create
```

El archivo `refaccionaria.db` se crea en la raíz del proyecto y está excluido del control de versiones.

> **Precaución:** `hibernate.hbm2ddl.auto=create` recrea el esquema cada vez que se inicia la aplicación o las pruebas, por lo que **se pierden los datos existentes**. Para conservarlos, cambiar el valor a `update` (o `validate` cuando el esquema ya sea estable).

## Estructura del proyecto

```text
src/main/java/com/poo/refaccionaria/
├── App.java                    # Punto de entrada JavaFX; configura vistas y servicios
├── config/ConfigProvider.java  # Construcción centralizada del SessionFactory de Hibernate
├── controllers/                # LoginController, MainViewController, Navigator, ViewRegistry
├── models/                     # Entidades JPA y claves compuestas (models/id)
└── services/                   # LoginService, UserService
src/main/resources/
├── hibernate.properties        # Conexión y comportamiento de Hibernate
└── com/poo/refaccionaria/view/ # FXML y CSS de la interfaz
src/test/java/                  # Pruebas con JUnit 5
```

## Arquitectura

- **`App`** crea el `SessionFactory`, registra los controladores y carga la primera vista. Implementa `stop()` para cerrar Hibernate al salir.
- **`ConfigProvider`** aísla la configuración de Hibernate del resto de la aplicación y expone el `SessionFactory`.
- **`ViewRegistry` + `Navigator`** permiten registrar proveedores de controladores (inyección de dependencias para FXML) y cambiar la escena con `navigator.goTo(node, rutaFxml)`.
- **`services`** contiene la lógica de negocio: `LoginService.login(...)` valida credenciales y `LoginService.register(...)` crea usuarios si el correo no existe.
- **`models`** define el esquema con anotaciones JPA. Las entidades con clave primaria compuesta usan `@IdClass` (`ProductId`, `ProductInventoryId`, `SalesProductsId`).

### Entidades

| Entidad | Tabla | Descripción |
| --- | --- | --- |
| `UserModel` | `users` | Usuarios (id UUID, nombre, apellido, correo, contraseña) |
| `AdminModel` | `admin` | Rol de administrador asociado 1:1 a un usuario |
| `ProviderModel` | `provider` | Proveedores de refacciones |
| `ProductModel` | `products` | Productos con precio y proveedor (clave: producto + proveedor) |
| `LocationModel` | `location` | Sucursales/almacenes |
| `ProductInventoryModel` | `product_inventory` | Existencias de un producto en una ubicación |
| `SalesModel` | `sales` | Ventas con fecha y ubicación |
| `SalesProductsModel` | `sales_products` | Detalle de productos por venta y cantidad |

## Pruebas

```bash
mvn test
```

Incluye `LoginServiceTest`, que registra un usuario, verifica que sus credenciales sean correctas y rechaza una contraseña inválida, además de una prueba básica de `AppTest`.

## Estado y trabajo pendiente

- Vista de login funcional: actualmente `LoginController` solo recibe sus dependencias; faltan los campos y eventos FXML para iniciar sesión y registrarse.
- `UserService` y `home.fxml` son plantillas sin funcionalidad.
- Faltan las pantallas de productos, proveedores, inventario, ventas y administración.
- Las contraseñas se almacenan en texto plano (aún no se aplica hashing).
- `ConfigProvider.getConfigProvider()` devuelve una instancia nueva en cada llamada; conviene convertirlo en singleton real para que `App.stop()` cierre la misma `SessionFactory` que abrió.
- Hibernate usa su pool de conexiones integrado, recomendado solo para desarrollo.
