import java.awt.Container;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Ejercicio 6.6
 */
public class Ejercicio6_6 {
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
    private JTextField campoValor;
    private JButton botonLogaritmo;
    private JButton botonRaiz;
    private JLabel resultado;
    private JTextArea historial;

    public VentanaPrincipal() {
        inicio();
        setTitle("Cálculos numéricos");
        setSize(440, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        contenedor = getContentPane();
        contenedor.setLayout(null);

        JLabel etiquetaValor = new JLabel("Valor:");
        etiquetaValor.setBounds(30, 20, 60, 25);
        contenedor.add(etiquetaValor);
        campoValor = new JTextField();
        campoValor.setBounds(90, 20, 150, 25);
        contenedor.add(campoValor);

        botonLogaritmo = new JButton("Logaritmo neperiano");
        botonLogaritmo.setBounds(30, 60, 180, 30);
        botonLogaritmo.addActionListener(this);
        contenedor.add(botonLogaritmo);

        botonRaiz = new JButton("Raíz cuadrada");
        botonRaiz.setBounds(220, 60, 180, 30);
        botonRaiz.addActionListener(this);
        contenedor.add(botonRaiz);

        resultado = new JLabel("Resultado:");
        resultado.setBounds(30, 105, 380, 25);
        resultado.setFont(resultado.getFont().deriveFont(Font.BOLD, 14f));
        contenedor.add(resultado);

        JLabel etiquetaHistorial = new JLabel("Historial de cálculos:");
        etiquetaHistorial.setBounds(30, 145, 380, 25);
        contenedor.add(etiquetaHistorial);

        historial = new JTextArea();
        historial.setEditable(false);
        historial.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        historial.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane desplazamiento = new JScrollPane(historial);
        desplazamiento.setBounds(30, 172, 370, 170);
        contenedor.add(desplazamiento);
    }

    public void actionPerformed(ActionEvent evento) {
        boolean esLogaritmo = evento.getSource() == botonLogaritmo;
        String operacion = esLogaritmo ? "ln" : "raíz";
        String texto = campoValor.getText().trim();
        String registro;
        try {
            double valor = Double.parseDouble(texto.replace(',', '.'));
            double calculado = esLogaritmo
                    ? CalculosNumericos.calcularLogaritmoNeperiano(valor)
                    : CalculosNumericos.calcularRaizCuadrada(valor);
            resultado.setText("Resultado: " + operacion + "(" + texto + ") = " + formatear(calculado));
            registro = operacion + "(" + texto + ") = " + formatear(calculado);
        } catch (NumberFormatException e) {
            resultado.setText("Resultado:");
            registro = operacion + "(" + texto + "): valor no numérico";
            JOptionPane.showMessageDialog(this, "Ingrese un valor numérico.", "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ArithmeticException e) {
            resultado.setText("Resultado:");
            registro = operacion + "(" + texto + "): excepción aritmética";
            JOptionPane.showMessageDialog(this, e.getMessage(), "Excepción aritmética", JOptionPane.ERROR_MESSAGE);
        } finally {
            campoValor.requestFocus();
            campoValor.selectAll();
        }
        historial.append(registro + "\n");
    }

    private String formatear(double valor) {
        return String.format(Locale.US, "%.4f", valor);
    }
}

class CalculosNumericos {
    public static double calcularLogaritmoNeperiano(double valor) {
        if (Double.isNaN(valor) || valor <= 0) {
            throw new ArithmeticException("El valor debe ser positivo para calcular el logaritmo");
        }
        return Math.log(valor);
    }

    public static double calcularRaizCuadrada(double valor) {
        if (Double.isNaN(valor) || valor <= 0) {
            throw new ArithmeticException("El valor debe ser positivo para calcular la raíz cuadrada");
        }
        return Math.sqrt(valor);
    }
}
