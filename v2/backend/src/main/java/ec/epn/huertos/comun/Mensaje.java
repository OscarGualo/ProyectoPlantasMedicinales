package ec.epn.huertos.comun;

import org.springframework.http.HttpStatus;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Catálogo de mensajes del sistema, MSG-01 a MSG-55 (ERS V2 §6.1). Los textos son literales de los criterios
 * de aceptación (Anexo A): los casos de prueba los comparan exactamente. Los valores entre llaves se reemplazan, en orden,
 * por los argumentos recibidos.
 */
public enum Mensaje {

    MSG_01("Usuario o contraseña incorrectos.", HttpStatus.UNAUTHORIZED),
    MSG_02("Tu sesión ha finalizado. Inicia sesión para continuar.", HttpStatus.UNAUTHORIZED),
    MSG_03("No tienes permiso para modificar la información de este huerto.", HttpStatus.FORBIDDEN),
    MSG_04("Completa el campo obligatorio: {campo}.", HttpStatus.BAD_REQUEST),
    MSG_05("La superficie debe ser un número mayor o igual a 0.", HttpStatus.BAD_REQUEST),
    MSG_06("Las coordenadas no son válidas: la latitud debe estar entre -90 y 90 y la longitud entre -180 y 180.",
            HttpStatus.BAD_REQUEST),
    MSG_07("La imagen debe estar en formato JPEG o PNG y pesar como máximo 5 MiB.", HttpStatus.BAD_REQUEST),
    MSG_08("La fecha y hora de la actividad no pueden ser posteriores al momento actual.", HttpStatus.BAD_REQUEST),
    MSG_09("La zona seleccionada no pertenece a este huerto.", HttpStatus.BAD_REQUEST),
    MSG_10("Selecciona un estado válido: sembrado, en crecimiento, cosechado o perdido.", HttpStatus.BAD_REQUEST),
    MSG_11("No se pudo guardar la fotografía. La actividad no se registró. Inténtalo nuevamente.",
            HttpStatus.SERVICE_UNAVAILABLE),
    MSG_12("Indica el motivo de la corrección.", HttpStatus.BAD_REQUEST),
    MSG_13("No se pudo cargar la vista 3D del huerto. Puedes consultar sus zonas y cultivos en la lista.",
            HttpStatus.OK),
    MSG_14("El huerto solicitado no existe o no está publicado.", HttpStatus.NOT_FOUND),
    MSG_15("Conforme con la condición lunar: la siembra se realizó en {fase}.", HttpStatus.OK),
    MSG_16("No conforme con la condición lunar: la siembra se realizó en {fase}. La práctica indica luna creciente o luna llena.",
            HttpStatus.OK),
    MSG_17("Pendiente de comprobación: no hay información de fase lunar para la fecha de la siembra.", HttpStatus.OK),
    MSG_18("Tu comunidad aún no tiene la insignia Documentación lunar: se necesita al menos una siembra con fotografía realizada en luna creciente o luna llena.",
            HttpStatus.OK),
    MSG_19("El cultivo seleccionado no pertenece a tu huerto.", HttpStatus.FORBIDDEN),
    MSG_20("El calendario lunar está disponible desde {fecha inicial} hasta {fecha final}.", HttpStatus.BAD_REQUEST),
    MSG_21("El huerto no tiene ubicación registrada y no puede publicarse en el mapa.", HttpStatus.BAD_REQUEST),
    MSG_22("Esta zona no tiene cultivos registrados.", HttpStatus.OK),
    MSG_23("Esta siembra no tiene correcciones registradas.", HttpStatus.OK),
    MSG_24("Este envío ya se registró con otros datos. Revisa el resultado antes de realizar un nuevo envío.",
            HttpStatus.CONFLICT),
    MSG_25("La siembra cambió desde que abriste la corrección. Revisa la versión vigente e inténtalo nuevamente.",
            HttpStatus.CONFLICT),
    MSG_26("No se pudo validar la solicitud. Actualiza la página e inténtalo nuevamente.",
            HttpStatus.FORBIDDEN),
    MSG_27("No se pudo guardar la actividad. Los cambios no se registraron. Inténtalo nuevamente.",
            HttpStatus.SERVICE_UNAVAILABLE),
    MSG_28("La información educativa proviene del catálogo del MSP. Selecciona una ficha institucional. "
            + "El contenido educativo es de lectura.", HttpStatus.BAD_REQUEST),
    MSG_29("La zona seleccionada no es una zona de cultivo.", HttpStatus.BAD_REQUEST),
    MSG_30("Revisa y acepta {documento} para continuar el registro.", HttpStatus.BAD_REQUEST),
    MSG_31("Reasigna los cultivos de esta zona antes de retirarla.", HttpStatus.CONFLICT),
    MSG_32("El MSP debe validar la versión actual del huerto antes de publicarla.", HttpStatus.CONFLICT),
    MSG_33("Revisa la observación del MSP: {motivo}.", HttpStatus.OK),
    MSG_34("La versión que abriste ya cambió. Revisa la versión vigente antes de decidir.", HttpStatus.CONFLICT),
    MSG_35("La cantidad supera las existencias disponibles de {recurso}. Revisa la cantidad que deseas retirar.",
            HttpStatus.CONFLICT),
    MSG_36("La ficha seleccionada no está disponible. Elige otra ficha activa del catálogo.", HttpStatus.BAD_REQUEST),
    MSG_37("Ingresa una cantidad mayor que cero.", HttpStatus.BAD_REQUEST),
    MSG_38("Completa los ítems pendientes del checklist antes de confirmar el hito.", HttpStatus.UNPROCESSABLE_CONTENT),
    MSG_39("Hito reportado. Sus puntos aparecerán en el ranking cuando el MSP verifique el respaldo vigente.",
            HttpStatus.OK),
    MSG_40("Tu aporte está pendiente de revisión por el líder de tu comunidad.", HttpStatus.OK),
    MSG_41("Dato no informado en la fuente autorizada.", HttpStatus.OK),
    MSG_42("Aún no hay huertos publicados para mostrar.", HttpStatus.OK),
    MSG_43("El mapa no está disponible. Puedes consultar los huertos en la lista.", HttpStatus.OK),
    MSG_44("No se ha confirmado el resultado del envío. Consulta el estado o reintenta el mismo envío.",
            HttpStatus.SERVICE_UNAVAILABLE),
    MSG_45("Revisa y acepta la versión vigente de {documento} para usar esta función.", HttpStatus.FORBIDDEN),
    MSG_46("Tu aporte requiere cambios: {motivo}.", HttpStatus.OK),
    MSG_47("No tienes permiso para realizar esta acción.", HttpStatus.FORBIDDEN),
    MSG_48("Caducidad no informada.", HttpStatus.OK),
    MSG_49("No pudimos iniciar la sesión. Espera {segundos} segundos antes de volver a intentar.",
            HttpStatus.TOO_MANY_REQUESTS),
    MSG_50("La actividad cambió desde que abriste la corrección. Revisa la versión vigente.", HttpStatus.CONFLICT),
    MSG_51("Condición lunar conforme para {labor}: fase {fase}.", HttpStatus.OK),
    MSG_52("Condición lunar no conforme para {labor}: fase {fase}. Consulta las fases de referencia: {fases admitidas}.",
            HttpStatus.OK),
    MSG_53("Condición lunar pendiente para {labor}. Falta información de fase para la fecha del hecho. "
            + "Comprueba su evaluación antes de acreditar el hito.", HttpStatus.OK),
    MSG_54("Indica por qué marcaste «{resultado}» en «{ítem}» antes de guardar la revisión.", HttpStatus.BAD_REQUEST),
    MSG_55("Registra el movimiento en {unidad}, que es la unidad de {recurso}.", HttpStatus.BAD_REQUEST);

    private static final Pattern MARCADOR = Pattern.compile("\\{[^}]+}");

    private final String plantilla;
    private final HttpStatus estadoHttp;

    Mensaje(String plantilla, HttpStatus estadoHttp) {
        this.plantilla = plantilla;
        this.estadoHttp = estadoHttp;
    }

    /** Identificador tal como aparece en los documentos, por ejemplo {@code MSG-04}. */
    public String codigo() {
        return name().replace('_', '-');
    }

    public HttpStatus estadoHttp() {
        return estadoHttp;
    }

    public String plantilla() {
        return plantilla;
    }

    /** Texto con los marcadores {…} reemplazados en orden por los argumentos. */
    public String texto(Object... argumentos) {
        Matcher m = MARCADOR.matcher(plantilla);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (m.find()) {
            String valor = i < argumentos.length ? String.valueOf(argumentos[i++]) : m.group();
            m.appendReplacement(sb, Matcher.quoteReplacement(valor));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
