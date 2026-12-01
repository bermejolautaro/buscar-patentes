# Feature Specification: Vueltas de zona y cuadras por hora

**Feature Branch**: `014-vueltas-de-zona`

**Created**: 2026-11-30

**Status**: Draft

**Input**: User description: "Me gustaría agregar un 'cuadras por hora caminadas' en las zonas que designo. También una manera de 'rejugar' una zona sin borrar el historial de la vez que ya se completó."

## Clarifications

### Session 2026-11-30

- Q: ¿Qué cuadras cuenta "cuadras por hora"? → A: Las dos medidas: **avance** (cuadras nuevas de la
  zona por hora) y **ritmo** (todas las cuadras de la zona pisadas por hora, repetidas incluidas).
- Q: ¿Qué horas se usan para dividir? → A: La duración entera de las salidas que cuentan para la
  zona, ida y vuelta incluidas.
- Q: ¿Dónde se ven? → A: Solo en el detalle de la zona.
- Q: ¿Cómo se rejuega una zona? → A: La misma zona arranca una vuelta nueva: mismo borde, mismas
  cuadras quitadas, cuenta desde ese momento, 0%. Las vueltas anteriores quedan en el detalle.
- Q: ¿Se puede rejugar una zona activa? → A: No, solo terminada (completada o cerrada). Para
  rejugar una activa, primero se cierra.
- Q: ¿Qué se guarda de cada vuelta anterior? → A: Fechas, porcentaje, tiempo, cuadras por hora, y
  el mapa de qué cuadras faltaban al terminarla.

## Contexto

- **Una zona termina una sola vez** (FR-014 y FR-015 de la 008): completada al 100% o cerrada a
  mano. Desde ahí no cambia más (FR-016 de la 008). Para volver a recorrerla hay que crear otra zona
  dibujando el mismo borde, y la búsqueda de cuadras y lo quitado se pierden.
- **El detalle de la zona** muestra el porcentaje y los días desde que cuenta, pero no cuánto rinde
  una hora de caminata: con el porcentaje solo no se ve si conviene salir a cuadras nuevas o si se
  está repitiendo camino.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Ver las cuadras por hora de una zona (Priority: P1)

En el detalle de una zona, el jugador ve dos números: cuántas cuadras nuevas de la zona suma por
hora de salida (avance), y cuántas cuadras de la zona pisa por hora, aunque repita (ritmo).

**Why this priority**: es la medida que pidió y no depende de lo otro.

**Independent Test**: con una zona activa y dos salidas que la recorren, abrir el detalle y comparar
los números con las cuadras y las horas de esas salidas.

**Acceptance Scenarios**:

1. **Given** una zona con 20 cuadras recorridas en salidas que suman 2 horas, **When** se abre el
   detalle, **Then** el avance dice 10 cuadras por hora.
2. **Given** dos salidas de 1 hora que pisan las mismas 8 cuadras de la zona, **When** se abre el
   detalle, **Then** el avance dice 4 por hora (8 nuevas en 2 horas) y el ritmo dice 8 por hora (16
   pisadas en 2 horas).
3. **Given** una salida que no pisa ninguna cuadra de la zona, **When** se abre el detalle, **Then**
   sus horas no cuentan.
4. **Given** una zona sin salidas que cuenten, **When** se abre el detalle, **Then** los dos números
   dicen que todavía no hay datos, no cero.
5. **Given** una zona terminada, **When** se abre el detalle, **Then** los números son los del
   momento de terminar y no cambian con salidas nuevas.

---

### User Story 2 - Rejugar una zona terminada (Priority: P2)

Con una zona completada o cerrada, el jugador toca "Jugar otra vuelta". La zona vuelve a estar
activa, en 0%, contando desde ese momento, con el mismo borde y las mismas cuadras quitadas. La vuelta
que terminó queda guardada en el detalle.

**Why this priority**: es lo que permite volver a recorrer un barrio sin perder lo logrado.

**Independent Test**: completar o cerrar una zona, jugar otra vuelta, salir a caminar una cuadra y ver
que la vuelta nueva cuenta solo esa, y que la anterior sigue con su porcentaje.

**Acceptance Scenarios**:

1. **Given** una zona completada, **When** el jugador toca "Jugar otra vuelta" y confirma, **Then** la
   zona queda activa, en 0%, con las mismas cuadras y las mismas quitadas.
2. **Given** la vuelta nueva, **When** termina una salida, **Then** cuentan solo las salidas que
   empezaron después de arrancar la vuelta.
3. **Given** una zona activa, **When** se abre su detalle, **Then** no hay botón para jugar otra
   vuelta: hay que cerrarla primero.
4. **Given** la vuelta nueva llega al 100%, **When** se completa, **Then** la app felicita de nuevo,
   una vez por vuelta.
5. **Given** una zona con vueltas, **When** el jugador la borra, **Then** se borran la zona y todas sus
   vueltas, con la misma confirmación de siempre.

---

### User Story 3 - Ver las vueltas anteriores (Priority: P3)

En el detalle de una zona con más de una vuelta, el jugador ve la lista de vueltas terminadas: cuándo
empezó y terminó cada una, si se completó o se cerró, su porcentaje, cuánto tardó, y sus cuadras por
hora. Tocando una, ve en el mapa qué cuadras le faltaban al terminarla.

**Why this priority**: es el historial que no se quiere perder; sin él, rejugar sería empezar de
cero.

**Independent Test**: con una zona en su segunda vuelta, abrir la primera y ver sus números y sus
cuadras faltantes en el mapa.

**Acceptance Scenarios**:

1. **Given** una zona en su tercera vuelta, **When** se abre el detalle, **Then** lista las vueltas 1
   y 2 con sus números, de la más nueva a la más vieja, y arriba la vuelta en curso.
2. **Given** una vuelta anterior, **When** se toca, **Then** el mapa muestra el borde y las cuadras que
   le faltaban al terminar; si se completó, ninguna.
3. **Given** una vuelta anterior, **When** pasan salidas nuevas, **Then** sus números y su mapa no
   cambian.
4. **Given** una zona que nunca se rejugó, **When** se abre el detalle, **Then** se ve como hoy, más
   las cuadras por hora.

---

### Edge Cases

- **Una salida en curso al jugar otra vuelta**: no cuenta para la vuelta nueva, porque empezó antes.
- **Rejugar el mismo día en que se completó**: la vuelta nueva cuenta desde el momento en que
  arrancó, no desde el comienzo del día, para no contar otra vez las salidas que la completaron.
- **Correr para atrás el "desde cuándo cuenta"** de la vuelta en curso (FR-022 de la 008): MUST NOT
  ir antes del fin de la vuelta anterior.
- **Editar el borde de la vuelta en curso** (FR-022 de la 008): vuelve a buscar las cuadras, como hoy.
  Las vueltas anteriores conservan sus números y su mapa tal como terminaron.
- **Una salida que pisa la zona y dura mucho**: cuenta entera, aunque la mayor parte haya sido afuera.
- **Una salida que pasa por dos zonas**: cuenta entera para cada una.
- **La zona que se ve en el mapa principal** (013): al rejugarla sigue siendo la misma zona, y el
  recorrido "de la zona" pasa a mostrar la vuelta en curso.
- **Un respaldo viejo**, sin vueltas: cada zona queda con una sola vuelta, la que tenía.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El detalle de cada zona MUST mostrar el **avance**: las cuadras recorridas de la vuelta
  en curso divididas por las horas de las salidas que cuentan, con un decimal.
- **FR-002**: El detalle de cada zona MUST mostrar el **ritmo**: la suma, salida por salida, de las
  cuadras de la zona que pisó cada una, dividida por las mismas horas. Una cuadra pisada en dos
  salidas suma dos; dentro de una salida suma una.
- **FR-003**: Una salida MUST contar para las cuadras por hora si terminó, empezó dentro de la vuelta
  (desde su "desde cuándo cuenta" y, si terminó, hasta que terminó) y pisó al menos una cuadra que
  cuenta. Sus horas MUST ser su duración entera.
- **FR-004**: Sin salidas que cuenten, el detalle MUST decir que no hay datos en vez de mostrar cero.
- **FR-005**: Las cuadras por hora MUST NOT aparecer en la pantalla principal (FR-020a de la 004).
- **FR-006**: Una zona completada o cerrada MUST ofrecer "Jugar otra vuelta", con confirmación. Una
  zona activa o buscando sus calles MUST NOT ofrecerlo.
- **FR-007**: Jugar otra vuelta MUST guardar la vuelta que terminó (comienzo, fin, si se completó o
  se cerró, porcentaje, cuadras recorridas y totales, horas, avance, ritmo y qué cuadras le faltaban)
  y dejar la zona activa, en 0%, contando desde ese momento.
- **FR-008**: La vuelta nueva MUST conservar el borde, las cuadras y las cuadras quitadas. Quitar o
  devolver una cuadra en la vuelta en curso MUST NOT cambiar las vueltas anteriores.
- **FR-009**: Una vuelta terminada MUST NOT cambiar más, igual que una zona terminada hoy (FR-016 de
  la 008).
- **FR-010**: El detalle de la zona MUST listar las vueltas terminadas, de la más nueva a la más
  vieja, con su número, fechas, cómo terminó, porcentaje, duración, avance y ritmo.
- **FR-011**: Tocar una vuelta terminada MUST mostrar en el mapa su borde y las cuadras que le
  faltaban al terminar.
- **FR-012**: La felicitación al completar (FR-005 de la 011) MUST darse una vez por vuelta.
- **FR-013**: Borrar una zona MUST borrar también sus vueltas.
- **FR-014**: Las vueltas MUST viajar en el respaldo. Un respaldo de antes MUST cargarse con una sola
  vuelta por zona.
- **FR-015**: Todo esto MUST funcionar igual en el Android y en el iPhone (regla de la 006).

### Key Entities

- **Zona**: la de la 008. Ahora tiene una vuelta en curso o terminada, y cero o más vueltas
  anteriores.
- **Vuelta**: una pasada completa por una zona. Tiene comienzo, fin, cómo terminó (completada o
  cerrada), y los números congelados al terminar: porcentaje, cuadras, horas, avance, ritmo, y qué
  cuadras faltaban.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Con salidas conocidas, el avance y el ritmo del detalle coinciden con la cuenta a mano,
  redondeados a un decimal.
- **SC-002**: Rejugar una zona deja la vuelta nueva en 0% sin volver a buscar las calles: la zona está
  lista en el mismo toque.
- **SC-003**: Después de rejugar, la vuelta anterior muestra exactamente el mismo porcentaje y las
  mismas cuadras faltantes que tenía antes.
- **SC-004**: Un respaldo de la versión anterior se carga sin perder ninguna zona ni su resultado.

## Assumptions

- "Cuadra recorrida" y "pisar una cuadra" usan la misma regla de la 011: 10 m o menos, con lo medido
  si la salida no se ajustó.
- Las cuadras gemelas de un bulevar cuentan como una, como en el porcentaje.
- Las horas son de las salidas enteras, no del tiempo dentro del borde.
- Las vueltas se numeran desde 1 en orden de comienzo. La primera vuelta de una zona existente es la
  que ya tenía.

## Out of Scope

- **Cuadras por hora en la pantalla principal, en la barra de la salida en curso o en cada salida.**
- **Comparar vueltas** con gráficos o récords.
- **Rejugar una zona activa** sin cerrarla.
- **Volver a buscar las calles** al rejugar: se usan las mismas cuadras.
