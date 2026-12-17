package ec.epn.huertos.comun;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Traduce los errores a la respuesta {codigo, mensaje, campo}. Nunca expone detalles internos.
 */
@Slf4j
@RestControllerAdvice
public class ManejadorErrores {

    static final String SOLICITUD_INVALIDA = "La solicitud no tiene un formato válido.";

    @ExceptionHandler(ErrorNegocio.class)
    ResponseEntity<RespuestaError> negocio(ErrorNegocio e) {
        Mensaje m = e.mensaje();
        return ResponseEntity.status(m.estadoHttp())
                .body(new RespuestaError(m.codigo(), e.getMessage(), e.campo()));
    }

    @Value("${huertos.clips.max-bytes:5242880}")
    private long maxBytesClip;

    @Value("${huertos.clips.max-duracion-ms:30000}")
    private int maxDuracionClip;

    /** Conserva la misma validación cuando el archivo se rechaza antes de llegar al servicio. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<RespuestaError> archivoGrande(MaxUploadSizeExceededException e, HttpServletRequest solicitud) {
        if (solicitud.getRequestURI().matches(".*/api/actividades/[^/]+/clip/?")) {
            return negocio(ErrorNegocio.campoObligatorio(LimitesClip.descripcion(maxBytesClip, maxDuracionClip), "clip"));
        }
        return negocio(ErrorNegocio.enCampo(Mensaje.MSG_07, "foto"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<RespuestaError> metodoNoAdmitido(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(e.getHeaders())
                .body(new RespuestaError("METODO_NO_ADMITIDO", "Esta operación no está disponible en el recurso solicitado.", null));
    }

    @ExceptionHandler({SolicitudInvalida.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class, BindException.class})
    ResponseEntity<RespuestaError> solicitudInvalida(Exception e) {
        return ResponseEntity.badRequest()
                .body(new RespuestaError("SOLICITUD_INVALIDA", SOLICITUD_INVALIDA, null));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<RespuestaError> noEncontrado(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new RespuestaError("NO_ENCONTRADO", "El recurso solicitado no existe.", null));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<RespuestaError> inesperado(Exception e) {
        log.error("Error no controlado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new RespuestaError("ERROR_INTERNO", "Ocurrió un error inesperado. Inténtalo nuevamente.", null));
    }
}
