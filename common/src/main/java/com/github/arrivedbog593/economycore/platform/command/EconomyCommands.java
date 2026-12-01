package com.github.arrivedbog593.economycore.platform.command;

import com.github.arrivedbog593.economycore.api.CreditFormat;
import com.github.arrivedbog593.economycore.api.MerchantPass;
import com.github.arrivedbog593.economycore.engine.CreditAccount;
import com.github.arrivedbog593.economycore.engine.CreditValueTable;
import com.github.arrivedbog593.economycore.engine.EconomyIssue;
import com.github.arrivedbog593.economycore.platform.BankSettings;
import com.github.arrivedbog593.economycore.platform.DeathLoss;
import com.github.arrivedbog593.economycore.platform.EconomyConfig;
import com.github.arrivedbog593.economycore.platform.EconomyData;
import com.github.arrivedbog593.economycore.platform.EconomyEvents;
import com.github.arrivedbog593.economycore.platform.ItemIds;
import com.github.arrivedbog593.economycore.platform.PassWatch;
import com.github.arrivedbog593.economycore.platform.SavingsInterest;
import com.github.arrivedbog593.economycore.platform.ShopEntry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * In-game editing of conversion values and shop prices.
 * <p>
 * Everything can be done with the item in hand, so nobody has to know or type
 * a registry id. Every change is validated before it is committed: a value
 * that would let players mint credits is refused at the command with the
 * correct figure suggested, rather than accepted and complained about in a log
 * after the damage is done.
 */
public final class EconomyCommands {

    private static final String LIST_COMMAND = "/economycore values list";
    private static final String SHOP_LIST_COMMAND = "/economycore shop list";

    private EconomyCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // The root carries no requirement, and each branch below carries its
        // own. Brigadier merges same-named roots but keeps the requirement of
        // whichever was registered first, so one gated root here would have
        // gated every other class's commands too — including the one branch
        // that has to work without operator rights.
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("economycore");

        root.then(Commands.literal("values")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("credits",
                                        LongArgumentType.longArg(1, CreditAccount.MAX_BALANCE))
                                .executes(context -> setHeld(
                                        context.getSource(),
                                        LongArgumentType.getLong(context, "credits")))))
                // Behind a literal, unlike before. A bare argument here meant
                // any mistyped subcommand was read as an item id, so
                // "/economycore values shop" reported that minecraft:shop had
                // no conversion value — and a real typo could have quietly
                // deleted one.
                .then(Commands.literal("remove")
                        .then(Commands.argument("item", ResourceLocationArgument.id())
                                .suggests(EconomySuggestions.PRICED_ITEMS)
                                .executes(context -> remove(
                                        context.getSource(),
                                        ResourceLocationArgument.getId(context, "item")
                                                .toString()))))
                .then(Commands.literal("list")
                        .executes(context -> listConversions(context.getSource(), 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(context -> listConversions(
                                        context.getSource(),
                                        IntegerArgumentType.getInteger(context, "page")))))
                .then(Commands.literal("check")
                        .executes(context -> check(context.getSource()))));

        root.then(Commands.literal("shop")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("add")
                        .then(Commands.argument("price",
                                        LongArgumentType.longArg(1, CreditAccount.MAX_BALANCE))
                                .executes(context -> addShopHeld(
                                        context.getSource(),
                                        LongArgumentType.getLong(context, "price")))))
                // By entry id, not by item. Two entries can sell the same item
                // at different prices now — a plain sword and an enchanted one
                // — so naming the item no longer says which one to touch.
                .then(Commands.literal("remove")
                        .then(Commands.argument("entry", IntegerArgumentType.integer(1))
                                .suggests(EconomySuggestions.SHOP_ENTRIES)
                                .executes(context -> removeShop(
                                        context.getSource(),
                                        IntegerArgumentType.getInteger(context, "entry")))))
                .then(Commands.literal("price")
                        .then(Commands.argument("entry", IntegerArgumentType.integer(1))
                                .suggests(EconomySuggestions.SHOP_ENTRIES)
                                .then(Commands.argument("price",
                                                LongArgumentType.longArg(1, CreditAccount.MAX_BALANCE))
                                        .executes(context -> repriceShop(
                                                context.getSource(),
                                                IntegerArgumentType.getInteger(context, "entry"),
                                                LongArgumentType.getLong(context, "price"))))))
                // On what terms an entry is sold: on or off, how many are left,
                // how often it fills back up, how many each player may buy a day.
                .then(Commands.literal("enable")
                        .then(shopEntryArgument().executes(context -> updateShop(context.getSource(),
                                entry(context), entry -> entry.withEnabled(true), "economycore.command.shop.enabled"))))
                .then(Commands.literal("disable")
                        .then(shopEntryArgument().executes(context -> updateShop(context.getSource(),
                                entry(context), entry -> entry.withEnabled(false), "economycore.command.shop.disabled"))))
                .then(Commands.literal("stock")
                        .then(shopEntryArgument()
                                .then(Commands.literal("unlimited")
                                        .executes(context -> updateShop(context.getSource(), entry(context),
                                                entry -> entry.withStock(ShopEntry.UNLIMITED, System.currentTimeMillis()),
                                                "economycore.command.shop.stock_unlimited")))
                                .then(Commands.argument("amount", LongArgumentType.longArg(0, CreditAccount.MAX_BALANCE))
                                        .executes(context -> updateShop(context.getSource(), entry(context),
                                                entry -> entry.withStock(LongArgumentType.getLong(context, "amount"),
                                                        System.currentTimeMillis()),
                                                "economycore.command.shop.stock_set",
                                                LongArgumentType.getLong(context, "amount"))))))
                .then(Commands.literal("restock")
                        .then(shopEntryArgument()
                                // Fills it up now and starts its clock over, so a
                                // restock need not be waited for to be seen.
                                .then(Commands.literal("now")
                                        .executes(context -> updateShop(context.getSource(), entry(context),
                                                entry -> entry.withStock(entry.capacity(), System.currentTimeMillis()),
                                                "economycore.command.shop.restocked")))
                                .then(Commands.argument("hours", IntegerArgumentType.integer(0, 24 * 365))
                                        .executes(context -> updateShop(context.getSource(), entry(context),
                                                entry -> entry.withRestock(IntegerArgumentType.getInteger(context, "hours"),
                                                        System.currentTimeMillis()),
                                                IntegerArgumentType.getInteger(context, "hours") == 0
                                                        ? "economycore.command.shop.restock_off"
                                                        : "economycore.command.shop.restock_set",
                                                IntegerArgumentType.getInteger(context, "hours"))))))
                .then(Commands.literal("limit")
                        .then(shopEntryArgument()
                                .then(Commands.argument("perDay", IntegerArgumentType.integer(0, 1_000_000))
                                        .executes(context -> updateShop(context.getSource(), entry(context),
                                                entry -> entry.withDailyLimit(IntegerArgumentType.getInteger(context, "perDay")),
                                                IntegerArgumentType.getInteger(context, "perDay") == 0
                                                        ? "economycore.command.shop.limit_off"
                                                        : "economycore.command.shop.limit_set",
                                                IntegerArgumentType.getInteger(context, "perDay"))))))
                .then(Commands.literal("info")
                        .then(shopEntryArgument().executes(context -> shopInfo(context.getSource(), entry(context)))))
                .then(Commands.literal("list")
                        .executes(context -> listShop(context.getSource(), 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(context -> listShop(
                                        context.getSource(),
                                        IntegerArgumentType.getInteger(context, "page"))))));

        root.then(Commands.literal("spread")
                .requires(source -> source.hasPermission(2))
                .executes(context -> showSpread(context.getSource()))
                .then(Commands.argument("percent", IntegerArgumentType.integer(
                                CreditValueTable.NO_SPREAD, CreditValueTable.MAX_SPREAD_PERCENT))
                        .executes(context -> spread(context.getSource(),
                                IntegerArgumentType.getInteger(context, "percent")))));

        root.then(Commands.literal("deathloss")
                .requires(source -> source.hasPermission(2))
                .executes(context -> showDeathLoss(context.getSource()))
                .then(Commands.argument("percent", IntegerArgumentType.integer(0, DeathLoss.MAX_PERCENT))
                        .executes(context -> deathLoss(context.getSource(),
                                IntegerArgumentType.getInteger(context, "percent"))))
                .then(Commands.literal("combat")
                        .then(Commands.argument("only", BoolArgumentType.bool())
                                .executes(context -> deathLossCombat(context.getSource(),
                                        BoolArgumentType.getBool(context, "only"))))));

        root.then(Commands.literal("interest")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("pay")
                        .executes(context -> payInterest(context.getSource()))));

        // What the bank's settings window changed is this world's alone; this
        // drops it, and the world follows the server config again.
        root.then(Commands.literal("banksettings")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("useconfig")
                        .executes(context -> {
                            BankSettings.useConfig(context.getSource().getServer());
                            context.getSource().sendSuccess(() -> Component.translatable(
                                    "economycore.command.banksettings.useconfig"), true);
                            return 1;
                        })));

        // As /effect gives a potion's: a pass without the item, for as many
        // seconds as asked, or ended at once — to try out what it allows, or
        // that it runs out, without waiting days.
        // On its own, for everyone: how long is left on your own pass, to the
        // second, for a player whose HUD is off or who wants more than its
        // two units. Giving and ending one stay with operators.
        root.then(Commands.literal("pass")
                .executes(context -> showPass(context.getSource()))
                .then(Commands.literal("give")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> givePass(context.getSource(),
                                        EntityArgument.getPlayers(context, "targets"),
                                        EconomyConfig.PASS_HOURS.get() * 3_600L))
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 24 * 365 * 3_600))
                                        .executes(context -> givePass(context.getSource(),
                                                EntityArgument.getPlayers(context, "targets"),
                                                IntegerArgumentType.getInteger(context, "seconds"))))))
                .then(Commands.literal("clear")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> clearPass(context.getSource(),
                                        EntityArgument.getPlayers(context, "targets"))))));

        dispatcher.register(root);
    }

    /** How long is left on the player's own pass, or that there is none. */
    private static int showPass(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        long left = MerchantPass.expiresAt(source.getServer(), player.getUUID()) - System.currentTimeMillis();
        if (left <= 0) {
            source.sendFailure(Component.translatable("economycore.pass.none"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("economycore.pass.activated",
                PassWatch.describeExactly(left)).withStyle(ChatFormatting.GOLD), false);
        return (int) Math.min(Integer.MAX_VALUE, left / 1_000);
    }

    /** Adds to each player's pass as using one would: from now, or from when it would have run out. */
    private static int givePass(CommandSourceStack source, Collection<ServerPlayer> targets, long seconds) {
        EconomyData data = EconomyData.get(source.getServer());
        long now = System.currentTimeMillis();
        for (ServerPlayer player : targets) {
            long until = data.extendPass(player.getUUID(), seconds * 1_000L, now);
            player.sendSystemMessage(Component.translatable("economycore.pass.activated",
                    PassWatch.describe(until - now)).withStyle(ChatFormatting.GOLD));
            PassWatch.changed(player);
        }
        source.sendSuccess(() -> Component.translatable("economycore.command.pass.given",
                PassWatch.describe(seconds * 1_000L), targets.size()), true);
        return targets.size();
    }

    /** Ends each player's pass now, as if it had run out. */
    private static int clearPass(CommandSourceStack source, Collection<ServerPlayer> targets) {
        EconomyData data = EconomyData.get(source.getServer());
        long now = System.currentTimeMillis();
        int ended = 0;
        for (ServerPlayer player : targets) {
            if (data.clearPass(player.getUUID(), now)) {
                ended++;
                player.sendSystemMessage(Component.translatable("economycore.pass.expired")
                        .withStyle(ChatFormatting.GOLD));
                PassWatch.changed(player);
            }
        }
        int count = ended;
        source.sendSuccess(() -> Component.translatable("economycore.command.pass.cleared", count), true);
        return count;
    }

    /**
     * Pays interest now instead of when it falls due, and starts the period
     * over: to try it out, or to make up for a payment a server missed.
     */
    private static int payInterest(CommandSourceStack source) {
        if (!SavingsInterest.isOn()) {
            source.sendFailure(Component.translatable("economycore.interest.off"));
            return 0;
        }
        SavingsInterest.Payment payment = SavingsInterest.payNow(source.getServer());
        source.sendSuccess(() -> Component.translatable("economycore.interest.paid_now",
                CreditFormat.of(payment.total()), payment.savers()), true);
        return payment.savers();
    }

    /**
     * What the surcharge on buying an item back is, typed without a value:
     * the setting now, its default, and how to change it.
     */
    private static int showSpread(CommandSourceStack source) {
        int percent = EconomyData.get(source.getServer()).spreadPercent();
        source.sendSuccess(() -> Component.translatable("economycore.spread.show",
                percent, CreditValueTable.NO_SPREAD), false);
        return percent;
    }

    /**
     * Sets the surcharge on buying an item back at the exchange.
     * <p>
     * What it earns is the server's income, handed to whoever receives that
     * — see {@code ServerIncome}. The catalog is rebuilt at once, so every
     * open exchange quotes the new price.
     */
    private static int spread(CommandSourceStack source, int percent) {
        EconomyData.get(source.getServer()).setSpreadPercent(percent);
        EconomyEvents.economy().rebuild(source.getServer());
        source.sendSuccess(() -> percent == CreditValueTable.NO_SPREAD
                ? Component.translatable("economycore.spread.off")
                : Component.translatable("economycore.spread.set", percent), true);
        return 1;
    }

    /** What a player loses on dying, typed without a value: the setting now and how to change it. */
    private static int showDeathLoss(CommandSourceStack source) {
        EconomyData data = EconomyData.get(source.getServer());
        int percent = data.deathLossPercent();
        source.sendSuccess(() -> Component.translatable("economycore.deathloss.show", percent), false);
        source.sendSuccess(() -> Component.translatable(data.deathLossCombatOnly()
                ? "economycore.deathloss.combat_on" : "economycore.deathloss.combat_off"), false);
        return percent;
    }

    /**
     * Sets the share of their free purse a player loses on dying. Savings are
     * never touched; see {@link DeathLoss}.
     */
    private static int deathLoss(CommandSourceStack source, int percent) {
        EconomyData.get(source.getServer()).setDeathLossPercent(percent);
        BankSettings.refresh(source.getServer());
        source.sendSuccess(() -> percent == 0
                ? Component.translatable("economycore.deathloss.off")
                : Component.translatable("economycore.deathloss.set", percent), true);
        return 1;
    }

    /** Whether only deaths at the hands of a mob or a player cost credits, as in SkyBlock. */
    private static int deathLossCombat(CommandSourceStack source, boolean only) {
        EconomyData.get(source.getServer()).setDeathLossCombatOnly(only);
        BankSettings.refresh(source.getServer());
        source.sendSuccess(() -> Component.translatable(only
                ? "economycore.deathloss.combat_on" : "economycore.deathloss.combat_off"), true);
        return 1;
    }

    // --- Conversion values --------------------------------------------------

    private static int setHeld(CommandSourceStack source, long credits)
            throws CommandSyntaxException {
        ItemStack held = requireHeld(source);
        if (held == null) {
            return 0;
        }
        return setConversion(source, ItemIds.idOf(held), credits);
    }

    private static int setConversion(CommandSourceStack source, String itemId, long credits) {
        MinecraftServer server = source.getServer();
        List<EconomyIssue> problems =
                EconomyEvents.economy().previewConversion(server, itemId, credits);
        if (reportRefusal(source, problems)) {
            return 0;
        }

        EconomyData.get(server).setConversion(itemId, credits);
        EconomyEvents.economy().rebuild(server);

        source.sendSuccess(() -> Component.translatable(
                "economycore.command.economy.set", ItemIds.displayName(itemId), CreditFormat.of(credits)), true);
        warnAboutRemaining(source, problems);
        return 1;
    }

    private static int remove(CommandSourceStack source, String itemId) {
        MinecraftServer server = source.getServer();
        if (EconomyData.get(server).removeConversion(itemId).isEmpty()) {
            // Two different failures wearing the same message until now. An
            // item priced by a datapack is listed, is convertible, and still
            // cannot be removed here — saying it is "not listed" sent admins
            // looking for a bug that was not there.
            source.sendFailure(EconomyEvents.economy().isFromDatapack(itemId)
                    ? Component.translatable("economycore.command.economy.from_datapack",
                    ItemIds.displayName(itemId))
                    : Component.translatable("economycore.command.economy.not_listed",
                    ItemIds.displayName(itemId)));
            return 0;
        }
        EconomyEvents.economy().rebuild(server);

        source.sendSuccess(() -> Component.translatable(
                "economycore.command.economy.removed", ItemIds.displayName(itemId)), true);

        // Removing an item can leave the rest without the recipe links that
        // justified their values, so say so rather than let it pass silently.
        warnAboutRemaining(source, EconomyEvents.economy().issues());
        return 1;
    }

    private static int listConversions(CommandSourceStack source, int requestedPage) {
        List<Map.Entry<String, Long>> entries = sortedEntries(
                EconomyEvents.economy().table().itemIds(),
                itemId -> EconomyEvents.economy().table().valueOf(itemId).orElse(0L));

        if (entries.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                    "economycore.command.economy.empty"), false);
            return 0;
        }

        int page = Pagination.clampPage(requestedPage, entries.size());
        source.sendSuccess(() -> Pagination.header(
                "economycore.command.economy.title", LIST_COMMAND, page, entries.size()), false);

        for (Map.Entry<String, Long> entry : Pagination.slice(entries, page)) {
            source.sendSuccess(() -> Component.translatable(
                            "economycore.command.economy.entry",
                            ItemIds.displayName(entry.getKey()),
                            CreditFormat.of(entry.getValue()),
                            Component.literal(entry.getKey()).withStyle(ChatFormatting.DARK_GRAY)),
                    false);
        }
        return entries.size();
    }

    // --- Shop ---------------------------------------------------------------

    private static int addShopHeld(CommandSourceStack source, long price)
            throws CommandSyntaxException {
        ItemStack held = requireHeld(source);
        if (held == null) {
            return 0;
        }
        String itemId = ItemIds.idOf(held);

        List<EconomyIssue> problems = EconomyEvents.economy().previewShopPrice(itemId, price);
        if (reportRefusal(source, problems)) {
            return 0;
        }

        // The whole held stack, components and all. What the admin is
        // holding is what buyers receive — an enchanted sword listed here
        // used to come back out plain, because only its id was ever stored.
        int number = EconomyData.get(source.getServer()).addShopEntry(held.copy(), price);
        EconomyEvents.economy().rebuild(source.getServer());

        source.sendSuccess(() -> Component.translatable(
                "economycore.command.shop.added",
                held.getHoverName(), CreditFormat.of(price), number), true);
        warnAboutRemaining(source, problems);
        return 1;
    }

    private static int removeShop(CommandSourceStack source, int number) {
        Optional<ShopEntry> removed =
                EconomyData.get(source.getServer()).removeShopEntry(number);
        if (removed.isEmpty()) {
            source.sendFailure(Component.translatable(
                    "economycore.command.shop.no_such_entry", number));
            return 0;
        }
        EconomyEvents.economy().rebuild(source.getServer());
        source.sendSuccess(() -> Component.translatable(
                "economycore.command.shop.removed",
                removed.get().stack().getHoverName(), number), true);
        return 1;
    }

    private static int repriceShop(CommandSourceStack source, int number, long price) {
        Optional<ShopEntry> updated =
                EconomyData.get(source.getServer()).repriceShopEntry(number, price);
        if (updated.isEmpty()) {
            source.sendFailure(Component.translatable(
                    "economycore.command.shop.no_such_entry", number));
            return 0;
        }
        EconomyEvents.economy().rebuild(source.getServer());
        source.sendSuccess(() -> Component.translatable(
                "economycore.command.shop.repriced",
                updated.get().stack().getHoverName(), CreditFormat.of(price), number), true);
        return 1;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> shopEntryArgument() {
        return Commands.argument("entry", IntegerArgumentType.integer(1)).suggests(EconomySuggestions.SHOP_ENTRIES);
    }

    private static int entry(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "entry");
    }

    /**
     * Changes the terms an entry is sold on, says so to the other staff, and
     * rebuilds the economy so every open shop shows it.
     *
     * @param extra what the message needs after the item's name and the entry's number
     */
    private static int updateShop(CommandSourceStack source, int number, UnaryOperator<ShopEntry> change,
                                  String key, Object... extra) {
        Optional<ShopEntry> updated = EconomyData.get(source.getServer()).updateShopEntry(number, change);
        if (updated.isEmpty()) {
            source.sendFailure(Component.translatable("economycore.command.shop.no_such_entry", number));
            return 0;
        }
        EconomyEvents.economy().rebuild(source.getServer());
        Object[] arguments = new Object[extra.length + 2];
        arguments[0] = updated.get().stack().getHoverName();
        arguments[1] = number;
        System.arraycopy(extra, 0, arguments, 2, extra.length);
        source.sendSuccess(() -> Component.translatable(key, arguments), true);
        return 1;
    }

    /** Everything about one entry: price, on or off, stock, restock, limit a day. */
    private static int shopInfo(CommandSourceStack source, int number) {
        Optional<ShopEntry> found = EconomyData.get(source.getServer()).shopEntry(number);
        if (found.isEmpty()) {
            source.sendFailure(Component.translatable("economycore.command.shop.no_such_entry", number));
            return 0;
        }
        ShopEntry entry = found.get();
        source.sendSuccess(() -> Component.translatable("economycore.command.shop.info",
                number, entry.stack().getHoverName(), CreditFormat.of(entry.price()),
                Component.translatable(entry.enabled() ? "economycore.command.shop.info_on" : "economycore.command.shop.info_off"),
                entry.unlimited() ? Component.translatable("economycore.command.shop.info_unlimited")
                        : Component.literal(CreditFormat.of(entry.stock())),
                entry.restockHours() <= 0 ? Component.translatable("economycore.command.shop.info_never")
                        : Component.translatable("economycore.command.shop.info_hours", entry.restockHours()),
                entry.dailyLimit() <= 0 ? Component.translatable("economycore.command.shop.info_none")
                        : Component.literal(String.valueOf(entry.dailyLimit()))), false);
        return 1;
    }

    private static int listShop(CommandSourceStack source, int requestedPage) {
        // Catalog order, which is what the numbers mean. An admin reads this
        // list to find the number to type into remove or price, so the
        // numbers running 1, 2, 3 are worth more here than the prices doing
        // so. How a player wants the shop itself sorted is their business,
        // and the shop screen handles that locally.
        List<ShopEntry> entries = EconomyData.get(source.getServer()).shopEntries();

        if (entries.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                    "economycore.command.shop.empty"), false);
            return 0;
        }

        int page = Pagination.clampPage(requestedPage, entries.size());
        source.sendSuccess(() -> Pagination.header(
                "economycore.command.shop.title", SHOP_LIST_COMMAND, page, entries.size()), false);

        // The number is the position in the whole catalog, not in the page,
        // so it stays the number the other commands take.
        int firstOnPage = Pagination.firstIndex(page);
        List<ShopEntry> slice = Pagination.slice(entries, page);
        for (int i = 0; i < slice.size(); i++) {
            ShopEntry entry = slice.get(i);
            int number = firstOnPage + i + 1;
            source.sendSuccess(() -> Component.translatable(
                            "economycore.command.shop.entry",
                            number,
                            entry.stack().getHoverName(),
                            CreditFormat.of(entry.price()),
                            Component.literal(entry.hasComponents()
                                            ? entry.itemId() + " *"
                                            : entry.itemId())
                                    .withStyle(ChatFormatting.DARK_GRAY)),
                    false);
        }
        return entries.size();
    }

    // --- Diagnostics ---------------------------------------------------------

    private static int check(CommandSourceStack source) {
        List<EconomyIssue> issues = EconomyEvents.economy().issues();
        if (issues.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                            "economycore.command.economy.check_clean",
                            EconomyEvents.economy().table().size(),
                            EconomyEvents.economy().pricedRecipeCount())
                    .withStyle(ChatFormatting.GREEN), false);
            return 0;
        }
        for (EconomyIssue issue : issues) {
            source.sendSuccess(() -> Component.literal(issue.message())
                            .withStyle(issue.isError() ? ChatFormatting.RED : ChatFormatting.YELLOW),
                    false);
        }
        return issues.size();
    }

    // --- Shared helpers ------------------------------------------------------

    /** The item in the sender's main hand, or null after reporting the failure. */
    private static ItemStack requireHeld(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.translatable("economycore.command.no_item_held"));
            return null;
        }
        return held;
    }

    /**
     * Reports and refuses if the proposed change would create an exploit.
     *
     * @return true when the command should stop
     */
    private static boolean reportRefusal(CommandSourceStack source, List<EconomyIssue> problems) {
        List<EconomyIssue> errors = problems.stream().filter(EconomyIssue::isError).toList();
        if (errors.isEmpty()) {
            return false;
        }
        source.sendFailure(Component.translatable("economycore.command.economy.refused")
                .withStyle(ChatFormatting.RED));
        for (EconomyIssue error : errors) {
            source.sendFailure(Component.literal(error.message()));
        }
        return true;
    }

    /** Passes along non-blocking warnings after a successful change. */
    private static void warnAboutRemaining(CommandSourceStack source,
                                           List<EconomyIssue> problems) {
        for (EconomyIssue issue : problems) {
            if (!issue.isError()) {
                source.sendSuccess(() -> Component.literal(issue.message())
                        .withStyle(ChatFormatting.YELLOW), false);
            }
        }
    }

    /** Entries sorted by value descending, then by id, so the list is stable. */
    private static List<Map.Entry<String, Long>> sortedEntries(
            Iterable<String> itemIds, Function<String, Long> valueOf) {
        List<Map.Entry<String, Long>> entries = new ArrayList<>();
        for (String itemId : itemIds) {
            entries.add(Map.entry(itemId, valueOf.apply(itemId)));
        }
        entries.sort(Comparator
                .<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue).reversed()
                .thenComparing(Map.Entry::getKey));
        return entries;
    }
}