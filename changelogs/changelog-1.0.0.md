# Economy Core 1.0.0

*NeoForge and Fabric 1.21.1 · 2026-11-30*

> **Now on Fabric too.** The same mod, the same worlds and the same config files, on NeoForge and on Fabric, from one codebase. And the API that other mods build on is frozen: from here on, 1.x only adds to it.

## ⚠️ Important Notes

- **Delete the old jar when updating.** The jars have new names, `economycore-neoforge-1.0.0+mc1.21.1.jar` and `economycore-fabric-1.0.0+mc1.21.1.jar`, so the new one does not replace `economycore-1.21.1-0.11.0-NeoForge.jar`: with both in `mods/`, NeoForge refuses to start
- Worlds, balances and `economycore-server.toml` carry over unchanged
- On Fabric there is nothing else to install: the jar brings [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) and [Forge Config API Port](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port) inside it, and uses whichever copy is newer if either is installed too. Forge Config API Port gives Fabric the same config files NeoForge has, the per-world copy in `serverconfig/` included. With [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) installed, the Config button is there too
- **For mod developers:** nothing in `com.github.arrivedbog593.economycore.api` changed shape. The registry of commitments that `Credits.commitments()` hands out can no longer be cleared by the mods it is handed to: `clear()` on it throws, as it would have freed every other mod's stakes. A commitment's key should start with your mod's id. A `switch` over `Settlement.Refusal` should keep a `default` branch, since more reasons may come. The mod is now published to its own Maven repository, one artifact per loader: see the README

## ✨ New Features

- **Fabric.** Everything the NeoForge version does, on Fabric: the bank, the exchange, the shop, the clerks, the merchant's pass, the purse on screen, the commands and the staff screens
- **Amounts in thousands of millions.** Amounts take a `b`, as SkyBlock's do: `3b` is 3,000,000,000. The bank's amount field says so in its hint, and on hover what each letter means
- **Bank levels build on each other's interest.** A level now lists only the tranches it adds: it pays what the level below it pays plus those, and the first level builds on `interest.tranches`. A level put in between passes what it adds on to every level above it, and a tranche ending where an inherited one ends takes its place. Levels written the old way, each with every tranche, pay exactly what they did. The bank's settings window shows what each level adds and the most it pays all told
- **`/economycore pass`** for everyone: how long is left on your merchant's pass, to the second, or that you have none
- **The Config screen in English and Spanish.** Every section and setting has its own title, and a tooltip saying what it does
- **Time left reads as SkyBlock writes it:** `1d 5h`, `10m 30s`, `20s`, on the merchant's pass, the shop's restocks and the bank
- **The cart says what cannot be bought, and why.** A line that sold out, or asks for more than is left, turns red with the reason, and Buy waits until it is fixed

## 🐛 Bug Fixes

- The Bank levels section of the Config screen stood empty: it now says the levels are edited in the bank's settings window, and why
- `/credits pay`, `give`, `take`, `set` and `banklevel` only took players who were online: they now take anyone who has played on the server
- The Config screen's own words, such as "Client Options" or why the server's settings are locked, stayed in English in Mexican Spanish, and on Fabric in any Spanish: the mod now brings them
- After a crash, the balances put back from the transaction log are saved at once. They waited for the next world save, and a second crash before it lost them
- A staff key could be left lying on the ground: after a death, through a container's window, in a broken chest. It now vanishes instead, and its owner is told that `/economycore staff key` gives another. Thrown with Q from the hand, it stays in the hand and in sight, where the screen used to lose it
- Some command and staff messages showed amounts without thousands separators

## 📦 Dependencies

- NeoForge: built against 21.1.267 (was 21.1.248); it accepts the same versions as before
- Fabric: Fabric Loader 0.16.0 or newer. Fabric API 0.116.18 and Forge Config API Port 21.1.6 come inside the jar

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

> **Ahora también en Fabric.** El mismo mod, los mismos mundos y los mismos archivos de configuración, en NeoForge y en Fabric, desde un solo código. Y la API sobre la que construyen otros mods queda congelada: de aquí en adelante, la 1.x solo le añade cosas.

## ⚠️ Notas Importantes

- **Borra el jar viejo al actualizar.** Los jars tienen nombres nuevos, `economycore-neoforge-1.0.0+mc1.21.1.jar` y `economycore-fabric-1.0.0+mc1.21.1.jar`, así que el nuevo no reemplaza a `economycore-1.21.1-0.11.0-NeoForge.jar`: con los dos en `mods/`, NeoForge no arranca
- Los mundos, los saldos y `economycore-server.toml` se mantienen sin cambios
- En Fabric no hay que instalar nada más: el jar trae dentro [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) y [Forge Config API Port](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port), y usa la copia más nueva si alguno también está instalado. Forge Config API Port le da a Fabric los mismos archivos de configuración que tiene NeoForge, incluida la copia por mundo en `serverconfig/`. Con [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) instalado, también está el botón Config
- **Para desarrolladores de mods:** nada en `com.github.arrivedbog593.economycore.api` cambió de forma. El registro de compromisos que entrega `Credits.commitments()` ya no puede vaciarlo un mod que lo recibe: `clear()` lanza una excepción, porque habría liberado las apuestas de todos los demás mods. La clave de un compromiso debería empezar con el id de tu mod. Un `switch` sobre `Settlement.Refusal` debería tener una rama `default`, porque pueden llegar más motivos. El mod ahora se publica en su propio repositorio Maven, un artefacto por loader: ver el README

## ✨ Nuevas Características

- **Fabric.** Todo lo que hace la versión de NeoForge, en Fabric: el banco, la casa de cambio, la tienda, los empleados, el pase de mercader, el monedero en pantalla, los comandos y las pantallas del staff
- **Cantidades en miles de millones.** Las cantidades aceptan una `b`, como en SkyBlock: `3b` son 3,000,000,000. El campo de cantidad del banco lo indica en su pista, y al pasar el ratón explica qué significa cada letra
- **Los niveles del banco acumulan el interés.** Cada nivel indica ahora solo los tramos que añade: paga lo mismo que el nivel de abajo más esos, y el primero parte de `interest.tranches`. Un nivel puesto en medio pasa lo que añade a todos los de arriba, y un tramo que acaba donde acaba uno heredado lo reemplaza. Los niveles escritos a la antigua, cada uno con todos sus tramos, pagan exactamente lo mismo que antes. La ventana de ajustes del banco muestra lo que añade cada nivel y lo máximo que paga en total
- **`/economycore pass`** para todos: cuánto le queda a tu pase de mercader, al segundo, o que no tienes ninguno
- **La pantalla Config en inglés y en español.** Cada sección y cada ajuste tiene su título y un tooltip que explica qué hace
- **El tiempo que queda se escribe como en SkyBlock:** `1d 5h`, `10m 30s`, `20s`, en el pase de mercader, la reposición de la tienda y el banco
- **El carrito dice qué no se puede comprar, y por qué.** Una línea agotada, o que pide más de lo que queda, se pone en rojo con el motivo, y Comprar espera a que se arregle

## 🐛 Correcciones

- La sección Niveles de banco de la pantalla Config aparecía vacía: ahora dice que los niveles se editan en la ventana de ajustes del banco, y por qué
- `/credits pay`, `give`, `take`, `set` y `banklevel` solo aceptaban jugadores conectados: ahora aceptan a cualquiera que haya jugado en el servidor
- Los textos propios de la pantalla Config, como "Opciones del cliente" o por qué los ajustes del servidor están bloqueados, salían en inglés en español de México, y en Fabric en cualquier español: ahora el mod los trae
- Tras una caída, los saldos que se recuperan del registro de transacciones se guardan al momento. Esperaban al siguiente guardado del mundo, y una segunda caída antes de él los perdía
- Una llave de staff podía quedar tirada en el suelo: al morir, desde la ventana de un contenedor, en un cofre roto. Ahora desaparece, y a su dueño se le dice que `/economycore staff key` le da otra. Tirada con Q desde la mano, se queda en la mano y a la vista, donde antes la pantalla la perdía
- Algunos mensajes de comandos y del staff mostraban las cantidades sin separador de miles

## 📦 Dependencias

- NeoForge: compilado contra la 21.1.267 (antes la 21.1.248); acepta las mismas versiones que antes
- Fabric: Fabric Loader 0.16.0 o más nuevo. Fabric API 0.116.18 y Forge Config API Port 21.1.6 vienen dentro del jar

</details>
