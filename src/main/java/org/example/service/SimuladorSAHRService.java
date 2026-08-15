package org.example.service;

import org.example.interfaces.ISimuladorSAHR;
import org.example.model.Campamento;
import org.example.model.Paciente;
import org.example.model.ResultadosSimulacion;
import org.example.util.GeneradorDatos;

import java.util.List;
import java.util.Queue;

public class SimuladorSAHRService implements ISimuladorSAHR {

    /** Evitar bucle infinito. */
    private static final int MAX_DIAS = 500;

    private final List<Campamento> campamentos;
    private final GeneradorDatos generadorDatos;
    private final ResultadosSimulacion resultados;

    public SimuladorSAHRService(List<Campamento> campamentos, GeneradorDatos generadorDatos) {
        if (campamentos == null || campamentos.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos un campamento");
        }
        this.campamentos = campamentos;
        this.generadorDatos = generadorDatos;
        this.resultados = new ResultadosSimulacion();
    }

    @Override
    public ResultadosSimulacion ejecutarSimulacion() {
        capturarInventarios(resultados::registrarInventarioInicial);

        int dia = 1;
        while (quedanPacientesEnAlgunaCola() && dia <= MAX_DIAS) {
            resultados.agregarBitacora("Día " + dia + ": ");
            log("Día " + dia + ": ");

            for (int i = 0; i < campamentos.size(); i++) {
                Campamento actual = campamentos.get(i);
                Campamento siguiente = campamentos.get((i + 1) % campamentos.size());

                generadorDatos.aprovisionar(actual);
                String mensajeAprovisionamiento = String.format(
                        "[%s] Aprovisionamiento -> raciones en pila: %d, inventario medicamentos: %s",
                        actual.getNombre(), actual.getPilaRaciones().size(), actual.getInventarioMedicamentos());
                resultados.agregarBitacora(mensajeAprovisionamiento);
                log(mensajeAprovisionamiento);

                if (!actual.getFilaPacientes().isEmpty()) {
                    atenderCampamento(actual, siguiente);
                }
            }
            dia++;
        }

        capturarInventarios(resultados::registrarInventarioFinal);
        return resultados;
    }


    ResultadosSimulacion getResultadosParaPruebas() {
        return resultados;
    }

    private boolean quedanPacientesEnAlgunaCola() {
        return campamentos.stream().anyMatch(c -> !c.getFilaPacientes().isEmpty());
    }

    void atenderCampamento(Campamento campamento, Campamento siguienteCampamento) {
        Queue<Paciente> cola = campamento.getFilaPacientes();
        int contadorSinExito = 0;

        while (!cola.isEmpty()) {
            Paciente paciente = cola.poll();

            boolean condicionRacion = !campamento.getPilaRaciones().isEmpty()
                    && campamento.getPilaRaciones().peek() == paciente.getPreferenciaRacion();
            boolean condicionMedicamentos = campamento.tieneMedicamentosSuficientes(paciente.getRecetaMedica());

            if (condicionRacion && condicionMedicamentos) {
                // Éxito: se elimina la ración, se extraen los medicamentos, paciente SANADO.
                campamento.getPilaRaciones().pop();
                campamento.consumirMedicamentos(paciente.getRecetaMedica());
                paciente.sanar();
                resultados.registrarSanado();
                registrar(String.format("[%s] Paciente %s SANADO.", campamento.getNombre(), paciente));
                contadorSinExito = 0;

            } else if (condicionMedicamentos) {
                // Espera (ciclo): tiene medicinas pero la ración del tope no es la suya.
                cola.add(paciente);
                contadorSinExito++;
                registrar(String.format(
                        "[%s] Paciente %s en ESPERA (la ración del tope no coincide). Vuelve al final de la cola.",
                        campamento.getNombre(), paciente));

                if (contadorSinExito >= cola.size()) {
                    // Bloqueo logístico: nadie quiere la comida del tope tras una vuelta completa.
                    registrar(String.format(
                            "[%s] BLOQUEO LOGÍSTICO: se traslada toda la cola restante (%d pacientes) a %s.",
                            campamento.getNombre(), cola.size(), siguienteCampamento.getNombre()));
                    trasladarPorBloqueo(cola, campamento, siguienteCampamento);
                    break;
                }

            } else {
                // Traslado por escasez: no hay medicamentos suficientes.
                paciente.perderIntento();
                if (paciente.estaMuerto()) {
                    resultados.registrarMuerto();
                    registrar(String.format(
                            "[%s] Paciente %s FALLECIÓ (escasez de medicamentos, sin intentos restantes).",
                            campamento.getNombre(), paciente));
                } else {
                    registrar(String.format(
                            "[%s] Paciente %s trasladado a %s por ESCASEZ de medicamentos. Intentos restantes: %d.",
                            campamento.getNombre(), paciente, siguienteCampamento.getNombre(),
                            paciente.getIntentosRestantes()));
                    siguienteCampamento.getFilaPacientes().add(paciente);
                }
            }
        }
    }

    private void trasladarPorBloqueo(Queue<Paciente> cola, Campamento campamentoOrigen, Campamento siguienteCampamento) {
        while (!cola.isEmpty()) {
            Paciente paciente = cola.poll();
            paciente.perderIntento();
            if (paciente.estaMuerto()) {
                resultados.registrarMuerto();
                registrar(String.format(
                        "[%s] Paciente %s FALLECIÓ (bloqueo logístico, sin intentos restantes).",
                        campamentoOrigen.getNombre(), paciente));
            } else {
                registrar(String.format(
                        "[%s] Paciente %s trasladado a %s por BLOQUEO. Intentos restantes: %d.",
                        campamentoOrigen.getNombre(), paciente, siguienteCampamento.getNombre(),
                        paciente.getIntentosRestantes()));
                siguienteCampamento.getFilaPacientes().add(paciente);
            }
        }
    }

    private void registrar(String mensaje) {
        resultados.agregarBitacora(mensaje);
        log(mensaje);
    }

    private void log(String mensaje) {
        System.out.println(mensaje);
    }

    private void capturarInventarios(java.util.function.BiConsumer<String, java.util.Map<Character, Integer>> registrador) {
        for (Campamento campamento : campamentos) {
            registrador.accept(campamento.getNombre(), campamento.copiarInventario());
        }
    }
}
