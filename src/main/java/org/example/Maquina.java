package org.example;

public class Maquina implements Runnable {
    private final BufferCafes buffer;
    private final int cantidadTotal;

    public Maquina(BufferCafes buffer, int cantidadTotal) {
        this.buffer = buffer;
        this.cantidadTotal = cantidadTotal;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= cantidadTotal; i++) {
                Thread.sleep((long) (Math.random() * 200 + 50));
                buffer.colocar(new Cafe(i));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            buffer.terminarProduccion();
        }
    }
}