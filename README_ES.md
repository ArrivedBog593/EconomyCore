# Economy Core

Un mod de Minecraft 1.21.1 para [NeoForge](https://neoforged.net/) y [Fabric](https://fabricmc.net/) que le
da a un servidor una economía en créditos, y una base sobre la que otros mods pueden
construir: casinos, casas de subastas, bazares. En Fabric trae
[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) y
[Forge Config API Port](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port) dentro de su jar: no hay que
instalar nada más.

[English](README.md)

> **Beta.** Todo lo de abajo funciona y se ha jugado en un servidor dedicado, pero puede
> cambiar antes de la 1.0. Haz una copia de tu mundo antes de actualizar.

---

## Qué añade

- **Cuentas personales en créditos** para cada jugador, guardadas con el mundo, en dos
  bolsillos: un monedero para gastar, del que el servidor puede hacer perder una parte al
  morir, y un banco donde guardar a salvo. Cada movimiento queda en un registro, y lo que un
  crash dejó a medias se repone al arrancar.
- **La casa de cambio**: entrega cualquier objeto a cambio de créditos y recómpralo
  después, a los precios que el servidor fija dentro del juego. Los objetos de cualquier mod
  pueden ser moneda, o simples lingotes de vanilla. Un recargo de recompra opcional evita
  que se use como almacén gratis.
- **La tienda**: vende objetos por créditos, incluso encantados o renombrados, tal cual se
  pusieron a la venta. Nunca compra nada, y por eso es por donde los créditos salen de la
  economía.
- **Revisión de precios**: antes de aceptar un precio se compara con las recetas de
  crafteo reales. Un conjunto de precios que permitiría fabricar créditos crafteando se
  rechaza, y se sugiere la cifra correcta.
- **Una lista de staff** que maneja la economía sin ser operadores. Los moderadores
  manejan la tienda y la casa de cambio; los administradores, además, el banco del servidor
  y los saldos de los jugadores. Cada uno tiene su propia llave de staff.

## Tres formas de entrar

La casa de cambio y la tienda abren la misma pantalla sin importar por dónde llegue el
jugador. Cada servidor elige cuáles usa.

- **Un bloque** para poner detrás de un mostrador.
- **Un empleado**: un NPC de la tienda o de la casa de cambio, que se pone con su huevo
  generador o con `/summon`, como cualquier mob. Se queda donde lo pones, mira hacia donde
  lo pusiste, no recibe daño, no desaparece y gira la cabeza hacia quien tenga cerca. Cada
  tipo tiene tres atuendos propios. En creativo, agáchate y haz clic derecho con la mano
  vacía para cambiarle el atuendo; golpéalo en creativo para quitarlo. Ponle nombre con una
  etiqueta.
- **Un comando**: `/exchange` y `/shop`, desde cualquier sitio. Los dos vienen encendidos
  y se pueden apagar en la configuración del servidor para que los jugadores tengan que ir
  a un mostrador.

Una llave de staff abre la configuración de cualquiera de ellos: precios, lo que vende la
tienda, el recargo.

El banco de los jugadores también tiene las tres: un bloque **cajero automático**, un
**banquero** (un tercer tipo de empleado, con el verde y dorado del banco) y **`/bank`**. Los
tres abren la misma ventana, dibujada como la de la tienda: el monedero y el banco arriba, y
pestañas al costado para depositar (todo, la mitad o una cantidad, que se puede escribir como
`1.5k` o `2m`), retirar (todo, la mitad, el 20 % o una cantidad), ver los últimos diez
movimientos y leer cómo funciona el banco en este servidor. Apagar `/bank` en la configuración
también cierra `/credits deposit` y `/credits withdraw`, para que los jugadores tengan que ir
a un cajero o a un banquero.

Cada jugador ve su monedero y su banco a la derecha de la pantalla, encima de la barra
lateral del marcador si la hay. Se puede ocultar en `config/economycore-client.toml`.

Las ventanas del mod pueden ser claras, como las de vanilla, u oscuras. `ui.theme` en el mismo
archivo elige; por defecto, `AUTO`, se ponen oscuras cuando tus paquetes de recursos oscurecen
las ventanas del propio Minecraft, como hace un paquete de modo oscuro. El resto de Minecraft
lo oscurece ese paquete, no este mod.

El banco puede pagar **interés**, desactivado por defecto: cada tantas horas reales, a todos
los que tengan algo guardado, por tramos como en SkyBlock (un 2 % por los primeros
10.000.000 y un 1 % hasta 15.000.000, salvo que la configuración diga otra cosa). Cada
crédito que paga es dinero nuevo.

Las cuentas del banco tienen **niveles**, los siete de SkyBlock por defecto: la Inicial guarda
50.000.000, y cada nivel siguiente guarda más y paga interés por más, hasta los
60.000.000.000 de la Palaciega. El siguiente nivel se compra en la pestaña Mejoras del
banquero, con créditos del banco y bloques de oro del inventario (los costes de SkyBlock, con
un bloque de oro por cada uno encantado). Los depósitos se paran en el límite de la cuenta, y
el interés también. `bankLevels.levels` fija los niveles, lo que cuestan y su interés: solo
créditos, solo objetos, o ambos. Vacío, los bancos no tienen límite.
El interés se acumula de nivel en nivel: el primero paga `interest.tranches`, y cada nivel paga
lo mismo que el de abajo más los tramos que añade, así que un nivel puesto en medio pasa los
suyos a todos los de arriba.
El staff cambia todo esto desde dentro del juego: la llave de staff en un banquero o un cajero
abre los ajustes del banco, con el interés, lo que cuesta morir y los niveles, cada uno con su
nombre, límite, coste e interés, y los objetos que cuesta puestos en una casilla como en la
tienda. Lo que cambia se guarda con el mundo
abierto (ver Configuración).

Un **pase de mercader**, como la booster cookie de SkyBlock, se gasta a cambio de 96 horas
reales de privilegios (cuentan aunque el jugador no esté; usar otro suma a lo que queda):
`/bank`, `/exchange` y `/shop` desde cualquier sitio aunque estén apagados, y no perder el
monedero al morir. Otros mods pueden dar más con él a través de la API. Se pone en la tienda la
primera vez que arranca un mundo, desactivado, para que el dueño le ponga precio y lo active.

Cada artículo de la tienda se puede **desactivar**, y sigue en la ventana pero no se vende; tener
**existencias** que se agotan y que se pueden **reponer** cada tantas horas; y un **límite** de
cuántas veces al día puede comprarlo cada jugador.

## Comandos

| Comando | Quién | Qué hace |
|---|---|---|
| `/exchange`, `/shop` | todos, salvo que estén apagados | Abre la casa de cambio o la tienda |
| `/bank` | todos, salvo que esté apagado | Abre tu banco |
| `/credits` | todos | Tu monedero y tu banco |
| `/credits pay <jugador> <cantidad>` | todos | Envía créditos a otro jugador |
| `/credits deposit <cantidad>` | todos, salvo que esté apagado | Guarda créditos del monedero en el banco; `all` para todo |
| `/credits withdraw <cantidad>` | todos, salvo que esté apagado | Saca créditos del banco al monedero; `all` para todo |
| `/credits balance <jugador>` | administradores del staff, operadores | El saldo de cualquiera, conectado o no |
| `/credits give / take / set` | administradores del staff, operadores | Cambia un monedero; `bank` al final para el banco |
| `/credits banklevel <jugador>` | administradores del staff, operadores | Ve o cambia el nivel de un banco, sin cobrar |
| `/economycore pass` | todos | Cuánto le queda a tu pase de mercader, al segundo |
| `/economycore help [página]` | todos | Todos los comandos que puedes usar, con una línea sobre cada uno |

Para administrar la economía, dentro de `/economycore`. El staff hace casi todo lo mismo desde
las ventanas que abre una llave de staff.

| Comando | Quién | Qué hace |
|---|---|---|
| `values set <créditos>` | operadores | Pone precio en la casa de cambio al objeto que tienes en la mano |
| `values remove <objeto>` | operadores | Hace que la casa de cambio deje de aceptar un objeto |
| `values list [página]` | operadores | Todos los objetos con precio |
| `values check` | operadores | Comprueba todos los precios contra las recetas de crafteo |
| `spread [porcentaje]` | operadores | Ve o cambia el recargo de recompra de la casa de cambio |
| `shop add <precio>` | operadores | Pone a la venta el objeto que tienes en la mano, tal como está |
| `shop remove <artículo>` | operadores | Quita un artículo de la tienda |
| `shop price <artículo> <precio>` | operadores | Cambia el precio de un artículo |
| `shop enable <artículo>`, `shop disable <artículo>` | operadores | Pone un artículo a la venta, o lo deja en la ventana sin vender |
| `shop stock <artículo> <cantidad \| unlimited>` | operadores | Da a un artículo existencias que se agotan, o ninguna |
| `shop restock <artículo> <horas \| now>` | operadores | Repone las existencias cada tantas horas reales (`0`: nunca), o ahora |
| `shop limit <artículo> <porDía>` | operadores | Cuántas veces al día puede comprarlo cada jugador (`0`: sin límite) |
| `shop info <artículo>`, `shop list [página]` | operadores | Las condiciones de un artículo, o todos los artículos |
| `deathloss [porcentaje]` | operadores | Ve o cambia la parte del monedero que se pierde al morir (`0`: desactivado) |
| `deathloss combat <true \| false>` | operadores | Que solo cuesten las muertes a manos de un mob o un jugador |
| `interest pay` | operadores | Paga el interés ahora y empieza el periodo de nuevo |
| `banksettings useconfig` | operadores | Descarta los ajustes del banco propios de este mundo y vuelve a seguir la configuración |
| `pass give <jugadores> [segundos]` | operadores | Da un pase de mercader sin el objeto, como `/effect` da una poción |
| `pass clear <jugadores>` | operadores | Termina un pase |
| `bank`, `bank add / take / set <cantidad>` | administradores del staff, operadores | Ve el banco del servidor, o lo cambia |
| `staff add <jugador> <moderator \| admin>` | operadores | Añade a un jugador a la lista de staff, o le cambia el rango |
| `staff remove <jugador>`, `staff list` | operadores | Quita a un jugador de la lista, o la muestra |
| `staff key` | cualquiera de la lista de staff | Una llave de staff nueva, para reemplazar una perdida |

## Configuración

`config/economycore-server.toml`. Una copia en la carpeta `serverconfig` de un mundo la
reemplaza para ese mundo. También se puede cambiar en el juego: Mods → Economy Core → Config en
NeoForge, y lo mismo con [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) en Fabric.

La ventana de ajustes del banco (una llave de staff en un banquero o un cajero) cambia el interés,
lo que cuesta morir y los niveles del banco solo para el mundo abierto. Mientras no lo haga, el
mundo sigue la configuración; `/economycore banksettings useconfig` hace que vuelva a seguirla.

| Opción | Por defecto | Qué hace |
|---|---|---|
| `access.exchangeCommand` | `true` | Deja que los jugadores abran la casa de cambio con `/exchange` |
| `access.shopCommand` | `true` | Deja que los jugadores abran la tienda con `/shop` |
| `access.bankCommand` | `true` | Deja que los jugadores usen su banco desde cualquier sitio, con `/bank` y con `/credits deposit` y `withdraw` |
| `bank.alwaysOn` | `false` | Mantiene el banco del servidor encendido aunque ningún mod lo pida |
| `bank.incomeToBank` | `true` | Mete al banco lo que cobra el servidor, en vez de retirarlo |
| `players.welcomeBalance` | `0` | Créditos con los que empieza un jugador la primera vez que entra al mundo |
| `interest.enabled` | `false` | Paga interés por lo que los jugadores guardan en el banco |
| `interest.periodHours` | `31` | Cada cuántas horas reales se paga |
| `interest.tranches` | `["10000000:2", "15000000:1"]` | Cada tramo del saldo y lo que rinde, como `"hasta:porcentaje"`; por encima del último, nada. Lo que paga el primer nivel del banco, y la base de todos |
| `bankLevels.levels` | los siete de SkyBlock | Los niveles de una cuenta del banco: `"nombre; cap=...; cost=...; items=minecraft:gold_block*5; tranches=..."`, con solo los tramos que añade cada nivel; uno que acaba donde acaba uno heredado lo reemplaza |
| `pass.durationHours` | `96` | Cuántas horas reales dura un pase de mercader |

Las de cada jugador, en `config/economycore-client.toml`:

| Opción | Por defecto | Qué hace |
|---|---|---|
| `hud.showPurse` | `true` | Muestra tu monedero y tu banco a la derecha de la pantalla |
| `ui.theme` | `AUTO` | `LIGHT`, `DARK` o `AUTO`: oscuras cuando tus paquetes de recursos oscurecen las ventanas de Minecraft |

## El banco del servidor y lo que cobra el servidor

Las ventas de la tienda, el recargo de recompra de la casa de cambio y cualquier comisión
que cobre otro mod siempre se les quitan a los jugadores: así salen créditos de
circulación. Si hay instalado un mod que paga desde un banco, como un casino, ese dinero
entra al banco del servidor. Si no, simplemente desaparece.

---

## Para desarrolladores de mods

Economy Core no sabe nada de los mods que lo usan: ellos dependen de él, nunca al revés.
Todo lo que un mod necesita está en el paquete `com.github.arrivedbog593.economycore.api`,
y solo ese paquete conserva su forma entre versiones.

- **`Credits`**: el saldo de un jugador, y lo que todavía puede gastar de él.
- **`PlayerCommitments`** (de `Credits.commitments()`): apunta créditos que un jugador
  prometió pero aún no pagó, como una apuesta o una puja, para que la tienda y la casa de
  cambio no los gasten dos veces.
- **`Settlement`**: mueve créditos entre cualquier número de cuentas a la vez. Primero se
  revisan todas, nada se mueve si una no puede pagar, y todo el movimiento queda registrado
  y se recupera tras un crash.
- **`Bank`**: la cuenta del propio servidor. Un mod que paga desde ella la enciende con
  `Bank.enable(modId)` al cargar, y declara lo que debe con `Bank.promise(...)` para que los
  retiros del staff nunca lo toquen.
- **`TransactionType`**: registra tus propios tipos de movimiento para el registro con
  `TransactionType.register(code, recoverable)` mientras tu mod carga: en su constructor en
  NeoForge, en `onInitialize` en Fabric.
- **`Staff`** y **`StaffRank`**: si un jugador es del staff, y si un objeto es una llave de
  staff.
- **`CreditFormat`**: los créditos escritos como los escribe el resto del mod.

Todo se usa solo desde el hilo del servidor.

Desde la 1.0.0, la API sigue el [versionado semántico](https://semver.org/lang/es/): una versión 1.x
solo le añade cosas. Nada se quita, se renombra ni cambia de firma antes de la 2.0; lo que vaya
a desaparecer se marca primero con `@Deprecated` y sigue funcionando hasta entonces. Todo lo que
está fuera del paquete `api` puede cambiar en cualquier versión.

### Cómo depender de él

Desde su repositorio Maven, con un artefacto por loader, y `common` para el código
compartido de un mod multiloader. La versión lleva también la de Minecraft:

```gradle
repositories {
    maven { url = "https://arrivedbog593.github.io/maven" }
}

dependencies {
    // NeoForge
    implementation "com.github.arrivedbog593:economycore-neoforge:<versión>+mc1.21.1"
    // Fabric (Loom)
    modImplementation "com.github.arrivedbog593:economycore-fabric:<versión>+mc1.21.1"
}
```

O desde CurseForge con [CurseMaven](https://cursemaven.com), con
`curse.maven:economy-core-1775541:<fileId>`, donde `<fileId>` es el número al final de la
página de ese archivo en CurseForge.

## Compilar

Una rama por versión de Minecraft (`NeoFabric/1.21.1`), con el código compartido en
`common/` y el punto de entrada y el pegamento de cada loader en `neoforge/` y `fabric/`.
Gradle corre en Java 25 (lo descarga si falta); el mod se compila para Java 21.

```
./gradlew build                 # neoforge/build/libs y fabric/build/libs
./gradlew publishToMavenLocal   # para mods que dependen de él, mientras se desarrollan
```

## Licencia

[MIT](LICENSE).
