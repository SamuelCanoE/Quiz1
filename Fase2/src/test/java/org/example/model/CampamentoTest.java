package org.example.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CampamentoTest {

    @Test
    void tieneMedicamentosSuficientes_esVerdaderoCuandoElInventarioAlcanza() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 3);
        campamento.agregarMedicamentos('B', 2);

        assertTrue(campamento.tieneMedicamentosSuficientes("AAB"));
    }

    @Test
    void tieneMedicamentosSuficientes_esFalsoCuandoFaltaUnaDosis() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 2);

        assertFalse(campamento.tieneMedicamentosSuficientes("AAA"));
    }

    @Test
    void tieneMedicamentosSuficientes_esFalsoCuandoFaltaUnMedicamentoCompleto() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 5);

        assertFalse(campamento.tieneMedicamentosSuficientes("AB"));
    }

    @Test
    void consumirMedicamentos_descuentaExactamenteLasDosisDeLaReceta() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 5);
        campamento.agregarMedicamentos('B', 2);

        campamento.consumirMedicamentos("AAB");

        assertEquals(3, (int) campamento.getInventarioMedicamentos().get('A'));
        assertEquals(1, (int) campamento.getInventarioMedicamentos().get('B'));
    }

    @Test
    void agregarMedicamentos_acumulaCantidadesEnVezDeSobrescribir() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 2);
        campamento.agregarMedicamentos('A', 3);

        assertEquals(5, (int) campamento.getInventarioMedicamentos().get('A'));
    }

    @Test
    void agregarMedicamentos_ignoraCantidadesNoPositivas() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 0);
        campamento.agregarMedicamentos('A', -3);

        assertNull(campamento.getInventarioMedicamentos().get('A'));
    }

    @Test
    void copiarInventario_devuelveUnaCopiaIndependiente() {
        Campamento campamento = new Campamento("C1");
        campamento.agregarMedicamentos('A', 2);

        var copia = campamento.copiarInventario();
        copia.put('A', 100);

        assertEquals(2, (int) campamento.getInventarioMedicamentos().get('A'));
    }

    @Test
    void filaPacientes_respetaOrdenFIFO() {
        Campamento campamento = new Campamento("C1");
        Paciente p1 = new Paciente(1, 0, "A");
        Paciente p2 = new Paciente(2, 1, "B");

        campamento.getFilaPacientes().add(p1);
        campamento.getFilaPacientes().add(p2);

        assertEquals(p1, campamento.getFilaPacientes().poll());
        assertEquals(p2, campamento.getFilaPacientes().poll());
    }

    @Test
    void pilaRaciones_respetaOrdenLIFO() {
        Campamento campamento = new Campamento("C1");
        campamento.getPilaRaciones().push(0);
        campamento.getPilaRaciones().push(1);

        assertEquals(1, (int) campamento.getPilaRaciones().peek());
    }
}
