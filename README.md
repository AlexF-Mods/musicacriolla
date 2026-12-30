# Música Criolla (`musicacriolla`)

Fabric, Minecraft 26.3, Java 25. El picó costeño y sus discos. Hay que tenerlo en cliente y servidor.

- **Picó (`pico`)**: reproduce a largo alcance los discos del mod y los de vanilla. Clic derecho con un disco para ponerlo y otra vez para sacarlo. Mientras suena da Suerte a los jugadores cercanos.
- **Discos**: `disco_cumbia`, `disco_vallenato`, `disco_salsa` y `disco_rap_local`. También sirven en el tocadiscos.

## Configuración

`config/musicacriolla.json` se crea en el primer arranque. Los valores fuera de rango se corrigen; un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `enablePicoPartyBuff` | `true` | | Suerte para quien esté cerca de un picó sonando |
| `picoAudioRangeBlocks` | `48` | 16–96 | Alcance del sonido, en bloques |

## Viene de `puebloyparamo`

Este contenido estaba en `puebloyparamo` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada bloque e ítem. Las opciones que tuvieras en `config/puebloyparamo.json` se copian la primera vez. No se puede combinar con `puebloyparamo` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.
