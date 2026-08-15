package org.example.model;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Stack;

public class Campamento {

    private final String nombre;
    private final Queue<Paciente> filaPacientes;
    private final Stack<Integer> pilaRaciones;
    private final Map<Character, Integer> inventarioMedicamentos;

    public Campamento(String nombre) {
        this.nombre = nombre;
        this.filaPacientes = new LinkedList<>();
        this.pilaRaciones = new Stack<>();
        this.inventarioMedicamentos = new HashMap<>();
    }


    public boolean tieneMedicamentosSuficientes(String recetaMedica) {
        Map<Character, Integer> requerido = new HashMap<>();
        for (char letra : recetaMedica.toCharArray()) {
            requerido.merge(letra, 1, Integer::sum);
        }
        for (Map.Entry<Character, Integer> entry : requerido.entrySet()) {
            int disponible = inventarioMedicamentos.getOrDefault(entry.getKey(), 0);
            if (disponible < entry.getValue()) {
                return false;
            }
        }
        return true;
    }


    public void consumirMedicamentos(String recetaMedica) {
        for (char letra : recetaMedica.toCharArray()) {
            inventarioMedicamentos.merge(letra, -1, Integer::sum);
        }
    }


    public void agregarMedicamentos(char letra, int cantidad) {
        if (cantidad <= 0) return;
        inventarioMedicamentos.merge(letra, cantidad, Integer::sum);
    }

    public Map<Character, Integer> copiarInventario() {
        return new HashMap<>(inventarioMedicamentos);
    }

    public String getNombre() {
        return nombre;
    }

    public Queue<Paciente> getFilaPacientes() {
        return filaPacientes;
    }

    public Stack<Integer> getPilaRaciones() {
        return pilaRaciones;
    }

    public Map<Character, Integer> getInventarioMedicamentos() {
        return inventarioMedicamentos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Campamento)) return false;
        Campamento that = (Campamento) o;
        return Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    @Override
    public String toString() {
        return String.format(
                "Campamento{%s, pacientesEnCola=%d, racionesDisponibles=%d, inventarioMedicamentos=%s}",
                nombre, filaPacientes.size(), pilaRaciones.size(), inventarioMedicamentos
        );
    }
}
