# Quickstart: Vueltas de zona y cuadras por hora

## Pruebas automáticas

```powershell
./gradlew :shared:testAndroidHostTest
```

- `CoberturaDeZonaTest`: el avance, el ritmo y las horas. Una salida que no pisa la zona no suma horas.
- `ZonasTest`: "desde cuándo cuenta" no va antes del fin de la última vuelta.
- `MigracionTest`: de la 11 a la 12.

## En el teléfono

1. **Cuadras por hora**: abrir el detalle de una zona con salidas y ver el avance y el ritmo. En una zona sin salidas dice que no hay datos.
2. **Jugar otra vuelta**:
   - en una zona completada o cerrada, tocar "Jugar otra vuelta" y confirmar;
   - la zona queda activa, en 0%, con las mismas quitadas;
   - la vuelta 1 aparece en la lista.
3. **Mapa de la vuelta anterior**: tocar la vuelta 1. El mapa muestra su borde y las cuadras que le faltaban.
4. **La vuelta nueva cuenta sola**: salir a caminar una cuadra. Solo esa suma a la vuelta 2; la 1 no cambia.
5. **Zona activa**: no ofrece jugar otra vuelta.
6. **Respaldo**: restaurar uno de la base 11. Las zonas aparecen con una sola vuelta.
