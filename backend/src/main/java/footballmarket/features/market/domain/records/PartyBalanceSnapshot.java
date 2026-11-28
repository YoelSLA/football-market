package footballmarket.features.market.domain.records;

/**
 * Fotografía de balance de créditos y tokens de una parte involucrada en una liquidación
 * financiera.
 *
 * <p>Conserva los estados de créditos y tokens antes y después de la operación para garantizar la
 * trazabilidad y auditoría completa de la transacción.
 */
public record PartyBalanceSnapshot(
    long creditsBefore, long creditsAfter, int tokensBefore, int tokensAfter) {

  /**
   * Crea una fotografía de balance a partir de los valores previos y posteriores.
   *
   * @param creditsBefore créditos disponibles previos
   * @param creditsAfter créditos disponibles posteriores
   * @param tokensBefore cantidad de tokens previa
   * @param tokensAfter cantidad de tokens posterior
   * @return instancia de fotografía de balance
   */
  public static PartyBalanceSnapshot of(
      long creditsBefore, long creditsAfter, int tokensBefore, int tokensAfter) {
    return new PartyBalanceSnapshot(creditsBefore, creditsAfter, tokensBefore, tokensAfter);
  }
}
