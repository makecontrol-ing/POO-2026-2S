import java.awt.Container;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Ejercicio 6.8
 */
public class Ejercicio6_8 {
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
    private JTextField campoRuta;
    private JButton botonExaminar;
    private JButton botonLeer;
    private JTextArea areaContenido;
    private JLabel estado;

    public VentanaPrincipal() {
        inicio();
        setTitle("Lectura de archivos");
        setSize(560, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicio() {
        contenedor = getContentPane();
        contenedor.setLayout(null);

        JLabel etiquetaRuta = new JLabel("Archivo:");
        etiquetaRuta.setBounds(20, 20, 70, 25);
        contenedor.add(etiquetaRuta);
        campoRuta = new JTextField("prueba.txt");
        campoRuta.setBounds(90, 20, 300, 25);
        contenedor.add(campoRuta);

        botonExaminar = new JButton("Examinar...");
        botonExaminar.setBounds(400, 18, 130, 29);
        botonExaminar.addActionListener(this);
        contenedor.add(botonExaminar);

        botonLeer = new JButton("Leer archivo");
        botonLeer.setBounds(90, 58, 150, 30);
        botonLeer.addActionListener(this);
        contenedor.add(botonLeer);

        JLabel etiquetaContenido = new JLabel("Contenido del archivo:");
        etiquetaContenido.setBounds(20, 100, 300, 25);
        contenedor.add(etiquetaContenido);

        areaContenido = new JTextArea();
        areaContenido.setEditable(false);
        areaContenido.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaContenido.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane desplazamiento = new JScrollPane(areaContenido);
        desplazamiento.setBounds(20, 127, 510, 220);
        contenedor.add(desplazamiento);

        estado = new JLabel(" ");
        estado.setBounds(20, 355, 510, 25);
        estado.setFont(estado.getFont().deriveFont(Font.BOLD));
        contenedor.add(estado);
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonExaminar) {
            JFileChooser selector = new JFileChooser(new File(campoRuta.getText().trim()).getAbsoluteFile().getParentFile());
            if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                campoRuta.setText(selector.getSelectedFile().getPath());
            }
        } else if (evento.getSource() == botonLeer) {
            LeerArchivo lector = new LeerArchivo(campoRuta.getText().trim());
            try {
                List<String> lineas = lector.leer();
                StringBuilder texto = new StringBuilder();
                for (String linea : lineas) {
                    texto.append(linea).append('\n');
                }
                areaContenido.setText(texto.toString());
                areaContenido.setCaretPosition(0);
                estado.setText("Se leyeron " + lineas.size() + " líneas de " + lector.getRuta());
            } catch (IOException e) {
                areaContenido.setText("");
                estado.setText("No se pudo leer el archivo.");
                JOptionPane.showMessageDialog(this, "Error al leer el archivo:\n" + e.getMessage(),
                        "IOException", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class LeerArchivo {
    private String ruta;

    public LeerArchivo(String ruta) {
        this.ruta = ruta;
    }

    public String getRuta() {
        return ruta;
    }

    public List<String> leer() throws IOException {
        List<String> lineas = new ArrayList<String>();
        FileInputStream flujo = new FileInputStream(ruta);
        BufferedReader lector = new BufferedReader(new InputStreamReader(flujo, StandardCharsets.UTF_8));
        try {
            String linea = lector.readLine();
            while (linea != null) {
                lineas.add(linea);
                linea = lector.readLine();
            }
        } finally {
            lector.close();
        }
        return lineas;
    }
}
