package footballmarket.common.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Utilidades transversales para la normalización canónica de texto, diacríticos y nombres. */
public final class TextNormalizer {

  private static final Pattern DIACRITIC_MARKS = Pattern.compile("\\p{M}+");
  private static final Pattern SPACES = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

  private TextNormalizer() {}

  /**
   * Elimina marcas diacríticas y acentos mediante descomposición Unicode NFD.
   *
   * @param text texto original
   * @return texto sin acentos ni diacríticos, o cadena vacía si es nulo
   */
  public static String stripDiacritics(String text) {
    if (text == null) {
      return "";
    }
    return DIACRITIC_MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
  }

  /**
   * Normaliza un texto eliminando diacríticos, colapsando espacios y convirtiendo a mayúsculas.
   *
   * @param text texto original
   * @return texto normalizado en mayúsculas sin diacríticos
   */
  public static String normalizeUpper(String text) {
    if (text == null) {
      return "";
    }
    String stripped = stripDiacritics(text);
    return SPACES.matcher(stripped).replaceAll(" ").strip().toUpperCase(Locale.ROOT);
  }
}
