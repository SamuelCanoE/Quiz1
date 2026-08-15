package org.example.util;

import org.example.model.Campamento;
import org.example.model.Paciente;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Encapsula toda la aleatoriedad del sistema: generación del lote inicial
 * de pacientes y el evento de aprovisionamiento diario de cada campamento
 * (raciones y medicamentos).
 */
public class GeneradorDatos {

    private static final char[] MEDICAMENTOS = {'A', 'B', 'C'};
    private static final int LONGITUD_MINIMA_RECETA = 2;
    private static final int LONGITUD_MAXIMA_RECETA = 6;
    private static final int MIN_RACIONES_POR_APROVISIONAMIENTO = 2;
    private static final int MAX_RACIONES_POR_APROVISIONAMIENTO = 6;
    private static final int MAX_DOSIS_POR_MEDICAMENTO = 6;

    private final Random random;
    private int siguienteCc = 1000;

    public GeneradorDatos(Random random) {
        this.random = random;
    }

    public GeneradorDatos() {
        this(new Random());
    }

    /**
     * Genera un lote de pacientes con CC, preferencia de ración y receta
     * médica aleatorias.
     */
    public List<Paciente> generarLotePacientes(int cantidad) {
        List<Paciente> lote = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            int cc = siguienteCc++;
            int preferenciaRacion = random.nextInt(2);
            String recetaMedica = generarRecetaMedica();
            lote.add(new Paciente(cc, preferenciaRacion, recetaMedica));
        }
        return lote;
    }

    public String generarRecetaMedica() {
        int longitud = LONGITUD_MINIMA_RECETA
                + random.nextInt(LONGITUD_MAXIMA_RECETA - LONGITUD_MINIMA_RECETA + 1);
        StringBuilder receta = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            receta.append(MEDICAMENTOS[random.nextInt(MEDICAMENTOS.length)]);
        }
        return receta.toString();
    }

    /**
     * Evento de aprovisionamiento: antes de iniciar la atención, inyecta
     * aleatoriamente raciones en la pila del campamento y dosis de
     * medicamentos en su inventario.
     */
    public void aprovisionar(Campamento campamento) {
        int cantidadRaciones = MIN_RACIONES_POR_APROVISIONAMIENTO
                + random.nextInt(MAX_RACIONES_POR_APROVISIONAMIENTO - MIN_RACIONES_POR_APROVISIONAMIENTO + 1);
        for (int i = 0; i < cantidadRaciones; i++) {
            campamento.getPilaRaciones().push(random.nextInt(2));
        }

        for (char medicamento : MEDICAMENTOS) {
            int dosis = random.nextInt(MAX_DOSIS_POR_MEDICAMENTO + 1);
            campamento.agregarMedicamentos(medicamento, dosis);
        }
    }
}
