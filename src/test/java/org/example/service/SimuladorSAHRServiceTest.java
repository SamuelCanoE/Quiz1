package org.example.service;

import org.example.model.Campamento;
import org.example.model.Paciente;
import org.example.model.ResultadosSimulacion;
import org.example.util.GeneradorDatos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la lógica de negocio central del "Día de Triage":
 * Éxito, Espera, Traslado por escasez, Bloqueo logístico y Muerte.
 *
 * Estas pruebas llaman directamente a atenderCampamento (paquete-privado)
 * sobre campamentos armados a mano, para poder controlar de forma
 * determinista cada escenario sin depender del azar.
 */
class SimuladorSAHRServiceTest {

    private SimuladorSAHRService servicio;

    @BeforeEach
    void setUp() {
        List<Campamento> campamentos = new ArrayList<>();
        campamentos.add(new Campamento("C1"));
        campamentos.add(new Campamento("C2"));
        servicio = new SimuladorSAHRService(campamentos, new GeneradorDatos(new Random(42)));
    }

    @Test
    void exito_pacienteEsSanadoCuandoRacionYRecetaCoinciden() {
        Campamento c1 = new Campamento("C1");
        Campamento c2 = new Campamento("C2");

        Paciente paciente = new Paciente(1, 1, "AA");
        c1.getFilaPacientes().add(paciente);
        c1.getPilaRaciones().push(1); // tope coincide con la preferencia
        c1.agregarMedicamentos('A', 2);

        ResultadosSimulacion resultados = invocarAtenderCampamento(c1, c2);

        assertTrue(paciente.estaSanado());
        assertEquals(1, resultados.getTotalSanados());
        assertEquals(0, resultados.getTotalMuertos());
        assertTrue(c1.getPilaRaciones().isEmpty());
        assertEquals(0, (int) c1.getInventarioMedicamentos().getOrDefault('A', 0));
        assertTrue(c1.getFilaPacientes().isEmpty());
    }

    @Test
    void espera_pacienteVuelveAlFinalDeLaColaSiLaRacionDelTopeNoEsLaSuya() {
        Campamento c1 = new Campamento("C1");
        Campamento c2 = new Campamento("C2");

        // Dos pacientes: A prefiere 0, B prefiere 1. El tope de la pila es 1.
        Paciente pacienteA = new Paciente(1, 0, "X");
        Paciente pacienteB = new Paciente(2, 1, "X");
        c1.getFilaPacientes().add(pacienteA);
        c1.getFilaPacientes().add(pacienteB);

        c1.getPilaRaciones().push(0); // queda debajo
        c1.getPilaRaciones().push(1); // tope: coincide con B

        c1.agregarMedicamentos('X', 2);

        ResultadosSimulacion resultados = invocarAtenderCampamento(c1, c2);

        // A hace un ciclo de "espera" y luego, al liberarse la ración 0, también sana.
        assertTrue(pacienteA.estaSanado());
        assertTrue(pacienteB.estaSanado());
        assertEquals(2, resultados.getTotalSanados());
        assertTrue(resultados.getBitacora().stream().anyMatch(m -> m.contains("en ESPERA")));
    }

    @Test
    void escasez_pacienteEsTrasladadoInmediatamenteSiFaltanMedicamentos() {
        Campamento c1 = new Campamento("C1");
        Campamento c2 = new Campamento("C2");

        Paciente paciente = new Paciente(1, 0, "AAA");
        c1.getFilaPacientes().add(paciente);
        c1.getPilaRaciones().push(0);
        c1.agregarMedicamentos('A', 1); // insuficiente para "AAA"

        ResultadosSimulacion resultados = invocarAtenderCampamento(c1, c2);

        assertEquals(2, paciente.getIntentosRestantes());
        assertFalse(paciente.estaMuerto());
        assertTrue(c2.getFilaPacientes().contains(paciente));
        assertTrue(c1.getFilaPacientes().isEmpty());
        assertEquals(0, resultados.getTotalMuertos());
    }

    @Test
    void muerte_pacienteFalleceAlAgotarIntentosPorEscasez() {
        Campamento c1 = new Campamento("C1");
        Campamento c2 = new Campamento("C2");

        Paciente paciente = new Paciente(1, 0, "AAA");
        paciente.perderIntento(); // 2
        paciente.perderIntento(); // 1
        c1.getFilaPacientes().add(paciente);
        c1.getPilaRaciones().push(0);
        // Sin medicamentos suficientes -> tercer intento perdido -> muere

        ResultadosSimulacion resultados = invocarAtenderCampamento(c1, c2);

        assertTrue(paciente.estaMuerto());
        assertEquals(0, paciente.getIntentosRestantes());
        assertEquals(1, resultados.getTotalMuertos());
        assertFalse(c2.getFilaPacientes().contains(paciente));
    }

    @Test
    void bloqueoLogistico_trasladaATodosLosPacientesRestantesTrasUnaVueltaSinExito() {
        Campamento c1 = new Campamento("C1");
        Campamento c2 = new Campamento("C2");

        // 3 pacientes prefieren ración 1, pero el único elemento en la pila es 0.
        Paciente p1 = new Paciente(1, 1, "A");
        Paciente p2 = new Paciente(2, 1, "A");
        Paciente p3 = new Paciente(3, 1, "A");
        c1.getFilaPacientes().add(p1);
        c1.getFilaPacientes().add(p2);
        c1.getFilaPacientes().add(p3);

        c1.getPilaRaciones().push(0); // nunca coincide con la preferencia 1
        c1.agregarMedicamentos('A', 10); // medicamentos sobran para los tres

        ResultadosSimulacion resultados = invocarAtenderCampamento(c1, c2);

        assertTrue(c1.getFilaPacientes().isEmpty());
        assertEquals(3, c2.getFilaPacientes().size());
        for (Paciente p : List.of(p1, p2, p3)) {
            assertEquals(2, p.getIntentosRestantes());
            assertFalse(p.estaMuerto());
        }
        assertEquals(0, resultados.getTotalSanados());
        assertTrue(resultados.getBitacora().stream().anyMatch(m -> m.contains("BLOQUEO")));
    }

    /**
     * Invoca el método package-private atenderCampamento sobre un servicio
     * "fresco" construido con los campamentos indicados, para mantener cada
     * escenario de prueba completamente aislado y determinista.
     */
    private ResultadosSimulacion invocarAtenderCampamento(Campamento actual, Campamento siguiente) {
        List<Campamento> campamentos = List.of(actual, siguiente);
        SimuladorSAHRService servicioLocal = new SimuladorSAHRService(
                campamentos, new GeneradorDatos(new Random(1)));
        servicioLocal.atenderCampamento(actual, siguiente);
        return obtenerResultados(servicioLocal);
    }

    private ResultadosSimulacion obtenerResultados(SimuladorSAHRService servicioLocal) {
        // atenderCampamento no retorna resultados directamente; se accede a
        // través de un pequeño ejecutarSimulacion "vacío" no es necesario:
        // el propio método ya escribió en resultados internos, expuestos vía
        // el método público ejecutarSimulacion no aplica aquí, así que se usa
        // reflexión sencilla mediante el getter interno.
        return servicioLocal.getResultadosParaPruebas();
    }
}
