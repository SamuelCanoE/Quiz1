package org.example;

import org.example.fase1.SimuladorFase1;
import org.example.model.Campamento;
import org.example.model.Paciente;
import org.example.model.ResultadosSimulacion;
import org.example.service.SimuladorSAHRService;
import org.example.util.GeneradorDatos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Main {

    private static final int MIN_PACIENTES_INICIALES = 20;
    private static final int MAX_PACIENTES_INICIALES = 30;

    public static void main(String[] args) {
        ejecutarFase1();
        ejecutarFase2();
    }

    /* Fase 1: se conserva la simulación original   */
    private static void ejecutarFase1() {
        System.out.println("FASE 1 - Simulación original");
        new SimuladorFase1().ejecutar();
        System.out.println();
    }

    /* Fase 2: Sistema de Asistencia Humanitaria y Refugiados (SAHR).  */
    private static void ejecutarFase2() {

        System.out.println("#  FASE 2 - Sistema de Asistencia Humanitaria y Refugiados  #");


        Random random = new Random();
        GeneradorDatos generadorDatos = new GeneradorDatos(random);

        List<Campamento> campamentos = new ArrayList<>();
        campamentos.add(new Campamento("Campamento 1"));
        campamentos.add(new Campamento("Campamento 2"));
        campamentos.add(new Campamento("Campamento 3"));

        int cantidadPacientesIniciales = MIN_PACIENTES_INICIALES
                + random.nextInt(MAX_PACIENTES_INICIALES - MIN_PACIENTES_INICIALES + 1);
        List<Paciente> loteInicial = generadorDatos.generarLotePacientes(cantidadPacientesIniciales);
        campamentos.get(0).getFilaPacientes().addAll(loteInicial);

        System.out.println("Se crearon " + cantidadPacientesIniciales
                + " pacientes iniciales en " + campamentos.get(0).getNombre() + ".");
        System.out.println();

        SimuladorSAHRService simulador = new SimuladorSAHRService(campamentos, generadorDatos);
        ResultadosSimulacion resultados = simulador.ejecutarSimulacion();

        imprimirReporteFinal(resultados);
    }

    private static void imprimirReporteFinal(ResultadosSimulacion resultados) {
        System.out.println();
        System.out.println("RESULTADOS FINALES (FASE 2)");
        System.out.println("Pacientes sanados: " + resultados.getTotalSanados());
        System.out.println("Pacientes fallecidos: " + resultados.getTotalMuertos());

        System.out.println();
        System.out.println("Inventario INICIAL por campamento");
        for (Map.Entry<String, Map<Character, Integer>> entrada
                : resultados.getInventarioInicialPorCampamento().entrySet()) {
            System.out.println(entrada.getKey() + ": " + entrada.getValue());
        }

        System.out.println();
        System.out.println("Inventario FINAL por campamento");
        for (Map.Entry<String, Map<Character, Integer>> entrada
                : resultados.getInventarioFinalPorCampamento().entrySet()) {
            System.out.println(entrada.getKey() + ": " + entrada.getValue());
        }
    }
}
