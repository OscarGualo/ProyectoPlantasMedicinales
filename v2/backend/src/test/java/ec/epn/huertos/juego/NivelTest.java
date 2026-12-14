package ec.epn.huertos.juego;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NivelTest {

    @Test
    @DisplayName("P-V2-10-03702 Aprendiz, Oficial o Maestro según los tipos de misión acreditados y el talento vigente")
    void niveles() {
        assertThat(Nivel.de(0, false)).isEqualTo(Nivel.APRENDIZ);
        assertThat(Nivel.de(1, true)).isEqualTo(Nivel.APRENDIZ);
        assertThat(Nivel.de(2, false)).isEqualTo(Nivel.OFICIAL);
        assertThat(Nivel.de(4, false)).isEqualTo(Nivel.OFICIAL);
        assertThat(Nivel.de(4, true)).isEqualTo(Nivel.MAESTRO);
        assertThat(Nivel.MAESTRO.criterio()).contains("cuatro tipos").contains("talento vigente");
    }
}
