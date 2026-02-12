package analizadortextojava;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class AnalizadorTextoJava extends JFrame implements ActionListener {
    
    // Componentes de la interfaz
    private JTextArea txtEntrada;
    private JTextArea txtResultados;
    private JButton btnAnalizar;
    private JButton btnCargarArchivo;
    private JButton btnLimpiar;
    private JLabel lblInfo;
    
    public AnalizadorTextoJava() {
        // Configuracion de la ventana
        setTitle("Analizador de Texto en Java - Lenguaje Hibrido");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setResizable(false);
        
        // Informacion del sistema
        String sistemaOperativo = System.getProperty("os.name");
        String versionJava = System.getProperty("java.version");
        
        lblInfo = new JLabel("Sistema: " + sistemaOperativo + " | Java: " + versionJava);
        lblInfo.setBounds(20, 10, 750, 25);
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 11));
        add(lblInfo);
        
        // Etiqueta entrada
        JLabel lblEntrada = new JLabel("Texto a analizar:");
        lblEntrada.setBounds(20, 40, 200, 25);
        add(lblEntrada);
        
        // Area de texto entrada
        txtEntrada = new JTextArea();
        txtEntrada.setLineWrap(true);
        txtEntrada.setWrapStyleWord(true);
        JScrollPane scrollEntrada = new JScrollPane(txtEntrada);
        scrollEntrada.setBounds(20, 70, 750, 150);
        add(scrollEntrada);
        
        // Panel de botones
        JPanel panelBotones = new JPanel();
        panelBotones.setBounds(20, 230, 750, 40);
        panelBotones.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        btnAnalizar = new JButton("Analizar Texto");
        btnCargarArchivo = new JButton("Cargar Archivo");
        btnLimpiar = new JButton("Limpiar");
        
        btnAnalizar.addActionListener(this);
        btnCargarArchivo.addActionListener(this);
        btnLimpiar.addActionListener(this);
        
        panelBotones.add(btnAnalizar);
        panelBotones.add(btnCargarArchivo);
        panelBotones.add(btnLimpiar);
        
        add(panelBotones);
        
        // Etiqueta resultados
        JLabel lblResultados = new JLabel("Resultados del analisis:");
        lblResultados.setBounds(20, 280, 200, 25);
        add(lblResultados);
        
        // Area de texto resultados
        txtResultados = new JTextArea();
        txtResultados.setEditable(false);
        txtResultados.setBackground(Color.LIGHT_GRAY);
        txtResultados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultados = new JScrollPane(txtResultados);
        scrollResultados.setBounds(20, 310, 750, 240);
        add(scrollResultados);
        
        // Centrar ventana
        setLocationRelativeTo(null);
    }
    
    // Clase para almacenar resultados
    class Resultados {
        int totalPalabras = 0;
        int totalEspacios = 0;
        int totalSaltos = 0;
        int vocalesMinusculas = 0;
        int vocalesMayusculas = 0;
        int simbolosPuntuacion = 0;
        int totalNumeros = 0;
        ArrayList<String> palabrasTildadas = new ArrayList<>();
        ArrayList<String> palabrasDiptongo = new ArrayList<>();
        ArrayList<String> palabrasHiato = new ArrayList<>();
    }
    
    // Metodo para verificar si es vocal minuscula
    private boolean esVocalMinuscula(char c) {
        return "aeiou".indexOf(c) != -1;
    }
    
    // Metodo para verificar si es vocal mayuscula
    private boolean esVocalMayuscula(char c) {
        return "AEIOU".indexOf(c) != -1;
    }
    
    // Metodo para verificar si contiene vocal tildada
    private boolean tieneVocalTildada(String palabra) {
        return palabra.matches(".*[áéíóúÁÉÍÓÚüÜöÖ].*");
    }
    
    // Metodo para verificar si es vocal fuerte
    private boolean esVocalFuerte(char c) {
        char lower = Character.toLowerCase(c);
        return "aeo".indexOf(lower) != -1;
    }
    
    // Metodo para verificar si es vocal debil
    private boolean esVocalDebil(char c) {
        char lower = Character.toLowerCase(c);
        return "iu".indexOf(lower) != -1;
    }
    
    // Metodo para verificar si es vocal
    private boolean esVocal(char c) {
        return esVocalFuerte(c) || esVocalDebil(c);
    }
    
    // Metodo para detectar diptongo
    private boolean tieneDiptongo(String palabra) {
        for (int i = 0; i < palabra.length() - 1; i++) {
            char c1 = palabra.charAt(i);
            char c2 = palabra.charAt(i + 1);
            
            // Vocal fuerte + vocal debil o viceversa
            if ((esVocalFuerte(c1) && esVocalDebil(c2)) || 
                (esVocalDebil(c1) && esVocalFuerte(c2))) {
                return true;
            }
            
            // Dos vocales debiles
            if (esVocalDebil(c1) && esVocalDebil(c2)) {
                return true;
            }
        }
        return false;
    }
    
    // Metodo para detectar hiato
private boolean tieneHiato(String palabra) {
    for (int i = 0; i < palabra.length() - 1; i++) {
        char c1 = palabra.charAt(i);
        char c2 = palabra.charAt(i + 1);
        
        // Dos vocales fuertes juntas: caer, aereo, heroe
        if (esVocalFuerte(c1) && esVocalFuerte(c2)) {
            return true;
        }
        
        // Vocal debil tonica (con tilde) + cualquier vocal: pais, Maria, rio
        if ("íúÍÚ".indexOf(c1) != -1 && esVocal(c2)) {
            return true;
        }
        
        // Cualquier vocal + vocal debil tonica: raiz, baul
        if (esVocal(c1) && "íúÍÚ".indexOf(c2) != -1) {
            return true;
        }
        
        // Dos vocales iguales: leer, creer
        if (esVocal(c1) && c1 == c2) {
            return true;
        }
    }
    return false;
}
    
    // Metodo para verificar si es simbolo de puntuacion
    private boolean esPuntuacion(char c) {
        return ".,;:!?-()\"'[]{}".indexOf(c) != -1;
    }
    
    // Metodo para analizar el texto
    private Resultados analizarTexto(String texto) {
        Resultados res = new Resultados();
        
        // Dividir en palabras
        String[] palabras = texto.split("\\s+");
        
        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                res.totalPalabras++;
                
                // Limpiar palabra de puntuacion para analisis
                String palabraLimpia = palabra.replaceAll("[.,;:!?()\"'\\[\\]{}]", "");
                
                if (tieneVocalTildada(palabraLimpia)) {
                    res.palabrasTildadas.add(palabra);
                }
                
                if (tieneDiptongo(palabraLimpia)) {
                    res.palabrasDiptongo.add(palabra);
                }
                
                if (tieneHiato(palabraLimpia)) {
                    res.palabrasHiato.add(palabra);
                }
            }
        }
        
        // Analizar caracter por caracter
        for (char c : texto.toCharArray()) {
            if (c == ' ') {
                res.totalEspacios++;
            }
            
            if (c == '\n') {
                res.totalSaltos++;
            }
            
            if (esVocalMinuscula(c)) {
                res.vocalesMinusculas++;
            }
            
            if (esVocalMayuscula(c)) {
                res.vocalesMayusculas++;
            }
            
            if (esPuntuacion(c)) {
                res.simbolosPuntuacion++;
            }
            
            if (Character.isDigit(c)) {
                res.totalNumeros++;
            }
        }
        
        return res;
    }
    
    // Metodo para formatear resultados
    private String formatearResultados(Resultados res) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("========================================\n");
        sb.append("       RESULTADOS DEL ANALISIS\n");
        sb.append("========================================\n\n");
        
        sb.append("Cantidades:\n");
        sb.append("  Total de palabras: ").append(res.totalPalabras).append("\n");
        sb.append("  Total de espacios en blanco: ").append(res.totalEspacios).append("\n");
        sb.append("  Total de saltos de linea: ").append(res.totalSaltos).append("\n");
        sb.append("  Vocales minusculas (a,e,i,o,u): ").append(res.vocalesMinusculas).append("\n");
        sb.append("  Vocales mayusculas (A,E,I,O,U): ").append(res.vocalesMayusculas).append("\n");
        sb.append("  Simbolos de puntuacion: ").append(res.simbolosPuntuacion).append("\n");
        sb.append("  Total de numeros: ").append(res.totalNumeros).append("\n");
        
        sb.append("\n----------------------------------------\n");
        sb.append("Palabras con vocales tildadas: ").append(res.palabrasTildadas.size()).append("\n");
        if (!res.palabrasTildadas.isEmpty()) {
            sb.append("  Listado: ").append(String.join(", ", res.palabrasTildadas)).append("\n");
        }
        
        sb.append("\nPalabras con diptongo: ").append(res.palabrasDiptongo.size()).append("\n");
        if (!res.palabrasDiptongo.isEmpty()) {
            sb.append("  Listado: ").append(String.join(", ", res.palabrasDiptongo)).append("\n");
        }
        
        sb.append("\nPalabras con hiato: ").append(res.palabrasHiato.size()).append("\n");
        if (!res.palabrasHiato.isEmpty()) {
            sb.append("  Listado: ").append(String.join(", ", res.palabrasHiato)).append("\n");
        }
        
        sb.append("========================================\n");
        
        return sb.toString();
    }
    
    // Eventos de los botones
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAnalizar) {
            String texto = txtEntrada.getText();
            
            if (texto.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Por favor ingrese texto para analizar", 
                    "Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Resultados res = analizarTexto(texto);
            txtResultados.setText(formatearResultados(res));
        }
        else if (e.getSource() == btnCargarArchivo) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                public boolean accept(File f) {
                    return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
                }
                public String getDescription() {
                    return "Archivos de texto (*.txt)";
                }
            });
            
            int resultado = fileChooser.showOpenDialog(this);
            
            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivo = fileChooser.getSelectedFile();
                
                try {
                    BufferedReader reader = new BufferedReader(new FileReader(archivo));
                    StringBuilder contenido = new StringBuilder();
                    String linea;
                    
                    while ((linea = reader.readLine()) != null) {
                        contenido.append(linea).append("\n");
                    }
                    reader.close();
                    
                    txtEntrada.setText(contenido.toString());
                    
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, 
                        "Error al leer el archivo: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        else if (e.getSource() == btnLimpiar) {
            txtEntrada.setText("");
            txtResultados.setText("");
            txtEntrada.requestFocus();
        }
    }
    
    // Metodo principal
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                AnalizadorTextoJava analizador = new AnalizadorTextoJava();
                analizador.setVisible(true);
            }
        });
    }
}