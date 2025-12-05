/*
     INTEGRANTES DEL EQUIPO:
     1.- ANGUIANO GONZALES OMAR ALEJANDRO
     2.- GUERRERO CARRASCO CAMILA GERALDINE
     3.- SOSA MENDOZA NOLBERTO
     
     SISTEMAS OPERATIVOS  -  3ER SEMESTRE  -  GRUPO A
 
 */


import javax.swing.JOptionPane; 
import java.util.ArrayList; 
import java.util.List; 

public class PlanificacionProcesos_V1 { 
    
    static class Proceso { // define una clase interna que representa a un proceso individual
        String id; // identificador unico del proceso ejemplo p1 p2
        int tiempoLlegada; // momento en el que el proceso llega al sistema y esta listo para ejecutarse
        int tiempoEjecucion; // tiempo total de cpu que el proceso necesita para completarse tambien conocido como burst time
        int prioridad; // nivel de importancia del proceso se usa en colas multinivel
        int tiempoRestante; // tiempo de ejecucion que le queda al proceso inicialmente igual a tiempoejecucion
        int tiempoInicio; // momento en el que el proceso comienza a ejecutarse por primera vez
        int tiempoFinalizacion; // momento en el que el proceso termina completamente su ejecucion tambien conocido como tiempo de terminacion
        int tiempoEspera; // tiempo total que el proceso paso esperando en la cola listo para ser ejecutado
        int tiempoRespuesta; // tiempo transcurrido desde la llegada hasta la finalizacion del proceso tambien conocido como turnaround time
        List<Integer> tiemposEjecucion; // lista que registra en que unidades de tiempo se estuvo ejecutando el proceso esto se usa para el diagrama de gantt

        Proceso(String id, int llegada, int ejecucion, int prioridad) { // constructor de la clase proceso para inicializar sus atributos
            this.id = id; // asigna el identificador
            this.tiempoLlegada = llegada; // asigna el tiempo de llegada
            this.tiempoEjecucion = ejecucion; // asigna el tiempo de ejecucion total
            this.prioridad = prioridad; // asigna la prioridad
            this.tiempoRestante = ejecucion; // inicializa el tiempo restante con el tiempo de ejecucion
            this.tiempoInicio = -1; // inicializa el tiempo de inicio a menos uno para indicar que aun no ha comenzado
            this.tiempoFinalizacion = 0; // inicializa el tiempo de finalizacion
            this.tiempoEspera = 0; // inicializa el tiempo de espera
            this.tiempoRespuesta = 0; // inicializa el tiempo de respuesta
            this.tiemposEjecucion = new ArrayList<>(); // inicializa la lista para el diagrama de gantt
        }
    }

    public static void main(String[] args) { // metodo principal donde comienza la ejecucion del programa
        while (true) { // ciclo infinito para que el usuario pueda seleccionar y ejecutar multiples algoritmos
            String[] opciones = {"FCFS", "SNJ", "SRT", "ROUND ROBIN", "COLAS MULTINIVEL", "SALIR"}; // arreglo de cadenas con las opciones del menu
            int seleccion = JOptionPane.showOptionDialog(null, "Selecciona un Algoritmo de Planificacion", // muestra un cuadro de dialogo con las opciones y espera la seleccion del usuario
                                                         "Planificacion de Procesos", // titulo de la ventana
                                                         JOptionPane.DEFAULT_OPTION, // tipo de opcion predeterminada
                                                         JOptionPane.INFORMATION_MESSAGE, // tipo de mensaje de informacion
                                                         null, opciones, opciones[0]); // icono nulo el arreglo de opciones y la opcion inicial seleccionada
            
            if (seleccion == 5 || seleccion == -1) { // verifica si el usuario selecciono la opcion salir que tiene indice 5 o cerro la ventana con -1
                JOptionPane.showMessageDialog(null, "Saliendo del Programa"); // muestra un mensaje de despedida
                System.exit(0); // termina la ejecucion del programa
            }
            
            switch (seleccion) { // estructura de control para ejecutar el metodo correspondiente a la seleccion
                case 0: ejecutarFCFS(); break; // si seleccion es 0 ejecuta el algoritmo first come first served
                case 1: ejecutarSNJ(); break;// si seleccion es 1 ejecuta el algoritmo shortest job next
                case 2: ejecutarSRT(); break;// si seleccion es 2 ejecuta el algoritmo shortest remaining time
                case 3: ejecutarRoundRobin(); break;// si seleccion es 3 ejecuta el algoritmo round robin
                case 4: ejecutarColasMultinivel(); break;// si seleccion es 4 ejecuta el algoritmo de colas multinivel
            }
        }
    }

    private static int pedirNumeroProcesos() { // metodo para solicitar al usuario el numero de procesos a simular
        String entrada = JOptionPane.showInputDialog("Ingrese el numero de Procesos"); // muestra un cuadro de dialogo para la entrada de texto
        return Integer.parseInt(entrada); // convierte la cadena de entrada a un entero y la retorna
    }

    private static Proceso pedirDatosProceso(int posicion) { // metodo para solicitar los datos de un proceso en particular
        String id = "P" + (posicion + 1); // crea el identificador del proceso ejemplo p1 p2
        int llegada = Integer.parseInt(JOptionPane.showInputDialog("Tiempo de Llegada para " + id + "")); // pide y convierte el tiempo de llegada
        int ejecucion = Integer.parseInt(JOptionPane.showInputDialog("Tiempo de Ejecucion para " + id + "")); // pide y convierte el tiempo de ejecucion
        int prioridad = Integer.parseInt(JOptionPane.showInputDialog("Prioridad para " + id + " 1 o 2 para Multinivel")); // pide y convierte la prioridad
        return new Proceso(id, llegada, ejecucion, prioridad); // crea y retorna un nuevo objeto proceso con los datos ingresados
    }

    private static int pedirQuantum() { // metodo para solicitar el valor del quantum usado en round robin y colas multinivel
        return Integer.parseInt( JOptionPane.showInputDialog("Ingrese el Quantum")); // pide el valor del quantum
    }

    // metodo para calcular y mostrar los tiempos promedio de respuesta y espera ademas de los tiempos individuales
    private static void mostrarPromedios(Proceso[] procesos) {
        double sumaEspera = 0; // acumulador para la suma de todos los tiempos de espera
        double sumaRespuesta = 0; // acumulador para la suma de todos los tiempos de respuesta
        int n = procesos.length; // numero total de procesos
        StringBuilder mensaje = new StringBuilder(); // objeto para construir el mensaje que se mostrara en el dialogo

        mensaje.append("TIEMPO DE RESPUESTA \n"); // encabezado para los tiempos de respuesta
        for (Proceso p : procesos) { // ciclo para iterar sobre cada proceso
            // el tiempo de respuesta se calcula como el tiempo de finalizacion menos el tiempo de llegada
            p.tiempoRespuesta = p.tiempoFinalizacion - p.tiempoLlegada; 
            // el tiempo de espera se calcula como el tiempo de respuesta menos el tiempo de ejecucion
            p.tiempoEspera = p.tiempoRespuesta - p.tiempoEjecucion; 
            sumaEspera += p.tiempoEspera; // suma el tiempo de espera del proceso al total
            sumaRespuesta += p.tiempoRespuesta; // suma el tiempo de respuesta del proceso al total
            mensaje.append(p.id).append(" ").append(p.tiempoRespuesta).append("\n"); // añade el tiempo de respuesta individual al mensaje
        }
        double promedioRespuesta = sumaRespuesta / n; // calcula el promedio de tiempo de respuesta
        mensaje.append("TIEMPO DE RESPUESTA PROMEDIO: ").append(String.format("%.2f", promedioRespuesta)).append("\n\n"); // añade el promedio al mensaje

        mensaje.append("TIEMPO DE ESPERA \n"); // encabezado para los tiempos de espera
        for (Proceso p : procesos) { // ciclo para iterar de nuevo sobre cada proceso
            mensaje.append(p.id).append(" ").append(p.tiempoEspera).append("\n"); // añade el tiempo de espera individual al mensaje
        }
        double promedioEspera = sumaEspera / n; // calcula el promedio de tiempo de espera
        mensaje.append("TIEMPO DE ESPERA PROMEDIO: ").append(String.format("%.2f", promedioEspera)); // añade el promedio al mensaje

        // muestra el mensaje en un cuadro de dialogo usando html y pre para mantener el formato de texto fijo
        JOptionPane.showMessageDialog(null, "<html><pre>" + mensaje.toString() + "</pre></html>"); 
    }

    // metodo para mostrar el diagrama de gantt de la ejecucion de los procesos
    private static void mostrarGantt(Proceso[] procesos, String titulo) {
        int tiempoMax = 0; // variable para guardar el tiempo maximo de finalizacion de todos los procesos
        for (Proceso p : procesos) { // busca el tiempo de finalizacion mas alto
            if (p.tiempoFinalizacion > tiempoMax) {
                tiempoMax = p.tiempoFinalizacion;
            }
        }

        int longitudMaxId = 0; // variable para la longitud del id mas largo
        for (Proceso p : procesos) { // determina la longitud maxima de los ids para el formato
            if (p.id.length() > longitudMaxId) {
                longitudMaxId = p.id.length();
            }
        }
        int anchoEtiqueta = longitudMaxId + 3; // calcula el ancho para la etiqueta del id mas un separador

        int digitosMax = String.valueOf(tiempoMax).length(); // numero de digitos del tiempo maximo
        String formatoTiempo = "%" + digitosMax + "d  "; // crea una cadena de formato para alinear los numeros de tiempo
        int anchoCelda = digitosMax + 2; // calcula el ancho de cada celda en el diagrama

        StringBuilder gantt = new StringBuilder(titulo + "\n"); // inicializa el stringbuilder con el titulo
        gantt.append(" ".repeat(anchoEtiqueta)); // añade espacio para alinear la linea de tiempo
        for (int t = 0; t <= tiempoMax; t++) { // ciclo para crear la linea de tiempo
            gantt.append(String.format(formatoTiempo, t)); // añade la unidad de tiempo formateada
        }
        gantt.append("\n"); // salto de linea

        for (Proceso p : procesos) { // ciclo para dibujar la barra de gantt de cada proceso
            gantt.append(String.format("%-" + longitudMaxId + "s", p.id)); // añade el id del proceso alineado a la izquierda
            gantt.append(" | "); // separador

            for (int t = 0; t <= tiempoMax; t++) { // ciclo para iterar sobre las unidades de tiempo
                String celda; // contenido de la celda de la unidad de tiempo actual
                if (t == p.tiempoFinalizacion) { // si el tiempo actual es el de finalizacion
                    celda = "F" + " ".repeat(anchoCelda - 1); // marca con f de finalizacion
                } else if (t == p.tiempoInicio) { // si el tiempo actual es el de inicio
                    celda = "I" + " ".repeat(anchoCelda - 1); // marca con i de inicio
                } else if (p.tiemposEjecucion.contains(t)) { // si el proceso se ejecuto en este tiempo
                    celda = p.id.charAt(1) + " ".repeat(anchoCelda - 1); // usa el numero del proceso ejemplo 1 para p1
                } else { // si el proceso no se ejecuto en este tiempo
                    celda = " ".repeat(anchoCelda); // celda vacia
                }
                gantt.append(celda); // añade la celda al diagrama
            }
            gantt.append("\n"); // salto de linea para el siguiente proceso
        }

        // muestra el diagrama de gantt en un cuadro de dialogo
        JOptionPane.showMessageDialog(null, "<html><pre>" + gantt.toString() + "</pre></html>");
    }

    // implementacion del algoritmo first come first served fcfs
    private static void ejecutarFCFS() {
        int n = pedirNumeroProcesos(); // obtiene el numero de procesos
        Proceso[] procesos = new Proceso[n]; // crea un arreglo para almacenar los procesos
        for (int i = 0; i < n; i++) { // ciclo para pedir los datos de cada proceso
            procesos[i] = pedirDatosProceso(i);
        }

        // algoritmo de ordenamiento de burbuja para ordenar los procesos por tiempo de llegada ascendente
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (procesos[j].tiempoLlegada > procesos[j + 1].tiempoLlegada) { // si el proceso actual llego despues que el siguiente
                    Proceso temp = procesos[j]; // intercambio de procesos
                    procesos[j] = procesos[j + 1];
                    procesos[j + 1] = temp;
                }
            }
        }

        int tiempoActual = 0; // contador para simular el tiempo transcurrido
        for (Proceso p : procesos) { // ciclo para procesar cada proceso en el orden de llegada
            if (tiempoActual < p.tiempoLlegada) { // si la cpu esta inactiva hasta que llegue el proceso
                tiempoActual = p.tiempoLlegada; // el tiempo actual se adelanta al tiempo de llegada del proceso
            }
            p.tiempoInicio = tiempoActual; // el proceso comienza a ejecutarse ahora
            for (int k = 0; k < p.tiempoEjecucion; k++) { // ciclo para registrar las unidades de tiempo de ejecucion para el gantt
                p.tiemposEjecucion.add(tiempoActual + k);
            }
            tiempoActual += p.tiempoEjecucion; // el tiempo actual avanza por todo el tiempo de ejecucion del proceso
            p.tiempoFinalizacion = tiempoActual; // se registra el tiempo de finalizacion
        }

        mostrarPromedios(procesos); // muestra los promedios y tiempos individuales
        mostrarGantt(procesos, "GRÁFICO DE GANTT FCFS"); // muestra el diagrama de gantt
    }

    // implementacion del algoritmo shortest job next snf o sjf no apropiativo
    private static void ejecutarSNJ() {
        int n = pedirNumeroProcesos(); // obtiene el numero de procesos
        Proceso[] procesos = new Proceso[n]; // crea un arreglo para los procesos
        for (int i = 0; i < n; i++) { // ciclo para pedir los datos
            procesos[i] = pedirDatosProceso(i);
        }

        // ordenamiento inicial por tiempo de llegada para manejar los procesos que llegan primero
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (procesos[j].tiempoLlegada > procesos[j + 1].tiempoLlegada) {
                    Proceso temp = procesos[j];
                    procesos[j] = procesos[j + 1];
                    procesos[j + 1] = temp;
                }
            }
        }

        boolean[] completado = new boolean[n]; // arreglo para marcar si un proceso ya termino
        int tiempoActual = 0; // contador de tiempo
        int procesosCompletados = 0; // contador de procesos terminados

        while (procesosCompletados < n) { // el ciclo continua hasta que todos los procesos esten completados
            int posicion = -1; // indice del proceso con el menor tiempo de ejecucion
            int menorEjecucion = Integer.MAX_VALUE; // inicializa la menor ejecucion con el valor maximo de un entero

            for (int i = 0; i < n; i++) { // ciclo para buscar el proceso candidato
                // condiciones el proceso debe haber llegado su llegada debe ser menor o igual al tiempo actual
                // el proceso no debe estar completado
                // su tiempo de ejecucion debe ser menor que el menor tiempo encontrado hasta ahora
                if (procesos[i].tiempoLlegada <= tiempoActual && !completado[i] && 
                    procesos[i].tiempoEjecucion < menorEjecucion) {
                    menorEjecucion = procesos[i].tiempoEjecucion; // actualiza el menor tiempo de ejecucion
                    posicion = i; // guarda la posicion del proceso
                }
            }

            if (posicion != -1) { // si se encontro un proceso para ejecutar
                Proceso p = procesos[posicion]; // obtiene el proceso
                p.tiempoInicio = tiempoActual; // registra el tiempo de inicio
                for (int k = 0; k < p.tiempoEjecucion; k++) { // registra las unidades de ejecucion
                    p.tiemposEjecucion.add(tiempoActual + k);
                }
                tiempoActual += p.tiempoEjecucion; // el tiempo avanza por todo el tiempo de ejecucion
                p.tiempoFinalizacion = tiempoActual; // registra la finalizacion
                completado[posicion] = true; // marca el proceso como completado
                procesosCompletados++; // incrementa el contador de completados
            } else { // si no hay procesos listos en el tiempo actual
                tiempoActual++; // avanza el tiempo en una unidad para esperar la llegada de un proceso
            }
        }

        mostrarPromedios(procesos); // muestra los resultados
        mostrarGantt(procesos, "GRÁFICO DE GANTT SNJ"); // muestra el gantt
    }

    // implementacion del algoritmo shortest remaining time srt apropiativo
    private static void ejecutarSRT() {
        int n = pedirNumeroProcesos(); // obtiene el numero de procesos
        Proceso[] procesos = new Proceso[n]; // crea un arreglo para los procesos
        for (int i = 0; i < n; i++) { // ciclo para pedir los datos
            procesos[i] = pedirDatosProceso(i);
        }

        // ordenamiento inicial por tiempo de llegada
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (procesos[j].tiempoLlegada > procesos[j + 1].tiempoLlegada) {
                    Proceso temp = procesos[j];
                    procesos[j] = procesos[j + 1];
                    procesos[j + 1] = temp;
                }
            }
        }

        int tiempoActual = 0; // contador de tiempo
        int procesosCompletados = 0; // contador de procesos terminados

        while (procesosCompletados < n) { // el ciclo continua hasta que todos los procesos esten completados
            int posicion = -1; // indice del proceso con el menor tiempo restante
            int menorRestante = Integer.MAX_VALUE; // inicializa el menor tiempo restante con el valor maximo

            for (int i = 0; i < n; i++) { // ciclo para buscar el proceso candidato
                // condiciones el proceso debe haber llegado su tiempo restante debe ser mayor que cero
                // su tiempo restante debe ser menor que el menor restante encontrado hasta ahora
                if (procesos[i].tiempoLlegada <= tiempoActual && procesos[i].tiempoRestante > 0 && 
                    procesos[i].tiempoRestante < menorRestante) {
                    menorRestante = procesos[i].tiempoRestante; // actualiza el menor restante
                    posicion = i; // guarda la posicion del proceso
                }
            }

            if (posicion != -1) { // si se encontro un proceso para ejecutar
                Proceso p = procesos[posicion]; // obtiene el proceso
                if (p.tiempoInicio == -1) { // si es la primera vez que se ejecuta
                    p.tiempoInicio = tiempoActual; // registra el tiempo de inicio
                }
                p.tiemposEjecucion.add(tiempoActual); // registra la ejecucion de esta unidad de tiempo
                p.tiempoRestante--; // decrementa el tiempo restante
                tiempoActual++; // avanza el tiempo en una unidad
                if (p.tiempoRestante == 0) { // si el proceso ha terminado
                    p.tiempoFinalizacion = tiempoActual; // registra la finalizacion
                    procesosCompletados++; // incrementa el contador de completados
                }
            } else { // si no hay procesos listos
                tiempoActual++; // avanza el tiempo en una unidad
            }
        }

        mostrarPromedios(procesos); // muestra los resultados
        mostrarGantt(procesos, "GRÁFICO DE GANTT SRT"); // muestra el gantt
    }

    // implementacion del algoritmo round robin
    private static void ejecutarRoundRobin() {
        int n = pedirNumeroProcesos(); // obtiene el numero de procesos
        Proceso[] procesos = new Proceso[n]; // crea un arreglo para los procesos
        for (int i = 0; i < n; i++) { // ciclo para pedir los datos
            procesos[i] = pedirDatosProceso(i);
        }
        int quantum = pedirQuantum(); // obtiene el valor del quantum

        // ordenamiento inicial por tiempo de llegada
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (procesos[j].tiempoLlegada > procesos[j + 1].tiempoLlegada) {
                    Proceso temp = procesos[j];
                    procesos[j] = procesos[j + 1];
                    procesos[j + 1] = temp;
                }
            }
        }

        int tiempoActual = 0; // contador de tiempo
        int posicionActual = 0; // indice del proceso que se esta considerando en el arreglo

        while (true) { // ciclo principal de round robin
            boolean todosTerminados = true; // bandera para verificar si todos han terminado
            for (Proceso p : procesos) { // verifica si aun queda algun proceso con tiempo restante
                if (p.tiempoRestante > 0) {
                    todosTerminados = false;
                    break;
                }
            }
            if (todosTerminados) break; // sale del ciclo si todos han terminado

            Proceso p = procesos[posicionActual]; // obtiene el proceso actual segun la posicion
            // condiciones el proceso debe haber llegado y su tiempo restante debe ser mayor que cero
            if (p.tiempoLlegada <= tiempoActual && p.tiempoRestante > 0) {
                if (p.tiempoInicio == -1) { // si es la primera vez que se ejecuta
                    p.tiempoInicio = tiempoActual; // registra el tiempo de inicio
                }
                int unidadesAEjecutar = Math.min(quantum, p.tiempoRestante); // calcula cuantas unidades se ejecutaran el quantum o el restante
                for (int k = 0; k < unidadesAEjecutar; k++) { // ciclo para ejecutar las unidades
                    p.tiemposEjecucion.add(tiempoActual); // registra la ejecucion
                    tiempoActual++; // avanza el tiempo
                }
                p.tiempoRestante -= unidadesAEjecutar; // decrementa el tiempo restante
                if (p.tiempoRestante == 0) { // si el proceso termina
                    p.tiempoFinalizacion = tiempoActual; // registra la finalizacion
                }
            } else if (p.tiempoLlegada > tiempoActual) { // si el proceso actual aun no ha llegado
                tiempoActual++; // avanza el tiempo para esperar
            }
            posicionActual = (posicionActual + 1) % n; // avanza a la siguiente posicion en forma circular
        }

        mostrarPromedios(procesos); // muestra los resultados
        mostrarGantt(procesos, "GRÁFICO DE GANTT ROUND ROBIN"); // muestra el gantt
    }

    // implementacion del algoritmo de colas multinivel dos colas round robin y srt
    private static void ejecutarColasMultinivel() {
        int n = pedirNumeroProcesos(); // obtiene el numero de procesos
        Proceso[] todosProcesos = new Proceso[n]; // arreglo para todos los procesos
        for (int i = 0; i < n; i++) { // ciclo para pedir los datos
            todosProcesos[i] = pedirDatosProceso(i);
        }
        int quantum = pedirQuantum(); // obtiene el valor del quantum para la cola de round robin

        int conteoRR = 0, conteoSRT = 0; // contadores para el numero de procesos en cada cola
        for (Proceso p : todosProcesos) { // cuenta cuantos procesos van a cada cola segun su prioridad
            if (p.prioridad == 2) conteoRR++; // prioridad 1 va a round robin
            else if (p.prioridad == 1) conteoSRT++; // prioridad 2 va a srt
        }

        Proceso[] colaRR = new Proceso[conteoRR]; // arreglo para los procesos de round robin
        Proceso[] colaSRT = new Proceso[conteoSRT]; // arreglo para los procesos de srt
        int indiceRR = 0, indiceSRT = 0; // indices para llenar los arreglos de las colas
        for (Proceso p : todosProcesos) { // distribuye los procesos en sus respectivas colas
            if (p.prioridad == 2) colaRR[indiceRR++] = p;
            else if (p.prioridad == 1) colaSRT[indiceSRT++] = p;
        }

        // ejecucion de round robin cola de mayor prioridad
        if (conteoRR > 0) {
            // ordenamiento inicial por tiempo de llegada para la cola rr
            for (int i = 0; i < conteoRR - 1; i++) {
                for (int j = 0; j < conteoRR - i - 1; j++) {
                    if (colaRR[j].tiempoLlegada > colaRR[j + 1].tiempoLlegada) {
                        Proceso temp = colaRR[j];
                        colaRR[j] = colaRR[j + 1];
                        colaRR[j + 1] = temp;
                    }
                }
            }

            int tiempoActualRR = 0; // contador de tiempo para rr
            int posicionRR = 0; // indice de posicion para rr
            while (true) { // ciclo de ejecucion rr
                boolean terminado = true;
                for (Proceso p : colaRR) { // verifica si todos los de rr han terminado
                    if (p.tiempoRestante > 0) {
                        terminado = false;
                        break;
                    }
                }
                if (terminado) break; // si terminaron sale

                Proceso p = colaRR[posicionRR];
                if (p.tiempoLlegada <= tiempoActualRR && p.tiempoRestante > 0) { // si el proceso esta listo y tiene trabajo
                    if (p.tiempoInicio == -1) p.tiempoInicio = tiempoActualRR; // registra el inicio
                    int ejec = Math.min(quantum, p.tiempoRestante); // unidades a ejecutar
                    for (int k = 0; k < ejec; k++) { // ejecuta
                        p.tiemposEjecucion.add(tiempoActualRR++);
                    }
                    p.tiempoRestante -= ejec; // actualiza el restante
                    if (p.tiempoRestante == 0) p.tiempoFinalizacion = tiempoActualRR; // registra la finalizacion
                } else if (p.tiempoLlegada > tiempoActualRR) { // si aun no llega
                    tiempoActualRR++; // espera
                }
                posicionRR = (posicionRR + 1) % conteoRR; // avanza al siguiente en rr
            }
        }

        // ejecucion de srt cola de menor prioridad
        if (conteoSRT > 0) {
            // ordenamiento inicial por tiempo de llegada para la cola srt
            for (int i = 0; i < conteoSRT - 1; i++) {
                for (int j = 0; j < conteoSRT - i - 1; j++) {
                    if (colaSRT[j].tiempoLlegada > colaSRT[j + 1].tiempoLlegada) {
                        Proceso temp = colaSRT[j];
                        colaSRT[j] = colaSRT[j + 1];
                        colaSRT[j + 1] = temp;
                    }
                }
            }

            int tiempoActualSRT = 0; // contador de tiempo para srt
            int completadosSRT = 0; // contador de procesos terminados en srt
            while (completadosSRT < conteoSRT) { // ciclo de ejecucion srt
                int posicion = -1; // indice del proceso con menor restante
                int menorRestante = Integer.MAX_VALUE;
                for (int i = 0; i < conteoSRT; i++) { // busca el proceso srt candidato
                    if (colaSRT[i].tiempoLlegada <= tiempoActualSRT && colaSRT[i].tiempoRestante > 0 && 
                        colaSRT[i].tiempoRestante < menorRestante) {
                        menorRestante = colaSRT[i].tiempoRestante;
                        posicion = i;
                    }
                }
                if (posicion != -1) { // si se encuentra un proceso srt
                    Proceso p = colaSRT[posicion];
                    if (p.tiempoInicio == -1) p.tiempoInicio = tiempoActualSRT; // registra el inicio
                    p.tiemposEjecucion.add(tiempoActualSRT); // registra la ejecucion
                    p.tiempoRestante--; // actualiza el restante
                    tiempoActualSRT++; // avanza el tiempo
                    if (p.tiempoRestante == 0) { // si el proceso termina
                        p.tiempoFinalizacion = tiempoActualSRT; // registra la finalizacion
                        completadosSRT++;
                    }
                } else { // si no hay procesos listos
                    tiempoActualSRT++; // espera
                }
            }
        } //"GRÁFICO DE GANTT ROUND ROBIN (Prioridad 1)"

        mostrarPromedios(todosProcesos); // muestra los resultados de todos los procesos
        if (conteoRR > 0) mostrarGantt(colaRR, "GRÁFICO DE SRT (Prioridad 1)"); // muestra el gantt de rr
        if (conteoSRT > 0) mostrarGantt(colaSRT, "GRÁFICO DE GANTT ROUND ROBIN (Prioridad 2)"); // muestra el gantt de srt
    }
}
