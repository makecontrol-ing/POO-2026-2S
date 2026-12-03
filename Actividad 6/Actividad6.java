import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Actividad 6
 */
public class Actividad6 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ArchivoContactos archivo = new ArchivoContactos(new File("contactos.txt"));
                VentanaPrincipal ventana = new VentanaPrincipal(archivo);
                ventana.setVisible(true);
            }
        });
    }
}

@SuppressWarnings("serial")
class VentanaPrincipal extends JFrame implements ActionListener, ListSelectionListener {
    private ArchivoContactos archivo;
    private JTextField campoNombre;
    private JTextField campoNumero;
    private JButton botonCreate;
    private JButton botonRead;
    private JButton botonUpdate;
    private JButton botonDelete;
    private JButton botonLimpiar;
    private DefaultTableModel modelo;
    private JTable tablaContactos;
    private JLabel estado;

    public VentanaPrincipal(ArchivoContactos archivo) {
        this.archivo = archivo;
        inicio();
        setTitle("Agenda de contactos");
        setSize(560, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        try {
            cargarTabla();
        } catch (IOException e) {
            estado.setText("No se pudo leer el archivo " + archivo.getNombre() + ": " + e.getMessage());
        }
    }

    private void inicio() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Datos del contacto"));
        campoNombre = new JTextField(24);
        campoNumero = new JTextField(24);
        agregarFila(formulario, 0, "Nombre:", campoNombre);
        agregarFila(formulario, 1, "Número:", campoNumero);

        JPanel botones = new JPanel(new GridLayout(1, 5, 8, 0));
        botonCreate = crearBoton(botones, "Create");
        botonRead = crearBoton(botones, "Read");
        botonUpdate = crearBoton(botones, "Update");
        botonDelete = crearBoton(botones, "Delete");
        botonLimpiar = crearBoton(botones, "Limpiar");

        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        norte.add(formulario, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);

        modelo = new DefaultTableModel(new Object[] {"#", "Nombre", "Número"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaContactos = new JTable(modelo);
        tablaContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaContactos.getSelectionModel().addListSelectionListener(this);
        tablaContactos.getColumnModel().getColumn(0).setMaxWidth(40);
        JScrollPane panelTabla = new JScrollPane(tablaContactos);
        panelTabla.setBorder(BorderFactory.createTitledBorder("Contactos guardados en " + archivo.getNombre()));
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        centro.add(panelTabla, BorderLayout.CENTER);

        estado = new JLabel(" ");
        estado.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 14));

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout(0, 8));
        contenedor.add(norte, BorderLayout.NORTH);
        contenedor.add(centro, BorderLayout.CENTER);
        contenedor.add(estado, BorderLayout.SOUTH);
    }

    private void agregarFila(JPanel panel, int fila, String texto, JComponent componente) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridy = fila;
        restricciones.insets = new Insets(4, 8, 4, 8);
        restricciones.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(texto), restricciones);
        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        panel.add(componente, restricciones);
    }

    private JButton crearBoton(JPanel panel, String texto) {
        JButton boton = new JButton(texto);
        boton.addActionListener(this);
        panel.add(boton);
        return boton;
    }

    public void actionPerformed(ActionEvent evento) {
        Object origen = evento.getSource();
        if (origen == botonLimpiar) {
            limpiar();
            return;
        }
        String operacion = ((JButton) origen).getText();
        try {
            if (origen == botonCreate) {
                crear();
            } else if (origen == botonRead) {
                leer();
            } else if (origen == botonUpdate) {
                actualizar();
            } else if (origen == botonDelete) {
                eliminar();
            }
        } catch (IllegalArgumentException e) {
            mostrarError(operacion, e.getMessage());
        } catch (IOException e) {
            mostrarError(operacion, "No se pudo usar el archivo " + archivo.getNombre() + ".\n" + e.getMessage());
        }
    }

    private void crear() throws IOException {
        Contacto contacto = new Contacto(Contacto.validarNombre(campoNombre.getText()),
                Contacto.validarNumero(campoNumero.getText()));
        archivo.crear(contacto);
        cargarTabla();
        seleccionar(contacto.getNombre());
        mostrarMensaje("Create", "Contacto agregado al archivo:\n" + contacto);
    }

    private void leer() throws IOException {
        String nombre = campoNombre.getText().trim();
        int cantidad = cargarTabla();
        if (nombre.isEmpty()) {
            mostrarMensaje("Read", "Contactos leídos del archivo " + archivo.getNombre() + ": " + cantidad);
            return;
        }
        Contacto contacto = archivo.buscar(nombre);
        if (contacto == null) {
            throw new IllegalArgumentException("No existe un contacto con el nombre " + nombre + ".");
        }
        seleccionar(contacto.getNombre());
        mostrarMensaje("Read", "Contacto encontrado:\n" + contacto);
    }

    private void actualizar() throws IOException {
        String nombre = Contacto.validarNombre(campoNombre.getText());
        long numero = Contacto.validarNumero(campoNumero.getText());
        archivo.actualizar(nombre, numero);
        cargarTabla();
        seleccionar(nombre);
        mostrarMensaje("Update", "Contacto actualizado:\n" + archivo.buscar(nombre));
    }

    private void eliminar() throws IOException {
        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Escriba o seleccione el nombre del contacto que desea eliminar.");
        }
        Contacto contacto = archivo.buscar(nombre);
        if (contacto == null) {
            throw new IllegalArgumentException("No existe un contacto con el nombre " + nombre + ".");
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea eliminar a " + contacto + "?", "Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            archivo.eliminar(contacto.getNombre());
            cargarTabla();
            limpiar();
            mostrarMensaje("Delete", "Contacto eliminado del archivo:\n" + contacto);
        }
    }

    private int cargarTabla() throws IOException {
        List<Contacto> contactos = archivo.leer();
        modelo.setRowCount(0);
        for (int i = 0; i < contactos.size(); i++) {
            Contacto contacto = contactos.get(i);
            modelo.addRow(new Object[] {i + 1, contacto.getNombre(), contacto.getNumero()});
        }
        estado.setText("Contactos en el archivo " + archivo.getNombre() + ": " + contactos.size());
        return contactos.size();
    }

    private void seleccionar(String nombre) {
        for (int fila = 0; fila < modelo.getRowCount(); fila++) {
            if (nombre.equalsIgnoreCase(String.valueOf(modelo.getValueAt(fila, 1)))) {
                tablaContactos.setRowSelectionInterval(fila, fila);
                tablaContactos.scrollRectToVisible(tablaContactos.getCellRect(fila, 0, true));
                return;
            }
        }
    }

    private void limpiar() {
        tablaContactos.clearSelection();
        campoNombre.setText("");
        campoNumero.setText("");
        campoNombre.requestFocusInWindow();
    }

    public void valueChanged(ListSelectionEvent evento) {
        int fila = tablaContactos.getSelectedRow();
        if (!evento.getValueIsAdjusting() && fila >= 0) {
            campoNombre.setText(String.valueOf(modelo.getValueAt(fila, 1)));
            campoNumero.setText(String.valueOf(modelo.getValueAt(fila, 2)));
        }
    }

    private void mostrarMensaje(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String operacion, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error en " + operacion, JOptionPane.ERROR_MESSAGE);
    }
}

class ArchivoContactos {
    private File archivo;
    private File archivoTemporal;

    public ArchivoContactos(File archivo) {
        this.archivo = archivo;
        archivoTemporal = new File(archivo.getAbsoluteFile().getParentFile(), "temp.txt");
    }

    public String getNombre() {
        return archivo.getName();
    }

    public List<Contacto> leer() throws IOException {
        List<Contacto> contactos = new ArrayList<Contacto>();
        RandomAccessFile lector = abrir(archivo);
        try {
            String linea;
            while ((linea = leerLinea(lector)) != null) {
                if (!linea.trim().isEmpty()) {
                    contactos.add(convertir(linea));
                }
            }
        } finally {
            lector.close();
        }
        return contactos;
    }

    public Contacto buscar(String nombre) throws IOException {
        for (Contacto contacto : leer()) {
            if (contacto.getNombre().equalsIgnoreCase(nombre.trim())) {
                return contacto;
            }
        }
        return null;
    }

    public void crear(Contacto nuevo) throws IOException {
        for (Contacto contacto : leer()) {
            if (contacto.getNombre().equalsIgnoreCase(nuevo.getNombre())) {
                throw new IllegalArgumentException("Ya existe un contacto con el nombre " + contacto.getNombre() + ".");
            }
            if (contacto.getNumero() == nuevo.getNumero()) {
                throw new IllegalArgumentException("El número " + nuevo.getNumero() + " ya pertenece a "
                        + contacto.getNombre() + ".");
            }
        }
        RandomAccessFile escritor = abrir(archivo);
        try {
            escritor.seek(escritor.length());
            escribirLinea(escritor, nuevo.convertirLinea());
        } finally {
            escritor.close();
        }
    }

    public void actualizar(String nombre, long numero) throws IOException {
        boolean existe = false;
        for (Contacto contacto : leer()) {
            if (contacto.getNombre().equalsIgnoreCase(nombre)) {
                existe = true;
            } else if (contacto.getNumero() == numero) {
                throw new IllegalArgumentException("El número " + numero + " ya pertenece a " + contacto.getNombre() + ".");
            }
        }
        if (!existe) {
            throw new IllegalArgumentException("No existe un contacto con el nombre " + nombre + ".");
        }
        reescribir(nombre, false, numero);
    }

    public void eliminar(String nombre) throws IOException {
        if (buscar(nombre) == null) {
            throw new IllegalArgumentException("No existe un contacto con el nombre " + nombre + ".");
        }
        reescribir(nombre, true, 0);
    }

    private void reescribir(String nombre, boolean eliminar, long numero) throws IOException {
        RandomAccessFile original = abrir(archivo);
        RandomAccessFile temporal = abrir(archivoTemporal);
        try {
            temporal.setLength(0);
            String linea;
            while ((linea = leerLinea(original)) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                Contacto contacto = convertir(linea);
                if (contacto.getNombre().equalsIgnoreCase(nombre)) {
                    if (eliminar) {
                        continue;
                    }
                    contacto.setNumero(numero);
                }
                escribirLinea(temporal, contacto.convertirLinea());
            }
            original.seek(0);
            temporal.seek(0);
            while ((linea = leerLinea(temporal)) != null) {
                escribirLinea(original, linea);
            }
            original.setLength(temporal.length());
        } finally {
            original.close();
            temporal.close();
            archivoTemporal.delete();
        }
    }

    private static RandomAccessFile abrir(File archivo) throws IOException {
        if (!archivo.exists()) {
            archivo.createNewFile();
        }
        return new RandomAccessFile(archivo, "rw");
    }

    private static String leerLinea(RandomAccessFile archivo) throws IOException {
        String linea = archivo.readLine();
        if (linea == null) {
            return null;
        }
        return new String(linea.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
    }

    private static void escribirLinea(RandomAccessFile archivo, String linea) throws IOException {
        archivo.write((linea + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
    }

    private static Contacto convertir(String linea) throws IOException {
        try {
            return Contacto.desdeLinea(linea);
        } catch (IllegalArgumentException e) {
            throw new IOException("La línea \"" + linea + "\" no tiene el formato nombre" + Contacto.SEPARADOR + "número.");
        }
    }
}

class Contacto {
    public static final String SEPARADOR = "!";
    private String nombre;
    private long numero;

    public Contacto(String nombre, long numero) {
        this.nombre = nombre;
        this.numero = numero;
    }

    public String getNombre() {
        return nombre;
    }

    public long getNumero() {
        return numero;
    }

    public void setNumero(long numero) {
        this.numero = numero;
    }

    public String convertirLinea() {
        return nombre + SEPARADOR + numero;
    }

    public static Contacto desdeLinea(String linea) {
        String[] partes = linea.split(SEPARADOR);
        if (partes.length != 2) {
            throw new IllegalArgumentException("Formato inválido: " + linea);
        }
        return new Contacto(validarNombre(partes[0]), validarNumero(partes[1]));
    }

    public static String validarNombre(String texto) {
        String nombre = texto.trim().replaceAll("\\s+", " ");
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el nombre del contacto.");
        }
        if (!nombre.matches("[\\p{L} .'-]+")) {
            throw new IllegalArgumentException("El nombre solo puede tener letras y espacios.");
        }
        if (nombre.length() > 40) {
            throw new IllegalArgumentException("El nombre puede tener máximo 40 caracteres.");
        }
        return nombre;
    }

    public static long validarNumero(String texto) {
        String numero = texto.trim();
        if (numero.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el número del contacto.");
        }
        if (!numero.matches("[1-9]\\d{6,9}")) {
            throw new IllegalArgumentException("El número debe tener solo dígitos, entre 7 y 10, y no empezar por 0.");
        }
        return Long.parseLong(numero);
    }

    public String toString() {
        return nombre + " (" + numero + ")";
    }
}
