package Entidades;

/**
 * Clase que representa una nota musical con nombre, figura y octava.
 */
public class NotaMusical {
    private Nota nota;
    private Figura figura;
    private int octava;

    public NotaMusical(Nota nota, Figura figura, int octava) {
        this.nota = nota;
        this.figura = figura;
        this.octava = octava;
    }

    public Nota getNota() { return nota; }
    public Figura getFigura() { return figura; }
    public int getOctava() { return octava; }

    public void setNota(Nota nota) { this.nota = nota; }
    public void setFigura(Figura figura) { this.figura = figura; }
    public void setOctava(int octava) { this.octava = octava; }

    public double getDuracionNegra() {
        return figura.getDuracion();
    }

    @Override
    public String toString() {
        return nota + " - " + figura + " - Octava " + octava;
    }
}