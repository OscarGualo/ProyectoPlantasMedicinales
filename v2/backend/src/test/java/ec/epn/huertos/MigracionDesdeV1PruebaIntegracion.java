package ec.epn.huertos;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.sql.DataSource;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Ensayo de migración desde la V1 (diseño detallado, Parte III §6.1 a §6.5; corte V9). Sobre un PostgreSQL propio se
 * aplica la V1 tal como quedó entregada (V1 a V4), se cargan datos con la forma que escribía la aplicación de V1 y
 * se migra hasta la última versión. Luego se recorre la lista de aceptación de §6.5 y los datos de demostración de
 * V9 (RT-V2-01). No usa el contexto de Spring: Flyway corre igual que al arrancar la aplicación.
 */
class MigracionDesdeV1PruebaIntegracion {

    private static final Map<String, String> MARCADORES = Map.of("demo_password", "clave-demo");
    private static final byte[] FOTO = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x01, 0x02, 0x03, 0x04, (byte) 0xD9};

    private static PostgreSQLContainer postgres;
    private static JdbcClient db;
    private static Origen origen;

    /** Claves de control del origen (§6.1, paso 2) que deben recuperarse tras la migración. */
    private record Origen(long lider, long comunidad, long huerto, long zona, long plantaConCodigo,
                          long plantaSinCodigo, long cultivo, long foto, long actividad, long version1,
                          long version2, String sha256, Map<String, Integer> conteos) {
    }

    @BeforeAll
    static void migrarDesdeV1() throws Exception {
        postgres = new PostgreSQLContainer("postgres:17-alpine");
        postgres.start();
        DataSource ds = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        db = JdbcClient.create(ds);

        // 1. La base de V1 tal como se entregó (V1 a V4, con su demostración).
        flyway(ds).target("4").load().migrate();
        origen = cargarDatosV1();

        // 2. Cortes V5 a V9.
        flyway(ds).load().migrate();
    }

    @AfterAll
    static void detener() {
        if (postgres != null) {
            postgres.stop();
        }
    }

    private static org.flywaydb.core.api.configuration.FluentConfiguration flyway(DataSource ds) {
        return Flyway.configure().dataSource(ds).locations("classpath:db/migration").placeholders(MARCADORES);
    }

    /** Datos con la forma que guardaba la aplicación de V1: huerto publicado, plantas, una siembra corregida. */
    private static Origen cargarDatosV1() throws Exception {
        long lider = id("""
                INSERT INTO usuario (usuario, hash_contrasena, nombre, activo)
                VALUES ('lider.v1', crypt('clave', gen_salt('bf', 4)), 'Líder de V1', TRUE) RETURNING id""");
        long comunidad = id("INSERT INTO comunidad (nombre, contacto_responsable) VALUES ('Comunidad V1', "
                + "'privado@ejemplo.ec') RETURNING id");
        long huerto = id("""
                INSERT INTO huerto (comunidad_id, lider_id, nombre, provincia, parroquia, latitud, longitud,
                                    superficie_m2, diseno, tipo_cerca, publicado)
                VALUES (%d, %d, 'Huerto publicado en V1', 'Pichincha', 'Nayón', -0.15, -78.43, 20, 'camellones',
                        'Cerca viva', TRUE) RETURNING id""".formatted(comunidad, lider));
        long zona = id("""
                INSERT INTO zona (huerto_id, codigo, nombre, tipo, geometria)
                VALUES (%d, 'Z1', 'Camellón', 'CULTIVO', '{"x": 0, "z": 0, "ancho": 2, "largo": 1, "alto": 0.3}')
                RETURNING id""".formatted(huerto));
        String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(FOTO));
        long foto = db.sql("INSERT INTO foto (contenido, tipo_mime, tamano_bytes, sha256) VALUES (:c, 'image/jpeg', "
                        + ":t, :s) RETURNING id")
                .param("c", FOTO).param("t", FOTO.length).param("s", sha).query(Long.class).single();
        long conCodigo = id("""
                INSERT INTO planta (huerto_id, nombre_comun, nombre_cientifico, familia, fuente, catalogo_codigo, foto_id)
                VALUES (%d, 'Manzanilla', 'Matricaria chamomilla', 'Asteraceae', 'Catálogo MSP', 'MSP-MANZANILLA', %d)
                RETURNING id""".formatted(huerto, foto));
        long sinCodigo = id("""
                INSERT INTO planta (huerto_id, nombre_comun, nombre_cientifico, familia, fuente)
                VALUES (%d, 'Hierba local', 'Planta sin catálogo', 'Familia local', 'Saber de la comunidad')
                RETURNING id""".formatted(huerto));
        long cultivo = id("""
                INSERT INTO cultivo (huerto_id, planta_id, zona_id, estado, registrado_en, actualizado_en)
                VALUES (%d, %d, %d, 'SEMBRADO', '2026-06-01 09:00:00-05', '2026-06-01 09:00:00-05')
                RETURNING id""".formatted(huerto, conCodigo, zona));
        long actividad = id("""
                INSERT INTO actividad (cultivo_id, tipo, clave_envio, autor_id, registrada_en, huella_envio)
                VALUES (%d, 'SIEMBRA', gen_random_uuid(), %d, '2026-06-01 09:00:00-05', 'huella-v1')
                RETURNING id""".formatted(cultivo, lider));
        long v1 = id("""
                INSERT INTO actividad_version (actividad_id, numero, fecha_hecho, tecnica, descripcion, foto_id,
                                               autor_id, creada_en)
                VALUES (%d, 1, '2026-06-01 08:00:00-05', 'SEMILLAS', 'Siembra en luna creciente', %d, %d,
                        '2026-06-01 09:00:00-05') RETURNING id""".formatted(actividad, foto, lider));
        long v2 = id("""
                INSERT INTO actividad_version (actividad_id, numero, fecha_hecho, tecnica, descripcion, foto_id, motivo,
                                               autor_id, creada_en, clave_correccion, huella_correccion)
                VALUES (%d, 2, '2026-06-02 08:00:00-05', 'PLANTULAS', 'Corregida', %d, 'La fecha era otra', %d,
                        '2026-06-02 09:00:00-05', gen_random_uuid(), 'huella-correccion') RETURNING id"""
                .formatted(actividad, foto, lider));
        Map<String, Integer> conteos = new java.util.TreeMap<>();
        for (String t : List.of("usuario", "comunidad", "huerto", "zona", "planta", "cultivo", "foto", "actividad",
                "actividad_version")) {
            conteos.put(t, contar(t));
        }
        return new Origen(lider, comunidad, huerto, zona, conCodigo, sinCodigo, cultivo, foto, actividad, v1, v2, sha,
                conteos);
    }

    private static long id(String sql) {
        return db.sql(sql).query(Long.class).single();
    }

    private static int contar(String tabla) {
        return db.sql("SELECT count(*) FROM " + tabla).query(Integer.class).single();
    }

    private static String texto(String sql) {
        return db.sql(sql).query(String.class).single();
    }

    @Test
    @DisplayName("§6.5 Se recuperan los IDs y conteos de V1 de usuario, comunidad, huerto, zona, planta, cultivo, foto y actividad")
    void ids_y_conteos() {
        assertThat(contar("comunidad")).isEqualTo(origen.conteos().get("comunidad"));
        for (String t : List.of("huerto", "zona", "planta", "cultivo", "foto", "actividad", "actividad_version")) {
            assertThat(contar(t)).as(t).isEqualTo(origen.conteos().get(t));
        }
        // Los cortes solo agregan cuentas de demostración o de sistema; ninguna de V1 se pierde.
        assertThat(db.sql("SELECT usuario FROM usuario WHERE id > (SELECT max(id) FROM usuario WHERE usuario = "
                + "'lider.v1') ORDER BY usuario").query(String.class).list())
                .containsExactly("contenido.inicial", "moderador.demo", "msp.demo", "participante.demo");
        assertThat(contar("usuario")).isEqualTo(origen.conteos().get("usuario") + 4);
        assertThat(texto("SELECT usuario FROM usuario WHERE id = " + origen.lider())).isEqualTo("lider.v1");
        assertThat(texto("SELECT nombre FROM comunidad WHERE id = " + origen.comunidad())).isEqualTo("Comunidad V1");
        assertThat(db.sql("SELECT lider_id FROM huerto WHERE id = " + origen.huerto()).query(Long.class).single())
                .isEqualTo(origen.lider());
        assertThat(texto("SELECT codigo FROM zona WHERE id = " + origen.zona())).isEqualTo("Z1");
        assertThat(db.sql("SELECT planta_id FROM cultivo WHERE id = " + origen.cultivo()).query(Long.class).single())
                .isEqualTo(origen.plantaConCodigo());
    }

    @Test
    @DisplayName("§6.5 Las FK compuestas de planta y zona mantienen el aislamiento por huerto")
    void aislamiento_por_huerto() {
        long otro = db.sql("SELECT id FROM huerto WHERE id <> :h ORDER BY id LIMIT 1").param("h", origen.huerto())
                .query(Long.class).single();
        assertThatThrownBy(() -> db.sql("""
                        INSERT INTO cultivo (huerto_id, planta_id, zona_id, estado, registrado_en, actualizado_en)
                        VALUES (:otro, :planta, :zona, 'SEMBRADO', now(), now())""")
                .param("otro", otro).param("planta", origen.plantaConCodigo()).param("zona", origen.zona()).update())
                .hasMessageContaining("cultivo_");
    }

    @Test
    @DisplayName("§6.5 Versiones, motivos y autores coinciden; la foto conserva sus bytes y las versiones siguen siendo de solo inserción")
    void historial_y_fotos() {
        var versiones = db.sql("""
                        SELECT numero, tecnica, motivo, autor_id, foto_id FROM actividad_version
                         WHERE actividad_id = :a ORDER BY numero""")
                .param("a", origen.actividad()).query().listOfRows();
        assertThat(versiones).hasSize(2);
        assertThat(versiones.get(0)).containsEntry("numero", 1).containsEntry("tecnica", "SEMILLAS")
                .containsEntry("autor_id", origen.lider());
        assertThat(versiones.get(1)).containsEntry("numero", 2).containsEntry("motivo", "La fecha era otra");
        byte[] bytes = db.sql("SELECT contenido FROM foto WHERE id = " + origen.foto()).query(byte[].class).single();
        assertThat(bytes).isEqualTo(FOTO);
        assertThat(texto("SELECT sha256 FROM foto WHERE id = " + origen.foto())).isEqualTo(origen.sha256());
        assertThatThrownBy(() -> db.sql("UPDATE actividad_version SET descripcion = 'x' WHERE id = "
                + origen.version1()).update()).hasMessageContaining("solo inserción");
    }

    @Test
    @DisplayName("§6.5 Las labores antiguas son hechos del huerto con su detalle migrado")
    void hechos_migrados() {
        assertThat(db.sql("SELECT huerto_id FROM actividad WHERE id = " + origen.actividad()).query(Long.class).single())
                .isEqualTo(origen.huerto());
        assertThat(db.sql("""
                        SELECT count(*) FROM actividad_detalle_version
                         WHERE actividad_version_id IN (:v1, :v2) AND origen = 'V1_MIGRADA' AND huerto_id = :h""")
                .param("v1", origen.version1()).param("v2", origen.version2()).param("h", origen.huerto())
                .query(Integer.class).single()).isEqualTo(2);
    }

    @Test
    @DisplayName("§6.5 La planta con código recupera su versión institucional; la que no lo tiene queda en su ámbito privado")
    void plantas_y_catalogo() {
        var con = db.sql("""
                        SELECT p.foto_id, v.catalogo_codigo FROM planta p
                          JOIN ficha_catalogo_version v ON v.id = p.ficha_version_id WHERE p.id = :p""")
                .param("p", origen.plantaConCodigo()).query().singleRow();
        assertThat(con).containsEntry("catalogo_codigo", "MSP-MANZANILLA").containsEntry("foto_id", origen.foto());
        assertThat(db.sql("SELECT ficha_version_id FROM planta WHERE id = " + origen.plantaSinCodigo())
                .query(Long.class).optional()).isEmpty();
        assertThat(texto("SELECT fuente FROM planta WHERE id = " + origen.plantaSinCodigo()))
                .isEqualTo("Saber de la comunidad");
    }

    @Test
    @DisplayName("§6.3 y §6.5 El huerto publicado en V1 queda como revisión de origen y fuera de la consulta pública hasta su validación")
    void publicacion_heredada() {
        assertThat(texto("SELECT nombre FROM revision_huerto WHERE huerto_id = %d AND numero = 1"
                .formatted(origen.huerto()))).isEqualTo("Huerto publicado en V1");
        assertThat(contar("publicacion_huerto WHERE huerto_id = " + origen.huerto())).isZero();
        assertThat(contar("expediente_huerto WHERE huerto_id = " + origen.huerto())).isZero();
        // La relación heredada de líder no se convierte en una autorización del MSP sin evidencia.
        assertThat(contar("asignacion WHERE usuario_id = " + origen.lider())).isZero();
        assertThat(contar("aceptacion WHERE usuario_id = " + origen.lider())).isZero();
    }

    @Test
    @DisplayName("V9 · Índices de §5.5 y perfiles de demostración: participante, moderador, líderes integrantes, dos huertos publicados y foro")
    void demostracion_v9() {
        for (String indice : List.of("labor_planificada_huerto_aviso_idx", "referencia_evidencia_por_actividad",
                "aporte_tema_instante", "decision_foro_version_instante", "movimiento_bodega_recurso_idx",
                "expediente_huerto_envio_idx", "decision_msp_expediente_idx", "labor_planificada_huerto_fecha_idx")) {
            assertThat(contar("pg_indexes WHERE indexname = '" + indice + "'")).as(indice).isEqualTo(1);
        }
        assertThat(contar("asignacion a JOIN usuario u ON u.id = a.usuario_id "
                + "WHERE u.usuario = 'moderador.demo' AND a.permiso = 'MODERACION' AND a.ambito_territorial = 'EC'"))
                .isEqualTo(1);
        assertThat(contar("aceptacion a JOIN usuario u ON u.id = a.usuario_id WHERE u.usuario = 'participante.demo'"))
                .isEqualTo(3);
        assertThat(contar("integrante i JOIN usuario u ON u.id = i.usuario_id "
                + "WHERE u.usuario IN ('participante.demo', 'lider.demo1', 'lider.demo2', 'lider.demo3')"))
                .isEqualTo(4);
        assertThat(db.sql("""
                        SELECT h.nombre FROM publicacion_huerto p JOIN huerto h ON h.id = p.huerto_id
                         WHERE p.retirada_en IS NULL ORDER BY h.nombre""").query(String.class).list())
                .containsExactly("Huerto demostrativo Sumak Kawsay", "Huerto familiar demostrativo Hampi");
        assertThat(contar("aporte WHERE version_publicada_id IS NOT NULL")).isEqualTo(2);
        assertThat(contar("aporte WHERE version_publicada_id IS NULL")).isEqualTo(1);
        // Las cuentas heredadas no reciben aceptaciones: solo las nuevas de demostración.
        assertThat(contar("aceptacion a JOIN usuario u ON u.id = a.usuario_id WHERE u.usuario LIKE 'lider.demo%'"))
                .isZero();
    }
}
