package org.example;

import java.util.LinkedList;
import java.util.Queue;

public class BufferCafes {
    private final Queue<Cafe> bandeja = new LinkedList<>();
    private final int limite;
    private boolean finProduccion = false;

    public BufferCafes(int limite) {
        this.limite = limite;
    }

    public synchronized void colocar(Cafe cafe) throws InterruptedException {
        while (bandeja.size() == limite) {
            System.out.println("Cafetera espera: depósito lleno (" + bandeja.size() + ")");
            wait();
        }
        bandeja.add(cafe);
        System.out.println("Cafetera prepara y deposita Cafe-" + cafe.getNumero()
                + ". En depósito: " + bandeja.size());
        notifyAll();
    }

    public synchronized Cafe extraer(String quien) throws InterruptedException {
        while (bandeja.isEmpty() && !finProduccion) {
            System.out.println("Profesor " + quien + " espera: depósito vacío");
            wait();
        }
        if (bandeja.isEmpty()) return null;

        Cafe c = bandeja.poll();
        System.out.println("Profesor " + quien + " retira Cafe-" + c.getNumero()
                + ". En depósito: " + bandeja.size());
        notifyAll();
        return c;
    }

    public synchronized void terminarProduccion() {
        finProduccion = true;
        notifyAll();
    }
}