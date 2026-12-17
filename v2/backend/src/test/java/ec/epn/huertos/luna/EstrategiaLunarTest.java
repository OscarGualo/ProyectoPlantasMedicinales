package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.luna.CondicionLunar.Resultado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Patrón Estrategia de la condición lunar (diseño detallado, Parte IV, Figura 5; RV2-11 y RV2-12). Usa fases
 * fijas, sin base de datos ni efemérides reales, como {@link LunaTest}.
 */
class EstrategiaLunarTest {

    private static final ZoneId GYE = ZoneId.of("America/Guayaquil");
    private static final Instant HECHO = Instant.parse("2026-11-20T15:00:00Z");
    private static final Instant AHORA = Instant.parse("2026-12-01T12:00:00Z");

    private static ContextoEvaluacion contexto(Etapa etapa, String parte) {
        return new ContextoEvaluacion(7L, etapa, HECHO, GYE, parte);
    }

    @Nested
    @DisplayName("HU-029 · Preparación del suelo (RV2-12.1)")
    class Preparacion {

        private final ReglaPreparacion regla = new ReglaPreparacion();

        @Test
        @DisplayName("P-V2-06-02904 Luna oscura es conforme con MSG-51")
        void P_V2_06_02904_lunaOscuraEsConforme() {
            CondicionLunar c = regla.evaluar(Optional.of(FaseLunar.LUNA_OSCURA), contexto(Etapa.PREPARACION, null));
            assertThat(c.resultado()).isEqualTo(Resultado.CONFORME);
            assertThat(c.codigo()).isEqualTo("MSG-51");
            assertThat(c.mensaje()).isEqualTo("Condición lunar conforme para preparación de la tierra: fase luna oscura.");
            assertThat(c.fase()).isEqualTo(FaseLunar.LUNA_OSCURA);
        }

        @Test
        @DisplayName("P-V2-06-02905 Luna llena es no conforme con MSG-52 y luna oscura como fase admitida")
        void P_V2_06_02905_lunaLlenaNoEsConforme() {
            CondicionLunar c = regla.evaluar(Optional.of(FaseLunar.LUNA_LLENA), contexto(Etapa.PREPARACION, null));
            assertThat(c.resultado()).isEqualTo(Resultado.NO_CONFORME);
            assertThat(c.codigo()).isEqualTo("MSG-52");
            assertThat(c.mensaje()).isEqualTo("Condición lunar no conforme para preparación de la tierra: fase luna "
                    + "llena. Consulta las fases de referencia: luna oscura.");
        }

        @Test
        @DisplayName("P-V2-06-02906 Sin fase queda pendiente con MSG-53")
        void P_V2_06_02906_sinFaseQuedaPendiente() {
            CondicionLunar c = regla.evaluar(Optional.empty(), contexto(Etapa.PREPARACION, null));
            assertThat(c.resultado()).isEqualTo(Resultado.PENDIENTE);
            assertThat(c.codigo()).isEqualTo("MSG-53");
            assertThat(c.fase()).isNull();
            assertThat(c.conforme()).isFalse();
        }

        @Test
        void identificaSuCodigoYVersion() {
            assertThat(regla.etapa()).isEqualTo(Etapa.PREPARACION);
            assertThat(regla.codigo()).isEqualTo("LUNA_PREPARACION");
            assertThat(regla.version()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("HU-014 · Siembra como estrategia (RV2-12.1)")
    class Siembra {

        private final ReglaSiembra regla = new ReglaSiembra();

        @ParameterizedTest
        @EnumSource(value = FaseLunar.class, names = {"LUNA_CRECIENTE", "LUNA_LLENA"})
        void crecienteOLlenaSonConformes(FaseLunar fase) {
            CondicionLunar c = regla.evaluar(Optional.of(fase), contexto(Etapa.SIEMBRA, null));
            assertThat(c.resultado()).isEqualTo(Resultado.CONFORME);
            assertThat(c.codigo()).isEqualTo("MSG-15");
        }

        @ParameterizedTest
        @EnumSource(value = FaseLunar.class, names = {"LUNA_OSCURA", "LUNA_MENGUANTE"})
        void oscuraOMenguanteNoSonConformes(FaseLunar fase) {
            CondicionLunar c = regla.evaluar(Optional.of(fase), contexto(Etapa.SIEMBRA, null));
            assertThat(c.resultado()).isEqualTo(Resultado.NO_CONFORME);
            assertThat(c.codigo()).isEqualTo("MSG-16");
        }

        @Test
        void comoEstrategiaDaElMismoResultadoQueLaEvaluacionDeV1() {
            for (FaseLunar fase : FaseLunar.values()) {
                assertThat(regla.evaluar(Optional.of(fase), contexto(Etapa.SIEMBRA, null)))
                        .isEqualTo(regla.evaluar(Optional.of(fase)));
            }
            assertThat(regla.evaluar(Optional.empty(), contexto(Etapa.SIEMBRA, null)).codigo()).isEqualTo("MSG-17");
            assertThat(regla.codigo()).isEqualTo("LUNA_SIEMBRA");
        }
    }

    @Nested
    @DisplayName("HU-030 · Cosecha según la parte (RV2-12.2 y RV2-12.3)")
    class Cosecha {

        private final ReglaCosecha regla = new ReglaCosecha();

        @ParameterizedTest(name = "{0} en {1} → {2}")
        @CsvSource({
                "HOJAS,LUNA_CRECIENTE,CONFORME",
                "Flores,LUNA_LLENA,CONFORME",
                "frutos,LUNA_MENGUANTE,NO_CONFORME",
                "HOJAS,LUNA_OSCURA,NO_CONFORME",
                "SEMILLAS,LUNA_MENGUANTE,CONFORME",
                "Raíces,LUNA_MENGUANTE,CONFORME",
                "RAICES,LUNA_LLENA,NO_CONFORME",
                "semillas,LUNA_CRECIENTE,NO_CONFORME"
        })
        void evaluaSegunLaParteRecolectada(String parte, FaseLunar fase, Resultado esperado) {
            CondicionLunar c = regla.evaluar(Optional.of(fase), contexto(Etapa.COSECHA, parte));
            assertThat(c.resultado()).isEqualTo(esperado);
            assertThat(c.codigo()).isEqualTo(esperado == Resultado.CONFORME ? "MSG-51" : "MSG-52");
        }

        @Test
        void elMensajeNombraLaParteYLasFasesAdmitidas() {
            CondicionLunar c = regla.evaluar(Optional.of(FaseLunar.LUNA_LLENA), contexto(Etapa.COSECHA, "RAICES"));
            assertThat(c.mensaje()).isEqualTo("Condición lunar no conforme para cosecha de raíces: fase luna llena. "
                    + "Consulta las fases de referencia: luna menguante.");
        }

        @Test
        void sinFaseQuedaPendiente() {
            CondicionLunar c = regla.evaluar(Optional.empty(), contexto(Etapa.COSECHA, "HOJAS"));
            assertThat(c.resultado()).isEqualTo(Resultado.PENDIENTE);
            assertThat(c.mensaje()).isEqualTo("Condición lunar pendiente para cosecha de hojas. Falta información de "
                    + "fase para la fecha del hecho. Comprueba su evaluación antes de acreditar el hito.");
        }

        @Test
        void sinParteCosechadaPideElCampoObligatorio() {
            assertThatThrownBy(() -> regla.evaluar(Optional.of(FaseLunar.LUNA_LLENA), contexto(Etapa.COSECHA, " ")))
                    .isInstanceOf(ErrorNegocio.class)
                    .hasMessageContaining("parte cosechada");
        }
    }

    @Nested
    @DisplayName("EvaluadorLunar · contexto de la estrategia (RV2-11.2)")
    class Evaluador {

        private final AtomicInteger consultas = new AtomicInteger();
        private Optional<FaseLunar> faseFija = Optional.of(FaseLunar.LUNA_OSCURA);
        private final CalculadoraFase calculadora = (instante, zona) -> {
            consultas.incrementAndGet();
            return faseFija;
        };
        private final EvaluadorLunar evaluador = new EvaluadorLunar(calculadora,
                List.of(new ReglaPreparacion(), new ReglaSiembra(), new ReglaCosecha()),
                Clock.fixed(AHORA, ZoneOffset.UTC));

        @Test
        @DisplayName("P-V2-07-02902 Una etapa sin regla se evalúa como no aplica sin consultar la fase")
        void P_V2_07_02902_etapaSinReglaNoAplica() {
            for (Etapa etapa : List.of(Etapa.CUIDADO, Etapa.BANO_PREVIO, Etapa.LIMPIEZA, Etapa.SECADO,
                    Etapa.EMPAQUETADO)) {
                EvaluacionLunar e = evaluador.evaluar(contexto(etapa, null));
                assertThat(e.getResultado()).isEqualTo(Resultado.NO_APLICA);
                assertThat(e.getFase()).isNull();
                assertThat(e.getCodigoMensaje()).isNull();
            }
            assertThat(consultas).hasValue(0);
        }

        @Test
        void eligeLaReglaDeLaEtapaYConservaVersionDelHechoEInstante() {
            EvaluacionLunar e = evaluador.evaluar(contexto(Etapa.PREPARACION, null));
            assertThat(e.getResultado()).isEqualTo(Resultado.CONFORME);
            assertThat(e.getFase()).isEqualTo(FaseLunar.LUNA_OSCURA);
            assertThat(e.getCodigoMensaje()).isEqualTo("MSG-51");
            assertThat(e.getActividadVersionId()).isEqualTo(7L);
            assertThat(e.getEvaluadaEn()).isEqualTo(AHORA);
            assertThat(consultas).hasValue(1);

            assertThat(evaluador.evaluar(contexto(Etapa.SIEMBRA, null)).getResultado())
                    .isEqualTo(Resultado.NO_CONFORME);
            assertThat(evaluador.evaluar(contexto(Etapa.COSECHA, "RAICES")).getResultado())
                    .isEqualTo(Resultado.NO_CONFORME);
        }

        @Test
        void reglaAplicableSinFaseQuedaPendiente() {
            faseFija = Optional.empty();
            assertThat(evaluador.evaluar(contexto(Etapa.SIEMBRA, null)).getResultado())
                    .isEqualTo(Resultado.PENDIENTE);
            assertThat(evaluador.evaluar(contexto(Etapa.COSECHA, "HOJAS")).getCodigoMensaje()).isEqualTo("MSG-53");
        }

        @Test
        void rechazaDosReglasParaLaMismaEtapa() {
            List<ReglaLunarPorEtapa> repetidas = List.of(new ReglaSiembra(), new ReglaSiembra());
            Clock reloj = Clock.systemUTC();
            assertThatThrownBy(() -> new EvaluadorLunar(calculadora, repetidas, reloj))
                    .isInstanceOf(IllegalStateException.class);
        }
    }
}
