package ec.epn.huertos.foro;

import ec.epn.huertos.foro.ForoDtos.AportePublico;
import ec.epn.huertos.foro.ForoDtos.Pagina;

import java.util.List;

/** Aportes publicados del foro para la consulta pública (diseño detallado, Parte IV, Figuras 21 y 26). */
public interface ConsultaForo {

    List<AportePublico> publicados(Pagina p);
}
