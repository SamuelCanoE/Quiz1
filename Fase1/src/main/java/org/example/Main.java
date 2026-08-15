package org.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        try {

            // 1. Crear
            // 1.1 Crear Cola Refugiados
            Queue<Integer> cola_refugiados = new LinkedList<>();

            // 1.2 Crear Pila Raciones
            Stack<Integer> pila_raciones = new Stack<>();

            // 2. Crear Datos en Cola

            // 2.1 Refugiados
            cola_refugiados.add(1);
            cola_refugiados.add(1);
            cola_refugiados.add(1);
            cola_refugiados.add(0);
            cola_refugiados.add(0);
            cola_refugiados.add(1);

            // 2.2 Raciones
            pila_raciones.add(1);
            pila_raciones.add(1);
            pila_raciones.add(0);
            pila_raciones.add(0);
            pila_raciones.add(0);
            pila_raciones.add(1);

            //aaa
            System.out.println("Refugiados OG: " + cola_refugiados);
            System.out.println("Raciones OG: " + pila_raciones);

            // 3. Proceso

            // 3.1 Comparar las 2 para ver si son iguales, elementos


            int comida_entregada = 0;
            int contador_bucle=0;
            while (!cola_refugiados.isEmpty() && !pila_raciones.isEmpty()) {

                // 3.2 Sacar los Primeros

                // 3.22 Primero en cola_refugiaos
                int primero_refugiados =  cola_refugiados.remove();

                // 3.23 Primero en pila pila_raciones
                int primero_raciones = pila_raciones.peek();

                // 4. Flujo

                if (primero_refugiados == primero_raciones) {

                    // Contador De Comida Entregada

                    pila_raciones.pop();
                    System.out.println("Se ha entregado una racion a un refugiado");
                    System.out.println("Refugiados Actual: " + cola_refugiados);
                    System.out.println("Raciones Actual: " + pila_raciones);

                    comida_entregada++;

                    contador_bucle=0;

                }
                else{
                    cola_refugiados.add(primero_refugiados);
                    contador_bucle++;

                }
                if (contador_bucle>=cola_refugiados.size()) {

                    System.out.println("Comida entregada: " + comida_entregada);

                    System.out.println("Refugiados Sin Comer: " +  cola_refugiados.size());
                    break;

                }

            }

        }
        catch (Exception e){
            System.out.println("Error en la sistema" + e);
        }

    }




}
