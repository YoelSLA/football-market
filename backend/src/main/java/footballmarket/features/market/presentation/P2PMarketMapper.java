package footballmarket.features.market.presentation;

import footballmarket.features.market.application.P2PMarketQuery;
import footballmarket.features.market.domain.records.P2PMarketCatalog;
import footballmarket.features.market.domain.records.P2PMarketPlayer;
import footballmarket.features.market.presentation.dtos.request.P2PMarketQueryRequestDTO;
import footballmarket.features.market.presentation.dtos.response.P2PMarketPageResponseDTO;
import footballmarket.features.market.presentation.dtos.response.P2PMarketPlayerResponseDTO;
import footballmarket.features.market.presentation.dtos.response.P2PMarketPriceRangeResponseDTO;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;

/**
 * Mapper estático para la transformación entre representaciones de presentación y dominio del
 * catálogo del Mercado P2P.
 */
public final class P2PMarketMapper {

  private static final Set<String> ALLOWED_SORT_PROPERTIES =
      Set.of("id", "name", "price", "quantity");
  private static final Set<String> ALLOWED_SORT_DIRECTIONS = Set.of("asc", "desc");

  private P2PMarketMapper() {}

  /**
   * Transforma y valida los criterios de consulta HTTP hacia el value object de dominio {@link
   * P2PMarketQuery}.
   *
   * @param requestDTO DTO con parámetros de consulta
   * @param rawSortValues valores crudos del parámetro sort para detectar múltiples ocurrencias
   * @return consulta normalizada para la capa de aplicación
   */
  public static P2PMarketQuery toQuery(
      P2PMarketQueryRequestDTO requestDTO, String[] rawSortValues) {
    MarketQueryValidationHelper.validateSingleSortParameter(rawSortValues);
    int page = MarketQueryValidationHelper.resolvePage(requestDTO.page());
    int size = MarketQueryValidationHelper.resolveSize(requestDTO.size(), 8);
    MarketQueryValidationHelper.validatePriceRange(requestDTO.minPrice(), requestDTO.maxPrice());

    MarketQueryValidationHelper.SortCriteria sortCriteria =
        MarketQueryValidationHelper.resolveSort(
            requestDTO.sort(), "price", "asc", ALLOWED_SORT_PROPERTIES, ALLOWED_SORT_DIRECTIONS);

    return new P2PMarketQuery(
        page,
        size,
        sortCriteria.property(),
        sortCriteria.direction(),
        MarketQueryValidationHelper.trimToNull(requestDTO.search()),
        requestDTO.leagueId(),
        requestDTO.teamId(),
        requestDTO.position(),
        requestDTO.minPrice(),
        requestDTO.maxPrice());
  }

  /**
   * Transforma el catálogo de dominio al DTO de respuesta paginado {@link
   * P2PMarketPageResponseDTO}.
   */
  public static P2PMarketPageResponseDTO toResponse(P2PMarketCatalog catalog) {
    Page<P2PMarketPlayer> page = catalog.players();
    List<P2PMarketPlayerResponseDTO> content =
        page.getContent().stream().map(P2PMarketMapper::toResponse).toList();
    return new P2PMarketPageResponseDTO(
        content,
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages(),
        new P2PMarketPriceRangeResponseDTO(catalog.priceRange().min(), catalog.priceRange().max()));
  }

  /** Transforma un jugador de dominio al DTO de respuesta {@link P2PMarketPlayerResponseDTO}. */
  public static P2PMarketPlayerResponseDTO toResponse(P2PMarketPlayer player) {
    return new P2PMarketPlayerResponseDTO(
        player.id(),
        player.name(),
        player.position(),
        player.nationality(),
        player.teamId(),
        player.teamName(),
        player.teamBadgeUrl(),
        player.leagueId(),
        player.leagueName(),
        player.imageUrl(),
        player.listingCount(),
        player.availableQuantity(),
        player.minimumUnitPrice());
  }
}
