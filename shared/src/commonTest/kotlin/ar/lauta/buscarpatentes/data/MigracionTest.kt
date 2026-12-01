package ar.lauta.buscarpatentes.data

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import ar.lauta.buscarpatentes.respaldo.ESQUEMA_7
import ar.lauta.buscarpatentes.respaldo.Respaldo.lista
import ar.lauta.buscarpatentes.respaldo.Respaldo.numero
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory

/**
 * Las migraciones: de la 7 a la 8 suma las zonas (T006 de la 008), y de la 8 a la 9 el peso del
 * jugador (T005 de la 010). Ninguna toca nada de lo que había.
 *
 * Room no se abre acá. Que el SQL sea el que Room espera lo garantiza haberlo copiado de su
 * `createAllTables`, y lo confirma la app al abrir una base migrada (quickstart §2).
 */
class MigracionTest {

    private val archivo = Path(SystemTemporaryDirectory, "migracion-${Random.nextLong().toULong()}.db")

    @AfterTest
    fun limpiar() {
        SystemFileSystem.delete(archivo, mustExist = false)
    }

    @Test
    fun `la 8 suma zona y cuadra sin tocar las salidas`() {
        abrir().use { con ->
            ESQUEMA_7.forEach(con::execSQL)
            con.execSQL("INSERT INTO recorrido VALUES (1, 1789970000000, 1789975000000, 'TERMINADO', '3:abc')")
            con.execSQL("INSERT INTO punto_de_trayecto VALUES (1, 1, -34.6000001, -58.4000001, 4.25, 1789970100000)")
            val antes = volcado(con)

            SQL_7_8.forEach(con::execSQL)

            val tablas = con.lista("SELECT name FROM sqlite_master WHERE type = 'table'") { it.getText(0) }
            assertTrue("zona" in tablas && "cuadra" in tablas, "faltan tablas: $tablas")
            con.execSQL(
                "INSERT INTO zona (nombre, borde, creadaEn, cuentaDesde, estado) VALUES ('Zona del 30/09', 'abc', 1, 1, 'ACTIVA')",
            )
            con.execSQL("INSERT INTO cuadra (zonaId, nombre, forma, quitada, recorridaAlTerminar) VALUES (1, NULL, 'abc', 0, 0)")
            assertEquals(1L, con.numero("SELECT COUNT(*) FROM cuadra"))
            assertEquals(antes, volcado(con))
        }
    }

    @Test
    fun `la 9 suma el peso en null sin tocar el estado del juego ni las salidas`() {
        abrir().use { con ->
            ESQUEMA_7.forEach(con::execSQL)
            SQL_7_8.forEach(con::execSQL)
            con.execSQL("INSERT INTO estado_del_juego VALUES (1, 316, 1, 'ANTIGUEDAD')")
            con.execSQL("INSERT INTO recorrido VALUES (1, 1789970000000, 1789975000000, 'TERMINADO', '3:abc')")
            val antes = volcado(con)

            SQL_8_9.forEach(con::execSQL)

            assertEquals(
                listOf("1, 316, 1, ANTIGUEDAD, null"),
                con.lista("SELECT id, numeroActual, avisosActivos, modoMapa, pesoKg FROM estado_del_juego") { s ->
                    (0 until s.getColumnCount()).joinToString { if (s.isNull(it)) "null" else s.getText(it) }
                },
            )
            assertEquals(antes, volcado(con))
        }
    }

    @Test
    fun `la 10 suma la zona del mapa y el zoom sin grupos en null`() {
        abrir().use { con ->
            ESQUEMA_7.forEach(con::execSQL)
            SQL_7_8.forEach(con::execSQL)
            SQL_8_9.forEach(con::execSQL)
            con.execSQL("INSERT INTO estado_del_juego VALUES (1, 316, 1, 'ANTIGUEDAD', 70)")
            val antes = volcado(con)

            SQL_9_10.forEach(con::execSQL)

            assertEquals(
                listOf("1, 316, 1, ANTIGUEDAD, 70, null, null"),
                con.lista("SELECT id, numeroActual, avisosActivos, modoMapa, pesoKg, zonaEnElMapa, zoomSinGrupos FROM estado_del_juego") { s ->
                    (0 until s.getColumnCount()).joinToString { if (s.isNull(it)) "null" else s.getText(it) }
                },
            )
            assertEquals(antes, volcado(con))
        }
    }

    @Test
    fun `la 11 suma la distancia de agrupado y el recorrido de la zona en null`() {
        abrir().use { con ->
            ESQUEMA_7.forEach(con::execSQL)
            (SQL_7_8 + SQL_8_9 + SQL_9_10).forEach(con::execSQL)
            con.execSQL("INSERT INTO estado_del_juego VALUES (1, 316, 1, 'ANTIGUEDAD', 70, 4, 16)")
            val antes = volcado(con)

            SQL_10_11.forEach(con::execSQL)

            assertEquals(
                listOf("1, 316, 1, ANTIGUEDAD, 70, 4, 16, null, null"),
                con.lista("SELECT * FROM estado_del_juego") { s ->
                    (0 until s.getColumnCount()).joinToString { if (s.isNull(it)) "null" else s.getText(it) }
                },
            )
            assertEquals(antes, volcado(con))
        }
    }

    @Test
    fun `la 12 suma la tabla de vueltas vacia sin tocar zonas ni cuadras`() {
        abrir().use { con ->
            ESQUEMA_7.forEach(con::execSQL)
            (SQL_7_8 + SQL_8_9 + SQL_9_10 + SQL_10_11).forEach(con::execSQL)
            con.execSQL("INSERT INTO zona VALUES (1, 'Centro', 'b', 10, 10, 'COMPLETADA', null, 20, 100)")
            con.execSQL("INSERT INTO cuadra VALUES (1, 1, 'Calle', 'f', null, 0, 1)")
            val zonas = { con.lista("SELECT * FROM zona") { s -> (0 until s.getColumnCount()).joinToString { if (s.isNull(it)) "null" else s.getText(it) } } }
            val antes = zonas()

            SQL_11_12.forEach(con::execSQL)

            assertEquals(antes, zonas())
            assertEquals(listOf("0"), con.lista("SELECT COUNT(*) FROM vuelta") { it.getText(0) })
            assertEquals(
                listOf("index_vuelta_zonaId"),
                con.lista("SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = 'vuelta'") { it.getText(0) },
            )
        }
    }

    private fun volcado(con: SQLiteConnection): List<String> =
        con.lista("SELECT * FROM recorrido") { s -> (0 until s.getColumnCount()).joinToString { s.getText(it) } } +
            con.lista("SELECT * FROM punto_de_trayecto") { s -> (0 until s.getColumnCount()).joinToString { s.getText(it) } }

    private fun abrir(): SQLiteConnection = BundledSQLiteDriver().open(archivo.toString())
}
