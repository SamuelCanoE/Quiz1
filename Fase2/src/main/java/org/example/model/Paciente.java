package org.example.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Paciente {

    private static final int INTENTOS_INICIALES = 3;

    private final int cc;
    private final int preferenciaRacion;
    private final String recetaMedica;
    private int intentosRestantes;
    private EstadoPaciente estado;

    public Paciente(int cc, int preferenciaRacion, String recetaMedica) {
        if (preferenciaRacion != 0 && preferenciaRacion != 1) {
            throw new IllegalArgumentException("preferenciaRacion debe ser 0 o 1");
        }
        if (recetaMedica == null || recetaMedica.isEmpty()) {
            throw new IllegalArgumentException("recetaMedica no puede ser nula o vacía");
        }
        this.cc = cc;
        this.preferenciaRacion = preferenciaRacion;
        this.recetaMedica = recetaMedica;
        this.intentosRestantes = INTENTOS_INICIALES;
        this.estado = EstadoPaciente.EN_ATENCION;
    }

    /**
     * Traduce la recetaMedica (ej: "AABCCAAABCC") en la cantidad exacta de
     * dosis requeridas por cada medicamento. Se usa un mapa de frecuencias
     * (Character -> Integer) porque lo relevante es CUÁNTAS dosis de cada
     * letra se necesitan, no el orden en que aparecen en la receta.
     */
    public Map<Character, Integer> obtenerRequerimientoMedico() {
        Map<Character, Integer> requerimiento = new HashMap<>();
        for (char letra : recetaMedica.toCharArray()) {
            requerimiento.merge(letra, 1, Integer::sum);
        }
        return requerimiento;
    }

    /**
     * Resta un intento. Si llega a 0, el paciente fallece inmediatamente.
     */
    public void perderIntento() {
        if (intentosRestantes > 0) {
            intentosRestantes--;
        }
        if (intentosRestantes <= 0) {
            this.estado = EstadoPaciente.MUERTO;
        }
    }

    public void sanar() {
        this.estado = EstadoPaciente.SANADO;
    }

    public boolean estaMuerto() {
        return estado == EstadoPaciente.MUERTO;
    }

    public boolean estaSanado() {
        return estado == EstadoPaciente.SANADO;
    }

    public int getCc() {
        return cc;
    }

    public int getPreferenciaRacion() {
        return preferenciaRacion;
    }

    public String getRecetaMedica() {
        return recetaMedica;
    }

    public int getIntentosRestantes() {
        return intentosRestantes;
    }

    public EstadoPaciente getEstado() {
        return estado;
    }

    /**
     * Dos pacientes se consideran iguales si tienen la misma CC.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Paciente)) return false;
        Paciente paciente = (Paciente) o;
        return cc == paciente.cc;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cc);
    }

    @Override
    public String toString() {
        return String.format(
                "Paciente{CC=%d, prefRacion=%d, receta='%s', intentosRestantes=%d, estado=%s}",
                cc, preferenciaRacion, recetaMedica, intentosRestantes, estado
        );
    }
}
