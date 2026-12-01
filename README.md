# Economy Core

A Minecraft 1.21.1 mod for [NeoForge](https://neoforged.net/) and [Fabric](https://fabricmc.net/) that gives a
server an economy in credits, and a base other mods can build on: casinos, auction houses,
bazaars. On Fabric it brings [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) and
[Forge Config API Port](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port) inside its jar: nothing else to install.

[Español](README_ES.md)

> **Beta.** Everything below works and has been played on a dedicated server, but things
> may still change before 1.0. Back up your world before updating.

---

## What it adds

- **Personal accounts in credits** for every player, saved with the world, in two pockets: a
  purse to spend from, which the server can make players lose a share of when they die, and
  savings put away out of reach. Every movement is written to a log, and whatever a crash
  interrupted is put back when the server starts.
- **The Exchange**: hand any item in for credits and buy it back later, at prices the
  server sets in game. Any mod's items can be currency, or plain vanilla ingots. An optional
  buyback surcharge keeps players from using it as free storage.
- **The Shop**: sells items for credits, including enchanted or renamed ones, exactly as they
  were listed. It never buys anything back, which makes it the place credits leave the
  economy.
- **Price checking**: before a price is accepted, it is checked against the real crafting
  recipes. A set of prices that would let players mint credits by crafting is refused, and
  the right figure is suggested.
- **A staff list** that runs the economy without operator rights. Moderators run the shop
  and the exchange; administrators also run the server bank and players' balances. Each
  gets a staff key of their own.

## Three ways in

The exchange and the shop open the same screen whichever way a player reaches them. Each
server chooses which ones it uses.

- **A block** to place behind a counter.
- **A clerk**: a shop or exchange NPC, placed with its spawn egg or `/summon` like any mob.
  Clerks stay where they are put, face the way they were placed, never take damage and
  never despawn, and turn their head to whoever is nearby. Each kind has three outfits of
  its own. Crouch and right-click one in creative with an empty hand to change its outfit;
  hit it in creative to remove it. Name one with a name tag.
- **A command**: `/exchange` and `/shop`, from anywhere. Both are on by default and can be
  switched off in the server config to make players walk to a counter.

A staff key opens the settings of any of them: prices, the shop's listings, the surcharge.

Players' banks have all three too: an **ATM** block, a **banker** (a third kind of clerk, in
the bank's green and gold) and **`/bank`**. Each opens the same window, drawn like the shop's:
the purse and the bank at the top, and tabs down its side to deposit (all, half or an amount,
which may be typed as `1.5k` or `2m`), to withdraw (all, half, 20% or an amount), to see the
last ten movements, and to read how the bank works on this server. Switching `/bank` off in
the config also closes `/credits deposit` and `/credits withdraw`, so players have to go to
an ATM or a banker.

Each player sees their purse and their bank at the right of the screen, above any
scoreboard sidebar. It can be hidden in `config/economycore-client.toml`.

The mod's windows come light, like vanilla's, or dark. `ui.theme` in the same file picks one; the
default, `AUTO`, goes dark when your resource packs make Minecraft's own windows dark, as a
dark-mode pack does. The rest of Minecraft is darkened by such a pack, not by this mod.

The bank can pay **interest**, off by default: every so many real hours, to everyone with
savings, by tranches, as SkyBlock does (2% on the first 10,000,000 and 1% up to 15,000,000
unless the config says otherwise). Every credit it pays is new money.

Bank accounts have **levels**, SkyBlock's seven by default: Starter holds 50,000,000, and each
level after holds more and pays interest on more of it, up to Palatial's 60,000,000,000. The
next level is bought at the banker's Upgrades tab, with credits from the bank and gold blocks
from the inventory (SkyBlock's costs, with a gold block for each enchanted one). Deposits stop
at the account's limit, and so does interest. `bankLevels.levels` sets the levels, their
costs and their interest; credits only, items only, or both. Empty, banks have no limit.
Interest builds up level by level: the first pays `interest.tranches`, and each level pays what
the one below it does plus the tranches it adds, so a level put in between passes its own on to
every level above it.
Staff change all of it from inside the game: a staff key on a banker or an ATM opens the
bank's settings, with interest, what dying costs, and the levels, each with its name, limit,
cost and interest, and the items it costs put in a slot as the shop's are. What it changes is
kept with the world that is open (see Configuration).

A **merchant's pass**, like SkyBlock's booster cookie, is used up for 96 real hours of
privileges (counting while the player is away; using another adds to what is left): `/bank`,
`/exchange` and `/shop` from anywhere even when they are switched off, and keeping the purse on
dying. Other mods can grant more with it through the API. It is put in the shop the first time a
world starts, switched off, for the owner to price and switch on.

Each shop entry can be **switched off**, staying in the window but not for sale; given a
**stock** that runs out, which can **fill back up** every so many hours; and a **limit** on how
many times each player may buy it a day.

## Commands

| Command                          | Who                             | What it does                                   |
|----------------------------------|---------------------------------|------------------------------------------------|
| `/exchange`, `/shop`             | everyone, unless switched off   | Open the exchange or the shop                  |
| `/bank`                          | everyone, unless switched off   | Open your bank                                 |
| `/credits`                       | everyone                        | Your purse and your savings                    |
| `/credits pay <player> <amount>` | everyone                        | Send credits to another player                 |
| `/credits deposit <amount>`      | everyone, unless switched off   | Put credits away in savings; `all` for all     |
| `/credits withdraw <amount>`     | everyone, unless switched off   | Take credits out of savings; `all` for all     |
| `/credits balance <player>`      | staff administrators, operators | Anybody's balance, online or not               |
| `/credits give / take / set`     | staff administrators, operators | Change a purse; `bank` on the end for the bank |
| `/credits banklevel <player>`    | staff administrators, operators | See or set a bank's level, charging nothing    |
| `/economycore pass`              | everyone                        | How long is left on your merchant's pass       |
| `/economycore help [page]`       | everyone                        | Every command you can use, with a line on each |

Running the economy, under `/economycore`. Staff do most of the same from the windows a
staff key opens.

| Command                                         | Who                             | What it does                                                         |
|-------------------------------------------------|---------------------------------|----------------------------------------------------------------------|
| `values set <credits>`                          | operators                       | Price the item in your hand at the exchange                          |
| `values remove <item>`                          | operators                       | Stop the exchange taking an item                                     |
| `values list [page]`                            | operators                       | Every priced item                                                    |
| `values check`                                  | operators                       | Check every price against the crafting recipes                       |
| `spread [percent]`                              | operators                       | See or set the exchange's buyback surcharge                          |
| `shop add <price>`                              | operators                       | Put the item in your hand on sale, exactly as it is                  |
| `shop remove <entry>`                           | operators                       | Take an entry out of the shop                                        |
| `shop price <entry> <price>`                    | operators                       | Change an entry's price                                              |
| `shop enable <entry>`, `shop disable <entry>`   | operators                       | Put an entry on sale, or keep it in the window but not for sale      |
| `shop stock <entry> <amount \| unlimited>`      | operators                       | Give an entry a stock that runs out, or none                         |
| `shop restock <entry> <hours \| now>`           | operators                       | Fill the stock back up every so many real hours (`0`: never), or now |
| `shop limit <entry> <perDay>`                   | operators                       | How many times a day each player may buy it (`0`: no limit)          |
| `shop info <entry>`, `shop list [page]`         | operators                       | An entry's terms, or every entry                                     |
| `deathloss [percent]`                           | operators                       | See or set the share of their purse players lose on dying (`0`: off) |
| `deathloss combat <true \| false>`              | operators                       | Charge only deaths at the hands of a mob or a player                 |
| `interest pay`                                  | operators                       | Pay interest now and start the period over                           |
| `banksettings useconfig`                        | operators                       | Drop this world's own bank settings and follow the server config     |
| `pass give <players> [seconds]`                 | operators                       | Give a merchant's pass without the item, as `/effect` gives a potion |
| `pass clear <players>`                          | operators                       | End a pass                                                           |
| `bank`, `bank add / take / set <amount>`        | staff administrators, operators | See the server bank, or change it                                    |
| `staff add <player> <moderator \| admin>`       | operators                       | Put a player on the staff list, or change their rank                 |
| `staff remove <player>`, `staff list`           | operators                       | Take a player off the list, or see it                                |
| `staff key`                                     | anyone on the staff list        | A new staff key, to replace a lost one                               |

## Configuration

`config/economycore-server.toml`. A copy in a world's `serverconfig` folder overrides it
for that world. It can also be changed in game: Mods → Economy Core → Config on NeoForge, and
the same with [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) on Fabric.

The bank's settings window (a staff key on a banker or an ATM) changes interest, what dying
costs and the bank levels for the world that is open only. Until it does, a world follows the
config; `/economycore banksettings useconfig` makes it follow the config again.

| Setting                  | Default | What it does                                                        |
|--------------------------|---------|---------------------------------------------------------------------|
| `access.exchangeCommand` | `true`  | Let players open the exchange with `/exchange`                      |
| `access.shopCommand`     | `true`  | Let players open the shop with `/shop`                              |
| `access.bankCommand`     | `true`  | Let players use their bank from anywhere, with `/bank` and `/credits deposit` and `withdraw` |
| `bank.alwaysOn`          | `false` | Keep the server bank on even when no mod asks for it                |
| `bank.incomeToBank`      | `true`  | Pay what the server takes in into the bank, rather than removing it |
| `players.welcomeBalance` | `0`     | Credits a player starts with the first time they join the world     |
| `interest.enabled`       | `false` | Pay interest on what players keep in the bank                       |
| `interest.periodHours`   | `31`    | How many real hours apart it is paid                                |
| `interest.tranches`      | `["10000000:2", "15000000:1"]` | Each slice of a balance and its rate, as `"upTo:percent"`; nothing above the last. What the first bank level pays, and every level builds on |
| `bankLevels.levels`      | SkyBlock's seven | The levels of a bank account: `"name; cap=...; cost=...; items=minecraft:gold_block*5; tranches=..."`, with only the tranches each level adds; one ending where an inherited one ends takes its place |
| `pass.durationHours`     | `96`    | How many real hours a merchant's pass lasts                         |

Each player's own, in `config/economycore-client.toml`:

| Setting         | Default | What it does                                                            |
|-----------------|---------|-------------------------------------------------------------------------|
| `hud.showPurse` | `true`  | Show your purse and your bank at the right of the screen                |
| `ui.theme`      | `AUTO`  | `LIGHT`, `DARK`, or `AUTO`: dark when your resource packs make Minecraft's windows dark |

## The server bank and the server's income

Shop sales, the exchange's buyback surcharge and any fee another mod charges are always
taken from players: that is how credits leave circulation. If a mod that pays out of a bank
is installed, such as a casino, that income goes into the server bank. Otherwise it simply
disappears.

---

## For mod developers

Economy Core knows nothing about the mods that use it: they depend on it, never the other
way round. Everything a mod needs is in the `com.github.arrivedbog593.economycore.api`
package, and only that package keeps its shape between releases.

- **`Credits`**: a player's balance, and what of it they can still spend.
- **`PlayerCommitments`** (from `Credits.commitments()`): record credits a player has
  promised but not yet paid, such as a bet or a bid, so the shop and the exchange cannot
  spend them twice.
- **`Settlement`**: move credits between any number of accounts at once. Every account is
  checked first, nothing moves if one cannot pay, and the whole movement is logged and
  recovered after a crash.
- **`Bank`**: the server's own account. A mod that pays out of it switches it on with
  `Bank.enable(modId)` while it loads, and declares what it owes with `Bank.promise(...)` so
  staff withdrawals never dip into it.
- **`TransactionType`**: register your own kinds of movement for the log with
  `TransactionType.register(code, recoverable)` while your mod loads: its constructor on
  NeoForge, `onInitialize` on Fabric.
- **`Staff`** and **`StaffRank`**: whether a player is staff, and whether an item is a staff
  key.
- **`CreditFormat`**: credits written the way the rest of the mod writes them.

All of it is server-thread only.

From 1.0.0 on, the API follows [semantic versioning](https://semver.org/): a 1.x release only adds to
it. Nothing in it is removed, renamed or given another signature before 2.0; what is to go is
marked `@Deprecated` first and keeps working until then. Everything outside the `api`
package may change in any release.

### Depending on it

From its Maven repository, with one artifact per loader, and `common` for a multiloader
mod's shared code. The version names the Minecraft version too:

```gradle
repositories {
    maven { url = "https://arrivedbog593.github.io/maven" }
}

dependencies {
    // NeoForge
    implementation "com.github.arrivedbog593:economycore-neoforge:<version>+mc1.21.1"
    // Fabric (Loom)
    modImplementation "com.github.arrivedbog593:economycore-fabric:<version>+mc1.21.1"
}
```

Or from CurseForge through [CurseMaven](https://cursemaven.com), with
`curse.maven:economy-core-1775541:<fileId>`, where `<fileId>` is the number at the end of
that file's page on CurseForge.

## Building

One branch per Minecraft version (`NeoFabric/1.21.1`), with the shared code in `common/`
and each loader's entry point and glue in `neoforge/` and `fabric/`. Gradle runs on Java 25
(it downloads it if missing); the mod is compiled for Java 21.

```
./gradlew build                 # neoforge/build/libs and fabric/build/libs
./gradlew publishToMavenLocal   # for mods that depend on it, during development
```

## License

[MIT](LICENSE).
