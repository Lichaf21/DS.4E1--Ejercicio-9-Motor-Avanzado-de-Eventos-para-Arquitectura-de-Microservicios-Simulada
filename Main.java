import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

// 1. Objeto Evento
class Evento {
    private String tipo;
    private String payload;

    public Evento(String tipo, String payload) {
        this.tipo = tipo;
        this.payload = payload;
    }

    public String getTipo() {
        return tipo;
    }

    public String getPayload() {
        return payload;
    }
}

// 2. Interfaz del Observador
interface ObservadorServicio {
    String getNombreServicio();
    void procesarEvento(Evento evento) throws Exception;
}

// 3. Bus de Eventos Centralizado (Sujeto / EventBus)
class BusEventos {
    private Map<String, List<ObservadorServicio>> suscriptores;

    public BusEventos() {
        this.suscriptores = new ConcurrentHashMap<>();
    }

    public void suscribir(String tipoEvento, ObservadorServicio o) {
        String tipoUpper = tipoEvento.toUpperCase();
        suscriptores.putIfAbsent(tipoUpper, new CopyOnWriteArrayList<>());
        suscriptores.get(tipoUpper).add(o);
        System.out.println("[BUS EVENTOS] Servicio '" + o.getNombreServicio() + "' suscrito al evento: " + tipoUpper);
    }

    public void desvincular(String tipoEvento, ObservadorServicio o) {
        String tipoUpper = tipoEvento.toUpperCase();
        if (suscriptores.containsKey(tipoUpper)) {
            suscriptores.get(tipoUpper).remove(o);
            System.out.println("[BUS EVENTOS] Servicio '" + o.getNombreServicio() + "' desvinculado del evento: " + tipoUpper);
        }
    }

    public void publicar(String tipoEvento, String payload) {
        String tipoUpper = tipoEvento.toUpperCase();
        Evento evento = new Evento(tipoUpper, payload);
        System.out.println("\n[EVENTO PUBLICADO] Tipo: " + tipoUpper + " | Payload: " + payload);

        List<ObservadorServicio> oyentes = suscriptores.get(tipoUpper);
        if (oyentes != null && !oyentes.isEmpty()) {
            for (ObservadorServicio oyente : oyentes) {
                try {
                    oyente.procesarEvento(evento);
                } catch (Exception e) {
                    System.out.println("[ERROR EN OYENTE] Fallo en servicio '" + oyente.getNombreServicio()
                            + "': " + e.getMessage() + " (Continuando despache a otros oyentes)");
                }
            }
        } else {
            System.out.println("[BUS EVENTOS] No hay servicios registrados para el evento: " + tipoUpper);
        }
    }
}

// 4. Observadores Concretos (Microservicios)
class ServicioEmail implements ObservadorServicio {
    @Override
    public String getNombreServicio() {
        return "ServicioEmail";
    }

    @Override
    public void procesarEvento(Evento evento) {
        System.out.println("[SERVICIO EMAIL] Enviando correo de bienvenida para: " + evento.getPayload());
    }
}

class ServicioFacturacion implements ObservadorServicio {
    @Override
    public String getNombreServicio() {
        return "ServicioFacturacion";
    }

    @Override
    public void procesarEvento(Evento evento) {
        System.out.println("[SERVICIO FACTURACION] Generando comprobante para pago: " + evento.getPayload());
    }
}

class ServicioAuditoria implements ObservadorServicio {
    @Override
    public String getNombreServicio() {
        return "ServicioAuditoria";
    }

    @Override
    public void procesarEvento(Evento evento) {
        System.out.println("[SERVICIO AUDITORIA] Registrando log -> Evento: " + evento.getTipo() + " | Datos: " + evento.getPayload());
    }
}

class ServicioInestable implements ObservadorServicio {
    @Override
    public String getNombreServicio() {
        return "ServicioInestable";
    }

    @Override
    public void procesarEvento(Evento evento) throws Exception {
        throw new Exception("Conexion rechazada por timeout en la base de datos.");
    }
}

// 5. Clase Principal Ejecutable
public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   MOTOR AVANZADO DE EVENTOS - MICROSERVICIOS     ");
        System.out.println("==================================================\n");

        BusEventos bus = new BusEventos();

        ObservadorServicio email = new ServicioEmail();
        ObservadorServicio facturacion = new ServicioFacturacion();
        ObservadorServicio auditoria = new ServicioAuditoria();
        ObservadorServicio inestable = new ServicioInestable();

        System.out.println("--- Configurando suscripciones de servicios ---");
        bus.suscribir("USUARIO_REGISTRADO", email);
        bus.suscribir("USUARIO_REGISTRADO", auditoria);
        bus.suscribir("PAGO_APROBADO", facturacion);
        bus.suscribir("PAGO_APROBADO", inestable);
        bus.suscribir("PAGO_APROBADO", auditoria);

        // Publicacion 1: UsuarioRegistrado
        bus.publicar("USUARIO_REGISTRADO", "ID: USR-501 | Email: juan@empresa.com");

        // Publicacion 2: PagoAprobado (Incluye servicio inestable con fallo capturado)
        bus.publicar("PAGO_APROBADO", "ID: PAG-8821 | Monto: $1250.00");

        // Desvincular servicio inestable y publicar nuevamente
        System.out.println("\n--- Desvinculando Servicio Inestable ---");
        bus.desvincular("PAGO_APROBADO", inestable);

        // Publicacion 3: PagoAprobado (Sin errores)
        bus.publicar("PAGO_APROBADO", "ID: PAG-8822 | Monto: $340.00");
    }
}
