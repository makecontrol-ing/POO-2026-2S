import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Ejercicio 8.4
 */
public class Ejercicio8_4 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                VentanaPrincipal ventana = new VentanaPrincipal();
                ventana.setVisible(true);
            }
        });
    }
}

@SuppressWarnings("serial")
class VentanaPrincipal extends JFrame implements ActionListener {
    private ListaEmpleados listaEmpleados;
    private JMenuBar barraMenu;
    private JMenu menuNomina;
    private JMenuItem itemAgregar;
    private JMenuItem itemCalcular;
    private JMenuItem itemGuardar;
    private JLabel resumen;
    private VentanaAgregarEmpleado ventanaAgregar;

    public VentanaPrincipal() {
        listaEmpleados = new ListaEmpleados();
        inicio();
        setTitle("Nómina de empleados");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        barraMenu = new JMenuBar();
        menuNomina = new JMenu("Nómina");
        itemAgregar = new JMenuItem("Agregar empleado");
        itemCalcular = new JMenuItem("Calcular nómina");
        itemGuardar = new JMenuItem("Guardar archivo");
        for (JMenuItem item : new JMenuItem[] {itemAgregar, itemCalcular, itemGuardar}) {
            item.addActionListener(this);
            menuNomina.add(item);
        }
        barraMenu.add(menuNomina);
        setJMenuBar(barraMenu);

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout());
        JLabel titulo = new JLabel("<html><center>Nómina de empleados<br>"
                + "<font size='3'>Use el menú Nómina para agregar empleados,<br>"
                + "calcular la nómina y guardar el archivo.</font></center></html>", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        contenedor.add(titulo, BorderLayout.CENTER);

        resumen = new JLabel();
        resumen.setBorder(BorderFactory.createEmptyBorder(10, 15, 12, 15));
        contenedor.add(resumen, BorderLayout.SOUTH);
        actualizarResumen();
    }

    public void actualizarResumen() {
        resumen.setText("Empleados registrados: " + listaEmpleados.getEmpleados().size()
                + "     Total nómina: " + ListaEmpleados.formatearPesos(listaEmpleados.calcularTotalNomina()));
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == itemAgregar) {
            if (ventanaAgregar == null) {
                ventanaAgregar = new VentanaAgregarEmpleado(this, listaEmpleados);
            }
            ventanaAgregar.setVisible(true);
        } else if (listaEmpleados.estaVacia()) {
            JOptionPane.showMessageDialog(this, "Primero agregue al menos un empleado.", "Nómina vacía",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (evento.getSource() == itemCalcular) {
            new VentanaNomina(listaEmpleados).setVisible(true);
        } else if (evento.getSource() == itemGuardar) {
            guardarArchivo();
        }
    }

    private void guardarArchivo() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccione la carpeta donde se guardará Nómina.txt");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = new File(selector.getSelectedFile(), "Nómina.txt");
            try {
                listaEmpleados.guardar(archivo);
                JOptionPane.showMessageDialog(this, "Se guardó el archivo:\n" + archivo.getPath(), "Archivo guardado",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo:\n" + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

@SuppressWarnings("serial")
class VentanaAgregarEmpleado extends JFrame implements ActionListener {
    private VentanaPrincipal principal;
    private ListaEmpleados listaEmpleados;
    private JPanel formulario;
    private JTextField campoNombre;
    private JTextField campoApellidos;
    private JList<Cargo> listaCargos;
    private JCheckBox casillaMasculino;
    private JCheckBox casillaFemenino;
    private ButtonGroup grupoGenero;
    private JTextField campoSalarioDia;
    private JSpinner spinnerDias;
    private JTextField campoOtrosIngresos;
    private JTextField campoPagosSalud;
    private JTextField campoAportePensiones;
    private JButton botonAgregar;
    private JButton botonLimpiar;

    public VentanaAgregarEmpleado(VentanaPrincipal principal, ListaEmpleados listaEmpleados) {
        this.principal = principal;
        this.listaEmpleados = listaEmpleados;
        inicio();
        setTitle("Agregar empleado");
        setSize(430, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        campoNombre = new JTextField(16);
        campoApellidos = new JTextField(16);
        listaCargos = new JList<Cargo>(Cargo.values());
        listaCargos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCargos.setVisibleRowCount(3);
        casillaMasculino = new JCheckBox(Genero.MASCULINO.toString());
        casillaFemenino = new JCheckBox(Genero.FEMENINO.toString());
        grupoGenero = new ButtonGroup();
        grupoGenero.add(casillaMasculino);
        grupoGenero.add(casillaFemenino);
        JPanel panelGenero = new JPanel(new GridBagLayout());
        panelGenero.add(casillaMasculino);
        panelGenero.add(casillaFemenino);
        campoSalarioDia = new JTextField(16);
        spinnerDias = new JSpinner(new SpinnerNumberModel(30, 1, 31, 1));
        campoOtrosIngresos = new JTextField(16);
        campoPagosSalud = new JTextField(16);
        campoAportePensiones = new JTextField(16);

        agregarFila(0, "Nombre:", campoNombre);
        agregarFila(1, "Apellidos:", campoApellidos);
        agregarFila(2, "Cargo:", new JScrollPane(listaCargos));
        agregarFila(3, "Género:", panelGenero);
        agregarFila(4, "Salario por día:", campoSalarioDia);
        agregarFila(5, "Días trabajados:", spinnerDias);
        agregarFila(6, "Otros ingresos:", campoOtrosIngresos);
        agregarFila(7, "Pagos por salud:", campoPagosSalud);
        agregarFila(8, "Aporte pensiones:", campoAportePensiones);

        botonAgregar = new JButton("Agregar");
        botonAgregar.addActionListener(this);
        botonLimpiar = new JButton("Limpiar");
        botonLimpiar.addActionListener(this);
        JPanel botones = new JPanel();
        botones.add(botonAgregar);
        botones.add(botonLimpiar);

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout());
        contenedor.add(formulario, BorderLayout.CENTER);
        contenedor.add(botones, BorderLayout.SOUTH);
    }

    private void agregarFila(int fila, String texto, JComponent componente) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridy = fila;
        restricciones.insets = new Insets(5, 5, 5, 5);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        formulario.add(new JLabel(texto), restricciones);
        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        formulario.add(componente, restricciones);
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonAgregar) {
            anadirEmpleado();
        } else if (evento.getSource() == botonLimpiar) {
            limpiarCampos();
        }
    }

    private void anadirEmpleado() {
        try {
            String nombre = leerTexto(campoNombre, "el nombre");
            String apellidos = leerTexto(campoApellidos, "los apellidos");
            Cargo cargo = listaCargos.getSelectedValue();
            if (cargo == null) {
                throw new IllegalArgumentException("Seleccione el cargo del empleado.");
            }
            Genero genero;
            if (casillaMasculino.isSelected()) {
                genero = Genero.MASCULINO;
            } else if (casillaFemenino.isSelected()) {
                genero = Genero.FEMENINO;
            } else {
                throw new IllegalArgumentException("Seleccione el género del empleado.");
            }
            double salarioDia = leerValor(campoSalarioDia, "salario por día");
            if (salarioDia == 0) {
                throw new IllegalArgumentException("Ingrese el salario por día del empleado.");
            }
            int diasTrabajados = (Integer) spinnerDias.getValue();
            double otrosIngresos = leerValor(campoOtrosIngresos, "otros ingresos");
            double pagosSalud = leerValor(campoPagosSalud, "pagos por salud");
            double aportePensiones = leerValor(campoAportePensiones, "aporte pensiones");
            Empleado empleado = new Empleado(nombre, apellidos, cargo, genero, salarioDia, diasTrabajados,
                    otrosIngresos, pagosSalud, aportePensiones);
            listaEmpleados.agregarEmpleado(empleado);
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Se agregó a " + nombre + " " + apellidos + ".\nSalario mensual: "
                    + ListaEmpleados.formatearPesos(empleado.calcularSalarioMensual()), "Empleado agregado",
                    JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dato inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String leerTexto(JTextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Ingrese " + nombreCampo + " del empleado.");
        }
        return texto;
    }

    private double leerValor(JTextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.matches("\\d{1,3}(\\.\\d{3})+(,\\d+)?")) {
            texto = texto.replace(".", "");
        }
        texto = texto.replace(',', '.');
        if (texto.isEmpty()) {
            return 0;
        }
        double valor;
        try {
            valor = Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El valor de " + nombreCampo + " debe ser numérico.");
        }
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new IllegalArgumentException("El valor de " + nombreCampo + " debe ser numérico.");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("El valor de " + nombreCampo + " no puede ser negativo.");
        }
        return valor;
    }

    private void limpiarCampos() {
        campoNombre.setText("");
        campoApellidos.setText("");
        listaCargos.clearSelection();
        grupoGenero.clearSelection();
        campoSalarioDia.setText("");
        spinnerDias.setValue(30);
        campoOtrosIngresos.setText("");
        campoPagosSalud.setText("");
        campoAportePensiones.setText("");
        campoNombre.requestFocus();
    }
}

@SuppressWarnings("serial")
class VentanaNomina extends JFrame {
    private ListaEmpleados listaEmpleados;
    private JTable tablaEmpleados;
    private JLabel total;

    public VentanaNomina(ListaEmpleados listaEmpleados) {
        this.listaEmpleados = listaEmpleados;
        inicio();
        setTitle("Nómina");
        setSize(520, 340);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void inicio() {
        String[] columnas = {"Nombre", "Apellidos", "Sueldo"};
        DefaultTableModel modelo = new DefaultTableModel(listaEmpleados.obtenerMatriz(), columnas) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaEmpleados = new JTable(modelo);
        tablaEmpleados.setRowHeight(24);

        total = new JLabel("Total nómina: " + ListaEmpleados.formatearPesos(listaEmpleados.calcularTotalNomina()),
                SwingConstants.RIGHT);
        total.setFont(total.getFont().deriveFont(Font.BOLD, 15f));
        total.setBorder(BorderFactory.createEmptyBorder(10, 15, 12, 15));

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout());
        contenedor.add(new JScrollPane(tablaEmpleados), BorderLayout.CENTER);
        contenedor.add(total, BorderLayout.SOUTH);
    }
}

class ListaEmpleados {
    private List<Empleado> empleados;

    public ListaEmpleados() {
        empleados = new ArrayList<Empleado>();
    }

    public void agregarEmpleado(Empleado empleado) {
        empleados.add(empleado);
    }

    public List<Empleado> getEmpleados() {
        return Collections.unmodifiableList(empleados);
    }

    public boolean estaVacia() {
        return empleados.isEmpty();
    }

    public double calcularTotalNomina() {
        double total = 0;
        for (Empleado empleado : empleados) {
            total += empleado.calcularSalarioMensual();
        }
        return total;
    }

    public Object[][] obtenerMatriz() {
        Object[][] matriz = new Object[empleados.size()][3];
        for (int i = 0; i < empleados.size(); i++) {
            Empleado empleado = empleados.get(i);
            matriz[i][0] = empleado.getNombre();
            matriz[i][1] = empleado.getApellidos();
            matriz[i][2] = formatearPesos(empleado.calcularSalarioMensual());
        }
        return matriz;
    }

    public String convertirTexto() {
        StringBuilder texto = new StringBuilder("NÓMINA DE EMPLEADOS\n\n");
        for (int i = 0; i < empleados.size(); i++) {
            texto.append("Empleado ").append(i + 1).append('\n').append(empleados.get(i).convertirTexto()).append('\n');
        }
        texto.append("Total nómina de la empresa: ").append(formatearPesos(calcularTotalNomina())).append('\n');
        return texto.toString();
    }

    public void guardar(File archivo) throws IOException {
        PrintWriter escritor = new PrintWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
        try {
            escritor.print(convertirTexto());
        } finally {
            escritor.close();
        }
        if (escritor.checkError()) {
            throw new IOException("Error al escribir " + archivo.getName());
        }
    }

    public static String formatearPesos(double valor) {
        return String.format(new Locale("es", "CO"), "$%,.0f", valor);
    }
}

class Empleado {
    private String nombre;
    private String apellidos;
    private Cargo cargo;
    private Genero genero;
    private double salarioDia;
    private int diasTrabajados;
    private double otrosIngresos;
    private double pagosSalud;
    private double aportePensiones;

    public Empleado(String nombre, String apellidos, Cargo cargo, Genero genero, double salarioDia,
            int diasTrabajados, double otrosIngresos, double pagosSalud, double aportePensiones) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.cargo = cargo;
        this.genero = genero;
        this.salarioDia = salarioDia;
        this.diasTrabajados = diasTrabajados;
        this.otrosIngresos = otrosIngresos;
        this.pagosSalud = pagosSalud;
        this.aportePensiones = aportePensiones;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public double calcularSalarioMensual() {
        return diasTrabajados * salarioDia + otrosIngresos - pagosSalud - aportePensiones;
    }

    public String convertirTexto() {
        return "  Nombre: " + nombre + "\n"
                + "  Apellidos: " + apellidos + "\n"
                + "  Cargo: " + cargo + "\n"
                + "  Género: " + genero + "\n"
                + "  Salario por día: " + ListaEmpleados.formatearPesos(salarioDia) + "\n"
                + "  Días trabajados: " + diasTrabajados + "\n"
                + "  Otros ingresos: " + ListaEmpleados.formatearPesos(otrosIngresos) + "\n"
                + "  Pagos por salud: " + ListaEmpleados.formatearPesos(pagosSalud) + "\n"
                + "  Aporte pensiones: " + ListaEmpleados.formatearPesos(aportePensiones) + "\n"
                + "  Salario mensual: " + ListaEmpleados.formatearPesos(calcularSalarioMensual()) + "\n";
    }
}

enum Cargo {
    DIRECTIVO("Directivo"),
    ESTRATEGICO("Estratégico"),
    OPERATIVO("Operativo");

    private String nombre;

    Cargo(String nombre) {
        this.nombre = nombre;
    }

    public String toString() {
        return nombre;
    }
}

enum Genero {
    MASCULINO("Masculino"),
    FEMENINO("Femenino");

    private String nombre;

    Genero(String nombre) {
        this.nombre = nombre;
    }

    public String toString() {
        return nombre;
    }
}
