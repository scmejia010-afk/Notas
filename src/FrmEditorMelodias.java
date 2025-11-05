import Entidades.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.*;

public class FrmEditorMelodias extends JFrame {
    private java.util.List<NotaMusical> listaNotas = new ArrayList<>();
    private JTable tabla;
    private JTextField tempoField;
    private ReproductorAudioMIDI player;

    public FrmEditorMelodias() {
        setTitle("🎶 Editor de Melodías");
        setSize(850, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabla = new JTable(new DefaultTableModel(new Object[]{"#", "Nota", "Figura", "Octava"}, 0));
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        tempoField = new JTextField("120", 5);
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCargar = new JButton("Cargar");
        JButton btnReproducir = new JButton("Reproducir");

        panel.add(new JLabel("Tempo:"));
        panel.add(tempoField);
        panel.add(btnAgregar);
        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnGuardar);
        panel.add(btnCargar);
        panel.add(btnReproducir);

        add(panel, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarNota());
        btnEditar.addActionListener(e -> editarNota());
        btnEliminar.addActionListener(e -> eliminarNota());
        btnGuardar.addActionListener(e -> guardarArchivo());
        btnCargar.addActionListener(e -> cargarArchivo());
        btnReproducir.addActionListener(e -> reproducirMelodia());

        try {
            player = new ReproductorAudioMIDI();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al inicializar MIDI");
        }
    }

    private void agregarNota() {
        NotaMusical nueva = mostrarDialogoNota(null);
        if (nueva != null) {
            listaNotas.add(nueva);
            actualizarTabla();
        }
    }

    private void editarNota() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            NotaMusical editada = mostrarDialogoNota(listaNotas.get(fila));
            if (editada != null) {
                listaNotas.set(fila, editada);
                actualizarTabla();
            }
        }
    }

    private void eliminarNota() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            listaNotas.remove(fila);
            actualizarTabla();
        }
    }

    private void guardarArchivo() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Archivo.guardar(fc.getSelectedFile(), listaNotas);
                JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
            }
        }
    }

    private void cargarArchivo() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                listaNotas = Archivo.cargar(fc.getSelectedFile());
                actualizarTabla();
                JOptionPane.showMessageDialog(this, "Archivo cargado correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
            }
        }
    }

    private void reproducirMelodia() {
        try {
            int tempo = Integer.parseInt(tempoField.getText());
            player.reproducir(listaNotas, tempo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al reproducir.");
        }
    }

    private NotaMusical mostrarDialogoNota(NotaMusical actual) {
        JComboBox<Nota> cbNota = new JComboBox<>(Nota.values());
        JComboBox<Figura> cbFigura = new JComboBox<>(Figura.values());
        JSpinner spOctava = new JSpinner(new SpinnerNumberModel(4, 0, 8, 1));

        if (actual != null) {
            cbNota.setSelectedItem(actual.getNota());
            cbFigura.setSelectedItem(actual.getFigura());
            spOctava.setValue(actual.getOctava());
        }

        JPanel p = new JPanel(new GridLayout(3, 2, 5, 5));
        p.add(new JLabel("Nota:")); p.add(cbNota);
        p.add(new JLabel("Figura:")); p.add(cbFigura);
        p.add(new JLabel("Octava:")); p.add(spOctava);

        int r = JOptionPane.showConfirmDialog(this, p, "Editar Nota", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            return new NotaMusical((Nota) cbNota.getSelectedItem(), (Figura) cbFigura.getSelectedItem(), (Integer) spOctava.getValue());
        }
        return null;
    }

    private void actualizarTabla() {
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);
        for (int i = 0; i < listaNotas.size(); i++) {
            NotaMusical n = listaNotas.get(i);
            model.addRow(new Object[]{i + 1, n.getNota(), n.getFigura(), n.getOctava()});
        }
    }
}