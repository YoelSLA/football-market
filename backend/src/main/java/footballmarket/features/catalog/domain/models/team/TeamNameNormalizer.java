package footballmarket.features.catalog.domain.models.team;

import footballmarket.common.util.TextNormalizer;

/** Normalización estricta de nombres de equipos, sin aliases, sufijos ni matching aproximado. */
public final class TeamNameNormalizer {

  private TeamNameNormalizer() {}

  /**
   * Produce la clave de comparación estricta; la ausencia no representa una identidad.
   *
   * @param name nombre observado, o {@code null}
   * @return nombre sin diacríticos, en mayúsculas y con espacios normalizados; vacío si ausente
   */
  public static String normalize(String name) {
    return TextNormalizer.normalizeUpper(name);
  }
}
