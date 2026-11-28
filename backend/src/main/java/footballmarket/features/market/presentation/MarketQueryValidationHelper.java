package footballmarket.features.market.presentation;

import footballmarket.features.market.application.exceptions.InvalidPageSizeException;
import footballmarket.features.market.application.exceptions.InvalidPaginationException;
import footballmarket.features.market.application.exceptions.InvalidPriceRangeException;
import footballmarket.features.market.application.exceptions.InvalidSortParameterException;
import java.util.Locale;
import java.util.Set;

/** Validador y normalizador de parámetros de consulta HTTP para los catálogos del mercado. */
final class MarketQueryValidationHelper {

  private MarketQueryValidationHelper() {}

  static void validateSingleSortParameter(String[] rawSortValues) {
    if (rawSortValues != null && rawSortValues.length > 1) {
      throw new InvalidSortParameterException(
          "Solo se admite un único criterio principal de ordenamiento");
    }
  }

  static int resolvePage(Integer page) {
    int resolved = page == null ? 0 : page;
    if (resolved < 0) {
      throw new InvalidPaginationException();
    }
    return resolved;
  }

  static int resolveSize(Integer size, int defaultSize) {
    int resolved = size == null ? defaultSize : size;
    if (resolved < 1 || resolved > 100) {
      throw new InvalidPageSizeException();
    }
    return resolved;
  }

  static void validatePriceRange(Long minPrice, Long maxPrice) {
    if (minPrice != null && minPrice < 0) {
      throw new InvalidPriceRangeException("El precio mínimo no puede ser negativo");
    }
    if (maxPrice != null && maxPrice < 0) {
      throw new InvalidPriceRangeException("El precio máximo no puede ser negativo");
    }
    if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
      throw new InvalidPriceRangeException(
          "El precio mínimo no puede ser mayor que el precio máximo");
    }
  }

  record SortCriteria(String property, String direction) {}

  static SortCriteria resolveSort(
      String rawSort,
      String defaultProperty,
      String defaultDirection,
      Set<String> allowedProperties,
      Set<String> allowedDirections) {
    if (rawSort == null || rawSort.isBlank()) {
      return new SortCriteria(defaultProperty, defaultDirection);
    }
    String trimmedSort = rawSort.trim();
    String[] parts = trimmedSort.split(",");
    if (parts.length != 2) {
      throw new InvalidSortParameterException(
          "El parámetro sort debe tener el formato 'propiedad,direccion'");
    }
    String property = parts[0].trim().toLowerCase(Locale.ROOT);
    String direction = parts[1].trim().toLowerCase(Locale.ROOT);

    if (!allowedProperties.contains(property) || !allowedDirections.contains(direction)) {
      throw new InvalidSortParameterException(
          "Criterio o dirección de ordenamiento no permitida: " + trimmedSort);
    }
    return new SortCriteria(property, direction);
  }

  static String trimToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
