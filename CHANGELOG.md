# Changelog

## [1.0.0] - Sin publicar

### Añadido
- Teclado para tocar los instrumentos con las teclas o el ratón, con una melodía para aprender en el acordeón y otra en la gaita.
- Tocar en banda: dos o más jugadores con instrumentos distintos hacen bailar a los aldeanos y dan Suerte. Opción `enableBandBonus`.
- Logros por aprender una melodía y por tocar en banda.
- Los aldeanos y comerciantes bailan al ritmo del picó.
- Discos de porro, champeta y mapalé.
- Discos de joropo, bambuco y currulao: el llano, los Andes y el Pacífico.
- Cinco instrumentos que se tocan: acordeón, gaita, caja vallenata, guacharaca y maracas.
- Siete logros.
- Escenario completo: plano que arma y desarma la tarima, y sus piezas (tarima, cercha, arco, lona, pantalla LED, pendón, cabeza móvil y consola de DJ).
- Picó ampliable: bafles de bajos, bafles de medios y luces que se encienden con él y aumentan su alcance.
- Picó costeño y cuatro discos, separados de `puebloyparamo`.
- Alias de los ids antiguos y copia de la configuración antigua: los mundos existentes no pierden nada.

### Cambiado
- Clic derecho con un instrumento abre el teclado. Para tocar según hacia dónde mires, como antes, agáchate.
- El picó se rediseñó: gabinete pintado a mano, parlante redondo y tornamesa encima. Ahora ocupa el bloque entero.
- El alcance del sonido lo decide el servidor.
- Canciones nuevas y completas, de unos 2 minutos, en los cuatro discos que ya existían. Antes duraban 24 segundos.

### Corregido
- La lluvia y la nieve atravesaban el picó, los bafles y el escenario, incluida la lona del techo. Ahora los detienen.
- Los aldeanos y animales ya no intentan atravesar las piezas del escenario ni del picó que no son cubos completos: las rodean.
- Si una explosión o un comando quitaba el picó, el disco se perdía.
- Quien llegaba a un picó con la canción empezada no oía nada hasta el siguiente disco. Ahora la oye por donde va, también al volver a entrar al mundo.
- La canción podía cortarse nada más empezar si el aviso llegaba antes que el estado del picó.
