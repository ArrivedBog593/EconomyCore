/**
 * What other mods may use of EconomyCore, and the only part that keeps its
 * shape from one release to the next.
 * <p>
 * Everything a mod needs to take part in the economy is here: reading a
 * balance, in a player's purse or savings ({@link com.github.arrivedbog593.economycore.api.Pocket}),
 * and what of it is spendable ({@link com.github.arrivedbog593.economycore.api.Credits}),
 * promising credits that are not yet paid ({@link com.github.arrivedbog593.economycore.api.PlayerCommitments}),
 * moving credits all at once, logged and recoverable
 * ({@link com.github.arrivedbog593.economycore.api.Settlement}), the server's own
 * account ({@link com.github.arrivedbog593.economycore.api.Bank}), shares of an
 * amount rounded to whole credits ({@link com.github.arrivedbog593.economycore.api.CreditMath}),
 * its own kinds of movement for the log ({@link com.github.arrivedbog593.economycore.api.TransactionType}),
 * staff ranks ({@link com.github.arrivedbog593.economycore.api.Staff}), whether a
 * player holds a merchant's pass ({@link com.github.arrivedbog593.economycore.api.MerchantPass})
 * and how credits are written and read ({@link com.github.arrivedbog593.economycore.api.CreditFormat}).
 * <p>
 * Each pocket of each account holds at most
 * {@link com.github.arrivedbog593.economycore.api.Credits#MAX_BALANCE}, a million
 * million credits, and always will: being a constant, it is compiled into the
 * mods that read it.
 * <p>
 * From 1.0.0 on, this package keeps semantic versioning's promise: a 1.x
 * release only adds to it. Nothing here is removed, renamed or given another
 * signature before 2.0; what is to go is marked {@code @Deprecated} first,
 * and keeps working until then. A test holds the package to its recorded
 * signature, so a change cannot slip into a release unnoticed.
 * <p>
 * Everything outside this package — {@code engine}, {@code platform},
 * {@code client}, {@code loader} — is EconomyCore's own and may change in
 * any release, however public its classes are. A mod that reaches past this
 * package may break on the next update; ask for what is missing here instead.
 * <p>
 * Server thread only, like the economy itself.
 */
package com.github.arrivedbog593.economycore.api;
