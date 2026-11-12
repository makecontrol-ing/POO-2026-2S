import java.awt.Container;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Ejercicio 6.4
 */
public class Ejercicio6_4 {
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
    private JTextField campoDividendo;
    private JTextField campoDivisor;
    private JCheckBox casillaObjetoNulo;
    private JButton botonMainLibro;
    private JButton botonEjecutar;
    private JButton botonLimpiar;
    private JTextArea areaSalida;

    public VentanaPrincipal() {
        inicio();
        setTitle("Prueba de excepciones");
        setSize(520, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        contenedor = getContentPane();
        contenedor.setLayout(null);

        JLabel primerTry = new JLabel("Primer try: cociente = dividendo / divisor");
        primerTry.setBounds(20, 15, 460, 25);
        contenedor.add(primerTry);

        JLabel etiquetaDividendo = new JLabel("Dividendo:");
        etiquetaDividendo.setBounds(40, 45, 80, 25);
        contenedor.add(etiquetaDividendo);
        campoDividendo = new JTextField("10000");
        campoDividendo.setBounds(120, 45, 100, 25);
        contenedor.add(campoDividendo);

        JLabel etiquetaDivisor = new JLabel("Divisor:");
        etiquetaDivisor.setBounds(250, 45, 70, 25);
        contenedor.add(etiquetaDivisor);
        campoDivisor = new JTextField("0");
        campoDivisor.setBounds(320, 45, 100, 25);
        contenedor.add(campoDivisor);

        JLabel segundoTry = new JLabel("Segundo try: objeto.toString()");
        segundoTry.setBounds(20, 85, 460, 25);
        contenedor.add(segundoTry);

        casillaObjetoNulo = new JCheckBox("El objeto es null", true);
        casillaObjetoNulo.setBounds(36, 112, 200, 25);
        contenedor.add(casillaObjetoNulo);

        botonMainLibro = new JButton("Ejecutar main del libro");
        botonMainLibro.setBounds(20, 152, 200, 30);
        botonMainLibro.addActionListener(this);
        contenedor.add(botonMainLibro);

        botonEjecutar = new JButton("Ejecutar con estos datos");
        botonEjecutar.setBounds(230, 152, 180, 30);
        botonEjecutar.addActionListener(this);
        contenedor.add(botonEjecutar);

        botonLimpiar = new JButton("Limpiar");
        botonLimpiar.setBounds(420, 152, 80, 30);
        botonLimpiar.addActionListener(this);
        contenedor.add(botonLimpiar);

        JLabel etiquetaSalida = new JLabel("Lo que se imprime en pantalla:");
        etiquetaSalida.setBounds(20, 195, 460, 25);
        contenedor.add(etiquetaSalida);

        areaSalida = new JTextArea();
        areaSalida.setEditable(false);
        areaSalida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaSalida.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane desplazamiento = new JScrollPane(areaSalida);
        desplazamiento.setBounds(20, 222, 480, 200);
        contenedor.add(desplazamiento);
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonMainLibro) {
            campoDividendo.setText("10000");
            campoDivisor.setText("0");
            casillaObjetoNulo.setSelected(true);
            mostrar(new PruebaExcepciones().ejecutarMain());
        } else if (evento.getSource() == botonEjecutar) {
            try {
                int dividendo = Integer.parseInt(campoDividendo.getText().trim());
                int divisor = Integer.parseInt(campoDivisor.getText().trim());
                Object objeto = casillaObjetoNulo.isSelected() ? null : "Objeto de prueba";
                mostrar(new PruebaExcepciones().ejecutar(dividendo, divisor, objeto));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "El dividendo y el divisor deben ser números enteros.",
                        "Dato inválido", JOptionPane.ERROR_MESSAGE);
            }
        } else if (evento.getSource() == botonLimpiar) {
            areaSalida.setText("");
        }
    }

    private void mostrar(List<String> lineas) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < lineas.size(); i++) {
            texto.append(i + 1).append(". ").append(lineas.get(i)).append('\n');
        }
        areaSalida.setText(texto.toString());
    }
}

class PruebaExcepciones {
    private List<String> salida;

    public PruebaExcepciones() {
        salida = new ArrayList<String>();
    }

    public List<String> ejecutarMain() {
        return ejecutar(10000, 0, null);
    }

    public List<String> ejecutar(int dividendo, int divisor, Object objeto) {
        salida.clear();
        primerTry(dividendo, divisor);
        segundoTry(objeto);
        return salida;
    }

    private void primerTry(int dividendo, int divisor) {
        try {
            salida.add("Ingresando al primer try");
            double cociente = dividendo / divisor;
            salida.add("Después de la división (cociente = " + cociente + ")");
        } catch (ArithmeticException e) {
            salida.add("División por cero");
        } finally {
            salida.add("Ingresando al primer finally");
        }
    }

    private void segundoTry(Object objeto) {
        try {
            salida.add("Ingresando al segundo try");
            String texto = objeto.toString();
            salida.add("Imprimiendo objeto: " + texto);
        } catch (ArithmeticException e) {
            salida.add("División por cero");
        } catch (Exception e) {
            salida.add("Ocurrió una excepción");
        } finally {
            salida.add("Ingresando al segundo finally");
        }
    }
}
