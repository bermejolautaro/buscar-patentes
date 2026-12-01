# Data Model: Vueltas de zona y cuadras por hora

## Vuelta (tabla nueva `vuelta`, base 12)

Una vuelta terminada de una zona. Se escribe al jugar otra vuelta y no cambia más (FR-009).

| Campo | Tipo | Qué es |
|---|---|---|
| id | Long PK | |
| zonaId | Long, índice | La zona. Se borra con ella (FR-013) |
| numero | Int | 1, 2, 3… en orden de comienzo |
| comienzo | Long | El "desde cuándo cuenta" de esa vuelta |
| fin | Long | Su `terminadaEn` |
| estado | EstadoZona | COMPLETADA o CERRADA |
| porcentaje | Int | El `porcentajeFinal` |
| recorridas | Int | Cuadras que cuentan, recorridas |
| total | Int | Cuadras que cuentan |
| pisadas | Int | Suma por salida, para el ritmo |
| horasMs | Long | Duración de las salidas que cuentan |
| borde | String | El borde de esa vuelta, polilínea |
| faltantes | String | Las formas de las cuadras que faltaban, polilíneas separadas por `;` |

El avance y el ritmo se derivan: `recorridas / horas` y `pisadas / horas`.

## Zona (sin cambios de columnas)

Sus campos describen la **vuelta en curso**. La cantidad de filas de `vuelta` + 1 es el número de la
vuelta en curso.

## Reglas

- **Jugar otra vuelta**: solo con `estado` COMPLETADA o CERRADA. Inserta la `vuelta` y después:
  - pone `estado = ACTIVA`, `cuentaDesde = ahora`, `terminadaEn = null` y `porcentajeFinal = null`;
  - pone `recorridaAlTerminar = false` en sus cuadras.
- **cuentaDesde de la vuelta en curso**: nunca antes del `fin` de su última vuelta.

## Migración 11 → 12

```sql
CREATE TABLE IF NOT EXISTS vuelta (… columnas de arriba …);
CREATE INDEX IF NOT EXISTS index_vuelta_zonaId ON vuelta (zonaId);
```

Sin datos que mover: cada zona queda con su única vuelta, la en curso.
