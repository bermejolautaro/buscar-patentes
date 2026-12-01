# Tasks: Vueltas de zona y cuadras por hora

**Input**: [plan.md](./plan.md), [spec.md](./spec.md), [data-model.md](./data-model.md)

## Phase 2: Foundational

- [X] T001 [P] `MigracionTest`: de la 11 a la 12 crea la tabla `vuelta` vacía, con su índice por `zonaId`, sin tocar zonas ni cuadras.
- [X] T002 La base 12, según [data-model.md](./data-model.md). T001 pasa.
  - Entidad `Vuelta` en `data/Entidades.kt`.
  - En `ZonaDao` (`data/Daos.kt`), sin un DAO aparte: `vueltasDe(zonaId)` ordenadas por número descendente, `ultimaVuelta(zonaId)` y `otraVuelta(vuelta, desde)`.
  - Registro en `data/BaseDeDatos.kt` (versión 12).
  - `SQL_11_12` en `data/Migraciones.kt`.
  - `MIGRACION_11_12` en los dos `ConstruirBase`.
  - `VERSION_BASE = 12` en `respaldo/Respaldo.kt` y el comentario de `RespaldoTest`.

## Phase 3: US1 - Cuadras por hora (P1)

- [X] T003 [P] [US1] `CoberturaDeZonaTest` para `porHora`:
  - dos salidas de 1 h que recorren las mismas 8 cuadras dan 8 recorridas, 16 pisadas y 2 h;
  - una salida que no recorre ninguna cuadra no suma horas;
  - una salida fuera de la ventana `[desde, hasta]` no cuenta;
  - sin salidas, 0 h.
- [X] T004 [US1] En `domain/CoberturaDeZona.kt`: `SalidaParaContar` suma `finalizadoEn`, y `porHora(cuadras, salidas, desde, hasta)` devuelve `recorridas`, `pisadas` y `horasMs`, con la misma regla del 80%. En `data/Zonas.kt`, `salidasParaContar` llena `finalizadoEn`. T003 pasa.
- [X] T005 [US1] `ui/PantallaZonas.kt`: en el detalle, "Avance: X cuadras nuevas por hora · Ritmo: Y cuadras por hora", con un decimal. Sin horas dice "Sin salidas todavía". La zona terminada usa la ventana `[cuentaDesde, terminadaEn]`.

## Phase 4: US2 - Jugar otra vuelta (P2)

- [X] T006 [P] [US2] `ZonasTest`: el "desde cuándo cuenta" recortado nunca va antes del fin de la última vuelta, y sin vueltas redondea al día como hoy.
- [X] T007 [US2] `data/Zonas.kt`:
  - `otraVuelta(id, ahora)`, solo con la zona COMPLETADA o CERRADA. Calcula `porHora` con la ventana, inserta la `Vuelta` con borde y faltantes, y reactiva la zona (`ZonaDao.otraVuelta`, en una transacción).
  - `cambiarCuentaDesde` recortado con `ultima().fin`.
  - `borrar` borra también las vueltas.

  T006 pasa.
- [X] T008 [US2] `ui/PantallaZonas.kt`: botón "Jugar otra vuelta" con confirmación, solo en zonas terminadas.

## Phase 5: US3 - Ver las vueltas anteriores (P3)

- [X] T009 [US3] `ui/PantallaZonas.kt`:
  - el detalle dice "Vuelta N" y lista las anteriores, de la más nueva a la más vieja, con fechas, cómo terminó, porcentaje, duración, avance y ritmo;
  - tocar una muestra en el mapa su borde y sus faltantes.

## Phase 6: Polish

- [X] T010 `./gradlew :shared:testAndroidHostTest :app:assembleDebug`, sin warnings nuevos.
- [X] T011 [P] `README.md` con la 014.
- [ ] T012 El `.ipa` a `Downloads\buscar-patentes-ios\vueltas-de-zona`. La base pasa a la 12: respaldo antes de instalar.
- [ ] T013 El jugador lo prueba con [quickstart.md](./quickstart.md).
- [X] T014 Antes de cada push, revisar el diff: nada de la zona de juego ni respaldos.

## Dependencies

- T002 antes de T007 y T009.
- T004 antes de T005 y T007.
- Las US2 y US3 tocan `PantallaZonas.kt`: van en orden.
- MVP: la US1 sola, sin la base nueva.
