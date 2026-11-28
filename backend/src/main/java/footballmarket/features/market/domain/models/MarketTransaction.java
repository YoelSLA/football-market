package footballmarket.features.market.domain.models;

import footballmarket.features.auth.domain.User;
import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.market.domain.exceptions.InvalidBuybackTransactionException;
import footballmarket.features.market.domain.records.PartyBalanceSnapshot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Registro financiero de una compra confirmada.
 *
 * <p>Es append-only desde la aplicación: solo existe para compras confirmadas y no expone
 * operaciones de modificación. Conserva los estados de créditos y tenencias anteriores y
 * posteriores de ambas partes, además del precio aplicado y su procedencia, de modo que la
 * operación pueda reconstruirse sin recalcular nada.
 */
@Entity
@Table(name = "market_transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MarketTransaction {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "buyer_id", nullable = false)
  private User buyer;

  @ManyToOne(optional = false)
  @JoinColumn(name = "seller_id", nullable = false)
  private User seller;

  @ManyToOne(optional = false)
  @JoinColumn(name = "player_id", nullable = false)
  private Player player;

  @ManyToOne
  @JoinColumn(name = "listing_id")
  private TokenListing listing;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "unit_price", nullable = false)
  private long unitPrice;

  @Column(name = "total_amount", nullable = false)
  private long totalAmount;

  @Column(name = "quote_price")
  private Long quotePrice;

  @Column(name = "discount_percentage")
  private Short discountPercentage;

  @Column(name = "buyer_credits_before", nullable = false)
  private long buyerCreditsBefore;

  @Column(name = "buyer_credits_after", nullable = false)
  private long buyerCreditsAfter;

  @Column(name = "seller_credits_before", nullable = false)
  private long sellerCreditsBefore;

  @Column(name = "seller_credits_after", nullable = false)
  private long sellerCreditsAfter;

  @Column(name = "buyer_tokens_before", nullable = false)
  private int buyerTokensBefore;

  @Column(name = "buyer_tokens_after", nullable = false)
  private int buyerTokensAfter;

  @Column(name = "seller_tokens_before", nullable = false)
  private int sellerTokensBefore;

  @Column(name = "seller_tokens_after", nullable = false)
  private int sellerTokensAfter;

  @Column(name = "quote_calculated_at", nullable = false)
  private OffsetDateTime quoteCalculatedAt;

  @Column(name = "quote_strategy_version")
  private String quoteStrategyVersion;

  @Column(name = "executed_at", nullable = false)
  private OffsetDateTime executedAt;

  private MarketTransaction(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long unitPrice,
      long totalAmount,
      Long quotePrice,
      Short discountPercentage,
      long buyerCreditsBefore,
      long buyerCreditsAfter,
      long sellerCreditsBefore,
      long sellerCreditsAfter,
      int buyerTokensBefore,
      int buyerTokensAfter,
      int sellerTokensBefore,
      int sellerTokensAfter,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt) {
    this.buyer = buyer;
    this.seller = seller;
    this.player = player;
    this.quantity = quantity;
    this.unitPrice = unitPrice;
    this.totalAmount = totalAmount;
    this.quotePrice = quotePrice;
    this.discountPercentage = discountPercentage;
    this.buyerCreditsBefore = buyerCreditsBefore;
    this.buyerCreditsAfter = buyerCreditsAfter;
    this.sellerCreditsBefore = sellerCreditsBefore;
    this.sellerCreditsAfter = sellerCreditsAfter;
    this.buyerTokensBefore = buyerTokensBefore;
    this.buyerTokensAfter = buyerTokensAfter;
    this.sellerTokensBefore = sellerTokensBefore;
    this.sellerTokensAfter = sellerTokensAfter;
    this.quoteCalculatedAt = quoteCalculatedAt;
    this.quoteStrategyVersion = quoteStrategyVersion;
    this.executedAt = executedAt;
  }

  /**
   * Registra una compra confirmada con los estados observados bajo bloqueo.
   *
   * @param buyer comprador autenticado
   * @param seller superusuario vendedor
   * @param player jugador comprado
   * @param quantity cantidad transferida
   * @param unitPrice precio por token en centésimas
   * @param totalAmount importe total en centésimas
   * @param buyerCreditsBefore saldo del comprador antes de la transferencia
   * @param buyerCreditsAfter saldo del comprador después de la transferencia
   * @param sellerCreditsBefore saldo del vendedor antes de la transferencia
   * @param sellerCreditsAfter saldo del vendedor después de la transferencia
   * @param buyerTokensBefore tenencia del comprador antes de la transferencia
   * @param buyerTokensAfter tenencia del comprador después de la transferencia
   * @param sellerTokensBefore tenencia del vendedor antes de la transferencia
   * @param sellerTokensAfter tenencia del vendedor después de la transferencia
   * @param quoteCalculatedAt instante de cálculo de la cotización aplicada
   * @param quoteStrategyVersion estrategia que produjo la cotización, o {@code null} si la fuente
   *     no la proporcionó
   * @param executedAt instante de confirmación de la operación
   * @return registro financiero de la operación
   */
  public static MarketTransaction record(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long unitPrice,
      long totalAmount,
      long buyerCreditsBefore,
      long buyerCreditsAfter,
      long sellerCreditsBefore,
      long sellerCreditsAfter,
      int buyerTokensBefore,
      int buyerTokensAfter,
      int sellerTokensBefore,
      int sellerTokensAfter,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt) {
    return new MarketTransaction(
        buyer,
        seller,
        player,
        quantity,
        unitPrice,
        totalAmount,
        null,
        null,
        buyerCreditsBefore,
        buyerCreditsAfter,
        sellerCreditsBefore,
        sellerCreditsAfter,
        buyerTokensBefore,
        buyerTokensAfter,
        sellerTokensBefore,
        sellerTokensAfter,
        quoteCalculatedAt,
        quoteStrategyVersion,
        executedAt);
  }

  /** Registra una compra confirmada utilizando fotografías de balance encapsuladas. */
  public static MarketTransaction record(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long unitPrice,
      long totalAmount,
      PartyBalanceSnapshot buyerBalance,
      PartyBalanceSnapshot sellerBalance,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt) {
    return record(
        buyer,
        seller,
        player,
        quantity,
        unitPrice,
        totalAmount,
        buyerBalance.creditsBefore(),
        buyerBalance.creditsAfter(),
        sellerBalance.creditsBefore(),
        sellerBalance.creditsAfter(),
        buyerBalance.tokensBefore(),
        buyerBalance.tokensAfter(),
        sellerBalance.tokensBefore(),
        sellerBalance.tokensAfter(),
        quoteCalculatedAt,
        quoteStrategyVersion,
        executedAt);
  }

  /**
   * Registra una venta oficial confirmada conservando la cotización de referencia y la comisión
   * aplicados, además del precio neto y del importe transferido.
   *
   * <p>La cotización y la comisión son obligatorias para esta modalidad: sin ellos el registro no
   * permitiría reconstruir las condiciones económicas de la operación. El importe debe ser
   * exactamente la cantidad por el precio neto.
   *
   * @param buyer superusuario comprador
   * @param seller usuario vendedor
   * @param player jugador vendido
   * @param quantity cantidad transferida
   * @param quotePrice cotización de referencia en centésimas
   * @param discountPercentage comisión aplicada entre 10 y 99
   * @param unitPrice precio neto por token en centésimas
   * @param totalAmount importe total en centésimas
   * @param buyerCreditsBefore saldo del comprador antes de la transferencia
   * @param buyerCreditsAfter saldo del comprador después de la transferencia
   * @param sellerCreditsBefore saldo del vendedor antes de la transferencia
   * @param sellerCreditsAfter saldo del vendedor después de la transferencia
   * @param buyerTokensBefore tenencia del comprador antes de la transferencia
   * @param buyerTokensAfter tenencia del comprador después de la transferencia
   * @param sellerTokensBefore tenencia del vendedor antes de la transferencia
   * @param sellerTokensAfter tenencia del vendedor después de la transferencia
   * @param quoteCalculatedAt instante de cálculo de la cotización aplicada
   * @param quoteStrategyVersion estrategia que produjo la cotización
   * @param executedAt instante de confirmación de la operación
   * @return registro financiero de la venta oficial
   * @throws InvalidBuybackTransactionException si alguna condición de la auditoría no se cumple
   */
  public static MarketTransaction recordBuyback(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long quotePrice,
      int discountPercentage,
      long unitPrice,
      long totalAmount,
      long buyerCreditsBefore,
      long buyerCreditsAfter,
      long sellerCreditsBefore,
      long sellerCreditsAfter,
      int buyerTokensBefore,
      int buyerTokensAfter,
      int sellerTokensBefore,
      int sellerTokensAfter,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt) {
    requireBuybackInvariants(quantity, quotePrice, discountPercentage, unitPrice, totalAmount);
    return new MarketTransaction(
        buyer,
        seller,
        player,
        quantity,
        unitPrice,
        totalAmount,
        quotePrice,
        (short) discountPercentage,
        buyerCreditsBefore,
        buyerCreditsAfter,
        sellerCreditsBefore,
        sellerCreditsAfter,
        buyerTokensBefore,
        buyerTokensAfter,
        sellerTokensBefore,
        sellerTokensAfter,
        quoteCalculatedAt,
        quoteStrategyVersion,
        executedAt);
  }

  /** Registra una venta oficial utilizando fotografías de balance encapsuladas. */
  public static MarketTransaction recordBuyback(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long quotePrice,
      int discountPercentage,
      long unitPrice,
      long totalAmount,
      PartyBalanceSnapshot buyerBalance,
      PartyBalanceSnapshot sellerBalance,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt) {
    return recordBuyback(
        buyer,
        seller,
        player,
        quantity,
        quotePrice,
        discountPercentage,
        unitPrice,
        totalAmount,
        buyerBalance.creditsBefore(),
        buyerBalance.creditsAfter(),
        sellerBalance.creditsBefore(),
        sellerBalance.creditsAfter(),
        buyerBalance.tokensBefore(),
        buyerBalance.tokensAfter(),
        sellerBalance.tokensBefore(),
        sellerBalance.tokensAfter(),
        quoteCalculatedAt,
        quoteStrategyVersion,
        executedAt);
  }

  private static void requireBuybackInvariants(
      int quantity, long quotePrice, int discountPercentage, long unitPrice, long totalAmount) {
    if (quantity < 1) {
      throw new InvalidBuybackTransactionException(
          "La cantidad de una venta oficial debe ser positiva.");
    }
    if (quotePrice < 1) {
      throw new InvalidBuybackTransactionException(
          "La cotización de una venta oficial debe ser positiva.");
    }
    if (discountPercentage < 10 || discountPercentage > 99) {
      throw new InvalidBuybackTransactionException(
          "La comisión de una venta oficial debe estar entre 10 y 99.");
    }
    if (unitPrice < 1) {
      throw new InvalidBuybackTransactionException(
          "El precio neto de una venta oficial debe ser positivo.");
    }
    long expected;
    try {
      expected = Math.multiplyExact((long) quantity, unitPrice);
    } catch (ArithmeticException overflow) {
      throw new InvalidBuybackTransactionException(
          "El importe de la venta oficial excede el rango representable.");
    }
    if (totalAmount != expected) {
      throw new InvalidBuybackTransactionException(
          "El importe debe ser exactamente la cantidad por el precio neto.");
    }
  }

  /** Registra una liquidación secundaria conservando la fábrica original de compra directa. */
  public static MarketTransaction record(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long unitPrice,
      long totalAmount,
      PartyBalanceSnapshot buyerBalance,
      PartyBalanceSnapshot sellerBalance,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt,
      TokenListing listing) {
    MarketTransaction transaction =
        record(
            buyer,
            seller,
            player,
            quantity,
            unitPrice,
            totalAmount,
            buyerBalance,
            sellerBalance,
            quoteCalculatedAt,
            quoteStrategyVersion,
            executedAt);
    transaction.listing = listing;
    return transaction;
  }

  /** Registra una liquidación secundaria conservando la fábrica original de compra directa. */
  public static MarketTransaction record(
      User buyer,
      User seller,
      Player player,
      int quantity,
      long unitPrice,
      long totalAmount,
      long buyerCreditsBefore,
      long buyerCreditsAfter,
      long sellerCreditsBefore,
      long sellerCreditsAfter,
      int buyerTokensBefore,
      int buyerTokensAfter,
      int sellerTokensBefore,
      int sellerTokensAfter,
      OffsetDateTime quoteCalculatedAt,
      String quoteStrategyVersion,
      OffsetDateTime executedAt,
      TokenListing listing) {
    MarketTransaction transaction =
        record(
            buyer,
            seller,
            player,
            quantity,
            unitPrice,
            totalAmount,
            buyerCreditsBefore,
            buyerCreditsAfter,
            sellerCreditsBefore,
            sellerCreditsAfter,
            buyerTokensBefore,
            buyerTokensAfter,
            sellerTokensBefore,
            sellerTokensAfter,
            quoteCalculatedAt,
            quoteStrategyVersion,
            executedAt);
    transaction.listing = listing;
    return transaction;
  }
}
