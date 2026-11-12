import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Ejercicio 6.5
 */
public class Ejercicio6_5 {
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
    private Container contenedor;
    private JTextField campoNombre;
    private JTextField campoApellidos;
    private JTextField campoEdad;
    private JButton botonRegistrar;
    private JButton botonLimpiar;
    private JTextArea areaVendedor;

    public VentanaPrincipal() {
        inicio();
        setTitle("Registro de vendedor");
        setSize(420, 390);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        contenedor = getContentPane();
        contenedor.setLayout(null);

        JLabel instruccion = new JLabel("Ingrese los datos del vendedor:");
        instruccion.setBounds(20, 15, 360, 25);
        contenedor.add(instruccion);

        campoNombre = crearCampo("Nombre:", 50);
        campoApellidos = crearCampo("Apellidos:", 85);
        campoEdad = crearCampo("Edad:", 120);

        botonRegistrar = new JButton("Registrar");
        botonRegistrar.setBounds(60, 165, 130, 30);
        botonRegistrar.addActionListener(this);
        contenedor.add(botonRegistrar);

        botonLimpiar = new JButton("Limpiar");
        botonLimpiar.setBounds(210, 165, 130, 30);
        botonLimpiar.addActionListener(this);
        contenedor.add(botonLimpiar);

        JLabel etiquetaVendedor = new JLabel("Vendedor registrado:");
        etiquetaVendedor.setBounds(20, 210, 360, 25);
        contenedor.add(etiquetaVendedor);

        areaVendedor = new JTextArea();
        areaVendedor.setEditable(false);
        areaVendedor.setFont(areaVendedor.getFont().deriveFont(Font.PLAIN, 13f));
        areaVendedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        areaVendedor.setBounds(20, 237, 370, 95);
        contenedor.add(areaVendedor);
    }

    private JTextField crearCampo(String texto, int y) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setBounds(40, y, 90, 25);
        contenedor.add(etiqueta);
        JTextField campo = new JTextField();
        campo.setBounds(130, y, 230, 25);
        contenedor.add(campo);
        return campo;
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonRegistrar) {
            registrar();
        } else if (evento.getSource() == botonLimpiar) {
            campoNombre.setText("");
            campoApellidos.setText("");
            campoEdad.setText("");
            areaVendedor.setText("");
        }
    }

    private void registrar() {
        String nombre = campoNombre.getText().trim();
        String apellidos = campoApellidos.getText().trim();
        if (nombre.isEmpty() || apellidos.isEmpty()) {
            mostrarError("Ingrese el nombre y los apellidos del vendedor.");
            return;
        }
        try {
            int edad = Integer.parseInt(campoEdad.getText().trim());
            Vendedor.verificarEdad(edad);
            Vendedor vendedor = new Vendedor(nombre, apellidos, edad);
            areaVendedor.setText(vendedor.imprimir());
        } catch (NumberFormatException e) {
            mostrarError("La edad debe ser un número entero.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        areaVendedor.setText("");
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

class Vendedor {
    private String nombre;
    private String apellidos;
    private int edad;

    public Vendedor(String nombre, String apellidos, int edad) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.edad = edad;
    }

    public String imprimir() {
        return "Nombre: " + nombre + "\nApellidos: " + apellidos + "\nEdad: " + edad + " años";
    }

    public static void verificarEdad(int edad) {
        if (edad < 0 || edad > 120) {
            throw new IllegalArgumentException("La edad no puede ser negativa ni mayor a 120");
        }
        if (edad < 18) {
            throw new IllegalArgumentException("El vendedor debe ser mayor de 18 años");
        }
    }
}
