package ar.lauta.buscarpatentes.data

/**
 * De la base 7 a la 8: las zonas de la 008 (D7).
 *
 * Suma dos tablas y un índice, y no toca ninguna de las que existen: las salidas y las patentes
 * quedan igual. El SQL está copiado **textual** del `createAllTables` que genera Room, porque Room
 * compara el esquema al abrir y una columna distinta tira la app.
 *
 * Es una lista y no un `Migration` porque cada teléfono llama a Room de otra forma: el Android
 * abre la base con `SupportSQLiteDatabase` y el iPhone con el driver. Lo común es el SQL, y cada
 * `ConstruirBase` lo corre con lo suyo.
 */
val SQL_7_8: List<String> = listOf(
    "CREATE TABLE IF NOT EXISTS `zona` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, " +
        "`borde` TEXT NOT NULL, `creadaEn` INTEGER NOT NULL, `cuentaDesde` INTEGER NOT NULL, `estado` TEXT NOT NULL, " +
        "`problema` TEXT, `terminadaEn` INTEGER, `porcentajeFinal` INTEGER)",
    "CREATE TABLE IF NOT EXISTS `cuadra` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `zonaId` INTEGER NOT NULL, " +
        "`nombre` TEXT, `forma` TEXT NOT NULL, `gemelaDe` INTEGER, `quitada` INTEGER NOT NULL, " +
        "`recorridaAlTerminar` INTEGER NOT NULL)",
    "CREATE INDEX IF NOT EXISTS `index_cuadra_zonaId` ON `cuadra` (`zonaId`)",
)

/**
 * De la base 8 a la 9: el peso del jugador de la 010 (D3). Una columna que puede ir vacía, con la
 * definición copiada **textual** del `createAllTables` de Room, igual que [SQL_7_8].
 */
val SQL_8_9: List<String> = listOf(
    "ALTER TABLE `estado_del_juego` ADD COLUMN `pesoKg` INTEGER",
)

/** De la base 9 a la 10: la zona del mapa principal y el zoom sin grupos de la 013. */
val SQL_9_10: List<String> = listOf(
    "ALTER TABLE `estado_del_juego` ADD COLUMN `zonaEnElMapa` INTEGER",
    "ALTER TABLE `estado_del_juego` ADD COLUMN `zoomSinGrupos` INTEGER",
)

/** De la base 10 a la 11: la distancia de agrupado y el recorrido de la zona, de la 013. */
val SQL_10_11: List<String> = listOf(
    "ALTER TABLE `estado_del_juego` ADD COLUMN `distanciaAgrupadoM` INTEGER",
    "ALTER TABLE `estado_del_juego` ADD COLUMN `recorridoDeLaZona` INTEGER",
)

/** De la base 11 a la 12: las vueltas de la 014. Sin datos que mover: cada zona queda con la suya. */
val SQL_11_12: List<String> = listOf(
    "CREATE TABLE IF NOT EXISTS `vuelta` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `zonaId` INTEGER NOT NULL, " +
        "`numero` INTEGER NOT NULL, `comienzo` INTEGER NOT NULL, `fin` INTEGER NOT NULL, `estado` TEXT NOT NULL, " +
        "`porcentaje` INTEGER NOT NULL, `recorridas` INTEGER NOT NULL, `total` INTEGER NOT NULL, " +
        "`pisadas` INTEGER NOT NULL, `horasMs` INTEGER NOT NULL, `borde` TEXT NOT NULL, `faltantes` TEXT NOT NULL)",
    "CREATE INDEX IF NOT EXISTS `index_vuelta_zonaId` ON `vuelta` (`zonaId`)",
)
