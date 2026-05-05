package org.example;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        BufferCafes buffer = new BufferCafes(5);

        Thread Cafetera = new Thread(new Maquina(buffer, 20));
        Thread Profesor1 = new Thread(new Profesor("Jose", buffer));
        Thread Profesor2 = new Thread(new Profesor("Antonio", buffer));
        Thread Profesor3 = new Thread(new Profesor("Mario", buffer));

        Cafetera.start();
        Profesor1.start();
        Profesor2.start();
        Profesor3.start();

        Cafetera.join();
        Profesor1.join();
        Profesor2.join();
        Profesor3.join();

        System.out.println("\nSimulación finalizada.");
    }
}