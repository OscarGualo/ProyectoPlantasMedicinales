package ec.epn.huertos;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Límites del monolito modular (diseño detallado, Parte IV §1, Figuras 1 y 2; RC-I2-17 y HU-Q-10).
 *
 * <p>Cada paquete pertenece a un módulo M1–M12. Un módulo solo depende de los que el diseño permite, nunca hay
 * ciclos entre módulos y los repositorios solo se usan dentro de su propio módulo.
 *
 * <p>{@code fotos} guarda los archivos validados (bytes, tipo y huella) y lo usan M5 (foto de la planta) y M7
 * (evidencias). Se modela como el componente de plataforma {@code ARCHIVOS}, que solo depende de M1, para que la
 * foto de una planta no haga depender el catálogo del ciclo agrícola.
 */
class ArquitecturaModulosTest {

    enum Modulo { M1, M2, M3, M4, M5, M6, M7, M8, M9, M10, M11, M12, ARCHIVOS }

    private static final String RAIZ = "ec.epn.huertos.";

    private static final Map<String, Modulo> PAQUETES = Map.ofEntries(
            entry("acceso", Modulo.M1),
            entry("comunidades", Modulo.M2),
            entry("huertos", Modulo.M3), entry("cultivos", Modulo.M3),
            entry("institucional", Modulo.M4),
            entry("plantas", Modulo.M5), entry("aprender", Modulo.M5),
            entry("consulta", Modulo.M6),
            entry("actividades", Modulo.M7), entry("luna", Modulo.M7),
            entry("agenda", Modulo.M8),
            entry("bodega", Modulo.M9),
            entry("retos", Modulo.M10), entry("juego", Modulo.M10),
            entry("foro", Modulo.M11),
            entry("comun", Modulo.M12), entry("fotos", Modulo.ARCHIVOS));

    /**
     * Dependencias permitidas, además de M12 (que todos usan). M1 aporta {@code AutorizacionAmbito} a todo
     * servicio protegido; el resto sigue la Figura 2 del diseño.
     */
    private static final Map<Modulo, Set<Modulo>> PERMITIDAS = Map.ofEntries(
            entry(Modulo.M1, EnumSet.noneOf(Modulo.class)),
            entry(Modulo.M2, EnumSet.of(Modulo.M1, Modulo.M3)),
            entry(Modulo.M3, EnumSet.of(Modulo.M1, Modulo.M4, Modulo.M5)),
            entry(Modulo.M4, EnumSet.of(Modulo.M1)),
            entry(Modulo.M5, EnumSet.of(Modulo.M1, Modulo.ARCHIVOS)),
            entry(Modulo.M6, EnumSet.of(Modulo.M1, Modulo.M3, Modulo.M5, Modulo.M7, Modulo.M10, Modulo.M11)),
            entry(Modulo.M7, EnumSet.of(Modulo.M1, Modulo.M3, Modulo.M9, Modulo.ARCHIVOS)),
            entry(Modulo.M8, EnumSet.of(Modulo.M1, Modulo.M3)),
            entry(Modulo.M9, EnumSet.of(Modulo.M1, Modulo.M5)),
            entry(Modulo.M10, EnumSet.of(Modulo.M1, Modulo.M3, Modulo.M4, Modulo.M7)),
            entry(Modulo.M11, EnumSet.of(Modulo.M1, Modulo.M2)),
            entry(Modulo.M12, EnumSet.noneOf(Modulo.class)),
            entry(Modulo.ARCHIVOS, EnumSet.of(Modulo.M1)));

    /**
     * Deuda heredada de la V1: servicios que todavía leen repositorios de otro módulo. Cada fase que reescribe el
     * servicio la elimina de esta lista (F1 usuarios, F2 huertos y cultivos, F4 actividades, F7 retos). La lista
     * solo puede decrecer: la prueba falla si aparece un uso nuevo o si una excepción ya no existe.
     */
    private static final Set<String> DEUDA_V1 = Set.of(
            "ec.epn.huertos.actividades.ServicioActividades usa ec.epn.huertos.acceso.UsuarioRepositorio",
            "ec.epn.huertos.actividades.ServicioActividades usa ec.epn.huertos.cultivos.CultivoRepositorio",
            "ec.epn.huertos.actividades.ServicioActividades usa ec.epn.huertos.huertos.HuertoRepositorio",
            "ec.epn.huertos.cultivos.ServicioCultivos usa ec.epn.huertos.plantas.PlantaRepositorio",
            "ec.epn.huertos.retos.ServicioRetos usa ec.epn.huertos.huertos.HuertoRepositorio");

    private static JavaClasses clases;

    @BeforeAll
    static void importar() {
        clases = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("ec.epn.huertos");
    }

    private static Optional<Modulo> moduloDe(JavaClass clase) {
        String paquete = clase.getPackageName();
        if (!paquete.startsWith(RAIZ)) {
            return Optional.empty();
        }
        String primero = paquete.substring(RAIZ.length()).split("\\.")[0];
        return Optional.ofNullable(PAQUETES.get(primero));
    }

    @Test
    @DisplayName("Todo paquete de la aplicación pertenece a un módulo del diseño")
    void todoPaquetePerteneceAUnModulo() {
        Set<String> sinModulo = new TreeSet<>();
        for (JavaClass c : clases) {
            if (c.getPackageName().startsWith(RAIZ) && moduloDe(c).isEmpty()) {
                sinModulo.add(c.getPackageName());
            }
        }
        assertThat(sinModulo).as("paquetes sin módulo asignado en ArquitecturaModulosTest").isEmpty();
    }

    @Test
    @DisplayName("RC-I2-17 Cada módulo depende solo de los módulos permitidos por el diseño")
    void soloDependenciasPermitidas() {
        Set<String> violaciones = new TreeSet<>();
        for (JavaClass origen : clases) {
            Optional<Modulo> de = moduloDe(origen);
            if (de.isEmpty()) {
                continue;
            }
            for (Dependency d : origen.getDirectDependenciesFromSelf()) {
                Optional<Modulo> a = moduloDe(d.getTargetClass());
                if (a.isEmpty() || a.get() == de.get() || a.get() == Modulo.M12) {
                    continue;
                }
                if (!PERMITIDAS.get(de.get()).contains(a.get())) {
                    violaciones.add(de.get() + " → " + a.get() + ": " + origen.getName() + " usa "
                            + d.getTargetClass().getName());
                }
            }
        }
        assertThat(violaciones).isEmpty();
    }

    @Test
    @DisplayName("HU-Q-10 Las dependencias permitidas entre módulos no forman ciclos")
    void sinCiclosEntreModulos() {
        for (Modulo inicio : Modulo.values()) {
            Deque<Modulo> pendientes = new ArrayDeque<>(PERMITIDAS.get(inicio));
            Set<Modulo> vistos = new HashSet<>();
            while (!pendientes.isEmpty()) {
                Modulo m = pendientes.pop();
                assertThat(m).as("ciclo que vuelve a " + inicio).isNotEqualTo(inicio);
                if (vistos.add(m)) {
                    pendientes.addAll(PERMITIDAS.get(m));
                }
            }
        }
    }

    @Test
    @DisplayName("Un repositorio solo lo usa su propio módulo (salvo la deuda V1 registrada, que solo decrece)")
    void repositoriosSoloDentroDeSuModulo() {
        Set<String> violaciones = new TreeSet<>();
        for (JavaClass origen : clases) {
            Optional<Modulo> de = moduloDe(origen);
            if (de.isEmpty()) {
                continue;
            }
            for (Dependency d : origen.getDirectDependenciesFromSelf()) {
                JavaClass destino = d.getTargetClass();
                if (destino.getSimpleName().endsWith("Repositorio")
                        && !moduloDe(destino).equals(de)) {
                    violaciones.add(origen.getName() + " usa " + destino.getName());
                }
            }
        }
        assertThat(violaciones).as("usos de repositorios ajenos").isEqualTo(new TreeSet<>(DEUDA_V1));
    }
}
