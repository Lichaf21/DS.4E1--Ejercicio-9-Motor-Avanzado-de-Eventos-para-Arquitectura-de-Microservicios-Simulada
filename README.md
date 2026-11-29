# DS.4E1--Ejercicio-9-Motor-Avanzado-de-Eventos-para-Arquitectura-de-Microservicios-Simulada

## Explicacion y Razonamiento de la Solucion

En este ejercicio avanzado para arquitectura de microservicios, aplique el patron Observer combinandolo con un bus de eventos centralizado (Event Bus) indexado por categorias y con control de excepciones por oyente.

El razonamiento de la solucion fue el siguiente:

* La clase Evento: Encapsula el tipo de evento y el payload de datos que se transmite a los servicios.
* La interfaz (ObservadorServicio): Define el contrato comun mediante el metodo procesarEvento y getNombreServicio. Al permitir que procesarEvento declare que puede lanzar excepciones, los servicios pueden reportar fallos en su ejecucion.
* El Sujeto Central (BusEventos): Gestiona un mapa concurrente (ConcurrentHashMap) que relaciona cada tipo de evento con su lista de suscriptores (CopyOnWriteArrayList). Al publicar un evento con el metodo publicar, busca la lista de oyentes asociada a esa clave y ejecuta el despache dentro de un bloque try-catch individual para cada observador.
* Los Observadores Concretos (ServicioEmail, ServicioFacturacion, ServicioAuditoria y ServicioInestable): Implementan la interfaz reaccionando asincronamente o procesando los datos. El ServicioInestable simula un fallo mediante una excepcion para demostrar que el bus continua notificando a los demas oyentes sin interrumpir el flujo del sistema.

Con esta estructura se logra un enrutamiento rapido y seguro de eventos en entornos distribuidos simulados.

<img width="1487" height="772" alt="image" src="https://github.com/user-attachments/assets/090b4669-ae1c-4117-b6ce-f6640a0af64d" />
