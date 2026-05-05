package org.example;

public class Profesor implements Runnable {
    private final String nombre;
    private final BufferCafes buffer;

    public Profesor(String nombre, BufferCafes buffer) {
        this.nombre = nombre;
        this.buffer = buffer;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Cafe c = buffer.extraer(nombre);
                if (c == null) break;
                Thread.sleep((long) (Math.random() * 3000 + 1500));
            }
            System.out.println(">> " + nombre + " ha terminado");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}