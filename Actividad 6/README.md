# Actividad 6: Interfaz gráfica y archivos de texto (CRUD)

- **Universidad:** Universidad Nacional de Colombia Sede Medellín
- **Asignatura:** Programación Orientada a Objetos, semestre 2026-2S
- **Estudiante:** Andrés David Galeano Quintero
- **Docente:** Walter Hugo Arboleda Mazo
- **Material guía:** [File Handling in Java with CRUD operations](https://www.geeksforgeeks.org/file-handling-in-java-with-crud-operations/)

## Descripción

Agenda de contactos con interfaz gráfica en Java Swing. Cada contacto tiene un nombre y un número de teléfono, y se guarda en el archivo de texto `contactos.txt`. El formulario tiene los botones **Create**, **Read**, **Update** y **Delete**, y una tabla que muestra el contenido del archivo.

Como en el material guía, el archivo se maneja con `RandomAccessFile`. Cada línea tiene el formato `nombre!número`, y para actualizar o eliminar se usa un archivo temporal `temp.txt`.

## Funcionalidades

| Botón | Qué hace |
| --- | --- |
| Create | Valida el nombre y el número. Si ninguno de los dos está repetido, agrega la línea al final de `contactos.txt`. |
| Read | Con el nombre vacío, lee todo el archivo y lo muestra en la tabla. Con un nombre escrito, busca ese contacto y lo selecciona. |
| Update | Cambia el número del contacto que tiene ese nombre. Copia el archivo a `temp.txt` con el cambio, lo devuelve a `contactos.txt` y borra el temporal. |
| Delete | Pide confirmación y quita la línea del contacto, también a través de `temp.txt`. |
| Limpiar | Vacía el formulario y quita la selección de la tabla. |

Al hacer clic en una fila de la tabla, sus datos pasan al formulario.

Validaciones:

- El nombre es obligatorio, solo admite letras y espacios y tiene máximo 40 caracteres.
- El número es obligatorio, tiene entre 7 y 10 dígitos y no empieza por 0.
- No se permiten dos contactos con el mismo nombre (sin importar mayúsculas) ni con el mismo número.
- Cada error se muestra en un cuadro de diálogo con su causa.

## Formato del archivo

`contactos.txt` está en UTF-8, con un contacto por línea:

```
Ana María Restrepo!3001234567
Juan Pérez!3201112233
Sofía López!3157654321
```

## Estructura del código

Todo el código está en [`Actividad6.java`](Actividad6.java):

| Clase | Responsabilidad |
| --- | --- |
| `Actividad6` | Método `main`: crea el archivo de contactos y abre la ventana. |
| `VentanaPrincipal` | `JFrame` con el formulario, los botones CRUD y la tabla (`JTable`). Implementa `ActionListener` y `ListSelectionListener`. |
| `ArchivoContactos` | Operaciones CRUD sobre `contactos.txt` con `RandomAccessFile`. |
| `Contacto` | Nombre y número, conversión a la línea `nombre!número` y validación de los datos. |

## Cómo ejecutarlo

Requiere Java 8 o superior. Desde esta carpeta:

```
javac -encoding UTF-8 Actividad6.java
java Actividad6
```

El archivo `contactos.txt` se crea, si no existe, en la carpeta desde la que se ejecuta el programa.

## Interfaz funcionando

| | |
| --- | --- |
| ![Formulario](interfaz%20formulario.png) | ![Create](interfaz%20create.png) |
| Formulario con los datos de un contacto | Create: contacto agregado |
| ![Create repetido](interfaz%20create%20repetido.png) | ![Número inválido](interfaz%20numero%20invalido.png) |
| Create con un nombre repetido | Número con caracteres no válidos |
| ![Read todos](interfaz%20read%20todos.png) | ![Read buscar](interfaz%20read%20buscar.png) |
| Read: lectura de todo el archivo | Read: búsqueda por nombre |
| ![Update](interfaz%20update.png) | ![Update inexistente](interfaz%20update%20inexistente.png) |
| Update: número actualizado | Update de un contacto que no existe |
| ![Delete confirmar](interfaz%20delete%20confirmar.png) | ![Delete](interfaz%20delete.png) |
| Delete: confirmación | Delete: contacto eliminado |
| ![Final](interfaz%20final.png) | |
| Estado final del archivo | |

## Diagramas

### Diagrama de casos de uso

![Diagrama de casos de uso](diagrama%20de%20casos%20de%20uso.png)

### Diagrama de clases

![Diagrama de clases](diagrama%20de%20clases.png)
