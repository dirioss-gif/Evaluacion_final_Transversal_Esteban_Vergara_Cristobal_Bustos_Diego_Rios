# Taller de Pintura y Desabolladura — proyecto base EFT DSY1102

Misma lógica de HojaViva (clase abstracta, DAO interfaz + Impl, ConexionBD, try-with-resources,
`instanceof`, `PropertyValueFactory`, `ObservableList`, validación con `IllegalArgumentException`).

## Negocio
La aplicación abre en una pantalla de inicio con menú (igual que HojaViva):
- **Registrar > Nuevo trabajo**: abre el formulario vacío. CREAR (`guardarTrabajo`) registra y deja el formulario listo para otro trabajo.
- **Administrar > Trabajos**: abre la tabla con búsqueda en vivo y los botones EDITAR y ELIMINAR. EDITAR abre el formulario con los datos
  cargados (botón EDITAR = `modificarTrabajo`, patente y tipo bloqueados).
- **Salir > Cerrar Sesion**.
El cliente no tiene pantalla propia: se registra en el mismo formulario (si el RUT ya existe se usa ese cliente), como permite RF1.

Cada auto que ingresa al taller genera un **trabajo** de tipo Pintura, Desabolladura o Ambos. El trabajo
pertenece a un **cliente** (un cliente puede tener varios trabajos). La **patente** identifica el trabajo.

| Tipo | Datos propios | Precio (ficticio, cámbialo si quieres) |
|---|---|---|
| Pintura (implementa `ConGarantia`) | color, paneles (1-12), garantía extendida | $40.000 + $30.000 por panel; +10% si tiene garantía extendida |
| Desabolladura | abolladuras (1-15), tamaño (Pequeña/Mediana/Grande) | $20.000 + $15.000 por abolladura; +$10.000 Mediana / +$25.000 Grande |
| Ambos (`PinturaDesabolladura`) | color, paneles (1-12), abolladuras (1-15) | $60.000 + $28.000 por panel + $14.000 por abolladura |

Datos comunes: patente (BCDF12 o AB1234, no editable), marca, modelo, año (1980 al actual), estado
(Ingresado → En proceso → Listo → Entregado; se registra en el primero; solo avanza al siguiente y Entregado no se edita ni elimina). Cliente: RUT, nombre, teléfono (9 dígitos).

## Estructura (com.example.tallerpintura)
- `model/`: Trabajo (abstracta), Pintura, Desabolladura, PinturaDesabolladura, Cliente, ConGarantia (interfaz)
- `dao/`: TrabajoDAO, ClienteDAO + sus Impl (SQL con `?`) · `repository/TallerRepository` · `bbdd/`: ConexionBD, PersistenciaException, PruebaConexion
- `controller/`: MainController (menú), TrabajosController (tabla/búsqueda/eliminar), TrabajoFormController (formulario)
- `resources/.../view/`: main-view (menú), trabajos-view (tabla) y trabajo-form-view (formulario) · sin archivo CSS: los colores están en el atributo `style` de cada FXML (como en HojaViva) · `scripts/tallerpintura_mysql.sql`

## Requisitos → dónde
C1 herencia/abstracta: Trabajo + 3 hijos · C2 polimorfismo: `calcularPrecio()` · C3 interfaz: `ConGarantia` (Pintura)
C4 uno a muchos: `Trabajo.cliente` / `Cliente.trabajos` · C5 patente: regex en `Trabajo`, `final`, deshabilitada al editar
C6 estado: `Trabajo.ESTADOS` · C7 validaciones: setters del modelo · RF1 formulario en vista secundaria · RF2 tabla
RF3 búsqueda en vivo (`FilteredList`) · RF4 editar · RF5 eliminar con `Alert` · RF6 campos por tipo · RF7 estilos (ahora inline en los FXML; el documento habla de "hoja de estilos propia") · RF8 MySQL

## Elementos que la rúbrica exige y no están en tus códigos (avísame si quieres cambiarlos)
Clase Repository · `FilteredList`/`setPredicate` · `getController()`, `Modality`, `showAndWait()`, `getScene().getWindow()` ·
`String.matches` · `Year.now()` · `ConexionBD.cerrar` (del CRUD).

## Variantes (cuando el docente las sortee)
R1 avance de estado: validar con `getIndiceEstado()` en el Repository · R2/R3 límites: `for` sobre `listarTrabajos()` en el Repository ·
R4 descuento: sobrecarga `calcularPrecio(double)` usando `cliente.cantidadTrabajos()` · I1 tema: cambiar los colores `style` de los FXML (o crear la hoja de estilos) ·
I2 color por estado: `setRowFactory` · I3 filtro por tipo: `ComboBox` + `cumpleBusqueda` · I4 indicadores: dos `Label` en `listarTrabajos()`.

## Pendientes de entrega
[ ] Ficha al docente · [ ] Repo Git + docente colaborador · [ ] 10+ commits de ambos · [ ] MER 3FN coherente con el .sql
[ ] ZIP sin `target/` con `.git` · [ ] Subir ZIP + URL a AVA · [ ] Defensa de 10 min sin leer (EA1, EA2, EA3)

## Ejecutar
1. Iniciar MySQL (XAMPP) y correr `scripts/tallerpintura_mysql.sql`. 2. Ejecutar `PruebaConexion`. 3. `Launcher` o `mvn clean javafx:run`.
Nota: el modelo, DAO y Repository compilan y el modelo fue probado; los controladores/FXML no pude compilarlos aquí (sin JavaFX).

## Ojo con el caso
Como la patente identifica el trabajo, un mismo auto no puede tener dos trabajos a la vez. Si quieren permitirlo
(p. ej. un auto que vuelve), el identificador pasaría a ser un código de orden (OT-0001); díganme y lo cambio.
