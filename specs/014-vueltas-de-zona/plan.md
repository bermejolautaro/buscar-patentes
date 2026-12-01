# Implementation Plan: Vueltas de zona y cuadras por hora

**Branch**: `014-vueltas-de-zona` | **Date**: 2026-11-30 | **Spec**: [spec.md](./spec.md)

## Summary

- **D1. Cuadras por hora** se calculan, no se guardan, como el porcentaje (D7 de la 008).
  `CoberturaDeZona.porHora(cuadras, salidas, desde, hasta)` devuelve recorridas, pisadas y horas:
  - **avance** = cuadras recorridas de la vuelta ÷ horas;
  - **ritmo** = Σ por salida de las cuadras que esa salida sola recorre (la misma regla del 80%) ÷
    horas;
  - **horas** = duración entera de las salidas de la ventana que recorren al menos una cuadra que
    cuenta.
  `SalidaParaContar` suma `finalizadoEn`.
- **D2. La vuelta en curso sigue viviendo en la zona.** `cuentaDesde`, `estado`, `terminadaEn`,
  `porcentajeFinal` y `cuadra.recorridaAlTerminar` son los de la vuelta en curso, igual que hoy. Todo
  lo que ya lee la zona (mapa principal, recorrido de la zona, felicitación, cerrar) no cambia.
- **D3. Las vueltas anteriores van a una tabla nueva `vuelta`**, que se escribe solo al jugar otra
  vuelta. Guarda los números congelados y la **forma** de las cuadras que faltaban, no sus ids:
  editar el borde de la vuelta en curso vuelve a buscar las cuadras y los ids viejos desaparecen.
  También guarda el borde de esa vuelta.
- **D4. Jugar otra vuelta** (`Zonas.otraVuelta`), en una transacción:
  1. Calcula los números de la vuelta terminada con la ventana `[cuentaDesde, terminadaEn]`.
  2. Inserta la `vuelta`.
  3. Deja la zona `ACTIVA` con `cuentaDesde = ahora`, sin `terminadaEn` ni `porcentajeFinal`.
  4. Pone `recorridaAlTerminar = false` en sus cuadras.

  Las quitadas quedan como están.
- **D5. "Desde cuándo cuenta"** se recorta para no ir antes del fin de la última vuelta. La vuelta nueva
  arranca en el momento, no en el comienzo del día. Editarlo a mano sigue redondeando al día, pero
  nunca antes de ese fin.
- **D6. La felicitación** sale una vez por vuelta sin código nuevo: `revisar()` solo mira las
  activas, y la zona vuelve a ser activa.
- **Base 12**: tabla `vuelta` con `SQL_11_12` común. Un respaldo de antes no tiene vueltas: cada zona
  queda con la que tenía. `Respaldo.VERSION_BASE = 12`.

## Technical Context

**Language/Version**: Kotlin 2.4.20 (Multiplatform). **Dependencias nuevas**: ninguna.

**Storage**: Room, base 12, tabla nueva `vuelta`. El detalle está en [data-model.md](./data-model.md).

**Testing**:
- `CoberturaDeZonaTest`: avance, ritmo y horas, incluidas las salidas que no pisan la zona y la ventana con fin.
- `ZonasTest`: el recorte de "desde cuándo cuenta".
- `MigracionTest`: de la 11 a la 12.

Jugar otra vuelta y la lista de vueltas se prueban en el teléfono.

**Performance**: el ritmo corre la cuenta una vez por salida de la ventana. Las salidas que no tocan
la caja de la zona se descartan antes de muestrear, como hoy.

## Constitution Check

| Principio | Cómo lo cumple |
|---|---|
| I. Captura sin fricción | No toca la carga |
| II. La evidencia es inmutable | No toca salidas ni patentes. Las vueltas guardan su resultado aparte |
| III. Local-first | Sin red: rejugar no vuelve a buscar calles |
| IV. YAGNI | Las cuadras por hora no se guardan. La vuelta en curso no se duplica: vive en la zona. Una sola tabla nueva |
| Regla de la 006 | Todo común |
| Flujo: lógica con prueba | `CoberturaDeZonaTest`, `ZonasTest`, `MigracionTest` |

**Resultado**: pasa.

## Project Structure

```text
shared/src/commonMain/kotlin/ar/lauta/buscarpatentes/
├── domain/CoberturaDeZona.kt     # + porHora; SalidaParaContar + finalizadoEn
├── data/Entidades.kt, Daos.kt, BaseDeDatos.kt, Migraciones.kt   # base 12, Vuelta, VueltaDao
├── data/Zonas.kt                 # + otraVuelta, cuentaDesde recortado, borrar con vueltas
├── respaldo/Respaldo.kt          # VERSION_BASE = 12
└── ui/PantallaZonas.kt           # cuadras por hora, "Jugar otra vuelta", lista y mapa de vueltas
shared/src/androidMain/…/ConstruirBase.kt, shared/src/iosMain/…/ConstruirBase.ios.kt   # MIGRACION_11_12
```

## Complexity Tracking

Ninguna.
