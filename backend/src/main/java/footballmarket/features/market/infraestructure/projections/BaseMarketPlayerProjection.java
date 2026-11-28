package footballmarket.features.market.infraestructure.projections;

/**
 * Base común de proyecciones SQL para jugadores con datos de equipo y liga en el catálogo del
 * mercado.
 */
public interface BaseMarketPlayerProjection {

  Long getId();

  String getName();

  String getPosition();

  String getNationality();

  Long getTeamId();

  String getTeamName();

  String getTeamBadgeUrl();

  Long getLeagueId();

  String getLeagueName();

  String getImageUrl();
}
