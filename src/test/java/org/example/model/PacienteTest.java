package org.example.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PacienteTest {

    @Test
    void obtenerRequerimientoMedico_cuentaCadaLetraCorrectamente() {
        Paciente paciente = new Paciente(1, 0, "AABCCAAABCC");

        Map<Character, Integer> requerimiento = paciente.obtenerRequerimientoMedico();

        assertEquals(5, (int) requerimiento.get('A'));
        assertEquals(2, (int) requerimiento.get('B'));
        assertEquals(4, (int) requerimiento.get('C'));
        assertEquals(3, requerimiento.size());
    }

    @Test
    void constructor_inicializaIntentosRestantesEnTres() {
        Paciente paciente = new Paciente(1, 1, "AB");
        assertEquals(3, paciente.getIntentosRestantes());
        assertEquals(EstadoPaciente.EN_ATENCION, paciente.getEstado());
        assertFalse(paciente.estaMuerto());
        assertFalse(paciente.estaSanado());
    }

    @Test
    void perderIntento_reduceIntentosDeUnoEnUno() {
        Paciente paciente = new Paciente(1, 1, "AB");

        paciente.perderIntento();

        assertEquals(2, paciente.getIntentosRestantes());
        assertFalse(paciente.estaMuerto());
    }

    @Test
    void perderIntento_alLlegarACeroElPacienteMuereInmediatamente() {
        Paciente paciente = new Paciente(1, 1, "AB");

        paciente.perderIntento(); // 2
        paciente.perderIntento(); // 1
        paciente.perderIntento(); // 0 -> muere

        assertEquals(0, paciente.getIntentosRestantes());
        assertTrue(paciente.estaMuerto());
        assertEquals(EstadoPaciente.MUERTO, paciente.getEstado());
    }

    @Test
    void perderIntento_noBajaDeCero() {
        Paciente paciente = new Paciente(1, 1, "AB");
        for (int i = 0; i < 10; i++) {
            paciente.perderIntento();
        }
        assertEquals(0, paciente.getIntentosRestantes());
    }

    @Test
    void sanar_marcaElEstadoComoSanado() {
        Paciente paciente = new Paciente(1, 1, "AB");
        paciente.sanar();
        assertTrue(paciente.estaSanado());
        assertEquals(EstadoPaciente.SANADO, paciente.getEstado());
    }

    @Test
    void equalsYHashCode_seBasanUnicamenteEnLaCC() {
        Paciente paciente1 = new Paciente(555, 0, "AAA");
        Paciente paciente2 = new Paciente(555, 1, "BBB"); // misma CC, otros datos
        Paciente paciente3 = new Paciente(999, 0, "AAA");

        assertEquals(paciente1, paciente2);
        assertEquals(paciente1.hashCode(), paciente2.hashCode());
        assertNotEquals(paciente1, paciente3);
    }

    @Test
    void toString_incluyeLosDatosPrincipalesDelPaciente() {
        Paciente paciente = new Paciente(42, 1, "AB");
        String texto = paciente.toString();

        assertTrue(texto.contains("42"));
        assertTrue(texto.contains("AB"));
        assertTrue(texto.contains("EN_ATENCION"));
    }

    @Test
    void constructor_rechazaPreferenciaRacionInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Paciente(1, 5, "AB"));
    }

    @Test
    void constructor_rechazaRecetaMedicaVacia() {
        assertThrows(IllegalArgumentException.class, () -> new Paciente(1, 0, ""));
    }
}
