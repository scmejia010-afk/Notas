import Entidades.NotaMusical;
import Entidades.Nota;
import javax.sound.midi.*;

public class ReproductorAudioMIDI {

    private Synthesizer sintetizador;
    private MidiChannel canal;

    public ReproductorAudioMIDI() throws MidiUnavailableException {
        sintetizador = MidiSystem.getSynthesizer();
        sintetizador.open();
        canal = sintetizador.getChannels()[0];
    }

    private int convertirANumero(NotaMusical n) {
        int base = 12 * (n.getOctava() + 1);
        switch (n.getNota()) {
            case DO: return base;
            case RE: return base + 2;
            case MI: return base + 4;
            case FA: return base + 5;
            case SOL: return base + 7;
            case LA: return base + 9;
            case SI: return base + 11;
            default: return base;
        }
    }

    public void reproducir(java.util.List<NotaMusical> lista, int tempo) {
        new Thread(() -> {
            try {
                double negraMs = 60000.0 / tempo;
                for (NotaMusical n : lista) {
                    int nota = convertirANumero(n);
                    int duracion = (int) (negraMs * n.getDuracionNegra());
                    canal.noteOn(nota, 90);
                    Thread.sleep(duracion);
                    canal.noteOff(nota);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void cerrar() {
        if (sintetizador.isOpen()) sintetizador.close();
    }
}