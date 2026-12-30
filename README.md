# Música Criolla (`musicacriolla`)

Fabric, Minecraft 26.3, Java 25. El picó costeño, discos de música de la costa e instrumentos que se tocan. Hay que tenerlo en cliente y servidor.

- **Picó (`pico`)**: reproduce a largo alcance los discos del mod y los de vanilla. Clic derecho con un disco para ponerlo y otra vez para sacarlo. Mientras suena da Suerte a los jugadores cercanos. Quien llega con la canción empezada la oye por donde va.
- **Bafles y luces**: amplían el picó. Todo lo que lo toque, directamente o a través de otra pieza y en cualquier forma, se enciende con él.
  - **Bafle de bajos (`bafle_bajos`)**: suma 4 bloques de alcance. Cuatro en cuadrado, mirando al mismo lado, se unen en un parlante gigante.
  - **Bafle de medios (`bafle_medios`)**: suma 3 bloques de alcance.
  - **Luces (`luces_pico`)**: iluminan mientras suena la música.
- **Discos**: cumbia, vallenato, porro, champeta, mapalé, salsa y rap con acordeón. Siete canciones originales de unos 2 minutos. También sirven en el tocadiscos.
- **Instrumentos**: `acordeon`, `gaita`, `caja_vallenata`, `guacharaca` y `maracas`. Clic derecho toca una nota; si se mantiene, se repite.
  - **Acordeón y gaita**: 15 notas, dos octavas de Do mayor. Mira arriba para las agudas y abajo para las graves. Las canciones de los discos están en el mismo tono, así que se puede tocar encima sin desafinar.
  - **Caja, guacharaca y maracas**: el golpe cambia según hacia dónde mires: tres en la caja y dos en las otras.

## Recetas

Los discos se hacen con 4 pedernales alrededor de un material:

| Disco | En el centro |
|---|---|
| Cumbia | lingote de oro |
| Vallenato | redstone |
| Porro | lingote de cobre |
| Champeta | polvo de piedra luminosa |
| Mapalé | cuero |
| Salsa | polvo de blaze |
| Rap | fragmento de amatista |

| Pieza | Ingredientes |
|---|---|
| 4 bafles de bajos | 4 tablones, lana, 2 lingotes de hierro, bloque musical y redstone |
| 4 bafles de medios | 4 tablones, lana, 2 lingotes de cobre, bloque musical y redstone |
| 4 luces de picó | 3 pepitas de hierro, lámpara de redstone, tinte azul claro y tinte rojo |

| Instrumento | Ingredientes |
|---|---|
| Acordeón | 4 tablones, 2 tintes rojos, 2 pepitas de hierro y cuero |
| Gaita | 2 bambúes y panal, en diagonal |
| Caja vallenata | 3 cueros sobre 5 tablones |
| Guacharaca | 3 bambúes, pepita de hierro y palo |
| Maracas | 2 semillas de melón sobre 2 palos |

## Configuración

`config/musicacriolla.json` se crea en el primer arranque. Los valores fuera de rango se corrigen; un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `enablePicoPartyBuff` | `true` | | Suerte para quien esté cerca de un picó sonando |
| `picoAudioRangeBlocks` | `48` | 16–96 | Alcance del picó sin bafles, en bloques |
| `picoMaxRangeBlocks` | `128` | 16–192 | Alcance máximo con bafles, en bloques. Tampoco pasa de las distancias de visión y simulación del servidor |
| `picoMaxModules` | `64` | 0–256 | Cuántos bafles y luces puede tener un picó |

## Viene de `puebloyparamo`

Este contenido estaba en `puebloyparamo` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada bloque e ítem. Las opciones que tuvieras en `config/puebloyparamo.json` se copian la primera vez. No se puede combinar con `puebloyparamo` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.

Las canciones son composiciones originales de este repositorio, interpretadas con IA (Stable Audio 3 Small Music). Los sonidos de los instrumentos también se generaron con IA (Stable Audio 3 Small SFX).
