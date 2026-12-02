package footballmarket.features.quote.domain.models;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import footballmarket.features.catalog.domain.models.league.League;
import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.catalog.domain.models.team.Team;
import footballmarket.features.quote.domain.enums.QuoteExecutionOrigin;
import footballmarket.features.quote.domain.enums.QuoteOrigin;
import footballmarket.features.quote.domain.enums.QuoteRecalculationType;
import footballmarket.features.quote.domain.exceptions.InvalidQuoteException;
import footballmarket.features.valuation.domain.enums.ValuationStrategy;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class PlayerQuoteTest {
  private static final LocalDate EFFECTIVE_DATE = LocalDate.of(2026, 11, 23);
  private static final Instant CALCULATED_AT = Instant.parse("2026-11-23T10:00:00Z");

  @Nested
  @DisplayName("Auditoría histórica de cotizaciones")
  class HistoricalAudit {
    @Test
    @DisplayName("Conserva campos de auditoría nulos en una cotización histórica")
    void preservesNullMarketAuditForHistoricalQuote() {
      PlayerQuote quote =
          new PlayerQuote(
              player(),
              EFFECTIVE_DATE,
              105L,
              100L,
              new BigDecimal("1.050000"),
              new BigDecimal("0.600000"),
              ValuationStrategy.POSITIONAL_PERFORMANCE,
              "v1",
              EFFECTIVE_DATE.minusDays(1),
              QuoteOrigin.RECOMPUTED,
              CALCULATED_AT,
              execution());

      assertThat(quote.getSportMultiplier()).isNull();
      assertThat(quote.getMarketDemandFactor()).isNull();
      assertThat(quote.getMarketMultiplier()).isNull();
      assertThat(quote.getMarketNetDemandTokens()).isNull();
    }
  }

  @Nested
  @DisplayName("Trazabilidad de cotizaciones de mercado")
  class MarketAudit {
    @Test
    @DisplayName("Conserva los componentes de una cotización exclusiva de mercado")
    void createsMarketDemandQuoteWithAuditComponents() {
      PlayerQuote quote =
          new PlayerQuote(
              player(),
              EFFECTIVE_DATE,
              105L,
              100L,
              new BigDecimal("1.050000"),
              null,
              null,
              null,
              null,
              QuoteOrigin.MARKET_DEMAND,
              CALCULATED_AT,
              marketExecution(),
              null,
              new BigDecimal("0.050000"),
              new BigDecimal("1.050000"),
              10L);

      assertThat(quote.getOrigin()).isEqualTo(QuoteOrigin.MARKET_DEMAND);
      assertThat(quote.getScore()).isNull();
      assertThat(quote.getStrategyName()).isNull();
      assertThat(quote.getSportMultiplier()).isNull();
      assertThat(quote.getMarketDemandFactor()).isEqualByComparingTo("0.050000");
      assertThat(quote.getMarketMultiplier()).isEqualByComparingTo("1.050000");
      assertThat(quote.getMarketNetDemandTokens()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Rechaza cotización de mercado con datos deportivos")
    void rejectsMarketDemandQuoteWithSportData() {
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      105L,
                      100L,
                      new BigDecimal("1.050000"),
                      new BigDecimal("0.600000"),
                      ValuationStrategy.POSITIONAL_PERFORMANCE,
                      "v1",
                      EFFECTIVE_DATE.minusDays(1),
                      QuoteOrigin.MARKET_DEMAND,
                      CALCULATED_AT,
                      marketExecution(),
                      null,
                      new BigDecimal("0.050000"),
                      new BigDecimal("1.050000"),
                      10L))
          .isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    @DisplayName("Rechaza auditoría parcial en una cotización recalculada")
    void rejectsPartialMarketAudit() {
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      105L,
                      100L,
                      new BigDecimal("1.050000"),
                      new BigDecimal("0.600000"),
                      ValuationStrategy.POSITIONAL_PERFORMANCE,
                      "v1",
                      EFFECTIVE_DATE.minusDays(1),
                      QuoteOrigin.RECOMPUTED,
                      CALCULATED_AT,
                      execution(),
                      new BigDecimal("1.050000"),
                      null,
                      null,
                      null))
          .isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    @DisplayName("Valida invariantes de cotización INITIAL y CARRIED_FORWARD")
    void validatesInitialAndCarriedForwardInvariants() {
      // INITIAL válido
      PlayerQuote initial =
          new PlayerQuote(
              player(),
              EFFECTIVE_DATE,
              100L,
              null,
              BigDecimal.ONE,
              null,
              null,
              null,
              null,
              QuoteOrigin.INITIAL,
              CALCULATED_AT);
      assertThat(initial.getOrigin()).isEqualTo(QuoteOrigin.INITIAL);
      assertThat(initial.getPrice()).isEqualTo(100L);

      // INITIAL con precio anterior es rechazado
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      100L,
                      90L,
                      BigDecimal.ONE,
                      null,
                      null,
                      null,
                      null,
                      QuoteOrigin.INITIAL,
                      CALCULATED_AT,
                      null))
          .isInstanceOf(InvalidQuoteException.class);

      // Cotización no inicial sin precio anterior es rechazada
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      100L,
                      null,
                      BigDecimal.ONE,
                      null,
                      null,
                      null,
                      null,
                      QuoteOrigin.CARRIED_FORWARD,
                      CALCULATED_AT,
                      execution()))
          .isInstanceOf(InvalidQuoteException.class);

      // CARRIED_FORWARD con multiplicador distinto de 1 es rechazado
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      105L,
                      100L,
                      new BigDecimal("1.05"),
                      null,
                      null,
                      null,
                      null,
                      QuoteOrigin.CARRIED_FORWARD,
                      CALCULATED_AT,
                      execution()))
          .isInstanceOf(InvalidQuoteException.class);

      // CARRIED_FORWARD válido
      PlayerQuote carried =
          new PlayerQuote(
              player(),
              EFFECTIVE_DATE,
              100L,
              100L,
              BigDecimal.ONE,
              null,
              null,
              null,
              null,
              QuoteOrigin.CARRIED_FORWARD,
              CALCULATED_AT,
              execution());
      assertThat(carried.getOrigin()).isEqualTo(QuoteOrigin.CARRIED_FORWARD);
    }

    @Test
    @DisplayName("Valida límites y coherencia de factores de demanda en MARKET_DEMAND y RECOMPUTED")
    void validatesMarketDemandFactorBounds() {
      // Demanda fuera de rango (|factor| > 0.50)
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      160L,
                      100L,
                      new BigDecimal("1.600000"),
                      null,
                      null,
                      null,
                      null,
                      QuoteOrigin.MARKET_DEMAND,
                      CALCULATED_AT,
                      marketExecution(),
                      null,
                      new BigDecimal("0.550000"),
                      new BigDecimal("1.550000"),
                      10L))
          .isInstanceOf(InvalidQuoteException.class);

      // Multiplicador no coincide con 1 + factor
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      105L,
                      100L,
                      new BigDecimal("1.050000"),
                      null,
                      null,
                      null,
                      null,
                      QuoteOrigin.MARKET_DEMAND,
                      CALCULATED_AT,
                      marketExecution(),
                      null,
                      new BigDecimal("0.050000"),
                      new BigDecimal("1.100000"),
                      10L))
          .isInstanceOf(InvalidQuoteException.class);

      // RECOMPUTED sin score o sin estrategia es rechazado
      assertThatThrownBy(
              () ->
                  new PlayerQuote(
                      player(),
                      EFFECTIVE_DATE,
                      105L,
                      100L,
                      new BigDecimal("1.050000"),
                      null,
                      null,
                      "v1",
                      EFFECTIVE_DATE.minusDays(1),
                      QuoteOrigin.RECOMPUTED,
                      CALCULATED_AT,
                      execution()))
          .isInstanceOf(InvalidQuoteException.class);

      // Reemplazo en caliente de cálculo
      PlayerQuote initial =
          new PlayerQuote(
              player(),
              EFFECTIVE_DATE,
              100L,
              null,
              BigDecimal.ONE,
              null,
              null,
              null,
              null,
              QuoteOrigin.INITIAL,
              CALCULATED_AT);
      PlayerQuote newCalc =
          new PlayerQuote(
              player(),
              EFFECTIVE_DATE,
              105L,
              100L,
              new BigDecimal("1.050000"),
              new BigDecimal("0.600000"),
              ValuationStrategy.POSITIONAL_PERFORMANCE,
              "v1",
              EFFECTIVE_DATE.minusDays(1),
              QuoteOrigin.RECOMPUTED,
              CALCULATED_AT,
              execution());
      initial.replaceCalculation(newCalc);
      assertThat(initial.getPrice()).isEqualTo(105L);
      assertThat(initial.getOrigin()).isEqualTo(QuoteOrigin.RECOMPUTED);
    }
  }

  private Player player() {
    Player p = new Player("Jugador", new Team("Equipo", new League("Liga"), true), "Forward");
    org.springframework.test.util.ReflectionTestUtils.setField(p, "id", 1L);
    return p;
  }

  private QuoteExecution execution() {
    return new QuoteExecution(
        EFFECTIVE_DATE,
        QuoteExecutionOrigin.MANUAL,
        ValuationStrategy.POSITIONAL_PERFORMANCE,
        "v1",
        new BigDecimal("0.50"),
        new BigDecimal("0.10"),
        1L,
        0,
        0,
        0,
        0,
        0,
        CALCULATED_AT,
        null);
  }

  private QuoteExecution marketExecution() {
    return new QuoteExecution(
        EFFECTIVE_DATE,
        QuoteExecutionOrigin.MANUAL,
        null,
        null,
        null,
        new BigDecimal("0.10"),
        1L,
        0,
        0,
        0,
        0,
        0,
        CALCULATED_AT,
        null,
        QuoteRecalculationType.MARKET_DEMAND_ONLY,
        Duration.ofHours(24));
  }
}
