## Descripción del proyecto

Este programa simula el funcionamiento de una **cafetería automática** instalada en la sala de profesores de un instituto. La máquina prepara cafés y los deposita en un búfer compartido con capacidad limitada, mientras que varios profesores retiran cafés del mismo búfer para consumirlos.

El objetivo principal es practicar **programación multihilo en Java**, resolviendo el clásico problema **productor-consumidor** mediante monitores (`synchronized`, `wait()`, `notifyAll()`).

---

## Diseño de clases

### `Cafe`

Representa una unidad de café con un número identificador. Se ha creado como clase independiente para que el depósito almacene **objetos reales** en vez de simples contadores, lo que hace el código más legible y extensible.

### `BufferCafes` (Monitor / Recurso compartido)

Es la clase central del programa. Representa el **depósito de cafés** y actúa como **monitor** que coordina el acceso concurrente entre la máquina y los profesores.

- Internamente utiliza una `Queue<Cafe>` (implementada con `LinkedList`) para almacenar los cafés.
- Tiene una capacidad máxima configurable (`limite`).
- Expone dos métodos `synchronized`:
    - `colocar(Cafe)` → usado por la máquina (productor).
    - `extraer(String)` → usado por los profesores (consumidores).
- Incluye un flag `finProduccion` que permite a los consumidores saber cuándo la máquina ha dejado de producir, facilitando la **terminación limpia** de todos los hilos.

### `Maquina` (Productor)

Implementa `Runnable`. Su tarea es producir un número determinado de cafés (20), con una pequeña pausa aleatoria simulando la preparación, y depositarlos en el búfer. Al terminar, llama a `terminarProduccion()` para avisar a los consumidores.

### `Docente` (Consumidor)

Implementa `Runnable`. Cada docente intenta retirar cafés del búfer en un bucle. Tras retirar uno, espera un tiempo aleatorio simulando que lo bebe. El bucle termina cuando `extraer()` devuelve `null` (no quedan cafés y la producción ha finalizado).

### `Main`

Crea el búfer compartido, instancia los hilos (1 máquina + 3 profesores), los arranca con `start()` y espera a que todos terminen con `join()`.

---

## Recurso compartido

El recurso compartido es la **cola interna (`bandeja`)** dentro de la clase `BufferCafes`. Todos los hilos (máquina y profesores) acceden a esta cola para depositar o retirar cafés.

---

## Clase que actúa como monitor

**`BufferCafes`** es el monitor. Concentra todo el estado compartido y los métodos sincronizados que regulan el acceso. Ningún otro hilo accede directamente a la cola; siempre pasan por los métodos `colocar()` y `extraer()`.

---

## Uso de `wait()` y `notifyAll()`

### `wait()`

- En **`colocar()`**: si la cola ha alcanzado el límite máximo (`bandeja.size() == limite`), la máquina se queda esperando hasta que un profesor retire un café y libere espacio.
- En **`extraer()`**: si la cola está vacía y la producción no ha terminado (`bandeja.isEmpty() && !finProduccion`), el profesor se queda esperando hasta que la máquina deposite un café o indique que ha terminado.

### `notifyAll()`

- En **`colocar()`**: después de depositar un café, se despierta a todos los hilos en espera (profesores que estuvieran esperando café).
- En **`extraer()`**: después de retirar un café, se despierta a todos los hilos en espera (la máquina si estaba esperando espacio libre).
- En **`terminarProduccion()`**: se despierta a todos para que los profesores que estén esperando café puedan comprobar el flag y terminar.

### ¿Por qué son necesarios?

- **`wait()`** evita la **espera activa** (*busy waiting*): en vez de comprobar continuamente si la condición se cumple, el hilo se suspende hasta recibir una señal, ahorrando CPU.
- **`notifyAll()`** garantiza que **todos los hilos bloqueados se despierten** y puedan reevaluar su condición. Usar `notify()` solo despertaría a uno, con riesgo de dejar hilos bloqueados indefinidamente.
- Juntos, `wait()` y `notifyAll()` **evitan condiciones de carrera** y garantizan que ni la máquina deposita en un búfer lleno ni los profesores retiran de un búfer vacío.

---

## Decisiones de diseño

### ¿Por qué `Queue` en vez de un contador entero?

El código original del enunciado sugiere que cada café tiene un identificador (`Cafe-7`). Usar una `Queue<Cafe>` permite:

- Almacenar **objetos reales** con su número, en vez de calcular el id a partir de contadores.
- Respetar el orden FIFO (el primer café producido es el primero en ser consumido).
- Hacer el código más claro y fácil de extender (por ejemplo, si en el futuro se quisieran añadir atributos al café como tipo o tamaño).

### ¿Por qué `Runnable` en vez de `extends Thread`?

- Implementar `Runnable` es la práctica recomendada en Java porque permite que las clases puedan extender de otra clase si fuera necesario.
- Favorece la **composición sobre la herencia**: el hilo es un mecanismo de ejecución, no la identidad de la clase.

### ¿Por qué un flag `finProduccion`?

- Sin este flag, los profesores no tienen forma de saber cuándo la máquina ha terminado. Se quedarían bloqueados en `wait()` esperando un café que nunca llegará.
- Al activar el flag y llamar a `notifyAll()`, los profesores se despiertan, comprueban que no hay más cafés y terminan limpiamente.

### Tiempos de `sleep`

- La máquina produce rápido (50-250 ms) y los profesores beben lento (1500-4500 ms) **a propósito**, para que el búfer se llene y se pueda observar en la consola el mensaje de espera por depósito lleno.
- Esto demuestra que la sincronización funciona correctamente en ambos sentidos (búfer lleno y búfer vacío).

---

## Ejecución

Al ejecutar `Main`, se mostrará por consola la interacción entre los hilos:

```
Cafetera prepara y deposita Cafe-1. En depósito: 1
Cafetera prepara y deposita Cafe-2. En depósito: 2
Cafetera prepara y deposita Cafe-3. En depósito: 3
Profesor Jose retira Cafe-1. En depósito: 2
Cafetera prepara y deposita Cafe-4. En depósito: 3
Cafetera prepara y deposita Cafe-5. En depósito: 4
Cafetera prepara y deposita Cafe-6. En depósito: 5
Cafetera espera: depósito lleno (5)
Profesor Mario retira Cafe-2. En depósito: 4
Cafetera prepara y deposita Cafe-7. En depósito: 5
...
Simulación finalizada.
```

La salida varía en cada ejecución porque los tiempos de espera son aleatorios y el planificador de hilos del sistema operativo decide el orden de ejecución.