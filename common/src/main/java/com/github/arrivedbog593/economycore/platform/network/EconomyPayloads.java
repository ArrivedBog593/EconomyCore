package com.github.arrivedbog593.economycore.platform.network;

import com.github.arrivedbog593.economycore.loader.PayloadRegistrar;

/**
 * The economy's network channel: the exchange, the shop and the bank.
 * <p>
 * Versioned on its own, apart from the games, because it will ship apart from
 * them. Bump it whenever one of these payloads changes shape, so an
 * out-of-date client is refused at login rather than misreading a catalog.
 * NeoForge checks it. Fabric has no such check: there a client on another
 * version of this mod is disconnected when a payload fails to decode.
 */
public final class EconomyPayloads {

    public static final String VERSION = "4";

    private EconomyPayloads() {
    }

    /** Hands every payload and its handler to the running loader. */
    public static void register(PayloadRegistrar registrar) {
        registrar.playToClient(
                ExchangeCatalogPayload.TYPE,
                ExchangeCatalogPayload.STREAM_CODEC,
                ExchangeCatalogPayload::handleOnClient);

        registrar.playToClient(
                ShopCatalogPayload.TYPE,
                ShopCatalogPayload.STREAM_CODEC,
                ShopCatalogPayload::handleOnClient);

        registrar.playToServer(
                ShopPurchasePayload.TYPE,
                ShopPurchasePayload.STREAM_CODEC,
                ShopPurchasePayload::handleOnServer);

        registrar.playToServer(
                ExchangeRedeemPayload.TYPE,
                ExchangeRedeemPayload.STREAM_CODEC,
                ExchangeRedeemPayload::handleOnServer);

        registrar.playToClient(
                BankStatePayload.TYPE,
                BankStatePayload.STREAM_CODEC,
                BankStatePayload::handleOnClient);

        registrar.playToClient(
                PursePayload.TYPE,
                PursePayload.STREAM_CODEC,
                PursePayload::handleOnClient);

        registrar.playToServer(
                BankActionPayload.TYPE,
                BankActionPayload.STREAM_CODEC,
                BankActionPayload::handleOnServer);

        registrar.playToClient(
                AdminBankStatePayload.TYPE,
                AdminBankStatePayload.STREAM_CODEC,
                AdminBankStatePayload::handleOnClient);

        registrar.playToServer(
                AdminBankActionPayload.TYPE,
                AdminBankActionPayload.STREAM_CODEC,
                AdminBankActionPayload::handleOnServer);

        registrar.playToServer(
                BankUpgradePayload.TYPE,
                BankUpgradePayload.STREAM_CODEC,
                BankUpgradePayload::handleOnServer);

        registrar.playToServer(
                ExchangeConvertPayload.TYPE,
                ExchangeConvertPayload.STREAM_CODEC,
                ExchangeConvertPayload::handleOnServer);

        registrar.playToServer(
                AdminShopActionPayload.TYPE,
                AdminShopActionPayload.STREAM_CODEC,
                AdminShopActionPayload::handleOnServer);

        registrar.playToServer(
                AdminExchangeActionPayload.TYPE,
                AdminExchangeActionPayload.STREAM_CODEC,
                AdminExchangeActionPayload::handleOnServer);

        registrar.playToServer(
                AdminExchangeBatchPayload.TYPE,
                AdminExchangeBatchPayload.STREAM_CODEC,
                AdminExchangeBatchPayload::handleOnServer);
    }
}
