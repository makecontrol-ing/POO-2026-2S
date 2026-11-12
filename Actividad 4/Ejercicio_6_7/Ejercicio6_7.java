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
 * Ejercicio 6.7
 */
public class Ejercicio6_7 {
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
    private JTextField campoNombreEquipo;
    private JTextField campoUniversidad;
    private JTextField campoLenguaje;
    private JTextField campoNombreProgramador;
    private JTextField campoApellidosProgramador;
    private JButton botonCrearEquipo;
    private JButton botonAnadir;
    private JTextArea areaEquipo;
    private JLabel estado;
    private EquipoMaratonProgramacion equipo;

    public VentanaPrincipal() {
        inicio();
        setTitle("Equipo de maratón de programación");
        setSize(480, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        contenedor = getContentPane();
        contenedor.setLayout(null);

        crearTitulo("Datos del equipo", 15);
        campoNombreEquipo = crearCampo("Nombre:", 45);
        campoUniversidad = crearCampo("Universidad:", 80);
        campoLenguaje = crearCampo("Lenguaje:", 115);

        botonCrearEquipo = new JButton("Crear equipo");
        botonCrearEquipo.setBounds(150, 152, 160, 30);
        botonCrearEquipo.addActionListener(this);
        contenedor.add(botonCrearEquipo);

        crearTitulo("Programador", 195);
        campoNombreProgramador = crearCampo("Nombre:", 225);
        campoApellidosProgramador = crearCampo("Apellidos:", 260);

        botonAnadir = new JButton("Añadir programador");
        botonAnadir.setBounds(150, 297, 160, 30);
        botonAnadir.addActionListener(this);
        botonAnadir.setEnabled(false);
        contenedor.add(botonAnadir);

        areaEquipo = new JTextArea();
        areaEquipo.setEditable(false);
        areaEquipo.setFont(areaEquipo.getFont().deriveFont(Font.PLAIN, 13f));
        areaEquipo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        areaEquipo.setBounds(20, 342, 430, 140);
        contenedor.add(areaEquipo);

        estado = new JLabel("Cree el equipo para añadir programadores.");
        estado.setBounds(20, 490, 430, 25);
        estado.setFont(estado.getFont().deriveFont(Font.BOLD));
        contenedor.add(estado);
    }

    private void crearTitulo(String texto, int y) {
        JLabel titulo = new JLabel(texto);
        titulo.setBounds(20, y, 300, 25);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 14f));
        contenedor.add(titulo);
    }

    private JTextField crearCampo(String texto, int y) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setBounds(40, y, 100, 25);
        contenedor.add(etiqueta);
        JTextField campo = new JTextField();
        campo.setBounds(150, y, 260, 25);
        contenedor.add(campo);
        return campo;
    }

    public void actionPerformed(ActionEvent evento) {
        try {
            if (evento.getSource() == botonCrearEquipo) {
                crearEquipo();
            } else if (evento.getSource() == botonAnadir) {
                anadirProgramador();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Excepción", JOptionPane.ERROR_MESSAGE);
        }
        actualizar();
    }

    private void crearEquipo() throws Exception {
        String nombre = campoNombreEquipo.getText().trim();
        String universidad = campoUniversidad.getText().trim();
        String lenguaje = campoLenguaje.getText().trim();
        if (nombre.isEmpty() || universidad.isEmpty() || lenguaje.isEmpty()) {
            throw new Exception("Ingrese el nombre, la universidad y el lenguaje del equipo.");
        }
        equipo = new EquipoMaratonProgramacion(nombre, universidad, lenguaje);
        campoNombreEquipo.setEditable(false);
        campoUniversidad.setEditable(false);
        campoLenguaje.setEditable(false);
        botonCrearEquipo.setEnabled(false);
        botonAnadir.setEnabled(true);
    }

    private void anadirProgramador() throws Exception {
        String nombre = campoNombreProgramador.getText().trim();
        String apellidos = campoApellidosProgramador.getText().trim();
        EquipoMaratonProgramacion.validarCampo("nombre", nombre);
        EquipoMaratonProgramacion.validarCampo("apellidos", apellidos);
        equipo.anadirProgramador(new Programador(nombre, apellidos));
        campoNombreProgramador.setText("");
        campoApellidosProgramador.setText("");
    }

    private void actualizar() {
        if (equipo == null) {
            return;
        }
        areaEquipo.setText(equipo.describir());
        if (equipo.estaCompleto()) {
            estado.setText("El equipo está completo.");
        } else if (equipo.puedeParticipar()) {
            estado.setText("El equipo puede participar; admite un programador más.");
        } else {
            estado.setText("Faltan programadores: el mínimo es " + EquipoMaratonProgramacion.MINIMO + ".");
        }
    }
}

class EquipoMaratonProgramacion {
    public static final int MINIMO = 2;
    public static final int MAXIMO = 3;
    private static final int LONGITUD_MAXIMA = 20;

    private String nombreEquipo;
    private String universidad;
    private String lenguajeProgramacion;
    private int tamanoEquipo;
    private Programador[] programadores;

    public EquipoMaratonProgramacion(String nombreEquipo, String universidad, String lenguajeProgramacion) {
        this.nombreEquipo = nombreEquipo;
        this.universidad = universidad;
        this.lenguajeProgramacion = lenguajeProgramacion;
        this.tamanoEquipo = 0;
        this.programadores = new Programador[MAXIMO];
    }

    public boolean estaCompleto() {
        return tamanoEquipo == MAXIMO;
    }

    public boolean puedeParticipar() {
        return tamanoEquipo >= MINIMO;
    }

    public void anadirProgramador(Programador programador) throws Exception {
        if (estaCompleto()) {
            throw new Exception("El equipo está completo: no se pueden añadir más de " + MAXIMO + " programadores.");
        }
        programadores[tamanoEquipo] = programador;
        tamanoEquipo++;
    }

    public static void validarCampo(String campo, String valor) throws Exception {
        if (valor.isEmpty()) {
            throw new Exception("El campo " + campo + " no puede estar vacío.");
        }
        for (int i = 0; i < valor.length(); i++) {
            if (Character.isDigit(valor.charAt(i))) {
                throw new Exception("El campo " + campo + " no puede contener números: " + valor);
            }
        }
        if (valor.length() >= LONGITUD_MAXIMA) {
            throw new Exception("El campo " + campo + " debe tener menos de " + LONGITUD_MAXIMA + " caracteres.");
        }
    }

    public String describir() {
        StringBuilder texto = new StringBuilder();
        texto.append("Equipo: ").append(nombreEquipo).append('\n');
        texto.append("Universidad: ").append(universidad).append('\n');
        texto.append("Lenguaje: ").append(lenguajeProgramacion).append('\n');
        texto.append("Programadores (").append(tamanoEquipo).append(" de ").append(MAXIMO).append("):");
        for (int i = 0; i < tamanoEquipo; i++) {
            texto.append("\n   ").append(i + 1).append(". ").append(programadores[i].getNombreCompleto());
        }
        return texto.toString();
    }
}

class Programador {
    private String nombre;
    private String apellidos;

    public Programador(String nombre, String apellidos) {
        this.nombre = nombre;
        this.apellidos = apellidos;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }
}
