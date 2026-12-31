# Música Criolla (`musicacriolla`)

Fabric, Minecraft 26.3, Java 25. El picó costeño, discos de música colombiana e instrumentos que se tocan. Hay que tenerlo en cliente y servidor.

- **Picó (`pico`)**: reproduce a largo alcance los discos del mod y los de vanilla. Clic derecho con un disco para ponerlo y otra vez para sacarlo. Mientras suena da Suerte a los jugadores cercanos. Quien llega con la canción empezada la oye por donde va.
- **Baile**: los aldeanos y los comerciantes de `comerciocriollo` que estén quietos a 12 bloques o menos de un picó sonando bailan al ritmo de la canción. Un datapack puede añadir más en la etiqueta de entidades `musicacriolla:dancers`.
- **Bafles y luces**: amplían el picó. Todo lo que lo toque, directamente o a través de otra pieza y en cualquier forma, se enciende con él.
  - **Bafle de bajos (`bafle_bajos`)**: suma 4 bloques de alcance. Cuatro en cuadrado, mirando al mismo lado, se unen en un parlante gigante.
  - **Bafle de medios (`bafle_medios`)**: suma 3 bloques de alcance.
  - **Luces (`luces_pico`)**: iluminan mientras suena la música.
- **Plano de tarima (`plano_tarima`)**: arma un escenario completo de 29 × 9 bloques y 15 de alto, con arco de cercha, pantallas, pendones, luces móviles, mesa de DJ y una fila de bafles con el picó en el centro.
  - **Armar**: clic en el suelo para marcar el sitio (se ve el contorno) y otra vez para armar. La tarima mira hacia ti. No coloca nada si estorba un bloque, hay alguien dentro o la zona está protegida.
  - **En supervivencia** gasta las piezas del inventario y, si faltan, dice cuántas. En creativo es gratis.
  - **Letrero**: ponle nombre al plano en un yunque y saldrá en las pantallas y los pendones. Sin nombre dice «PICÓ COSTEÑO».
  - **Desarmar**: agáchate y úsalo sobre la tarima. Retira todas las piezas del mod que se toquen, también las que hayas añadido, y las devuelve.
- **Piezas de tarima**: también se colocan a mano.
  - **Tarima (`tarima`)** y **cercha (`cercha`)**: piso y estructura.
  - **Arco (`arco_cercha`)** y **lona (`lona_tarima`)**: techo curvo. Clic con la mano vacía cambia la inclinación.
  - **Pantalla LED (`pantalla_led`)** y **pendón (`pendon`)**: los contiguos se unen en una sola imagen. El letrero se cambia con una etiqueta con nombre.
  - **Cabeza móvil (`cabeza_movil`)**: su haz se mueve si suena un picó a 48 bloques o menos, o con redstone. Un tinte le cambia el color.
  - **Consola de DJ (`consola_dj`)**: decorativa.
- **Discos**: cumbia, vallenato, porro, champeta, mapalé, salsa, rap con acordeón, joropo, bambuco y currulao. Diez canciones originales de unos 2 minutos. También sirven en el tocadiscos.
- **Instrumentos**: `acordeon`, `gaita`, `caja_vallenata`, `guacharaca` y `maracas`. Clic derecho abre un teclado en la parte baja de la pantalla; se toca con las teclas o con el ratón y los demás lo oyen al instante. Agachado, cada clic derecho toca una nota según hacia dónde mires y, si se mantiene, se repite.
  - **Acordeón y gaita**: 15 notas, dos octavas de Do mayor. `A S D F G H J` son las graves y `Q W E R T Y U I`, las agudas: la misma columna es la misma nota. Agachado, mira arriba para las agudas y abajo para las graves. Las canciones de los discos están en el mismo tono, así que se puede tocar encima sin desafinar.
  - **Caja, guacharaca y maracas**: `A`, `S` y `D` son los golpes: tres en la caja y dos en las otras.
  - **Aprender**: el acordeón y la gaita traen una melodía original cada uno. *Escuchar* la toca solo para ti; *Aprender* ilumina la tecla que sigue y espera si te equivocas.
  - **En banda**: si dos o más jugadores tocan instrumentos distintos a 12 bloques o menos, los aldeanos cercanos bailan y todos los jugadores a 16 bloques reciben Suerte mientras dure.

Las teclas van por su posición en el teclado, no por la letra, así que sirven con cualquier distribución. El servidor comprueba cada nota y admite como mucho 20 por segundo por jugador.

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
| Joropo | cuerda |
| Bambuco | bambú |
| Currulao | alga |

| Pieza | Ingredientes |
|---|---|
| 4 bafles de bajos | 4 tablones, lana, 2 lingotes de hierro, bloque musical y redstone |
| 4 bafles de medios | 4 tablones, lana, 2 lingotes de cobre, bloque musical y redstone |
| 4 luces de picó | 3 pepitas de hierro, lámpara de redstone, tinte azul claro y tinte rojo |

| Pieza de tarima | Ingredientes | Lleva la tarima completa |
|---|---|---|
| 16 tarimas | 3 tablones, 2 tintes negros y lingote de hierro | 200 |
| 16 cerchas | 4 pepitas y 1 lingote de hierro | 137 |
| 3 arcos | 3 cerchas y polvo de piedra luminosa | 42 |
| 16 lonas | 3 lanas y 2 pepitas de hierro | 105 |
| 8 pantallas LED | 3 cristales, 2 redstone, polvo de piedra luminosa y 3 pepitas de hierro | 70 |
| 8 pendones | 3 lanas, 4 pepitas de hierro, polvo de piedra luminosa y tinte magenta | 36 |
| 2 cabezas móviles | lingote de hierro, lámpara de redstone y redstone | 15 |
| Consola de DJ | 2 bloques musicales, redstone y 3 lingotes de hierro | 3 |
| Plano de tarima | 3 papeles, tinte azul y cercha | |

La tarima completa lleva además el picó, 40 bafles de bajos, 17 de medios y 6 luces.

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
| `picoMaxModules` | `64` | 0–256 | Cuántos bafles y luces puede tener un picó. La tarima completa usa 63 |
| `enableStageBlueprint` | `true` | | Permite usar el plano de tarima |
| `enableDancing` | `true` | | Ver bailar a los aldeanos. Cada jugador lo decide en su propio juego |
| `enableBandBonus` | `true` | | Suerte y baile cuando varios jugadores tocan juntos. Lo decide el servidor |

## Viene de `puebloyparamo`

Este contenido estaba en `puebloyparamo` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada bloque e ítem. Las opciones que tuvieras en `config/puebloyparamo.json` se copian la primera vez. No se puede combinar con `puebloyparamo` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.

Las canciones y las melodías para aprender son composiciones originales de este repositorio; las canciones están interpretadas con IA (Stable Audio 3 Small Music). Los sonidos de los instrumentos también se generaron con IA (Stable Audio 3 Small SFX).
