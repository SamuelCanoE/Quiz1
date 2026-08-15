package org.example.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acumula los resultados y la bitácora de todo el
 * "Día de Triage" para que el programa pueda exponer el resumen global exigido por el enunciado.
 */
public class ResultadosSimulacion {

    private int totalSanados = 0;
    private int totalMuertos = 0;
    private final List<String> bitacora = new ArrayList<>();
    private final Map<String, Map<Character, Integer>> inventarioInicialPorCampamento = new LinkedHashMap<>();
    private final Map<String, Map<Character, Integer>> inventarioFinalPorCampamento = new LinkedHashMap<>();

    public void registrarSanado() {
        totalSanados++;
    }

    public void registrarMuerto() {
        totalMuertos++;
    }

    public void agregarBitacora(String mensaje) {
        bitacora.add(mensaje);
    }

    public void registrarInventarioInicial(String nombreCampamento, Map<Character, Integer> inventario) {
        inventarioInicialPorCampamento.put(nombreCampamento, inventario);
    }

    public void registrarInventarioFinal(String nombreCampamento, Map<Character, Integer> inventario) {
        inventarioFinalPorCampamento.put(nombreCampamento, inventario);
    }

    public int getTotalSanados() {
        return totalSanados;
    }

    public int getTotalMuertos() {
        return totalMuertos;
    }

    public List<String> getBitacora() {
        return bitacora;
    }

    public Map<String, Map<Character, Integer>> getInventarioInicialPorCampamento() {
        return inventarioInicialPorCampamento;
    }

    public Map<String, Map<Character, Integer>> getInventarioFinalPorCampamento() {
        return inventarioFinalPorCampamento;
    }
}
