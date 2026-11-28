import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Ejercicio 8.5
 */
public class Ejercicio8_5 {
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
    private Hotel hotel;
    private JMenuBar barraMenu;
    private JMenu menuHotel;
    private JMenuItem itemConsultar;
    private JMenuItem itemSalida;

    public VentanaPrincipal() {
        hotel = new Hotel();
        inicio();
        setTitle("Hotel");
        setSize(480, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        barraMenu = new JMenuBar();
        menuHotel = new JMenu("Hotel");
        itemConsultar = new JMenuItem("Consultar habitaciones");
        itemSalida = new JMenuItem("Salida de huéspedes");
        itemConsultar.addActionListener(this);
        itemSalida.addActionListener(this);
        menuHotel.add(itemConsultar);
        menuHotel.add(itemSalida);
        barraMenu.add(menuHotel);
        setJMenuBar(barraMenu);

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout());
        JLabel titulo = new JLabel("<html><center>Gestión de huéspedes<br><font size='3'>"
                + "Habitaciones 1 a " + Hotel.HABITACIONES_ECONOMICAS + ": " + Hotel.formatearPesos(Hotel.PRECIO_ECONOMICA)
                + " por día<br>Habitaciones " + (Hotel.HABITACIONES_ECONOMICAS + 1) + " a " + Hotel.CANTIDAD_HABITACIONES
                + ": " + Hotel.formatearPesos(Hotel.PRECIO_SUPERIOR) + " por día</font></center></html>",
                SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        contenedor.add(titulo, BorderLayout.CENTER);
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == itemConsultar) {
            new VentanaHabitaciones(hotel).setVisible(true);
        } else if (evento.getSource() == itemSalida) {
            solicitarSalida();
        }
    }

    private void solicitarSalida() {
        String texto = JOptionPane.showInputDialog(this, "Número de la habitación a entregar (1 a "
                + Hotel.CANTIDAD_HABITACIONES + "):", "Salida de huéspedes", JOptionPane.QUESTION_MESSAGE);
        if (texto == null) {
            return;
        }
        try {
            Habitacion habitacion = hotel.getHabitacion(Integer.parseInt(texto.trim()));
            if (habitacion.isDisponible()) {
                mostrarError("La habitación " + habitacion.getNumero() + " no está ocupada.");
            } else {
                new VentanaSalida(hotel, habitacion).setVisible(true);
            }
        } catch (NumberFormatException e) {
            mostrarError("\"" + texto + "\" no es un número de habitación válido.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

@SuppressWarnings("serial")
class VentanaHabitaciones extends JFrame implements ActionListener {
    private Hotel hotel;
    private JPanel panelHabitaciones;
    private JSpinner spinnerHabitacion;
    private JButton botonOcupar;

    public VentanaHabitaciones(Hotel hotel) {
        this.hotel = hotel;
        inicio();
        setTitle("Consultar habitaciones");
        setSize(700, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout(10, 10));

        JLabel instruccion = new JLabel("Estado de las habitaciones del hotel");
        instruccion.setFont(instruccion.getFont().deriveFont(Font.BOLD, 15f));
        instruccion.setBorder(BorderFactory.createEmptyBorder(12, 15, 0, 15));
        contenedor.add(instruccion, BorderLayout.NORTH);

        panelHabitaciones = new JPanel(new GridLayout(2, 5, 8, 8));
        panelHabitaciones.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        contenedor.add(panelHabitaciones, BorderLayout.CENTER);
        actualizar();

        spinnerHabitacion = new JSpinner(new SpinnerNumberModel(1, 1, Hotel.CANTIDAD_HABITACIONES, 1));
        botonOcupar = new JButton("Ocupar habitación");
        botonOcupar.addActionListener(this);
        JPanel panelSeleccion = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelSeleccion.add(new JLabel("Número de la habitación a ocupar:"));
        panelSeleccion.add(spinnerHabitacion);
        panelSeleccion.add(botonOcupar);
        contenedor.add(panelSeleccion, BorderLayout.SOUTH);
    }

    public void actualizar() {
        panelHabitaciones.removeAll();
        for (Habitacion habitacion : hotel.getHabitaciones()) {
            JLabel numero = new JLabel("Habitación " + habitacion.getNumero(), SwingConstants.CENTER);
            numero.setFont(numero.getFont().deriveFont(Font.BOLD));
            JLabel precio = new JLabel(Hotel.formatearPesos(habitacion.getPrecioDia()) + " / día", SwingConstants.CENTER);
            JLabel estado = new JLabel(habitacion.isDisponible() ? "Disponible" : "No disponible", SwingConstants.CENTER);
            estado.setFont(estado.getFont().deriveFont(Font.BOLD));
            estado.setForeground(habitacion.isDisponible() ? new Color(0, 110, 50) : new Color(170, 20, 20));
            JPanel tarjeta = new JPanel(new GridLayout(3, 1));
            tarjeta.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            tarjeta.add(numero);
            tarjeta.add(precio);
            tarjeta.add(estado);
            panelHabitaciones.add(tarjeta);
        }
        panelHabitaciones.revalidate();
        panelHabitaciones.repaint();
    }

    public void actionPerformed(ActionEvent evento) {
        Habitacion habitacion = hotel.getHabitacion((Integer) spinnerHabitacion.getValue());
        if (!habitacion.isDisponible()) {
            JOptionPane.showMessageDialog(this, "La habitación " + habitacion.getNumero() + " no está disponible.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            new VentanaIngreso(hotel, habitacion, this).setVisible(true);
        }
    }
}

@SuppressWarnings("serial")
class VentanaIngreso extends JFrame implements ActionListener {
    private Hotel hotel;
    private Habitacion habitacion;
    private VentanaHabitaciones ventanaHabitaciones;
    private JPanel formulario;
    private JTextField campoFechaIngreso;
    private JTextField campoNombre;
    private JTextField campoApellidos;
    private JTextField campoDocumento;
    private JButton botonRegistrar;

    public VentanaIngreso(Hotel hotel, Habitacion habitacion, VentanaHabitaciones ventanaHabitaciones) {
        this.hotel = hotel;
        this.habitacion = habitacion;
        this.ventanaHabitaciones = ventanaHabitaciones;
        inicio();
        setTitle("Ingreso a la habitación " + habitacion.getNumero());
        setSize(430, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 20, 5, 20));
        campoFechaIngreso = new JTextField(Fecha.formatear(LocalDate.now()), 16);
        campoNombre = new JTextField(16);
        campoApellidos = new JTextField(16);
        campoDocumento = new JTextField(16);
        agregarFila(formulario, 0, "Habitación:", new JLabel(habitacion.getNumero() + "  ("
                + Hotel.formatearPesos(habitacion.getPrecioDia()) + " por día)"));
        agregarFila(formulario, 1, "Fecha de ingreso:", campoFechaIngreso);
        agregarFila(formulario, 2, "Nombre:", campoNombre);
        agregarFila(formulario, 3, "Apellidos:", campoApellidos);
        agregarFila(formulario, 4, "Documento:", campoDocumento);
        agregarFila(formulario, 5, "", new JLabel("Fecha con formato dd/mm/aaaa"));

        botonRegistrar = new JButton("Registrar ingreso");
        botonRegistrar.addActionListener(this);
        JPanel botones = new JPanel();
        botones.add(botonRegistrar);

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout());
        contenedor.add(formulario, BorderLayout.CENTER);
        contenedor.add(botones, BorderLayout.SOUTH);
    }

    static void agregarFila(JPanel panel, int fila, String texto, JComponent componente) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridy = fila;
        restricciones.insets = new Insets(5, 5, 5, 5);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        panel.add(new JLabel(texto), restricciones);
        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        panel.add(componente, restricciones);
    }

    public void actionPerformed(ActionEvent evento) {
        try {
            LocalDate fechaIngreso = Fecha.leer(campoFechaIngreso.getText());
            String nombre = validarTexto(campoNombre.getText(), "el nombre");
            String apellidos = validarTexto(campoApellidos.getText(), "los apellidos");
            String documento = campoDocumento.getText().trim();
            if (!documento.matches("\\d{5,12}")) {
                throw new IllegalArgumentException("El documento debe tener solo números (entre 5 y 12 dígitos).");
            }
            hotel.registrarIngreso(habitacion.getNumero(), new Huesped(nombre, apellidos, documento), fechaIngreso);
            ventanaHabitaciones.actualizar();
            JOptionPane.showMessageDialog(this, "Ingreso registrado: " + nombre + " " + apellidos
                    + "\nHabitación " + habitacion.getNumero() + " desde el " + Fecha.formatear(fechaIngreso) + ".",
                    "Registro correcto", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dato inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String validarTexto(String texto, String campo) {
        texto = texto.trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Ingrese " + campo + " del huésped.");
        }
        if (!texto.matches("[\\p{L} .'-]+")) {
            throw new IllegalArgumentException("En " + campo + " solo se permiten letras.");
        }
        return texto;
    }
}

@SuppressWarnings("serial")
class VentanaSalida extends JFrame implements ActionListener, DocumentListener {
    private Hotel hotel;
    private Habitacion habitacion;
    private JTextField campoFechaSalida;
    private JLabel validacion;
    private JLabel dias;
    private JLabel totalPagar;
    private JButton botonCalcular;
    private JButton botonRegistrarSalida;
    private LocalDate fechaSalida;

    public VentanaSalida(Hotel hotel, Habitacion habitacion) {
        this.hotel = hotel;
        this.habitacion = habitacion;
        inicio();
        setTitle("Salida de la habitación " + habitacion.getNumero());
        setSize(460, 390);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 20, 5, 20));
        campoFechaSalida = new JTextField(16);
        campoFechaSalida.getDocument().addDocumentListener(this);
        validacion = new JLabel("Ingrese la fecha de salida (dd/mm/aaaa).");
        dias = new JLabel("-");
        totalPagar = new JLabel("-");
        totalPagar.setFont(totalPagar.getFont().deriveFont(Font.BOLD, 14f));

        VentanaIngreso.agregarFila(formulario, 0, "Habitación:", new JLabel(habitacion.getNumero() + "  ("
                + Hotel.formatearPesos(habitacion.getPrecioDia()) + " por día)"));
        VentanaIngreso.agregarFila(formulario, 1, "Huésped:", new JLabel(habitacion.getHuesped().getNombreCompleto()));
        VentanaIngreso.agregarFila(formulario, 2, "Documento:", new JLabel(habitacion.getHuesped().getDocumento()));
        VentanaIngreso.agregarFila(formulario, 3, "Fecha de ingreso:", new JLabel(Fecha.formatear(habitacion.getFechaIngreso())));
        VentanaIngreso.agregarFila(formulario, 4, "Fecha de salida:", campoFechaSalida);
        VentanaIngreso.agregarFila(formulario, 5, "", validacion);
        VentanaIngreso.agregarFila(formulario, 6, "Días de alojamiento:", dias);
        VentanaIngreso.agregarFila(formulario, 7, "Total a pagar:", totalPagar);

        botonCalcular = new JButton("Calcular");
        botonCalcular.setEnabled(false);
        botonCalcular.addActionListener(this);
        botonRegistrarSalida = new JButton("Registrar salida");
        botonRegistrarSalida.setEnabled(false);
        botonRegistrarSalida.addActionListener(this);
        JPanel botones = new JPanel();
        botones.add(botonCalcular);
        botones.add(botonRegistrarSalida);

        Container contenedor = getContentPane();
        contenedor.setLayout(new BorderLayout());
        contenedor.add(formulario, BorderLayout.CENTER);
        contenedor.add(botones, BorderLayout.SOUTH);
    }

    public void insertUpdate(DocumentEvent evento) {
        validarFecha();
    }

    public void removeUpdate(DocumentEvent evento) {
        validarFecha();
    }

    public void changedUpdate(DocumentEvent evento) {
        validarFecha();
    }

    private void validarFecha() {
        fechaSalida = null;
        dias.setText("-");
        totalPagar.setText("-");
        botonRegistrarSalida.setEnabled(false);
        try {
            LocalDate fecha = Fecha.leer(campoFechaSalida.getText());
            if (fecha.isAfter(habitacion.getFechaIngreso())) {
                fechaSalida = fecha;
                validacion.setText("Fecha válida.");
            } else {
                validacion.setText("Debe ser posterior al " + Fecha.formatear(habitacion.getFechaIngreso()) + ".");
            }
        } catch (IllegalArgumentException e) {
            validacion.setText(e.getMessage());
        }
        botonCalcular.setEnabled(fechaSalida != null);
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonCalcular) {
            dias.setText(String.valueOf(habitacion.calcularDias(fechaSalida)));
            totalPagar.setText(Hotel.formatearPesos(habitacion.calcularTotal(fechaSalida)));
            botonRegistrarSalida.setEnabled(true);
        } else if (evento.getSource() == botonRegistrarSalida) {
            hotel.registrarSalida(habitacion.getNumero());
            JOptionPane.showMessageDialog(this, "Salida registrada. La habitación " + habitacion.getNumero()
                    + " queda disponible.", "Salida registrada", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }
}

class Hotel {
    public static final int CANTIDAD_HABITACIONES = 10;
    public static final int HABITACIONES_ECONOMICAS = 5;
    public static final double PRECIO_ECONOMICA = 120000;
    public static final double PRECIO_SUPERIOR = 160000;

    private Habitacion[] habitaciones;

    public Hotel() {
        habitaciones = new Habitacion[CANTIDAD_HABITACIONES];
        for (int i = 0; i < CANTIDAD_HABITACIONES; i++) {
            int numero = i + 1;
            habitaciones[i] = new Habitacion(numero, numero <= HABITACIONES_ECONOMICAS ? PRECIO_ECONOMICA : PRECIO_SUPERIOR);
        }
    }

    public Habitacion[] getHabitaciones() {
        return habitaciones.clone();
    }

    public Habitacion getHabitacion(int numero) {
        if (numero < 1 || numero > CANTIDAD_HABITACIONES) {
            throw new IllegalArgumentException("La habitación " + numero + " no existe; el hotel tiene habitaciones del 1 al "
                    + CANTIDAD_HABITACIONES + ".");
        }
        return habitaciones[numero - 1];
    }

    public void registrarIngreso(int numero, Huesped huesped, LocalDate fechaIngreso) {
        getHabitacion(numero).ocupar(huesped, fechaIngreso);
    }

    public void registrarSalida(int numero) {
        getHabitacion(numero).desocupar();
    }

    public static String formatearPesos(double valor) {
        return String.format(new Locale("es", "CO"), "$%,.0f", valor);
    }
}

class Habitacion {
    private int numero;
    private double precioDia;
    private boolean disponible;
    private Huesped huesped;
    private LocalDate fechaIngreso;

    public Habitacion(int numero, double precioDia) {
        this.numero = numero;
        this.precioDia = precioDia;
        this.disponible = true;
    }

    public int getNumero() {
        return numero;
    }

    public double getPrecioDia() {
        return precioDia;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public Huesped getHuesped() {
        return huesped;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void ocupar(Huesped huesped, LocalDate fechaIngreso) {
        if (!disponible) {
            throw new IllegalStateException("La habitación " + numero + " no está disponible.");
        }
        this.huesped = huesped;
        this.fechaIngreso = fechaIngreso;
        this.disponible = false;
    }

    public void desocupar() {
        huesped = null;
        fechaIngreso = null;
        disponible = true;
    }

    public long calcularDias(LocalDate fechaSalida) {
        return ChronoUnit.DAYS.between(fechaIngreso, fechaSalida);
    }

    public double calcularTotal(LocalDate fechaSalida) {
        return calcularDias(fechaSalida) * precioDia;
    }
}

class Huesped {
    private String nombre;
    private String apellidos;
    private String documento;

    public Huesped(String nombre, String apellidos, String documento) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.documento = documento;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public String getDocumento() {
        return documento;
    }
}

class Fecha {
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static LocalDate leer(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida: use el formato dd/mm/aaaa.");
        }
    }

    public static String formatear(LocalDate fecha) {
        return fecha.format(FORMATO);
    }
}
