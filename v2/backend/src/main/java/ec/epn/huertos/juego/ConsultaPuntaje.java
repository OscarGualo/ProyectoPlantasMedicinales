package ec.epn.huertos.juego;

import ec.epn.huertos.juego.JuegoDtos.FilaRanking;

import java.util.List;

/**
 * Ranking público de huertos de una campaña (diseño detallado, Figuras 3, 17 y 24). La implementa
 * {@link ServicioPuntaje}; sin identificador, la campaña vigente.
 */
public interface ConsultaPuntaje {

    List<FilaRanking> rankingPublico(Long campanaId);
}
