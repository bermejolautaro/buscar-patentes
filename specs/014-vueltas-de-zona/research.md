# Research: Vueltas de zona y cuadras por hora

## R1. ¿Una tabla de vueltas para todas, o solo para las anteriores?

- **Decisión**: solo las anteriores. La vuelta en curso sigue en la zona.
- **Por qué**: todo lo que hoy lee la zona sigue igual sin tocarlo: el mapa principal, el recorrido
  de la zona de la 013, `revisar()`, cerrar y la felicitación. Tampoco hay datos que mover en la
  migración.
- **Descartado**: mover `cuentaDesde`, `estado`, etc. a la vuelta. Implicaba reescribir cada lectura
  de la zona y migrar datos.

## R2. ¿Qué se guarda de las cuadras que faltaban?

- **Decisión**: su forma y el borde, como texto.
- **Por qué**: editar el borde de la vuelta en curso (FR-022 de la 008) borra y vuelve a buscar las
  cuadras. Los ids no sobreviven a eso, la forma sí.
- **Descartado**: guardar los ids de las cuadras. Se rompe en el primer cambio de borde.

## R3. ¿Qué es "pisar" una cuadra para el ritmo?

- **Decisión**: la misma regla del 80% de la 011, con cada salida sola.
- **Por qué**: es la regla que ya se usa para el porcentaje, y no inventa un umbral nuevo.
- **Consecuencia aceptada**: una cuadra hecha en dos mitades, en dos salidas, suma al avance pero no
  al ritmo.

## R4. ¿Se guardan las cuadras por hora?

- **Decisión**: de la vuelta en curso se calculan cada vez. De las anteriores, se guardan al
  rejugar.
- **Por qué**: la zona terminada se calcula con la ventana `[cuentaDesde, terminadaEn]`. Las salidas
  de esa ventana no cambian, así que el resultado tampoco. Solo al rejugar cambian las quitadas o el
  borde, y por eso se congela ahí.
