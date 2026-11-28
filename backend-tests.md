# Inventario y Catálogo de Tests del Backend

Documento generado con el conteo exhaustivo, la comparativa entre **métodos declarados en código** vs. **tests ejecutados en runtime (JUnit/Gradle)** y las rutas completas desde el directorio `backend`.

## Resumen Ejecutivo y Comparativa de Métricas

- **Tests ejecutados reportados por JUnit / Gradle (`./gradlew test`):** **`1804` tests**
- **Métodos / reglas de test declarados físicamente en código Java:** **`1355` métodos**
  - Métodos `@Test` estándar: `1.210`
  - Métodos `@ParameterizedTest`: `132` (que generan `581` ejecuciones dinámicas)
  - Reglas `@ArchTest` de arquitectura: `13`
- **Archivos / clases de test ejecutables (`*Test.java`):** **`187` archivos**
- **Clases auxiliares de soporte / fixtures / test data:** **`22` archivos**
- **Total general de archivos Java en `src/test/java`:** **`209` archivos**

> [!NOTE]
> **¿Por qué JUnit reporta 1804 tests en lugar de 1355?**
> En JUnit 5, cada método anotado con `@ParameterizedTest` se ejecuta una vez por cada argumento o fila del dataset provisto (`@CsvSource`, `@ValueSource`, `@MethodSource`, `@EnumSource`).
> En el backend existen **133 métodos parametrizados** que se expanden a **581 ejecuciones**, sumando **+449 tests dinámicos adicionales** a los 1.210 tests estándar y 13 reglas de arquitectura, alcanzando exactamente los **1804 tests** completados en el reporte de ejecución.

### Distribución por Módulo: Métodos Declarados vs. Tests Ejecutados

| Área Funcional | Archivos de Test | Métodos en Código | Tests Ejecutados (JUnit) | Invocaciones Parametrizadas |
| :--- | :---: | :---: | :---: | :---: |
| `architecture` | 4 | 13 | **13** | — |
| `common/config` | 4 | 5 | **5** | — |
| `common/persistence` | 2 | 6 | **6** | — |
| `common/presentation` | 2 | 5 | **5** | — |
| `features/auth` | 5 | 62 | **96** | +34 (en 9 @Param) |
| `features/businessmetrics` | 2 | 8 | **8** | — |
| `features/catalog` | 24 | 161 | **255** | +94 (en 28 @Param) |
| `features/dashboard` | 4 | 23 | **46** | +23 (en 4 @Param) |
| `features/identity` | 8 | 68 | **97** | +29 (en 6 @Param) |
| `features/images` | 8 | 74 | **74** | — |
| `features/market` | 38 | 338 | **436** | +98 (en 37 @Param) |
| `features/monitoring` | 2 | 6 | **6** | — |
| `features/portfolio` | 10 | 75 | **75** | — |
| `features/quote` | 20 | 146 | **158** | +12 (en 4 @Param) |
| `features/ranking` | 3 | 36 | **36** | — |
| `features/statistics` | 23 | 163 | **217** | +54 (en 17 @Param) |
| `features/valuation` | 12 | 26 | **30** | +4 (en 1 @Param) |
| `integrations/footballdata` | 3 | 36 | **92** | +56 (en 14 @Param) |
| `integrations/thesportsdb` | 2 | 21 | **24** | +3 (en 1 @Param) |
| `integrations/whoscored` | 9 | 68 | **104** | +36 (en 10 @Param) |
| `security` | 2 | 15 | **21** | +6 (en 2 @Param) |
| **TOTAL** | **187** | **1355** | **1804** | **+449** |

## Listado Completo de los 187 Archivos de Test

A continuación se lista cada uno de los archivos de test con su **ruta completa desde la carpeta `backend`** (`src/test/java/...`), clase, módulo, tag de Gradle y desglose de tests declarados vs. ejecutados:

| N° | Ruta desde `backend/` | Clase de Test | Módulo | Métodos Código | Tests Ejecutados | Tag |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| 1 | `src/test/java/footballmarket/architecture/ExceptionAndMapperRulesTest.java` | `ExceptionAndMapperRulesTest` | `architecture` | 2 | **2** | unit |
| 2 | `src/test/java/footballmarket/architecture/FeatureCyclesTest.java` | `FeatureCyclesTest` | `architecture` | 3 | **3** | unit |
| 3 | `src/test/java/footballmarket/architecture/LayerArchitectureTest.java` | `LayerArchitectureTest` | `architecture` | 4 | **4** | unit |
| 4 | `src/test/java/footballmarket/architecture/NamingAndAnnotationRulesTest.java` | `NamingAndAnnotationRulesTest` | `architecture` | 4 | **4** | unit |
| 5 | `src/test/java/footballmarket/common/config/BackendLoggingConfigurationTest.java` | `BackendLoggingConfigurationTest` | `common/config` | 1 | **1** | lightweight |
| 6 | `src/test/java/footballmarket/common/config/QueryCacheConfigurationTest.java` | `QueryCacheConfigurationTest` | `common/config` | 1 | **1** | lightweight |
| 7 | `src/test/java/footballmarket/common/config/QueryCacheInvalidationListenerTest.java` | `QueryCacheInvalidationListenerTest` | `common/config` | 2 | **2** | lightweight |
| 8 | `src/test/java/footballmarket/common/config/QueryCacheStartupTest.java` | `QueryCacheStartupTest` | `common/config` | 1 | **1** | lightweight |
| 9 | `src/test/java/footballmarket/common/persistence/FlywayMigrationPolicyTest.java` | `FlywayMigrationPolicyTest` | `common/persistence` | 4 | **4** | unit |
| 10 | `src/test/java/footballmarket/common/persistence/FlywaySchemaTest.java` | `FlywaySchemaTest` | `common/persistence` | 2 | **2** | integration |
| 11 | `src/test/java/footballmarket/common/presentation/GlobalExceptionHandlerTest.java` | `GlobalExceptionHandlerTest` | `common/presentation` | 2 | **2** | unit |
| 12 | `src/test/java/footballmarket/common/presentation/RequestAuditInterceptorTest.java` | `RequestAuditInterceptorTest` | `common/presentation` | 3 | **3** | lightweight |
| 13 | `src/test/java/footballmarket/features/auth/application/AuthenticationServiceTest.java` | `AuthenticationServiceTest` | `features/auth` | 19 | **22** | — |
| 14 | `src/test/java/footballmarket/features/auth/domain/UserTest.java` | `UserTest` | `features/auth` | 21 | **29** | — |
| 15 | `src/test/java/footballmarket/features/auth/e2e/AuthenticationJourneyE2ETest.java` | `AuthenticationJourneyE2ETest` | `features/auth` | 1 | **1** | — |
| 16 | `src/test/java/footballmarket/features/auth/presentation/AuthenticationControllerTest.java` | `AuthenticationControllerTest` | `features/auth` | 15 | **31** | — |
| 17 | `src/test/java/footballmarket/features/auth/security/UserRepositoryIdentityValidatorTest.java` | `UserRepositoryIdentityValidatorTest` | `features/auth` | 6 | **13** | — |
| 18 | `src/test/java/footballmarket/features/businessmetrics/application/BusinessMetricsServiceTest.java` | `BusinessMetricsServiceTest` | `features/businessmetrics` | 4 | **4** | integration |
| 19 | `src/test/java/footballmarket/features/businessmetrics/presentation/BusinessMetricsControllerTest.java` | `BusinessMetricsControllerTest` | `features/businessmetrics` | 4 | **4** | lightweight |
| 20 | `src/test/java/footballmarket/features/catalog/application/FootballDataPlayerServiceTest.java` | `FootballDataPlayerServiceTest` | `features/catalog` | 4 | **8** | — |
| 21 | `src/test/java/footballmarket/features/catalog/application/PlayerCatalogQueryServiceTest.java` | `PlayerCatalogQueryServiceTest` | `features/catalog` | 3 | **3** | integration |
| 22 | `src/test/java/footballmarket/features/catalog/application/PlayerCatalogServiceTest.java` | `PlayerCatalogServiceTest` | `features/catalog` | 21 | **25** | — |
| 23 | `src/test/java/footballmarket/features/catalog/application/PlayerSynchronizationOrchestratorTest.java` | `PlayerSynchronizationOrchestratorTest` | `features/catalog` | 5 | **5** | — |
| 24 | `src/test/java/footballmarket/features/catalog/application/TeamEnrichmentServiceTest.java` | `TeamEnrichmentServiceTest` | `features/catalog` | 4 | **5** | — |
| 25 | `src/test/java/footballmarket/features/catalog/application/TeamIdentityAndRetirementTest.java` | `TeamIdentityAndRetirementTest` | `features/catalog` | 6 | **6** | — |
| 26 | `src/test/java/footballmarket/features/catalog/domain/models/TeamLeagueTest.java` | `TeamLeagueTest` | `features/catalog` | 9 | **16** | — |
| 27 | `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerExternalReferenceTest.java` | `PlayerExternalReferenceTest` | `features/catalog` | 7 | **15** | — |
| 28 | `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerPresentationTest.java` | `PlayerPresentationTest` | `features/catalog` | 7 | **7** | — |
| 29 | `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerTeamAssociationTest.java` | `PlayerTeamAssociationTest` | `features/catalog` | 5 | **5** | — |
| 30 | `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerTest.java` | `PlayerTest` | `features/catalog` | 9 | **26** | — |
| 31 | `src/test/java/footballmarket/features/catalog/domain/models/team/TeamIdentityMatcherTest.java` | `TeamIdentityMatcherTest` | `features/catalog` | 5 | **5** | — |
| 32 | `src/test/java/footballmarket/features/catalog/domain/models/team/TeamNameNormalizerTest.java` | `TeamNameNormalizerTest` | `features/catalog` | 5 | **15** | — |
| 33 | `src/test/java/footballmarket/features/catalog/domain/models/team/TeamResolutionAttemptTest.java` | `TeamResolutionAttemptTest` | `features/catalog` | 3 | **3** | — |
| 34 | `src/test/java/footballmarket/features/catalog/domain/records/PlayerCandidateTest.java` | `PlayerCandidateTest` | `features/catalog` | 2 | **9** | — |
| 35 | `src/test/java/footballmarket/features/catalog/domain/records/PlayerCatalogStatisticsTest.java` | `PlayerCatalogStatisticsTest` | `features/catalog` | 2 | **2** | unit |
| 36 | `src/test/java/footballmarket/features/catalog/domain/records/PlayerSynchronizationResultTest.java` | `PlayerSynchronizationResultTest` | `features/catalog` | 4 | **13** | — |
| 37 | `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogPersistenceTest.java` | `PlayerCatalogPersistenceTest` | `features/catalog` | 11 | **13** | — |
| 38 | `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogQueryRepositoryTest.java` | `PlayerCatalogQueryRepositoryTest` | `features/catalog` | 8 | **8** | integration |
| 39 | `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogSearchMigrationTest.java` | `PlayerCatalogSearchMigrationTest` | `features/catalog` | 3 | **7** | integration |
| 40 | `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogStatisticsBatchTest.java` | `PlayerCatalogStatisticsBatchTest` | `features/catalog` | 2 | **4** | integration |
| 41 | `src/test/java/footballmarket/features/catalog/infraestructure/TeamProtectionPersistenceTest.java` | `TeamProtectionPersistenceTest` | `features/catalog` | 3 | **3** | — |
| 42 | `src/test/java/footballmarket/features/catalog/infraestructure/TeamResolutionAttemptPersistenceTest.java` | `TeamResolutionAttemptPersistenceTest` | `features/catalog` | 2 | **2** | — |
| 43 | `src/test/java/footballmarket/features/catalog/presentation/PlayerControllerTest.java` | `PlayerControllerTest` | `features/catalog` | 31 | **50** | — |
| 44 | `src/test/java/footballmarket/features/dashboard/application/DashboardOverviewServiceIntegrationTest.java` | `DashboardOverviewServiceIntegrationTest` | `features/dashboard` | 1 | **1** | unit |
| 45 | `src/test/java/footballmarket/features/dashboard/application/DashboardPerformanceServiceTest.java` | `DashboardPerformanceServiceTest` | `features/dashboard` | 5 | **6** | unit |
| 46 | `src/test/java/footballmarket/features/dashboard/presentation/DashboardControllerTest.java` | `DashboardControllerTest` | `features/dashboard` | 3 | **3** | lightweight |
| 47 | `src/test/java/footballmarket/features/dashboard/presentation/mappers/DashboardMapperTest.java` | `DashboardMapperTest` | `features/dashboard` | 14 | **36** | unit |
| 48 | `src/test/java/footballmarket/features/identity/application/PlayerIdentitySynchronizationServiceTest.java` | `PlayerIdentitySynchronizationServiceTest` | `features/identity` | 16 | **16** | integration |
| 49 | `src/test/java/footballmarket/features/identity/domain/models/PendingReviewCaseTest.java` | `PendingReviewCaseTest` | `features/identity` | 3 | **3** | — |
| 50 | `src/test/java/footballmarket/features/identity/domain/models/PlayerIdentityMatcherTest.java` | `PlayerIdentityMatcherTest` | `features/identity` | 16 | **16** | — |
| 51 | `src/test/java/footballmarket/features/identity/domain/models/WhoScoredIdentityMatcherTest.java` | `WhoScoredIdentityMatcherTest` | `features/identity` | 9 | **13** | — |
| 52 | `src/test/java/footballmarket/features/identity/domain/records/PlayerIdentitySyncSummaryTest.java` | `PlayerIdentitySyncSummaryTest` | `features/identity` | 5 | **26** | unit |
| 53 | `src/test/java/footballmarket/features/identity/e2e/PlayerIdentityE2ETest.java` | `PlayerIdentityE2ETest` | `features/identity` | 2 | **2** | — |
| 54 | `src/test/java/footballmarket/features/identity/infraestructure/PlayerIdentityPersistenceTest.java` | `PlayerIdentityPersistenceTest` | `features/identity` | 12 | **12** | integration |
| 55 | `src/test/java/footballmarket/features/identity/presentation/PlayerIdentityControllerTest.java` | `PlayerIdentityControllerTest` | `features/identity` | 5 | **9** | lightweight |
| 56 | `src/test/java/footballmarket/features/images/application/PlayerImageAuditServiceTest.java` | `PlayerImageAuditServiceTest` | `features/images` | 3 | **3** | — |
| 57 | `src/test/java/footballmarket/features/images/application/PlayerImageRunRecoveryServiceTest.java` | `PlayerImageRunRecoveryServiceTest` | `features/images` | 2 | **2** | — |
| 58 | `src/test/java/footballmarket/features/images/application/PlayerImageSynchronizationServiceTest.java` | `PlayerImageSynchronizationServiceTest` | `features/images` | 18 | **18** | — |
| 59 | `src/test/java/footballmarket/features/images/application/impl/PlayerImageProcessorTest.java` | `PlayerImageProcessorTest` | `features/images` | 18 | **18** | — |
| 60 | `src/test/java/footballmarket/features/images/domain/models/PlayerImageTest.java` | `PlayerImageTest` | `features/images` | 5 | **5** | — |
| 61 | `src/test/java/footballmarket/features/images/infraestructure/PlayerImagePersistenceTest.java` | `PlayerImagePersistenceTest` | `features/images` | 10 | **10** | — |
| 62 | `src/test/java/footballmarket/features/images/infraestructure/config/PlayerImageStartupConfigurationTest.java` | `PlayerImageStartupConfigurationTest` | `features/images` | 2 | **2** | — |
| 63 | `src/test/java/footballmarket/features/images/presentation/PlayerImageControllerTest.java` | `PlayerImageControllerTest` | `features/images` | 16 | **16** | — |
| 64 | `src/test/java/footballmarket/features/market/application/BuyOrderServiceTest.java` | `BuyOrderServiceTest` | `features/market` | 31 | **35** | — |
| 65 | `src/test/java/footballmarket/features/market/application/MarketTrendsServiceTest.java` | `MarketTrendsServiceTest` | `features/market` | 1 | **1** | integration |
| 66 | `src/test/java/footballmarket/features/market/application/OfficialBuybackServiceTest.java` | `OfficialBuybackServiceTest` | `features/market` | 18 | **22** | integration |
| 67 | `src/test/java/footballmarket/features/market/application/OfficialBuybackZeroPriceServiceTest.java` | `OfficialBuybackZeroPriceServiceTest` | `features/market` | 1 | **1** | integration |
| 68 | `src/test/java/footballmarket/features/market/application/OfficialMarketCatalogServiceTest.java` | `OfficialMarketCatalogServiceTest` | `features/market` | 6 | **6** | unit |
| 69 | `src/test/java/footballmarket/features/market/application/P2PMarketCatalogServiceTest.java` | `P2PMarketCatalogServiceTest` | `features/market` | 5 | **5** | lightweight |
| 70 | `src/test/java/footballmarket/features/market/application/SuperuserProvisioningServiceTest.java` | `SuperuserProvisioningServiceTest` | `features/market` | 9 | **9** | — |
| 71 | `src/test/java/footballmarket/features/market/application/TokenListingServiceTest.java` | `TokenListingServiceTest` | `features/market` | 27 | **40** | — |
| 72 | `src/test/java/footballmarket/features/market/domain/models/MarketTransactionTest.java` | `MarketTransactionTest` | `features/market` | 11 | **11** | unit |
| 73 | `src/test/java/footballmarket/features/market/domain/models/PlayerTokenTest.java` | `PlayerTokenTest` | `features/market` | 8 | **8** | — |
| 74 | `src/test/java/footballmarket/features/market/domain/models/TokenListingTest.java` | `TokenListingTest` | `features/market` | 12 | **19** | — |
| 75 | `src/test/java/footballmarket/features/market/domain/models/UserCreditTest.java` | `UserCreditTest` | `features/market` | 13 | **13** | — |
| 76 | `src/test/java/footballmarket/features/market/infraestructure/BusinessMetricsRepositoryTest.java` | `BusinessMetricsRepositoryTest` | `features/market` | 3 | **3** | integration |
| 77 | `src/test/java/footballmarket/features/market/infraestructure/MarketDomainPersistenceTest.java` | `MarketDomainPersistenceTest` | `features/market` | 29 | **31** | — |
| 78 | `src/test/java/footballmarket/features/market/infraestructure/MarketTransactionBuybackPersistenceTest.java` | `MarketTransactionBuybackPersistenceTest` | `features/market` | 3 | **3** | integration |
| 79 | `src/test/java/footballmarket/features/market/infraestructure/MarketTransactionTrendsRepositoryTest.java` | `MarketTransactionTrendsRepositoryTest` | `features/market` | 2 | **2** | integration |
| 80 | `src/test/java/footballmarket/features/market/infraestructure/OfficialMarketQuoteEquivalenceTest.java` | `OfficialMarketQuoteEquivalenceTest` | `features/market` | 3 | **3** | integration |
| 81 | `src/test/java/footballmarket/features/market/infraestructure/OfficialMarketRepositoryTest.java` | `OfficialMarketRepositoryTest` | `features/market` | 9 | **9** | integration |
| 82 | `src/test/java/footballmarket/features/market/infraestructure/PlayerTokenEmissionPersistenceTest.java` | `PlayerTokenEmissionPersistenceTest` | `features/market` | 2 | **2** | — |
| 83 | `src/test/java/footballmarket/features/market/infraestructure/SuperuserMarketRecoveryPersistenceTest.java` | `SuperuserMarketRecoveryPersistenceTest` | `features/market` | 5 | **8** | — |
| 84 | `src/test/java/footballmarket/features/market/infraestructure/TokenListingConcurrencyTest.java` | `TokenListingConcurrencyTest` | `features/market` | 5 | **5** | — |
| 85 | `src/test/java/footballmarket/features/market/infraestructure/TokenListingExpirationPersistenceTest.java` | `TokenListingExpirationPersistenceTest` | `features/market` | 2 | **2** | — |
| 86 | `src/test/java/footballmarket/features/market/infraestructure/TokenListingPersistenceTest.java` | `TokenListingPersistenceTest` | `features/market` | 13 | **18** | — |
| 87 | `src/test/java/footballmarket/features/market/infraestructure/TokenListingVisibilityPersistenceTest.java` | `TokenListingVisibilityPersistenceTest` | `features/market` | 2 | **2** | — |
| 88 | `src/test/java/footballmarket/features/market/infraestructure/config/OfficialBuybackPropertiesTest.java` | `OfficialBuybackPropertiesTest` | `features/market` | 3 | **7** | unit |
| 89 | `src/test/java/footballmarket/features/market/infraestructure/config/SuperuserInitializationTest.java` | `SuperuserInitializationTest` | `features/market` | 7 | **12** | — |
| 90 | `src/test/java/footballmarket/features/market/infraestructure/config/SuperuserStartupEnabledTest.java` | `SuperuserStartupEnabledTest` | `features/market` | 4 | **4** | — |
| 91 | `src/test/java/footballmarket/features/market/presentation/ListingControllerTest.java` | `ListingControllerTest` | `features/market` | 15 | **37** | — |
| 92 | `src/test/java/footballmarket/features/market/presentation/MarketTrendsControllerTest.java` | `MarketTrendsControllerTest` | `features/market` | 1 | **1** | lightweight |
| 93 | `src/test/java/footballmarket/features/market/presentation/OfficialMarketControllerTest.java` | `OfficialMarketControllerTest` | `features/market` | 22 | **22** | lightweight |
| 94 | `src/test/java/footballmarket/features/market/presentation/OfficialMarketMapperTest.java` | `OfficialMarketMapperTest` | `features/market` | 13 | **13** | lightweight |
| 95 | `src/test/java/footballmarket/features/market/presentation/OrderControllerTest.java` | `OrderControllerTest` | `features/market` | 30 | **53** | — |
| 96 | `src/test/java/footballmarket/features/market/presentation/P2PMarketControllerTest.java` | `P2PMarketControllerTest` | `features/market` | 5 | **5** | lightweight |
| 97 | `src/test/java/footballmarket/features/market/presentation/P2PMarketMapperTest.java` | `P2PMarketMapperTest` | `features/market` | 4 | **4** | lightweight |
| 98 | `src/test/java/footballmarket/features/market/presentation/dtos/request/OrderBuyRequestDeserializerTest.java` | `OrderBuyRequestDeserializerTest` | `features/market` | 6 | **12** | lightweight |
| 99 | `src/test/java/footballmarket/features/market/security/BuyOrderAuthorizationTest.java` | `BuyOrderAuthorizationTest` | `features/market` | 4 | **4** | — |
| 100 | `src/test/java/footballmarket/features/market/security/MarketTrendsAuthorizationTest.java` | `MarketTrendsAuthorizationTest` | `features/market` | 1 | **1** | lightweight |
| 101 | `src/test/java/footballmarket/features/market/security/TokenListingAuthorizationTest.java` | `TokenListingAuthorizationTest` | `features/market` | 3 | **3** | — |
| 102 | `src/test/java/footballmarket/features/monitoring/presentation/ActuatorMetricsHttpIntegrationTest.java` | `ActuatorMetricsHttpIntegrationTest` | `features/monitoring` | 2 | **2** | integration |
| 103 | `src/test/java/footballmarket/features/monitoring/security/ActuatorMonitoringSecurityIntegrationTest.java` | `ActuatorMonitoringSecurityIntegrationTest` | `features/monitoring` | 4 | **4** | integration |
| 104 | `src/test/java/footballmarket/features/portfolio/application/FinancialPositionServiceTest.java` | `FinancialPositionServiceTest` | `features/portfolio` | 10 | **10** | integration |
| 105 | `src/test/java/footballmarket/features/portfolio/application/OperationHistoryServiceTest.java` | `OperationHistoryServiceTest` | `features/portfolio` | 7 | **7** | — |
| 106 | `src/test/java/footballmarket/features/portfolio/application/PortfolioServiceTest.java` | `PortfolioServiceTest` | `features/portfolio` | 21 | **21** | — |
| 107 | `src/test/java/footballmarket/features/portfolio/domain/models/FinancialPositionCalculatorTest.java` | `FinancialPositionCalculatorTest` | `features/portfolio` | 6 | **6** | unit |
| 108 | `src/test/java/footballmarket/features/portfolio/domain/models/PlayerFinancialPositionTest.java` | `PlayerFinancialPositionTest` | `features/portfolio` | 7 | **7** | unit |
| 109 | `src/test/java/footballmarket/features/portfolio/infraestructure/FinancialPositionPersistenceTest.java` | `FinancialPositionPersistenceTest` | `features/portfolio` | 4 | **4** | integration |
| 110 | `src/test/java/footballmarket/features/portfolio/infraestructure/OperationHistoryPersistenceTest.java` | `OperationHistoryPersistenceTest` | `features/portfolio` | 3 | **3** | — |
| 111 | `src/test/java/footballmarket/features/portfolio/infraestructure/PortfolioPersistenceTest.java` | `PortfolioPersistenceTest` | `features/portfolio` | 5 | **5** | — |
| 112 | `src/test/java/footballmarket/features/portfolio/presentation/OperationHistoryControllerTest.java` | `OperationHistoryControllerTest` | `features/portfolio` | 5 | **5** | — |
| 113 | `src/test/java/footballmarket/features/portfolio/presentation/PortfolioControllerTest.java` | `PortfolioControllerTest` | `features/portfolio` | 7 | **7** | — |
| 114 | `src/test/java/footballmarket/features/quote/application/MarketDemandOnlyRecalculationServiceTest.java` | `MarketDemandOnlyRecalculationServiceTest` | `features/quote` | 3 | **3** | integration |
| 115 | `src/test/java/footballmarket/features/quote/application/QuoteAutomaticRecalculationFailureTest.java` | `QuoteAutomaticRecalculationFailureTest` | `features/quote` | 3 | **3** | integration |
| 116 | `src/test/java/footballmarket/features/quote/application/QuoteMarketInitializationServiceTest.java` | `QuoteMarketInitializationServiceTest` | `features/quote` | 6 | **6** | — |
| 117 | `src/test/java/footballmarket/features/quote/application/QuoteQueryServiceTest.java` | `QuoteQueryServiceTest` | `features/quote` | 16 | **17** | — |
| 118 | `src/test/java/footballmarket/features/quote/application/QuoteRecalculationServiceTest.java` | `QuoteRecalculationServiceTest` | `features/quote` | 13 | **13** | integration |
| 119 | `src/test/java/footballmarket/features/quote/domain/models/PlayerQuoteTest.java` | `PlayerQuoteTest` | `features/quote` | 4 | **4** | unit |
| 120 | `src/test/java/footballmarket/features/quote/domain/models/QuoteAdjustmentTest.java` | `QuoteAdjustmentTest` | `features/quote` | 17 | **26** | — |
| 121 | `src/test/java/footballmarket/features/quote/domain/models/QuoteExecutionTest.java` | `QuoteExecutionTest` | `features/quote` | 14 | **16** | unit |
| 122 | `src/test/java/footballmarket/features/quote/infraestructure/PlayerQuoteMigrationTest.java` | `PlayerQuoteMigrationTest` | `features/quote` | 6 | **6** | — |
| 123 | `src/test/java/footballmarket/features/quote/infraestructure/QuoteExecutionPersistenceTest.java` | `QuoteExecutionPersistenceTest` | `features/quote` | 6 | **6** | — |
| 124 | `src/test/java/footballmarket/features/quote/infraestructure/QuoteMarketDemandAuditPersistenceTest.java` | `QuoteMarketDemandAuditPersistenceTest` | `features/quote` | 3 | **3** | — |
| 125 | `src/test/java/footballmarket/features/quote/infraestructure/QuoteMarketOperationPersistenceTest.java` | `QuoteMarketOperationPersistenceTest` | `features/quote` | 3 | **3** | — |
| 126 | `src/test/java/footballmarket/features/quote/infraestructure/QuoteRankingPersistenceTest.java` | `QuoteRankingPersistenceTest` | `features/quote` | 3 | **3** | integration |
| 127 | `src/test/java/footballmarket/features/quote/infraestructure/QuoteSportAndMarketPersistenceTest.java` | `QuoteSportAndMarketPersistenceTest` | `features/quote` | 1 | **1** | — |
| 128 | `src/test/java/footballmarket/features/quote/infraestructure/RepositoryQuoteSourceTest.java` | `RepositoryQuoteSourceTest` | `features/quote` | 5 | **5** | — |
| 129 | `src/test/java/footballmarket/features/quote/infraestructure/config/QuotePropertiesTest.java` | `QuotePropertiesTest` | `features/quote` | 4 | **4** | lightweight |
| 130 | `src/test/java/footballmarket/features/quote/infraestructure/scheduling/AutomaticQuoteRecalculationSchedulerTest.java` | `AutomaticQuoteRecalculationSchedulerTest` | `features/quote` | 6 | **6** | unit |
| 131 | `src/test/java/footballmarket/features/quote/presentation/MarketDemandRecalculationControllerTest.java` | `MarketDemandRecalculationControllerTest` | `features/quote` | 3 | **3** | lightweight |
| 132 | `src/test/java/footballmarket/features/quote/presentation/PlayerQuoteControllerTest.java` | `PlayerQuoteControllerTest` | `features/quote` | 17 | **17** | — |
| 133 | `src/test/java/footballmarket/features/quote/presentation/QuoteControllerTest.java` | `QuoteControllerTest` | `features/quote` | 13 | **13** | — |
| 134 | `src/test/java/footballmarket/features/ranking/application/ScoreRankingQueryServiceTest.java` | `ScoreRankingQueryServiceTest` | `features/ranking` | 15 | **15** | — |
| 135 | `src/test/java/footballmarket/features/ranking/infraestructure/ScoreRankingQueryTest.java` | `ScoreRankingQueryTest` | `features/ranking` | 11 | **11** | — |
| 136 | `src/test/java/footballmarket/features/ranking/presentation/ScoreRankingControllerTest.java` | `ScoreRankingControllerTest` | `features/ranking` | 10 | **10** | — |
| 137 | `src/test/java/footballmarket/features/statistics/application/PlayerStatisticsQueryServiceTest.java` | `PlayerStatisticsQueryServiceTest` | `features/statistics` | 4 | **4** | integration |
| 138 | `src/test/java/footballmarket/features/statistics/application/json/JsonStatisticsUpdateServiceTest.java` | `JsonStatisticsUpdateServiceTest` | `features/statistics` | 5 | **5** | — |
| 139 | `src/test/java/footballmarket/features/statistics/application/scraping/ExtractionPopulationExecutorTest.java` | `ExtractionPopulationExecutorTest` | `features/statistics` | 4 | **4** | integration |
| 140 | `src/test/java/footballmarket/features/statistics/application/scraping/HeadedBrowserStartupTest.java` | `HeadedBrowserStartupTest` | `features/statistics` | 2 | **2** | — |
| 141 | `src/test/java/footballmarket/features/statistics/application/scraping/PlayerStatisticsExtractionServiceTest.java` | `PlayerStatisticsExtractionServiceTest` | `features/statistics` | 4 | **4** | — |
| 142 | `src/test/java/footballmarket/features/statistics/application/shared/PlayerStatisticsSynchronizationServiceTest.java` | `PlayerStatisticsSynchronizationServiceTest` | `features/statistics` | 27 | **27** | — |
| 143 | `src/test/java/footballmarket/features/statistics/application/shared/internal/ExtractionWorkerPoolTest.java` | `ExtractionWorkerPoolTest` | `features/statistics` | 7 | **8** | — |
| 144 | `src/test/java/footballmarket/features/statistics/domain/models/MetricCatalogTest.java` | `MetricCatalogTest` | `features/statistics` | 4 | **4** | — |
| 145 | `src/test/java/footballmarket/features/statistics/domain/models/MetricValuePipelineTest.java` | `MetricValuePipelineTest` | `features/statistics` | 7 | **22** | — |
| 146 | `src/test/java/footballmarket/features/statistics/domain/records/PlayerStatisticsSnapshotTest.java` | `PlayerStatisticsSnapshotTest` | `features/statistics` | 4 | **4** | unit |
| 147 | `src/test/java/footballmarket/features/statistics/e2e/PlayerStatisticsCrossChannelJourneyE2ETest.java` | `PlayerStatisticsCrossChannelJourneyE2ETest` | `features/statistics` | 6 | **6** | — |
| 148 | `src/test/java/footballmarket/features/statistics/e2e/PlayerStatisticsSyncJourneyE2ETest.java` | `PlayerStatisticsSyncJourneyE2ETest` | `features/statistics` | 2 | **2** | — |
| 149 | `src/test/java/footballmarket/features/statistics/infraestructure/PlayerSnapshotConsistencyPersistenceTest.java` | `PlayerSnapshotConsistencyPersistenceTest` | `features/statistics` | 14 | **18** | — |
| 150 | `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsCoverageTest.java` | `PlayerStatisticsCoverageTest` | `features/statistics` | 9 | **9** | — |
| 151 | `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsMigrationTest.java` | `PlayerStatisticsMigrationTest` | `features/statistics` | 5 | **5** | — |
| 152 | `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsPersistenceTest.java` | `PlayerStatisticsPersistenceTest` | `features/statistics` | 12 | **12** | — |
| 153 | `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsQueryRepositoryTest.java` | `PlayerStatisticsQueryRepositoryTest` | `features/statistics` | 2 | **2** | integration |
| 154 | `src/test/java/footballmarket/features/statistics/infraestructure/config/PlayerStatisticsConfigurationTest.java` | `PlayerStatisticsConfigurationTest` | `features/statistics` | 2 | **7** | — |
| 155 | `src/test/java/footballmarket/features/statistics/infraestructure/scheduling/AutomaticSportsDataSchedulerConfigurationTest.java` | `AutomaticSportsDataSchedulerConfigurationTest` | `features/statistics` | 3 | **3** | lightweight |
| 156 | `src/test/java/footballmarket/features/statistics/infraestructure/scheduling/AutomaticSportsDataSchedulerTest.java` | `AutomaticSportsDataSchedulerTest` | `features/statistics` | 13 | **15** | unit |
| 157 | `src/test/java/footballmarket/features/statistics/presentation/PlayerStatisticsContractFoundationTest.java` | `PlayerStatisticsContractFoundationTest` | `features/statistics` | 1 | **4** | — |
| 158 | `src/test/java/footballmarket/features/statistics/presentation/PlayerStatisticsControllerTest.java` | `PlayerStatisticsControllerTest` | `features/statistics` | 20 | **44** | — |
| 159 | `src/test/java/footballmarket/features/statistics/security/PlayerStatisticsSecurityIntegrationTest.java` | `PlayerStatisticsSecurityIntegrationTest` | `features/statistics` | 6 | **6** | — |
| 160 | `src/test/java/footballmarket/features/valuation/application/ValuationEvaluationServiceTest.java` | `ValuationEvaluationServiceTest` | `features/valuation` | 5 | **5** | — |
| 161 | `src/test/java/footballmarket/features/valuation/domain/enums/GeneralPositionTest.java` | `GeneralPositionTest` | `features/valuation` | 3 | **3** | — |
| 162 | `src/test/java/footballmarket/features/valuation/domain/models/AttributeValuationCalculatorTest.java` | `AttributeValuationCalculatorTest` | `features/valuation` | 1 | **1** | — |
| 163 | `src/test/java/footballmarket/features/valuation/domain/models/PositionalValuationCalculatorTest.java` | `PositionalValuationCalculatorTest` | `features/valuation` | 1 | **1** | — |
| 164 | `src/test/java/footballmarket/features/valuation/domain/models/ValuationMetricPipelineTest.java` | `ValuationMetricPipelineTest` | `features/valuation` | 3 | **3** | — |
| 165 | `src/test/java/footballmarket/features/valuation/infraestructure/AttributeValuationPersistenceTest.java` | `AttributeValuationPersistenceTest` | `features/valuation` | 1 | **1** | — |
| 166 | `src/test/java/footballmarket/features/valuation/infraestructure/PlayerValuationMigrationTest.java` | `PlayerValuationMigrationTest` | `features/valuation` | 1 | **1** | — |
| 167 | `src/test/java/footballmarket/features/valuation/infraestructure/PositionalValuationPersistenceTest.java` | `PositionalValuationPersistenceTest` | `features/valuation` | 1 | **1** | — |
| 168 | `src/test/java/footballmarket/features/valuation/infraestructure/ValuationSnapshotQueryTest.java` | `ValuationSnapshotQueryTest` | `features/valuation` | 1 | **1** | — |
| 169 | `src/test/java/footballmarket/features/valuation/infraestructure/config/ValuationConfigurationTest.java` | `ValuationConfigurationTest` | `features/valuation` | 2 | **6** | — |
| 170 | `src/test/java/footballmarket/features/valuation/presentation/ValuationControllerTest.java` | `ValuationControllerTest` | `features/valuation` | 4 | **4** | — |
| 171 | `src/test/java/footballmarket/features/valuation/security/ValuationAuthorizationTest.java` | `ValuationAuthorizationTest` | `features/valuation` | 3 | **3** | — |
| 172 | `src/test/java/footballmarket/integrations/footballdata/FootballDataIntegrationTest.java` | `FootballDataIntegrationTest` | `integrations/footballdata` | 27 | **71** | — |
| 173 | `src/test/java/footballmarket/integrations/footballdata/config/FootballDataClientConfigTest.java` | `FootballDataClientConfigTest` | `integrations/footballdata` | 6 | **11** | — |
| 174 | `src/test/java/footballmarket/integrations/footballdata/config/FootballDataPropertiesTest.java` | `FootballDataPropertiesTest` | `integrations/footballdata` | 3 | **10** | — |
| 175 | `src/test/java/footballmarket/integrations/thesportsdb/TheSportsDbIntegrationTest.java` | `TheSportsDbIntegrationTest` | `integrations/thesportsdb` | 17 | **20** | — |
| 176 | `src/test/java/footballmarket/integrations/thesportsdb/TheSportsDbRequestPacerTest.java` | `TheSportsDbRequestPacerTest` | `integrations/thesportsdb` | 4 | **4** | — |
| 177 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredIntegrationTest.java` | `WhoScoredIntegrationTest` | `integrations/whoscored` | 12 | **24** | — |
| 178 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredRequestPacerTest.java` | `WhoScoredRequestPacerTest` | `integrations/whoscored` | 4 | **4** | — |
| 179 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredScrapingConcurrencyTest.java` | `WhoScoredScrapingConcurrencyTest` | `integrations/whoscored` | 2 | **2** | — |
| 180 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredScrapingIntegrationTest.java` | `WhoScoredScrapingIntegrationTest` | `integrations/whoscored` | 11 | **18** | — |
| 181 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredScrapingTableParserTest.java` | `WhoScoredScrapingTableParserTest` | `integrations/whoscored` | 13 | **15** | — |
| 182 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredStatisticsIntegrationTest.java` | `WhoScoredStatisticsIntegrationTest` | `integrations/whoscored` | 13 | **13** | — |
| 183 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredStatisticsRequestPacerTest.java` | `WhoScoredStatisticsRequestPacerTest` | `integrations/whoscored` | 6 | **6** | — |
| 184 | `src/test/java/footballmarket/integrations/whoscored/WhoScoredStructuredDataParserTest.java` | `WhoScoredStructuredDataParserTest` | `integrations/whoscored` | 3 | **7** | — |
| 185 | `src/test/java/footballmarket/integrations/whoscored/config/WhoScoredConfigurationTest.java` | `WhoScoredConfigurationTest` | `integrations/whoscored` | 4 | **15** | — |
| 186 | `src/test/java/footballmarket/security/JwtAuthenticationIntegrationTest.java` | `JwtAuthenticationIntegrationTest` | `security` | 10 | **13** | — |
| 187 | `src/test/java/footballmarket/security/PersistedUserJwtAuthenticationConverterTest.java` | `PersistedUserJwtAuthenticationConverterTest` | `security` | 5 | **8** | — |

## Detalle de Tests por Módulo y Métodos de Prueba

### Módulo: `architecture`

#### `ExceptionAndMapperRulesTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/architecture/ExceptionAndMapperRulesTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@ArchTest` `excepcionesPropiasDebenHeredarDeFootballMarketException()`
  - `@ArchTest` `mappersDebenSerFinalesYNoBeansSpring()`

#### `FeatureCyclesTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/architecture/FeatureCyclesTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@ArchTest` `featuresLibresDeCiclos()`
  - `@ArchTest` `integracionesLibresDeCiclos()`
  - `@ArchTest` `commonLibreDeCiclos()`

#### `LayerArchitectureTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/architecture/LayerArchitectureTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@ArchTest` `controladoresNoDebenAccederARepositoriosNiInfraestructura()`
  - `@ArchTest` `presentacionNoDebeAccederARepositorios()`
  - `@ArchTest` `dominioNoDebeDependerDePresentacionNiWeb()`
  - `@ArchTest` `orquestadoresNoDebenAccederARepositoriosIntegracionesNiOtrosOrquestadores()`

#### `NamingAndAnnotationRulesTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/architecture/NamingAndAnnotationRulesTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@ArchTest` `controladoresDebenTenerAnotacionYSufijo()`
  - `@ArchTest` `clasesConSufijoControllerDebenEstarAnotadasConRestController()`
  - `@ArchTest` `dtosDebenSerRecords()`
  - `@ArchTest` `anotacionRepositorySoloEnInterfaces()`

### Módulo: `common/config`

#### `BackendLoggingConfigurationTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/config/BackendLoggingConfigurationTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `disablesFileLogging()`

#### `QueryCacheConfigurationTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/config/QueryCacheConfigurationTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `configuresEachCachePolicy()`

#### `QueryCacheInvalidationListenerTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/config/QueryCacheInvalidationListenerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `clearsOnlyNamedCachesAfterCommit()`
  - `@Test` `clearsNamedCacheWithoutTransaction()`

#### `QueryCacheStartupTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/config/QueryCacheStartupTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `startsWithEmptyCaches()`

### Módulo: `common/persistence`

#### `FlywayMigrationPolicyTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/persistence/FlywayMigrationPolicyTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `rejectsModification()`
  - `@Test` `rejectsDeletion()`
  - `@Test` `rejectsRename()`
  - `@Test` `acceptsLaterMigration()`

#### `FlywaySchemaTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/persistence/FlywaySchemaTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `migratesEmptyPostgres()`
  - `@Test` `migratesThroughCheckpoints()`

### Módulo: `common/presentation`

#### `GlobalExceptionHandlerTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/presentation/GlobalExceptionHandlerTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `handleAccessDenied()`
  - `@Test` `handlePersistenceFailure()`

#### `RequestAuditInterceptorTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/common/presentation/RequestAuditInterceptorTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `logsAuthenticatedRequestAndFiltersQueryParameters()`
  - `@Test` `logsAnonymousRequestWithoutParameters()`
  - `@Test` `logsRequestWhenHandlerFails()`

### Módulo: `features/auth`

#### `AuthenticationServiceTest` (19 métodos declarados | 22 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/auth/application/AuthenticationServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `rechazaSujetoSinUsuarioActual()`
  - `@Test` `recuperaElUsuarioPersistidoPorSujetoNormalizado()`
  - `@Test` `exponeNombreDeUsuarioYRolPersistidos()`
  - `@Test` `registraUnUsuarioQuePuedeIniciarSesion()`
  - `@Test` `normalizaElEmailAlRegistrar()`
  - `@Test` `normalizaElNombreDeUsuarioAlRegistrar()`
  - `@Test` `asignaRolUserAlRegistrar()`
  - `@Test` `hasheaLaContrasenaAlRegistrar()`
  - `@Test` `rechazaEmailDuplicado()`
  - `@Test` `rechazaNombreDeUsuarioDuplicado()`
  - `@Test` `rechazaNombreDeUsuarioDuplicadoPorMayusculas()`
  - `@Test` `noCreaElUsuarioCuandoElNombreDeUsuarioEstaEnUso()`
  - `@Test` `permiteIniciarSesionConLaContrasenaOriginal()`
  - `@Test` `rechazaLoginConLaContrasenaHasheada()`
  - `@Test` `emiteTokenConCredencialesValidas()`
  - `@Test` `normalizaElEmailAlIniciarSesion()`
  - `@Test` `rechazaLoginConNombreDeUsuario()`
  - `@Test` `rechazaLoginDeUsuarioInexistente()`
  - `@Test` `rechazaLoginConContrasenaIncorrecta()`

#### `UserTest` (21 métodos declarados | 29 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/auth/domain/UserTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `creacionDeUsuarioExitosa()`
  - `@ParameterizedTest` `rechazaNombreDeUsuarioVacio()`
  - `@ParameterizedTest` `rechazaNombreDeUsuarioConFormatoInvalido()`
  - `@ParameterizedTest` `rechazaNombreDeUsuarioDemasiadoCorto()`
  - `@Test` `rechazaNombreDeUsuarioDemasiadoLargo()`
  - `@Test` `aceptaNombresDeUsuarioEnLosLimitesDeLongitud()`
  - `@Test` `rechazaEmailVacio()`
  - `@Test` `rechazaEmailInvalido()`
  - `@Test` `rechazaPasswordVacia()`
  - `@Test` `rechazaPasswordMuyCorta()`
  - `@Test` `conservaElEmailAnteUnCambioRechazado()`
  - `@Test` `normalizaElNombreDeUsuarioAMinusculas()`
  - `@Test` `admiteNombreDeUsuarioEnMayusculas()`
  - `@Test` `asignaRolUserPorDefecto()`
  - `@Test` `conservaElRolIndicado()`
  - `@Test` `actualizaElEmail()`
  - `@Test` `rechazaEmailVacioEnElCambio()`
  - `@Test` `rechazaEmailInvalidoEnElCambio()`
  - `@Test` `actualizaLaPassword()`
  - `@Test` `rechazaPasswordVaciaEnElCambio()`
  - `@Test` `rechazaPasswordMuyCortaEnElCambio()`

#### `AuthenticationJourneyE2ETest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/auth/e2e/AuthenticationJourneyE2ETest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `registraIniciaSesionYAccedeAlCatalogoProtegido()`

#### `AuthenticationControllerTest` (15 métodos declarados | 31 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/auth/presentation/AuthenticationControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rechazaConsultaSinTokenConCuerpoVacio()`
  - `@ParameterizedTest` `rechazaCredencialesInvalidasAntesDelCasoDeUso()`
  - `@ParameterizedTest` `rechazaIdentidadInexistenteAntesDelController()`
  - `@Test` `devuelveSoloLaIdentidadPersistidaUsandoElSujeto()`
  - `@Test` `informaElRolPersistidoDelSuperuser()`
  - `@Test` `registraUsuarioYMapeaElContratoDeEntrada()`
  - `@Test` `ignoraElRolEnviadoPorElCliente()`
  - `@Test` `normalizaElNombreDeUsuarioEnElContratoDeEntrada()`
  - `@Test` `traduceEmailDuplicadoAlContratoConflict()`
  - `@Test` `traduceNombreDeUsuarioDuplicadoAlContratoConflict()`
  - `@Test` `iniciaSesionYDevuelveElContratoExacto()`
  - `@Test` `conservaElEmailDelContratoAlInvocarElCasoDeUso()`
  - `@Test` `traduceCredencialesInvalidasAlContratoUnauthorized()`
  - `@ParameterizedTest` `rechazaEntradaInvalidaAntesDelCasoDeUso()`
  - `@Test` `rechazaNombreDeUsuarioVacio()`

#### `UserRepositoryIdentityValidatorTest` (6 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/auth/security/UserRepositoryIdentityValidatorTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `devuelveFalseParaSujetoNuloOEnBlanco()`
  - `@Test` `normalizaCorreoAMinusculas()`
  - `@Test` `devuelveFalseSiUsuarioNoExiste()`
  - `@Test` `propagaExcepcionesDeInfraestructura()`
  - `@ParameterizedTest` `rejectsBlankSubjectWithoutRepositoryLookup()`
  - `@Test` `checksPersistedSuperuserRole()`

### Módulo: `features/businessmetrics`

#### `BusinessMetricsServiceTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/businessmetrics/application/BusinessMetricsServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `returnsZeroTotalsAndUtcQueryInstantWhenHistoryIsEmpty()`
  - `@Test` `aggregatesConfirmedTransactionsAndCancelledListings()`
  - `@Test` `doesNotCountRejectedPurchase()`
  - `@Test` `accumulatesCompletedOperationsAndVolumes()`

#### `BusinessMetricsControllerTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/businessmetrics/presentation/BusinessMetricsControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `returnsExactSharedContract()`
  - `@Test` `documentsBothProtectedRoutes()`
  - `@Test` `rejectsRequestsWithoutCredentials()`
  - `@Test` `permitsAuthenticatedAccountsRegardlessOfRole()`

### Módulo: `features/catalog`

#### `FootballDataPlayerServiceTest` (4 métodos declarados | 8 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/application/FootballDataPlayerServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preserveCanonicalPresentationAcrossCompetitions()`
  - `@Test` `consolidaPorIdConservandoLaPrimeraLigaYLosContadoresOriginales()`
  - `@ParameterizedTest` `propagaElFalloDeCualquierLigaRequerida()`
  - `@Test` `incluyeLasCincoLigasEnElOrdenConfigurado()`

#### `PlayerCatalogQueryServiceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/application/PlayerCatalogQueryServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `cachesEachCatalogQueryByItsEffectiveKey()`
  - `@Test` `ordersByNameAndId()`
  - `@Test` `enrichesWithoutExcludingPlayers()`

#### `PlayerCatalogServiceTest` (21 métodos declarados | 25 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/application/PlayerCatalogServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `invalidatesCatalogReadsAfterSynchronizationCommit()`
  - `@ParameterizedTest` `canonicalizeNewPlayerPresentation()`
  - `@Test` `creaJugadoresNuevos()`
  - `@Test` `actualizaJugadoresExistentes()`
  - `@Test` `reactivaJugadorInactivoCuandoReaparece()`
  - `@Test` `inactivaJugadoresActivosAusentesEnLaSincronizacion()`
  - `@Test` `noVuelveAContarComoInactivoUnJugadorQueYaEstabaInactivo()`
  - `@Test` `conservaLosContadoresOriginalesDelSnapshot()`
  - `@Test` `resuelveJugadoresDuplicadosSinCrearDosRegistros()`
  - `@Test` `inactivaTodosLosJugadoresActivosAnteUnConjuntoCompletoVacio()`
  - `@ParameterizedTest` `conservaOpcionales()`
  - `@Test` `actualizaOpcionalesValidos()`
  - `@Test` `unaResincronizacionIdenticaNoAfectaLaPresentacion()`
  - `@Test` `revierteAnteFalloTecnico()`
  - `@Test` `devuelveLaPaginaSolicitada()`
  - `@Test` `noDevuelveJugadoresInactivos()`
  - `@Test` `devuelveMetadatosDePaginaVacia()`
  - `@Test` `appliesMetricsEligibilityToDetail()`
  - `@Test` `devuelveJugadorVisible()`
  - `@Test` `fallaSiElJugadorNoExiste()`
  - `@Test` `fallaSiElJugadorEstaInactivo()`

#### `PlayerSynchronizationOrchestratorTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/application/PlayerSynchronizationOrchestratorTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `evitaCambiosLocalesSiFallaLaObtencion()`
  - `@Test` `aplicaElConjuntoCompletoUnaSolaVez()`
  - `@Test` `enrichmentFailurePreservesResult()`
  - `@Test` `principalFailurePreventsEnrichment()`
  - `@Test` `serializaObtencionYAplicacionEntreSolicitudesConcurrentes()`

#### `TeamEnrichmentServiceTest` (4 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/application/TeamEnrichmentServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `consumeValidEvaluation()`
  - `@Test` `retryAfterTechnicalFailure()`
  - `@Test` `evaluateOnlySemanticRename()`
  - `@Test` `allowPartialEnrichment()`

#### `TeamIdentityAndRetirementTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/application/TeamIdentityAndRetirementTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preserveIdentityAcrossRenameAndLeagueChange()`
  - `@Test` `transferKeepsPlayerIdentity()`
  - `@Test` `keepStateWhenTeamUnresolved()`
  - `@Test` `keepCatalogWhenLeagueUnresolved()`
  - `@Test` `retireAbsentTeamAndDeactivatePlayers()`
  - `@Test` `reactivateOnReturn()`

#### `TeamLeagueTest` (9 métodos declarados | 16 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/TeamLeagueTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `renameLeaguePreservesAssociation()`
  - `@Test` `changeLeaguePreservesReference()`
  - `@Test` `retirementPreservesIdentity()`
  - `@ParameterizedTest` `invalidRenameIsAtomic()`
  - `@Test` `missingLeagueIsAtomic()`
  - `@Test` `requireReferenceOwnerAndProvider()`
  - `@Test` `rejectReplacement()`
  - `@Test` `separateProviders()`
  - `@ParameterizedTest` `rejectEmptyIdentity()`

#### `PlayerExternalReferenceTest` (7 métodos declarados | 15 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerExternalReferenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `protectsWhoScoredIdentity()`
  - `@ParameterizedTest` `rejectsInvalidWhoScoredId()`
  - `@Test` `preservesOtherProviderCardinality()`
  - `@Test` `preservesOtherProviderCardinalityAlongsideWhoScored()`
  - `@Test` `distingueProveedoresSinDuplicarReferencia()`
  - `@ParameterizedTest` `rechazaIdentificadorInvalido()`
  - `@Test` `requiereJugadorYProveedor()`

#### `PlayerPresentationTest` (7 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerPresentationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preserveSingleOriginal()`
  - `@Test` `preferDiacritics()`
  - `@Test` `preferNaturalCasing()`
  - `@Test` `selectIndependentOfOrder()`
  - `@Test` `rejectContradictoryTexts()`
  - `@Test` `preserveExistingRepresentation()`
  - `@Test` `updateChangedMeaning()`

#### `PlayerTeamAssociationTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerTeamAssociationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `associateWithoutTeam()`
  - `@Test` `transferPreservesReferences()`
  - `@Test` `invalidUpdateIsAtomic()`
  - `@Test` `leagueAlwaysDerivedFromTeam()`
  - `@Test` `preserveMultipleProviderReferences()`

#### `PlayerTest` (9 métodos declarados | 26 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/player/PlayerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `creaJugadorActivo()`
  - `@Test` `desactivaJugador()`
  - `@Test` `actualizaJugador()`
  - `@Test` `reactivaJugador()`
  - `@Test` `rechazaAsociacionAusente()`
  - `@Test` `conservaOpcionales()`
  - `@ParameterizedTest` `rechazaNombreInvalido()`
  - `@ParameterizedTest` `rechazaPosicionInvalida()`
  - `@ParameterizedTest` `conservaDatosTrasActualizacionInvalida()`

#### `TeamIdentityMatcherTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/team/TeamIdentityMatcherTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `deduplicateIdentity()`
  - `@Test` `distinctIdentitiesAreAmbiguous()`
  - `@Test` `incompleteSearchAbstains()`
  - `@Test` `rejectSuffixAndSport()`
  - `@Test` `contradictoryDuplicatesAreInvalid()`

#### `TeamNameNormalizerTest` (5 métodos declarados | 15 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/team/TeamNameNormalizerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `normalizaVariantes()`
  - `@ParameterizedTest` `colapsaEspacios()`
  - `@ParameterizedTest` `conservaAusencia()`
  - `@Test` `conservaSufijosYPuntuacion()`
  - `@Test` `normalizaUnicode()`

#### `TeamResolutionAttemptTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/models/team/TeamResolutionAttemptTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `validEvaluationConsumesName()`
  - `@Test` `failureDoesNotConsumeNewName()`
  - `@Test` `rateLimitDefersOpportunity()`

#### `PlayerCandidateTest` (2 métodos declarados | 9 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/records/PlayerCandidateTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `rechazaCandidatoConPosicionInvalida()`
  - `@Test` `creaCandidatoValidoYNormalizaEspacios()`

#### `PlayerCatalogStatisticsTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/records/PlayerCatalogStatisticsTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `preservesOriginalValues()`
  - `@Test` `preservesMissingValues()`

#### `PlayerSynchronizationResultTest` (4 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/domain/records/PlayerSynchronizationResultTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `rechazaContadoresImposibles()`
  - `@Test` `permiteRegistrosDuplicadosEInactivacionesIndependientes()`
  - `@ParameterizedTest` `rechazaContadoresInconsistentes()`
  - `@Test` `copiaLaListaDeJugadores()`

#### `PlayerCatalogPersistenceTest` (11 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `persistsCanonicalPresentation()`
  - `@Test` `persistsNewPlayerWithoutMetrics()`
  - `@Test` `persistsFirstLeagueForDuplicateIdentity()`
  - `@Test` `queryCurrentCatalogWithDetachedAssociations()`
  - `@Test` `revierteErrorSinCandidatoEnCommit()`
  - `@Test` `guardaIdentidadesSeparadas()`
  - `@Test` `protegeOtrosOrigenesEImagenes()`
  - `@Test` `conservaIdentidadWhoScoredYOtrosProveedores()`
  - `@Test` `noDescartaOtraConstraint()`
  - `@Test` `descartaConflictoLogicoAntesDePersistir()`
  - `@ParameterizedTest` `recuperaConflictoConcurrente()`

#### `PlayerCatalogQueryRepositoryTest` (8 métodos declarados | 8 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogQueryRepositoryTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `excludesPlayersWithoutMetrics()`
  - `@Test` `considersLatestDateAcrossSources()`
  - `@Test` `retainsExistingVisibilityRules()`
  - `@Test` `doesNotDuplicatePlayersWithTwoPopulatedSources()`
  - `@Test` `pagesGlobalResults()`
  - `@Test` `filtersBeforePagination()`
  - `@Test` `escapesLiteralWildcards()`
  - `@Test` `preservesGlobalOptions()`

#### `PlayerCatalogSearchMigrationTest` (3 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogSearchMigrationTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@ParameterizedTest` `normalizesAccents()`
  - `@Test` `indexesNormalizedExpression()`
  - `@Test` `matchesLiteralPattern()`

#### `PlayerCatalogStatisticsBatchTest` (2 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/infraestructure/PlayerCatalogStatisticsBatchTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@ParameterizedTest` `usesOneStatementPerBatch()`
  - `@Test` `selectsOnlyMatchingRows()`

#### `TeamProtectionPersistenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/infraestructure/TeamProtectionPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `missingLeagueRollsBackEveryChange()`
  - `@Test` `excludeRetiredTeamFromCatalog()`
  - `@Test` `excludedLeagueKeepsPhotoApplicable()`

#### `TeamResolutionAttemptPersistenceTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/infraestructure/TeamResolutionAttemptPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `persistsNewAttempt()`
  - `@Test` `updatesExistingAttempt()`

#### `PlayerControllerTest` (31 métodos declarados | 50 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/catalog/presentation/PlayerControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `serializesOptionalStatistics()`
  - `@ParameterizedTest` `rejectsInvalidCriteria()`
  - `@Test` `returnsFilterOptions()`
  - `@Test` `returnsEligibleFilterOptions()`
  - `@Test` `protectsFilterOptions()`
  - `@ParameterizedTest` `returnsStatistics()`
  - `@ParameterizedTest` `strings()`
  - `@Test` `rejectsEmptySeason()`
  - `@Test` `requiresAuthentication()`
  - `@Test` `returnsNotFound()`
  - `@Test` `devuelveErrorDePersistencia()`
  - `@Test` `sincronizaConJwtValidoYDevuelveContadoresExactos()`
  - `@Test` `devuelveElErrorContractualSeguroAnteFalloDelProveedor()`
  - `@Test` `impideSincronizarSinAutorizacion()`
  - `@Test` `impideSincronizarConJwtInvalido()`
  - `@Test` `devuelveOpcionalesConocidos()`
  - `@Test` `devuelveCamposExactosYMetadatosPredeterminados()`
  - `@ParameterizedTest` `aceptaLimitesDePaginacionYPaginasVacias()`
  - `@ParameterizedTest` `rechazaPaginacionInvalida()`
  - `@Test` `rechazaJwtAusente()`
  - `@Test` `rechazaJwtInvalido()`
  - `@Test` `devuelveJugadorVisible()`
  - `@Test` `devuelveOpcionalesNulos()`
  - `@Test` `responde404SiNoEsVisible()`
  - `@ParameterizedTest` `strings()`
  - `@Test` `rechazaDetalleSinToken()`
  - `@Test` `rechazaDetalleConJwtInvalido()`
  - `@Test` `documentaContratoDeJugadorVisible()`
  - `@Test` `documentaJugadorNoEncontrado()`
  - `@Test` `documentaIdentificadorInvalido()`
  - `@Test` `documentaAccesoNoAutorizado()`

### Módulo: `features/dashboard`

#### `DashboardOverviewServiceIntegrationTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/dashboard/application/DashboardOverviewServiceIntegrationTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `getOverviewCalculatesCorrectly()`

#### `DashboardPerformanceServiceTest` (5 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/dashboard/application/DashboardPerformanceServiceTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `returnsEmptyWhenNoDatesAvailable()`
  - `@Test` `filtersOneMonthRangeAndCalculatesSeries()`
  - `@ParameterizedTest` `includesAllDatesForFullOrUnknownRange()`
  - `@Test` `userSeriesIsZeroWhenPortfolioValueIsZeroOrNull()`
  - `@Test` `fallsBackToAllDatesWhenFilteredDatesAreEmpty()`

#### `DashboardControllerTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/dashboard/presentation/DashboardControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `overviewUnauthorized()`
  - `@Test` `overviewSuccess()`
  - `@Test` `performanceSuccess()`

#### `DashboardMapperTest` (14 métodos declarados | 36 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/dashboard/presentation/mappers/DashboardMapperTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `mapsNullSummaryToDefaultValues()`
  - `@Test` `calculatesNetWorthWhenCurrentValueIsPresent()`
  - `@Test` `netWorthIsNullWhenTotalCurrentValueIsNull()`
  - `@Test` `handlesNullOrEmptyPositions()`
  - `@Test` `groupsAndCalculatesPercentagesForOpenPositions()`
  - `@Test` `usesAcquisitionCostWhenCurrentValueIsNull()`
  - `@Test` `mapsPlayerMoverWithFallbacks()`
  - `@ParameterizedTest` `handlesNameFormattingVariations()`
  - `@Test` `mapsValuePickWithFallbacks()`
  - `@Test` `mapsP2PDealWithFallbacks()`
  - `@Test` `handlesNullHistoryView()`
  - `@Test` `mapsTransactionsWithFallbacks()`
  - `@ParameterizedTest` `normalizesPositions()`
  - `@ParameterizedTest` `normalizesLeagues()`

### Módulo: `features/identity`

#### `PlayerIdentitySynchronizationServiceTest` (16 métodos declarados | 16 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/application/PlayerIdentitySynchronizationServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `resolvesAndRepeatsSafely()`
  - `@Test` `completesEmptyScopeWithoutNetwork()`
  - `@Test` `separatesLocalDataErrors()`
  - `@Test` `isolatesLeagueFailure()`
  - `@Test` `skipsHistoricalAfterFailure()`
  - `@Test` `excludesIncompleteLeagueCandidates()`
  - `@Test` `rejectsRepeatedPagesWithoutProgress()`
  - `@Test` `preservesInterruption()`
  - `@Test` `resolvesPendingOnce()`
  - `@Test` `retainsFinalNoMatch()`
  - `@Test` `failsWhenHistoricalFails()`
  - `@Test` `marksPartialHistorical()`
  - `@Test` `preservesPartialCurrent()`
  - `@Test` `resolvesGlobalAmbiguity()`
  - `@Test` `preservesHistoricalAmbiguity()`
  - `@Test` `capturesFreshHistoricalAttributes()`

#### `PendingReviewCaseTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/domain/models/PendingReviewCaseTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preserveOriginalEvidence()`
  - `@Test` `reconcileSubjectWithoutReassignment()`
  - `@Test` `rejectOlderObservation()`

#### `PlayerIdentityMatcherTest` (16 métodos declarados | 16 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/domain/models/PlayerIdentityMatcherTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `acceptsAlternateName()`
  - `@Test` `requiresSoccer()`
  - `@Test` `rejectsContradictoryDate()`
  - `@Test` `acceptsDifferentTeamOnlyWithStrongIdentity()`
  - `@Test` `requiresExactlyOneMatch()`
  - `@Test` `acceptsCompatibleNameWhenClubAndDateMatch()`
  - `@Test` `acceptsTheNetherlandsAlias()`
  - `@Test` `refusesPlayerWithoutTeam()`
  - `@Test` `matchesRosterAcceptsMinorDateDiscrepancyForExactName()`
  - `@Test` `matchesRosterAcceptsSecondaryNationalityForExactName()`
  - `@Test` `matchesRosterRejectsDifferentGenerationEvenWithExactName()`
  - `@Test` `matchesRosterRequiresExactDateForCompatibleNames()`
  - `@Test` `normalizesClubAffixesCorrectly()`
  - `@Test` `normalizesSpecialCharactersAndCountryAliases()`
  - `@Test` `acceptsMononymsInSameClub()`
  - `@Test` `acceptsMinorDateDiscrepancyInMatchesWhenClubAndNameMatch()`

#### `WhoScoredIdentityMatcherTest` (9 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/domain/models/WhoScoredIdentityMatcherTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `normalizesOnlySpecifiedCharacters()`
  - `@Test` `preservesNonLatinMarks()`
  - `@Test` `prioritizesInitialReferences()`
  - `@Test` `distinguishesHomonymsAndDeduplicatesContexts()`
  - `@Test` `matchesAnObservedNameVariant()`
  - `@Test` `rejectsGlobalAmbiguity()`
  - `@Test` `requiresOneCompleteContext()`
  - `@Test` `rejectsMultipleLocalOwners()`
  - `@Test` `rejectsAliasCollisions()`

#### `PlayerIdentitySyncSummaryTest` (5 métodos declarados | 26 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/domain/records/PlayerIdentitySyncSummaryTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `aggregatesFinalResults()`
  - `@Test` `aggregatesEmptyResults()`
  - `@ParameterizedTest` `rejectsInvalidTotals()`
  - `@ParameterizedTest` `classifiesPass()`
  - `@ParameterizedTest` `combinesStatuses()`

#### `PlayerIdentityE2ETest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/e2e/PlayerIdentityE2ETest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `resolvesPendingFromHttp()`
  - `@Test` `identifiesAndRepeatsFromHttp()`

#### `PlayerIdentityPersistenceTest` (12 métodos declarados | 12 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/infraestructure/PlayerIdentityPersistenceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `removesOnlyIdentityAuditSchema()`
  - `@Test` `snapshotsWithoutAdditionalFilters()`
  - `@Test` `recapturesEligibleIdsWithConcurrentReferences()`
  - `@Test` `enforcesInverseWhoScoredCardinality()`
  - `@Test` `enforcesExternalOwnership()`
  - `@Test` `snapshotsLegacyMultipleReferences()`
  - `@Test` `preservesConcurrentCatalogueChanges()`
  - `@Test` `serializesConcurrentSameReference()`
  - `@Test` `protectsConcurrentOwnership()`
  - `@Test` `preservesDifferentConcurrentReference()`
  - `@Test` `handlesDeletedPlayer()`
  - `@Test` `rollsBackFailedConfirmationAndContinues()`

#### `PlayerIdentityControllerTest` (5 métodos declarados | 9 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/identity/presentation/PlayerIdentityControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@ParameterizedTest` `returnsExactSummary()`
  - `@Test` `returnsEmptySummary()`
  - `@Test` `returnsControlledError()`
  - `@Test` `removesHistoricalEndpoint()`
  - `@ParameterizedTest` `rejectsInvalidJwt()`

### Módulo: `features/images`

#### `PlayerImageAuditServiceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/application/PlayerImageAuditServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `readsSummaryWithoutEmbeddingItems()`
  - `@Test` `missingRun()`
  - `@Test` `listsWithPagination()`

#### `PlayerImageRunRecoveryServiceTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/application/PlayerImageRunRecoveryServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `emptyRecoveryIsIdempotent()`
  - `@Test` `openRecoveryIsIdempotent()`

#### `PlayerImageSynchronizationServiceTest` (18 métodos declarados | 18 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/application/PlayerImageSynchronizationServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `persistsIdentityWithoutImage()`
  - `@Test` `persistsLocalImage()`
  - `@Test` `skipsRecentNotFound()`
  - `@Test` `excludesInactivePlayer()`
  - `@Test` `neverRematchesPersistedIdentity()`
  - `@Test` `emptyLookupPreservesImage()`
  - `@Test` `incompatibleIdentityIsIndividualFailure()`
  - `@Test` `absentOptionalIdentityIsNotContradiction()`
  - `@Test` `exhaustsDefaultRetries()`
  - `@Test` `retryableErrorEligibleAgain()`
  - `@Test` `permanentlyFailedOnlyWithForce()`
  - `@Test` `rejectsConcurrentExecution()`
  - `@Test` `conflictIsIndividual()`
  - `@Test` `finishesEvaluationDespiteDeactivation()`
  - `@Test` `globalFailurePreservesConfirmedPlayers()`
  - `@Test` `transientFailurePreservesExistingImage()`
  - `@Test` `invalidImageDoesNotBecomePermanentError()`
  - `@Test` `limitsRetries()`

#### `PlayerImageProcessorTest` (18 métodos declarados | 18 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/application/impl/PlayerImageProcessorTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `handlesPostgresReferenceUniqueConstraintConflict()`
  - `@Test` `rethrowsDataIntegrityViolationWhenConstraintDoesNotMatch()`
  - `@Test` `rethrowsDataIntegrityViolationWhenCauseIsNotPostgres()`
  - `@Test` `retriesOnRateLimitExceptionAndSucceeds()`
  - `@Test` `retriesOnUnavailableExceptionAndSucceeds()`
  - `@Test` `exhaustsRetriesAndFinishesWithRetryableError()`
  - `@Test` `doesNotRetryOnInvalidResponseException()`
  - `@Test` `finishesPermanentlyFailedWhenCandidatesNull()`
  - `@Test` `skipsInactivePlayer()`
  - `@Test` `skipsPlayerWithoutTeam()`
  - `@Test` `skipsFoundUnlessForce()`
  - `@Test` `skipsFailedUnlessForce()`
  - `@Test` `skipsNotFoundWithinRetryWindow()`
  - `@Test` `usesLookupWhenExternalIdPresent()`
  - `@Test` `failsWhenLookupReturnsMultipleCandidates()`
  - `@Test` `failsWhenLookupReturnsDifferentExternalId()`
  - `@Test` `detectsApplicationLevelOwnerConflict()`
  - `@Test` `finishesNotFoundWhenNoCandidatesMatch()`

#### `PlayerImageTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/domain/models/PlayerImageTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `prioritizesCutout()`
  - `@Test` `promotesThumbnail()`
  - `@Test` `avoidsDuplicates()`
  - `@Test` `preservesPreviousUrls()`
  - `@Test` `upgradesCutout()`

#### `PlayerImagePersistenceTest` (10 métodos declarados | 10 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/infraestructure/PlayerImagePersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `traversesAllPlayers()`
  - `@Test` `persistsResolutionSeparately()`
  - `@Test` `rejectsDuplicateItem()`
  - `@Test` `referenceOutlivesMissingImage()`
  - `@Test` `retainsConfirmedItemsAndDeletesWithoutOrphans()`
  - `@Test` `repairsMissingResolution()`
  - `@Test` `pagesHistoryAndItems()`
  - `@Test` `retainsPlayerDataWhenPurgingHistory()`
  - `@Test` `recoversOpenRunWithoutChangingFinishedItems()`
  - `@Test` `recoveryFailureRollsBackCurrentRun()`

#### `PlayerImageStartupConfigurationTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/infraestructure/config/PlayerImageStartupConfigurationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `invokesRecovery()`
  - `@Test` `abortsStartupOnFailure()`

#### `PlayerImageControllerTest` (16 métodos declarados | 16 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/images/presentation/PlayerImageControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `completedSummary()`
  - `@Test` `partialSummary()`
  - `@Test` `rejectsConcurrentSync()`
  - `@Test` `rejectsAnonymousSync()`
  - `@Test` `globalFailure()`
  - `@Test` `invalidConfiguration()`
  - `@Test` `listsRuns()`
  - `@Test` `acceptsMinimumSize()`
  - `@Test` `readsRun()`
  - `@Test` `readsItems()`
  - `@Test` `rejectsInvalidPage()`
  - `@Test` `rejectsZeroSize()`
  - `@Test` `rejectsInvalidItemsPage()`
  - `@Test` `missingRun()`
  - `@Test` `missingItems()`
  - `@Test` `requiresJwt()`

### Módulo: `features/market`

#### `BuyOrderServiceTest` (31 métodos declarados | 35 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/BuyOrderServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rejectsPurchaseWhenLatestMetricsAreEmpty()`
  - `@Test` `fechaCompraDirectaConRelojDeMercado()`
  - `@Test` `fechaLiquidacionConRelojValidado()`
  - `@Test` `liquidaPublicacion()`
  - `@Test` `rechazaCompraPropia()`
  - `@Test` `conservaCompraDirecta()`
  - `@Test` `devuelveElRegistroConLosImportesCalculados()`
  - `@Test` `laPrimeraCompraNoNecesitaTenenciaPrevia()`
  - `@Test` `cadaSolicitudValidaEsUnaCompraNueva()`
  - `@Test` `elImporteMultiplicaPrecioYCantidad()`
  - `@Test` `elSuperusuarioNoPuedeComprar()`
  - `@Test` `unUsuarioNormalPuedeComprar()`
  - `@ParameterizedTest` `rechazaCantidadesFueraDeRango()`
  - `@Test` `aceptaLosExtremosDelRango()`
  - `@Test` `unIdentificadorNoPositivoNoEncuentraJugador()`
  - `@Test` `unIdentificadorInexistenteSeDistingue()`
  - `@Test` `unJugadorNoVisibleProduceOtroRechazo()`
  - `@Test` `unaCotizacionAjenaIncumpleElContrato()`
  - `@Test` `unaCotizacionAusenteSeRechaza()`
  - `@Test` `unPrecioNoPositivoSeRechaza()`
  - `@Test` `unaEstrategiaAusenteNoImpideLaCompra()`
  - `@Test` `rechazaCantidadSuperiorAlInventario()`
  - `@Test` `rechazaUnaCompraSinInventarioSuficiente()`
  - `@Test` `unPrecioQueDesbordaSeRechaza()`
  - `@Test` `rechazaLaCompraDirecta()`
  - `@Test` `rechazaLaCompraDeUnaPublicacion()`
  - `@Test` `elRecalculoNoAlteraSaldosNiTenencias()`
  - `@Test` `invalidatesOfficialMarketAfterPurchase()`
  - `@Test` `invalidatesP2PMarketAfterPurchase()`
  - `@Test` `preservesReadsWhenOfficialPurchaseFails()`
  - `@Test` `preservesReadsWhenP2PPurchaseFails()`

#### `MarketTrendsServiceTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/MarketTrendsServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `distinguishesNoActivityFromBalancedTransactions()`

#### `OfficialBuybackServiceTest` (18 métodos declarados | 22 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/OfficialBuybackServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `devuelveElComprobanteConElImporteNeto()`
  - `@Test` `redondeaElPrecioNetoHaciaArriba()`
  - `@Test` `multiplicaCantidadPorPrecioNeto()`
  - `@ParameterizedTest` `rechazaCantidadFueraDeRango()`
  - `@Test` `aceptaLosExtremosDelRango()`
  - `@Test` `elSuperusuarioNoPuedeVender()`
  - `@Test` `excluyeLosTokensReservados()`
  - `@Test` `rechazaVenderMasTokensDeLosPoseidos()`
  - `@Test` `rechazaLaVentaSinSaldoDelSuperusuario()`
  - `@Test` `unRechazoNoDejaCambiosParciales()`
  - `@Test` `rechazaJugadorInexistente()`
  - `@Test` `rechazaJugadorNoVisible()`
  - `@Test` `rechazaCotizacionAusente()`
  - `@Test` `rechazaCotizacionNoPositiva()`
  - `@Test` `rechazaCotizacionAjena()`
  - `@Test` `rechazaLaVenta()`
  - `@Test` `invalidatesOfficialMarketAfterSale()`
  - `@Test` `preservesReadsWhenSaleFails()`

#### `OfficialBuybackZeroPriceServiceTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/OfficialBuybackZeroPriceServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `rechazaAntesDeLiquidar()`

#### `OfficialMarketCatalogServiceTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/OfficialMarketCatalogServiceTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `usesLightweightCountWithoutFinancialFilters()`
  - `@Test` `usesQuoteAwareCountWhenFinancialFiltersPresent()`
  - `@Test` `returnsEmptyListWhenOffsetExceedsTotalElements()`
  - `@Test` `mapsSportsAndQuoteFields()`
  - `@Test` `mapsGlobalPriceRange()`
  - `@Test` `cachesByCompleteQuery()`

#### `P2PMarketCatalogServiceTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/P2PMarketCatalogServiceTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `emptyCatalogWhenNoElements()`
  - `@Test` `catalogWithPlayers()`
  - `@Test` `reusesResultForSameViewerAndQuery()`
  - `@Test` `separatesViewerAndQueryKeys()`
  - `@Test` `reloadsAfterCacheIsCleared()`

#### `SuperuserProvisioningServiceTest` (9 métodos declarados | 9 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/SuperuserProvisioningServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `creaElSuperuserConLaIdentidadConfigurada()`
  - `@Test` `normalizaElEmailConfigurado()`
  - `@Test` `almacenaLaContrasenaCifrada()`
  - `@Test` `noCreaUnSegundoSuperuserAlAprovisionarRepetidamente()`
  - `@Test` `rechazaAprovisionarConEmailOcupado()`
  - `@Test` `rechazaAprovisionarConOtraIdentidadExistente()`
  - `@Test` `recuperaElSuperuserPersistido()`
  - `@Test` `noEncuentraSuperuserAntesDeAprovisionarlo()`
  - `@Test` `rechazaAprovisionarCuandoEstaEstaDeshabilitada()`

#### `TokenListingServiceTest` (27 métodos declarados | 40 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/application/TokenListingServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rechazaCancelacionVendida()`
  - `@Test` `rechazaCancelacionVencida()`
  - `@Test` `cancelaUnaVez()`
  - `@Test` `rechazaTercero()`
  - `@Test` `consultaPublicacion()`
  - `@ParameterizedTest` `rechazaEstado()`
  - `@Test` `consultaPaginadaPropias()`
  - `@Test` `ocultaPublicacionCerrada()`
  - `@Test` `rejectsSaleWhenLatestMetricsAreEmpty()`
  - `@Test` `rechazaLaPublicacion()`
  - `@Test` `elRechazoNoConsumeLaTenencia()`
  - `@Test` `rechazaReservaTotal()`
  - `@Test` `mantienePrecioCongelado()`
  - `@Test` `distingueJugadorNoVisible()`
  - `@Test` `rechazaSinTenencia()`
  - `@ParameterizedTest` `rechazaPrecioInvalido()`
  - `@Test` `rechazaCotizacionAjena()`
  - `@Test` `publicaTokens()`
  - `@ParameterizedTest` `rechazaCantidad()`
  - `@Test` `rechazaSuperusuario()`
  - `@Test` `descuentaReservas()`
  - `@Test` `rechazaSinCotizacion()`
  - `@ParameterizedTest` `publicaPrecioDentroDeBanda()`
  - `@ParameterizedTest` `rechazaPrecioFueraDeBanda()`
  - `@Test` `compraUsaElPrecioCongelado()`
  - `@Test` `invalidatesP2PReadsAfterPublicationAndCancellation()`
  - `@Test` `preservesP2PReadsWhenPublicationFails()`

#### `MarketTransactionTest` (11 métodos declarados | 11 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/domain/models/MarketTransactionTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `conservaLaAuditoriaCompleta()`
  - `@Test` `aceptaComisionMinima()`
  - `@Test` `aceptaComisionMaxima()`
  - `@Test` `rechazaPrecioNetoRedondeadoACero()`
  - `@Test` `rechazaCantidadNoPositiva()`
  - `@Test` `rechazaCotizacionNoPositiva()`
  - `@Test` `rechazaComisionFueraDeRango()`
  - `@Test` `rechazaPrecioNetoNoPositivo()`
  - `@Test` `rechazaImporteIncoherente()`
  - `@Test` `rechazaImporteDesbordado()`
  - `@Test` `laCompraNoAplicaCamposDeVentaOficial()`

#### `PlayerTokenTest` (8 métodos declarados | 8 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/domain/models/PlayerTokenTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `construyeTenenciasEmitidaYVacia()`
  - `@Test` `rechazaUnaCantidadNegativa()`
  - `@Test` `restauraElEstadoPersistido()`
  - `@Test` `rechazaTransferirMasDeLaTenencia()`
  - `@Test` `rechazaCantidadesNoPositivas()`
  - `@Test` `conservaElTotalEntrePropietarios()`
  - `@Test` `permiteTransferirLaTenenciaCompleta()`
  - `@Test` `rechazaTransferirEntreJugadoresDistintos()`

#### `TokenListingTest` (12 métodos declarados | 19 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/domain/models/TokenListingTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `congelaPrecio()`
  - `@ParameterizedTest` `rechazaCantidad()`
  - `@ParameterizedTest` `rechazaPrecio()`
  - `@Test` `detectaDesbordamiento()`
  - `@ParameterizedTest` `aceptaLimitesDePrecio()`
  - `@ParameterizedTest` `rechazaPrecioFueraDeBanda()`
  - `@Test` `usaCotizacionVigenteSiSeOmitePrecio()`
  - `@Test` `comparaPreciosGrandesSinDesbordamiento()`
  - `@Test` `calculaFronteraExacta()`
  - `@Test` `vendeUnaVez()`
  - `@Test` `cancelaUnaVez()`
  - `@Test` `rechazaVencida()`

#### `UserCreditTest` (13 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/domain/models/UserCreditTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `asignaSaldosInicialesSegunElRol()`
  - `@Test` `restauraElSaldoPersistido()`
  - `@Test` `restauraLaMarcaDeTiempoPersistida()`
  - `@Test` `rechazaConstruirUnaCuentaNegativa()`
  - `@Test` `rechazaDebitarMasQueElSaldo()`
  - `@Test` `descuentaElImporteSolicitado()`
  - `@Test` `permiteDejarElSaldoEnCero()`
  - `@Test` `rechazaDebitarUnImporteNegativo()`
  - `@Test` `rechazaOverflowSinModificarLaCuenta()`
  - `@Test` `permiteAcreditarHastaElLimite()`
  - `@Test` `sumaElImporteRecibido()`
  - `@Test` `rechazaAcreditarUnImporteNegativo()`
  - `@Test` `informaCoberturaExactaDelSaldo()`

#### `BusinessMetricsRepositoryTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/BusinessMetricsRepositoryTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `classifiesFinancialRowsAndAddsEachVolumeOnce()`
  - `@Test` `returnsZeroTotalsWhenHistoryIsEmpty()`
  - `@Test` `countsCancelledListingsAndExcludesExpiredOnes()`

#### `MarketDomainPersistenceTest` (29 métodos declarados | 31 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/MarketDomainPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `conservaRecursos()`
  - `@Test` `revierteFalloDeAuditoria()`
  - `@Test` `ocultaJugadorNoVisible()`
  - `@Test` `elAltaConfirmaUsuarioYSaldoInicial()`
  - `@Test` `revierteElAltaCuandoPostgresRechazaLaCuentaDeCreditos()`
  - `@Test` `rechazaSaldoNegativo()`
  - `@Test` `elModeloRechazaUnSaldoNegativo()`
  - `@Test` `rechazaUnaEmisionConCantidadDistinta()`
  - `@Test` `rechazaUnaTenenciaDuplicada()`
  - `@Test` `rechazaCantidadNegativa()`
  - `@Test` `elModeloRechazaUnaCantidadNegativa()`
  - `@Test` `unaCompraRechazadaNoDejaRastro()`
  - `@Test` `unaCompraSinCreditosNoDejaRastro()`
  - `@Test` `unaCompraSinVendedorNoDejaRastro()`
  - `@ParameterizedTest` `unaCompraConCantidadInvalidaNoDejaRastro()`
  - `@Test` `unaCompraDeJugadorNoVisibleNoDejaRastro()`
  - `@Test` `unaCompraSinCotizacionNoDejaRastro()`
  - `@Test` `unaCompraConPrecioDeCotizacionInvalidoNoDejaRastro()`
  - `@Test` `reejecutarCreditosNoRestauraSaldo()`
  - `@Test` `reejecutarElBackfillDeEmisionesNoReponeInventario()`
  - `@ParameterizedTest` `revierteLaCompraCuandoPostgresRechazaLaAuditoria()`
  - `@Test` `revierteLaCompraCuandoDesbordaElVendedor()`
  - `@Test` `confirmaLaCompraEnElLimiteDelVendedor()`
  - `@Test` `registraElSnapshotAplicado()`
  - `@Test` `conservaEstrategiaAusenteEnNull()`
  - `@Test` `comprasSimultaneasDelUltimoToken()`
  - `@Test` `comprasSimultaneasSinDobleGasto()`
  - `@Test` `comprasSimultaneasSobreJugadoresDistintosSinDobleGasto()`
  - `@Test` `creacionConcurrenteDeLaPrimeraTenencia()`

#### `MarketTransactionBuybackPersistenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/MarketTransactionBuybackPersistenceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `guardaCotizacionYDescuento()`
  - `@Test` `laCompraPersisteColumnasNulas()`
  - `@Test` `laVentaRechazadaNoPersisteRegistro()`

#### `MarketTransactionTrendsRepositoryTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/MarketTransactionTrendsRepositoryTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `countsPurchasesAndSalesInsideHalfOpenWindow()`
  - `@Test` `returnsFivePlayersWithDeterministicTieBreak()`

#### `OfficialMarketQuoteEquivalenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/OfficialMarketQuoteEquivalenceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `matchesInitialQuote()`
  - `@Test` `matchesRecomputedOverCarriedForwardOnSameDate()`
  - `@Test` `matchesAcrossMultiplePlayersWithDifferentHistories()`

#### `OfficialMarketRepositoryTest` (9 métodos declarados | 9 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/OfficialMarketRepositoryTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `filtersByNameInsensitiveToAccentsAndCase()`
  - `@Test` `filtersByQuoteAvailability()`
  - `@Test` `filtersByPriceRange()`
  - `@Test` `placesNullsLastInPriceOrdering()`
  - `@Test` `deterministicTieBreakByIdAscending()`
  - `@Test` `countsWithoutFinancialFilters()`
  - `@Test` `mutuallyExclusiveFiltersReturnZeroCount()`
  - `@Test` `findsGlobalPriceRange()`
  - `@Test` `inspectsExecutionPlanDiagnostically()`

#### `PlayerTokenEmissionPersistenceTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/PlayerTokenEmissionPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `emiteUnaSolaVezDesdeElCatalogo()`
  - `@Test` `actualizaElCatalogoSinReponerInventarioVendido()`

#### `SuperuserMarketRecoveryPersistenceTest` (5 métodos declarados | 8 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/SuperuserMarketRecoveryPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `recuperaPendientesUnaSolaVez()`
  - `@ParameterizedTest` `recuperaConPropietarioExistente()`
  - `@ParameterizedTest` `conservaInventarioYFinanzasTrasComprar()`
  - `@ParameterizedTest` `rechazaInventarioInconsistente()`
  - `@Test` `revierteTodoSiPostgresRechazaLaTenencia()`

#### `TokenListingConcurrencyTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/TokenListingConcurrencyTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rechazaCompraVencidaDuranteEspera()`
  - `@Test` `conservaTenenciaHastaCommit()`
  - `@Test` `compiteConCancelacion()`
  - `@Test` `liquidaUnaVez()`
  - `@Test` `evitaSobreventa()`

#### `TokenListingExpirationPersistenceTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/TokenListingExpirationPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rechazaFrontera()`
  - `@Test` `noRevalidaAlFinal()`

#### `TokenListingPersistenceTest` (13 métodos declarados | 18 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/TokenListingPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `liberaReservaSinTransferir()`
  - `@Test` `filtraEstadoEfectivo()`
  - `@Test` `filtraSinVisibilidad()`
  - `@ParameterizedTest` `indistinguibilidadDeCierres()`
  - `@Test` `rechazaSaldoInsuficiente()`
  - `@Test` `rechazaCuentaAusente()`
  - `@Test` `rechazaTenenciaInsuficiente()`
  - `@Test` `reservaSinTransferir()`
  - `@Test` `respetaDisponibilidad()`
  - `@Test` `expiraReserva()`
  - `@ParameterizedTest` `rechazaRestricciones()`
  - `@Test` `conservaReferencias()`
  - `@Test` `rechazaVencimientoInvalido()`

#### `TokenListingVisibilityPersistenceTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/TokenListingVisibilityPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `hidesListingWhenLatestMetricsAreEmpty()`
  - `@Test` `conservaHistorialPropio()`

#### `OfficialBuybackPropertiesTest` (3 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/config/OfficialBuybackPropertiesTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `aceptaComisionMinima()`
  - `@Test` `aceptaComisionMaxima()`
  - `@ParameterizedTest` `rechazaComisionFueraDeRango()`

#### `SuperuserInitializationTest` (7 métodos declarados | 12 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/config/SuperuserInitializationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `rechazaConfiguracionHabilitadaEIncompleta()`
  - `@Test` `admiteConfiguracionDeshabilitadaVacia()`
  - `@Test` `conservaLosValoresConfigurados()`
  - `@Test` `noExponeLosValoresSensiblesEnLaRepresentacion()`
  - `@Test` `noCreaSuperuserCuandoEstaDeshabilitada()`
  - `@Test` `aprovisionaSuperuserCuandoEstaHabilitada()`
  - `@Test` `repiteLaProvisionEnCadaArranque()`

#### `SuperuserStartupEnabledTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/infraestructure/config/SuperuserStartupEnabledTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `creaElSuperuserDuranteElArranque()`
  - `@Test` `elSuperuserPuedeIniciarSesion()`
  - `@Test` `almacenaCifradaLaContrasenaConfigurada()`
  - `@Test` `reejecutarLaProvisionNoCreaUnSegundoSuperuser()`

#### `ListingControllerTest` (15 métodos declarados | 37 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/ListingControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `cancelaPublicacion()`
  - `@ParameterizedTest` `rechazaCancelacion()`
  - `@Test` `exigeSesionCancelacion()`
  - `@Test` `listaPropiasSinFiltro()`
  - `@Test` `listaMercado()`
  - `@Test` `consultaDetalle()`
  - `@ParameterizedTest` `filtraPropias()`
  - `@ParameterizedTest` `rechazaFiltro()`
  - `@Test` `ocultaDetalle()`
  - `@ParameterizedTest` `exigeSesionConsulta()`
  - `@Test` `noExponePublicacionAlternativa()`
  - `@Test` `devuelvePublicacion()`
  - `@ParameterizedTest` `rechazaEstructura()`
  - `@ParameterizedTest` `traduceRechazos()`
  - `@Test` `exigeSesion()`

#### `MarketTrendsControllerTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/MarketTrendsControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `returnsMarketTrendsResponse()`

#### `OfficialMarketControllerTest` (22 métodos declarados | 22 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/OfficialMarketControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `returnsPagedOfficialCatalogWithQuotes()`
  - `@Test` `returnsNullQuoteWhenPlayerHasNoQuotes()`
  - `@Test` `returnsNullVariationPercentageWhenPreviousPriceNonPositive()`
  - `@Test` `returnsZeroVariationPercentageWhenPricesIdentical()`
  - `@Test` `rejectsInvertedPriceRange()`
  - `@Test` `rejectsNegativeMinPrice()`
  - `@Test` `rejectsNegativeMaxPrice()`
  - `@Test` `rejectsNegativePageNumber()`
  - `@Test` `rejectsZeroPageSize()`
  - `@Test` `rejectsExcessivePageSize()`
  - `@Test` `rejectsUnknownSortProperty()`
  - `@Test` `rejectsInvalidSortDirection()`
  - `@Test` `rejectsMultipleSortParameters()`
  - `@Test` `rejectsInvalidParameterType()`
  - `@Test` `rejectsUnauthenticatedRequest()`
  - `@Test` `confirmaLaVenta()`
  - `@Test` `rechazaVentaSinAutenticacion()`
  - `@Test` `rechazaVentaDelSuperusuario()`
  - `@Test` `rechazaCantidadInvalida()`
  - `@Test` `rechazaTenenciaInsuficiente()`
  - `@Test` `rechazaSaldoInsuficienteDelSuperusuario()`
  - `@Test` `rechazaCuerpoEstructural()`

#### `OfficialMarketMapperTest` (13 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/OfficialMarketMapperTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `toQueryDefaultValues()`
  - `@Test` `toQueryValidFullParameters()`
  - `@Test` `toQueryTrimsBlankNameToNull()`
  - `@Test` `toQueryInvalidPagination()`
  - `@Test` `toQueryInvalidPageSize()`
  - `@Test` `toQueryInvalidPriceRange()`
  - `@Test` `toQueryInvalidSort()`
  - `@Test` `toResponsePage()`
  - `@Test` `toResponseCatalog()`
  - `@Test` `toResponsePlayerWithoutQuote()`
  - `@Test` `toDomainFromProjection()`
  - `@Test` `toDomainEqualPriceZeroVariation()`
  - `@Test` `toDomainWithoutQuote()`

#### `OrderControllerTest` (30 métodos declarados | 53 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/OrderControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `compraPublicacionCompleta()`
  - `@ParameterizedTest` `rechazaIdentificador()`
  - `@ParameterizedTest` `noDerivaIdentificadorInexistente()`
  - `@ParameterizedTest` `traduceRechazo()`
  - `@Test` `devuelveElContratoCompleto()`
  - `@Test` `tomaElCompradorDeLaSesion()`
  - `@Test` `sinSesionRespondeNoAutorizado()`
  - `@Test` `superusuarioRecibeProhibido()`
  - `@Test` `jugadorInexistenteRespondeNoEncontrado()`
  - `@Test` `jugadorNoVisibleRespondeNoVisible()`
  - `@ParameterizedTest` `cantidadInvalidaRespondePeticionInvalida()`
  - `@Test` `cotizacionAusenteRespondeConflicto()`
  - `@Test` `precioNoPositivoRespondeConflicto()`
  - `@Test` `falloInternoRespondeErrorGenerico()`
  - `@Test` `violacionDelContratoDeCotizacionRespondeErrorGenerico()`
  - `@Test` `vendedorAusenteRespondeErrorGenerico()`
  - `@Test` `elRechazoPorStockNoExponeExistencias()`
  - `@Test` `elRechazoPorCreditosNoExponeSaldo()`
  - `@Test` `unRechazoDeCreditosDelDominioTambienEsGenerico()`
  - `@Test` `cuerpoIlegibleRespondePeticionInvalida()`
  - `@Test` `campoAusenteRespondePeticionInvalida()`
  - `@ParameterizedTest` `identificadorNoNumericoRespondePeticionInvalida()`
  - `@Test` `cantidadAusenteRespondePeticionInvalida()`
  - `@ParameterizedTest` `cantidadNoEnteraRespondePeticionInvalida()`
  - `@ParameterizedTest` `cantidadValidaContinuaLasValidaciones()`
  - `@ParameterizedTest` `unaSolicitudValidaAlcanzaAlService()`
  - `@Test` `aceptaPrecioExplicito()`
  - `@Test` `omitePrecioUnitario()`
  - `@Test` `rechazaPrecioFueraDeBanda()`
  - `@ParameterizedTest` `rechazaRepresentacionEstructuralInvalida()`

#### `P2PMarketControllerTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/P2PMarketControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `getP2PCatalogOk()`
  - `@Test` `getP2PCatalogInvalidSort()`
  - `@Test` `getP2PCatalogInvalidPagination()`
  - `@Test` `getP2PCatalogInvalidPageSize()`
  - `@Test` `getP2PCatalogInvalidPriceRange()`

#### `P2PMarketMapperTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/P2PMarketMapperTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `toQueryDefaultValues()`
  - `@Test` `toQuerySortValidation()`
  - `@Test` `toQueryRangesAndPagination()`
  - `@Test` `toResponseCatalog()`

#### `OrderBuyRequestDeserializerTest` (6 métodos declarados | 12 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/presentation/dtos/request/OrderBuyRequestDeserializerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `deserializeDirectPurchase()`
  - `@Test` `deserializeP2PPurchase()`
  - `@Test` `rejectNonIntegralListingId()`
  - `@Test` `rejectNonObject()`
  - `@Test` `deserializeP2PIgnoresExtraneousFields()`
  - `@ParameterizedTest` `rejectNonIntegralOrInvalidListingIdFormats()`

#### `BuyOrderAuthorizationTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/security/BuyOrderAuthorizationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `elSuperusuarioPersistenteRecibeProhibido()`
  - `@Test` `elUsuarioNormalCompletaLaCompra()`
  - `@Test` `laSesionSeValidaPorIdentidadPersistida()`
  - `@Test` `laAusenciaDeSesionSeRechaza()`

#### `MarketTrendsAuthorizationTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/security/MarketTrendsAuthorizationTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `rejectsRequestWithoutToken()`

#### `TokenListingAuthorizationTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/market/security/TokenListingAuthorizationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rechazaPublicacionSuperusuario()`
  - `@Test` `ignoraClaimSuperusuario()`
  - `@Test` `rechazaCompraSuperusuario()`

### Módulo: `features/monitoring`

#### `ActuatorMetricsHttpIntegrationTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/monitoring/presentation/ActuatorMetricsHttpIntegrationTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `devuelveMetricasIgualesConCualquierEstadoDeJwt()`
  - `@Test` `exponeSoloElEstadoMinimoDeSalud()`

#### `ActuatorMonitoringSecurityIntegrationTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/monitoring/security/ActuatorMonitoringSecurityIntegrationTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `permiteConsultaAnonima()`
  - `@Test` `permiteConsultarInfoAnonimamenteSinDatosSensibles()`
  - `@Test` `rechazaEndpointsNoExpuestosParaIdentidadAutenticada()`
  - `@Test` `rechazaConsultaAnonimaDeUsuarioActual()`

### Módulo: `features/portfolio`

#### `FinancialPositionServiceTest` (10 métodos declarados | 10 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/application/FinancialPositionServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `reconstruyeHistorialPropio()`
  - `@Test` `publicarNoEsVender()`
  - `@Test` `valoraEmision()`
  - `@Test` `adquiereLoteUnico()`
  - `@Test` `omiteLoteVacio()`
  - `@Test` `ausenciaNoEsFallo()`
  - `@Test` `propagaFallo()`
  - `@Test` `rechazaClaveAjena()`
  - `@Test` `rechazaSobreventaHistorica()`
  - `@Test` `conservaInstantaneaDuranteCompra()`

#### `OperationHistoryServiceTest` (7 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/application/OperationHistoryServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `conservaOperacionesSinMetricasRecientes()`
  - `@Test` `interpretaRolesValoresYPerfil()`
  - `@Test` `aplicaCriterios()`
  - `@Test` `devuelveHistorialVacio()`
  - `@Test` `rechazaCriteriosInvalidos()`
  - `@Test` `rechazaRangoInvalido()`
  - `@Test` `rechazaSubjectSinUsuario()`

#### `PortfolioServiceTest` (21 métodos declarados | 21 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/application/PortfolioServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `conservaTenenciaSinMetricasRecientes()`
  - `@Test` `informaPosicionAbierta()`
  - `@Test` `reservaTokensVigentes()`
  - `@Test` `portfolioVacio()`
  - `@Test` `posicionEmitidaDelSuperusuario()`
  - `@Test` `posicionSinCotizacion()`
  - `@Test` `posicionCerrada()`
  - `@Test` `jugadorInactivo()`
  - `@Test` `divergenciaEntreTenenciaYReconstruccion()`
  - `@Test` `consultaNoEscribe()`
  - `@Test` `filtraPorEstado()`
  - `@Test` `paginaElConjuntoFiltrado()`
  - `@Test` `paginaFueraDeRango()`
  - `@Test` `resumenIndependienteDelFiltroYDeLaPagina()`
  - `@Test` `ordenaSinCotizacionDespuesDeValoradas()`
  - `@Test` `ordenaCerradasPorNombre()`
  - `@Test` `ordenaPorValorActual()`
  - `@Test` `calculaPorcentajes()`
  - `@Test` `porcentajeIndefinido()`
  - `@Test` `rechazaParametrosInvalidos()`
  - `@Test` `rechazaEstadoDesconocido()`

#### `FinancialPositionCalculatorTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/domain/models/FinancialPositionCalculatorTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `ordenaHistorial()`
  - `@Test` `aplicaEmisionAntesDeVenta()`
  - `@Test` `rechazaDatosIncoherentes()`
  - `@Test` `calculaTercioSinRedondeoIntermedio()`
  - `@Test` `propagaAusencia()`
  - `@Test` `admiteVacio()`

#### `PlayerFinancialPositionTest` (7 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/domain/models/PlayerFinancialPositionTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `ponderaComprasYVenta()`
  - `@Test` `conservaResiduoYCiclos()`
  - `@Test` `emisionSinCompraFicticia()`
  - `@Test` `admitePerdidas()`
  - `@Test` `rechazaEntradasInvalidas()`
  - `@Test` `valoraConSnapshot()`
  - `@Test` `ausenciaNoEsCero()`

#### `FinancialPositionPersistenceTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/infraestructure/FinancialPositionPersistenceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `ordenaAmbosRoles()`
  - `@Test` `consultaEmisionesEIndice()`
  - `@Test` `evitaNMasUnoYEscrituras()`
  - `@Test` `conservaSnapshotEntreConsultas()`

#### `OperationHistoryPersistenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/infraestructure/OperationHistoryPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `paginaOperacionesPropias()`
  - `@Test` `filtraContenidoYAgregados()`
  - `@Test` `paginaSinDuplicados()`

#### `PortfolioPersistenceTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/infraestructure/PortfolioPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `devuelveTenenciasDelPropietario()`
  - `@Test` `aislaElPropietario()`
  - `@Test` `agrupaReservasVigentes()`
  - `@Test` `sinReservas()`
  - `@Test` `devuelveJugadoresConEquipo()`

#### `OperationHistoryControllerTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/presentation/OperationHistoryControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `devuelveContratoCompleto()`
  - `@Test` `propagaCriterios()`
  - `@Test` `rechazaFormatoInvalido()`
  - `@Test` `rechazaSinJwt()`
  - `@Test` `aislaIdentidad()`

#### `PortfolioControllerTest` (7 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/portfolio/presentation/PortfolioControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `entregaPosicionHistorica()`
  - `@Test` `devuelveElPortfolio()`
  - `@Test` `exigeSesion()`
  - `@Test` `trasladaParametros()`
  - `@Test` `rechazaParametroInvalido()`
  - `@Test` `traduceErrorDeIntegridad()`
  - `@Test` `traduceIndisponibilidadDeCotizaciones()`

### Módulo: `features/quote`

#### `MarketDemandOnlyRecalculationServiceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/application/MarketDemandOnlyRecalculationServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `recalculatesPopulationWithoutResolvingSportsScores()`
  - `@Test` `recordsUnchangedQuotesWithoutMarketActivity()`
  - `@Test` `continuesAfterIndividualPublicationFailure()`

#### `QuoteAutomaticRecalculationFailureTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/application/QuoteAutomaticRecalculationFailureTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `retriesManuallyWithoutFinishedSummary()`
  - `@Test` `rejectsUninitializedMarketWithoutConsumingDate()`
  - `@Test` `recordedIndividualFailuresAllowManualRetry()`

#### `QuoteMarketInitializationServiceTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/application/QuoteMarketInitializationServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `initializationAlongsidePublicationKeepsAnchor()`
  - `@Test` `concurrentInitializationIsIdempotent()`
  - `@Test` `initializesEveryPricablePlayer()`
  - `@Test` `skipsPlayersWithoutReportedMetrics()`
  - `@Test` `repeatsInitializationOnTheSameMarketDate()`
  - `@Test` `rejectsAnotherMarketDate()`

#### `QuoteQueryServiceTest` (16 métodos declarados | 17 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/application/QuoteQueryServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `oldScoreHasSeparateDailyValidity()`
  - `@Test` `delayedRunCannotRewriteFutureQuote()`
  - `@Test` `returnsHistoryOrdered()`
  - `@Test` `returnsEmptyHistoryWithoutQuotes()`
  - `@ParameterizedTest` `bothEntriesPublishEquivalentPrices()`
  - `@Test` `returnsCurrentQuote()`
  - `@Test` `reportsMissingCurrentQuote()`
  - `@Test` `returnsQuoteOnDate()`
  - `@Test` `reportsMissingQuoteBeforeFirstDate()`
  - `@Test` `recomputedPrecedesCarriedForward()`
  - `@Test` `filteredPagePreservesGlobalPosition()`
  - `@Test` `ordersPlayersByCurrentPrice()`
  - `@Test` `showsCarriedForwardPrice()`
  - `@Test` `excludesPlayersWithoutMetrics()`
  - `@Test` `showsSingleEntryWhenRowsTie()`
  - `@Test` `showsSingleEntryWithEveryOrigin()`

#### `QuoteRecalculationServiceTest` (13 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/application/QuoteRecalculationServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `invalidatesReadsAfterSuccessfulRecalculation()`
  - `@Test` `preservesReadsWhenRecalculationFails()`
  - `@Test` `incorporatesMarketDemandWithSportsScore()`
  - `@Test` `preservesCarryForwardWithoutSportsScore()`
  - `@Test` `neutralScoreIsRecomputed()`
  - `@Test` `acceptsRepeatedRun()`
  - `@Test` `reusesOldScoreNextDay()`
  - `@Test` `carriesWithoutScore()`
  - `@Test` `updatesInitialDay()`
  - `@Test` `lateScoreReplacesDailyQuote()`
  - `@Test` `concurrentRunsPublishBothCalculations()`
  - `@Test` `fixesUtcDayAtStart()`
  - `@Test` `preservesRejectionPrecedence()`

#### `PlayerQuoteTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/domain/models/PlayerQuoteTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `preservesNullMarketAuditForHistoricalQuote()`
  - `@Test` `createsMarketDemandQuoteWithAuditComponents()`
  - `@Test` `rejectsMarketDemandQuoteWithSportData()`
  - `@Test` `rejectsPartialMarketAudit()`

#### `QuoteAdjustmentTest` (17 métodos declarados | 26 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/domain/models/QuoteAdjustmentTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `calculatesBoundedMarketDemandFactor()`
  - `@Test` `calculatesAndRoundsHalfUp()`
  - `@Test` `capsIncrease()`
  - `@Test` `capsDecrease()`
  - `@Test` `appliesMinimumFloor()`
  - `@Test` `composesSportAndMarketMultipliersBeforeCap()`
  - `@Test` `appliesMinimumFloorAfterCombinedAdjustment()`
  - `@Test` `calculatesMarketDemandWithoutSportsImpact()`
  - `@Test` `leavesPriceUnchangedWithZeroDemand()`
  - `@Test` `appliesMarketCapAndPriceFloor()`
  - `@Test` `rejectsInvalidCurrentPriceInCompound()`
  - `@Test` `rejectsNullParametersInCompound()`
  - `@Test` `rejectsInvalidMinPriceFloorInCompound()`
  - `@Test` `rejectsInvalidCurrentPriceInMarketDemand()`
  - `@ParameterizedTest` `rejectsInvalidVariationCapInMarketDemand()`
  - `@Test` `rejectsNullCapOrInvalidFloorInMarketDemand()`
  - `@Test` `acceptsMaxVariationCapInMarketDemand()`

#### `QuoteExecutionTest` (14 métodos declarados | 16 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/domain/models/QuoteExecutionTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `rejectsMissingOrigin()`
  - `@Test` `defaultsLegacyExecutionToSportAndMarket()`
  - `@Test` `createsMarketOnlyExecutionWithoutSportParameters()`
  - `@Test` `rejectsMarketOnlyExecutionWithoutWindow()`
  - `@Test` `derivesSuccessfulResult()`
  - `@Test` `derivesIndividualFailure()`
  - `@Test` `rejectsUnfinishedResultAndRepeatedClose()`
  - `@Test` `rejectsNullContextAttributes()`
  - `@Test` `validatesSportAndMarketConstraints()`
  - `@Test` `validatesMarketDemandOnlyConstraints()`
  - `@ParameterizedTest` `rejectsInvalidVariationCap()`
  - `@Test` `rejectsInvalidMinPriceFloor()`
  - `@Test` `rejectsCounterInconsistencies()`
  - `@Test` `validatesCompleteMethodArguments()`

#### `PlayerQuoteMigrationTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/PlayerQuoteMigrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `requiresAuditReferenceByOrigin()`
  - `@Test` `allowsOneRowPerPlayerDateAndOrigin()`
  - `@Test` `rejectsNonPositivePrice()`
  - `@Test` `rejectsInitialRowWithStrategy()`
  - `@Test` `rejectsRecomputedRowWithoutTraceability()`
  - `@Test` `rejectsCarriedForwardRowWithScore()`

#### `QuoteExecutionPersistenceTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/QuoteExecutionPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `queriesOnlyFinishedInTotalOrder()`
  - `@Test` `requiresExplicitValidOrigin()`
  - `@Test` `rejectsDuplicateDate()`
  - `@Test` `allowsRepeatedManualExecutions()`
  - `@Test` `rejectedExecutionLeavesNoRow()`
  - `@Test` `concurrentExecutionsLeaveOneRow()`

#### `QuoteMarketDemandAuditPersistenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/QuoteMarketDemandAuditPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preservesHistoricalNullAuditFields()`
  - `@Test` `allowsMarketOnlyExecutionAndQuoteAudit()`
  - `@Test` `rejectsInvalidMarketOnlyExecutionParameters()`

#### `QuoteMarketOperationPersistenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/QuoteMarketOperationPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `consumeElPrecioYElInstantePersistidos()`
  - `@Test` `replacesDailyCalculationAndAuditReference()`
  - `@Test` `elRecalculoNoAlteraElMercado()`

#### `QuoteRankingPersistenceTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/QuoteRankingPersistenceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `ranksLatestEligibleMetrics()`
  - `@Test` `selectsLatestAndPaginates()`
  - `@Test` `filtersAfterNumbering()`

#### `QuoteSportAndMarketPersistenceTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/QuoteSportAndMarketPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `persistsCombinedCalculationComponents()`

#### `RepositoryQuoteSourceTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/RepositoryQuoteSourceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `batchPreservesDailyCarriedQuote()`
  - `@Test` `devuelveLaUltimaFilaDelJugador()`
  - `@Test` `devuelveVacioSinCotizacion()`
  - `@Test` `conservaElInstanteDeCalculo()`
  - `@Test` `conservaLaVersionNulaDeLaFilaInicial()`

#### `QuotePropertiesTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/config/QuotePropertiesTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `bindsDefaults()`
  - `@Test` `overridesConfiguration()`
  - `@Test` `rejectsUnknownStrategy()`
  - `@Test` `rejectsInvalidCronAtStartup()`

#### `AutomaticQuoteRecalculationSchedulerTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/infraestructure/scheduling/AutomaticQuoteRecalculationSchedulerTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `skipsAlreadyRegisteredAutomaticExecution()`
  - `@Test` `rejectsUninitializedMarket()`
  - `@Test` `failureDoesNotDisableNextTrigger()`
  - `@Test` `triggersAutomaticRecalculation()`
  - `@Test` `disabledTriggerDoesNothing()`
  - `@Test` `delegatesRepeatedTriggers()`

#### `MarketDemandRecalculationControllerTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/presentation/MarketDemandRecalculationControllerTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `returnsMarketOnlyExecution()`
  - `@Test` `rejectsRequestWithoutJwt()`
  - `@Test` `rejectsAuthenticatedNonSuperuser()`

#### `PlayerQuoteControllerTest` (17 métodos declarados | 17 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/presentation/PlayerQuoteControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `returnsHistory()`
  - `@Test` `returnsEmptyHistory()`
  - `@Test` `returnsQuoteOnDate()`
  - `@Test` `translatesMissingQuote()`
  - `@Test` `returnsCurrentQuote()`
  - `@Test` `translatesMissingCurrentQuote()`
  - `@Test` `returnsRanking()`
  - `@Test` `returnsEmptyRanking()`
  - `@Test` `rejectsMalformedIdentifier()`
  - `@Test` `rejectsMalformedDate()`
  - `@Test` `rejectsUnauthorizedRequests()`
  - `@Test` `preservesNullableIdentificationAndOutOfRangeTotals()`
  - `@Test` `hidesTechnicalFailure()`
  - `@Test` `returnsGlobalPositionsAndIdentification()`
  - `@Test` `defaultsAndEmptyPage()`
  - `@Test` `rejectsInvalidPaginationAndFilters()`
  - `@Test` `requiresJwt()`

#### `QuoteControllerTest` (13 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/quote/presentation/QuoteControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `returnsMarketState()`
  - `@Test` `usesDefaultMarketDateWithoutBody()`
  - `@Test` `translatesAlreadyInitialized()`
  - `@Test` `rejectsUnauthorizedRequest()`
  - `@Test` `returnsMultipleDailyExecutions()`
  - `@Test` `returnsExecutionSummary()`
  - `@Test` `returnsExecutionsByDate()`
  - `@Test` `acceptsRepeatedHttpRuns()`
  - `@Test` `returnsFailedExecutionWithoutInternalDetails()`
  - `@Test` `returnsAutomaticFailureAndEmptyDate()`
  - `@Test` `rejectsInvalidExecutionDate()`
  - `@Test` `rejectsBothRoutesWithoutJwt()`
  - `@Test` `translatesControlledRejections()`

### Módulo: `features/ranking`

#### `ScoreRankingQueryServiceTest` (15 métodos declarados | 15 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/ranking/application/ScoreRankingQueryServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `cachesByCompleteQuery()`
  - `@Test` `normalizesFilters()`
  - `@Test` `returnsPodiumAndGlobalTotal()`
  - `@Test` `filteredPagePreservesGlobalPosition()`
  - `@Test` `ordersEntriesAndAssignsPositions()`
  - `@Test` `maintainsTotalOrderAcrossRepeatedQueries()`
  - `@Test` `returnsAttributePage()`
  - `@Test` `exposesAttributeFinalScore()`
  - `@Test` `returnsEmptyPageWithHeader()`
  - `@Test` `preservesOptionsWithoutMatches()`
  - `@Test` `returnsEmptyPageWithoutExecution()`
  - `@Test` `preservesTotalsOutsideRange()`
  - `@Test` `returnsNullHeaderWithoutExecutions()`
  - `@Test` `returnsHeaderWithoutValuations()`
  - `@Test` `returnsEmptyRankingWhenAllPlayersWereCarriedForward()`

#### `ScoreRankingQueryTest` (11 métodos declarados | 11 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/ranking/infraestructure/ScoreRankingQueryTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `combinesFiltersAndPreservesGlobalOptions()`
  - `@Test` `ignoresNewerOpenExecution()`
  - `@Test` `includesPlayerWithMetricsFromOneLatestSource()`
  - `@Test` `paginatesBothStrategiesWithGlobalPositions()`
  - `@Test` `treatsWildcardsAsLiteral()`
  - `@Test` `excludesValuationsWithEmptyLatestMetrics()`
  - `@Test` `selectsLatestValuationAndOrdersTies()`
  - `@Test` `ordersAttributeScoresAndExcludesPlayersWithoutQuotes()`
  - `@Test` `maintainsPositionalOrderAcrossMultipleTieGroups()`
  - `@Test` `maintainsAttributeOrderAcrossMultipleTieGroups()`
  - `@Test` `selectsLatestExecutionByQuoteDate()`

#### `ScoreRankingControllerTest` (10 métodos declarados | 10 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/ranking/presentation/ScoreRankingControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `returnsPageWithPlayer()`
  - `@Test` `returnsEmptyPage()`
  - `@Test` `returnsOutsidePageWithTotals()`
  - `@Test` `returnsEmptyFilteredPageWithOptions()`
  - `@Test` `forwardsDocumentedParameters()`
  - `@Test` `rejectsNegativePage()`
  - `@Test` `rejectsInvalidSizes()`
  - `@Test` `rejectsMissingJwt()`
  - `@Test` `rejectsInvalidJwt()`
  - `@Test` `returnsInternalError()`

### Módulo: `features/statistics`

#### `PlayerStatisticsQueryServiceTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/PlayerStatisticsQueryServiceTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `composesIndividualSnapshot()`
  - `@Test` `returnsNoData()`
  - `@Test` `hidesPlayerWithoutMetrics()`
  - `@Test` `hidesInactivePlayer()`

#### `JsonStatisticsUpdateServiceTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/json/JsonStatisticsUpdateServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `confirmaJugadorJson()`
  - `@Test` `metricaNoPublicadaQuedaNula()`
  - `@Test` `noRepiteConfirmadoDelMismoDia()`
  - `@Test` `reconfirmaSinContextoResuelto()`
  - `@Test` `nuevaCampanaPermiteRepeticion()`

#### `ExtractionPopulationExecutorTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/scraping/ExtractionPopulationExecutorTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `recoversRecentOrphan()`
  - `@Test` `preservesInitialDateBeyondOldBudget()`
  - `@Test` `continuesAfterTimeouts()`
  - `@Test` `rejectsConcurrentRunUntilCleanup()`

#### `HeadedBrowserStartupTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/scraping/HeadedBrowserStartupTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `startsWithoutBrowser()`
  - `@Test` `browserFailureDoesNotBlockCatalog()`

#### `PlayerStatisticsExtractionServiceTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/scraping/PlayerStatisticsExtractionServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `confirmaJugadorYContextos()`
  - `@Test` `falloNoConfirmaDatosParciales()`
  - `@Test` `rechazaJugadorSinReferencia()`
  - `@Test` `rejectsClosedRun()`

#### `PlayerStatisticsSynchronizationServiceTest` (27 métodos declarados | 27 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/shared/PlayerStatisticsSynchronizationServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `scrapingAutomaticoComunicaDobleFallo()`
  - `@Test` `scrapingManualConservaContratoAnteDobleFallo()`
  - `@Test` `falloDeCierreSinErrorPrevio()`
  - `@Test` `falloInesperadoPermiteReanudarManual()`
  - `@Test` `interrupcionCoordinadorCierraCampana()`
  - `@Test` `falloDeCierreNoOcultaErrorPrincipal()`
  - `@Test` `scrapingManualDisponibleTrasFalloAutomatico()`
  - `@Test` `jsonInterrumpidoPorProveedor()`
  - `@Test` `jsonFallidoComunicaEstado()`
  - `@Test` `scrapingCompletoConservaEntradaManual()`
  - `@Test` `jsonCompletoConservaEntradaManual()`
  - `@Test` `jsonParcialNoOcultaCorteGlobal()`
  - `@Test` `jsonManualConservaResumenParcial()`
  - `@Test` `jsonParcialIndividualContinua()`
  - `@Test` `scrapingFallidoComunicaEstado()`
  - `@Test` `scrapingInterrumpidoComunicaCausa()`
  - `@Test` `jsonInterrumpidoNoContinua()`
  - `@Test` `scrapingParcialContinua()`
  - `@Test` `orphanRecoveryPreservesCompletedPlayers()`
  - `@Test` `noDataConContextoResuelto()`
  - `@Test` `recorrePoblacionCompleta()`
  - `@Test` `falloPuntualNoInvalidaElResto()`
  - `@Test` `estadoParcialConFallosYConfirmaciones()`
  - `@Test` `reanudaSinDuplicar()`
  - `@Test` `sinPendientesNoAbreNavegador()`
  - `@Test` `navegadorNoDisponible()`
  - `@Test` `rechazaFechaFutura()`

#### `ExtractionWorkerPoolTest` (7 métodos declarados | 8 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/application/shared/internal/ExtractionWorkerPoolTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `propagatesFirstFailure()`
  - `@Test` `emptyListDoesNotCreateWorkers()`
  - `@Test` `cleanupRunsBeforeReturnWithoutInterrupt()`
  - `@Test` `preservesPrimaryAndCleanupFailure()`
  - `@Test` `cleansUpOncePerWorkerThread()`
  - `@Test` `closeWaitsForCleanup()`
  - `@ParameterizedTest` `rejectsNonPositiveWorkers()`

#### `MetricCatalogTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/domain/models/MetricCatalogTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preservesNativeScrapingRates()`
  - `@Test` `rejectsUnsupportedDerivationSource()`
  - `@Test` `validatesCoverage()`
  - `@Test` `normalizesAliases()`

#### `MetricValuePipelineTest` (7 métodos declarados | 22 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/domain/models/MetricValuePipelineTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `preservesPublishedRate()`
  - `@Test` `stillDerivesSummary()`
  - `@ParameterizedTest` `preservesRating()`
  - `@ParameterizedTest` `distinguishesAbsence()`
  - `@ParameterizedTest` `rejectsInvalidText()`
  - `@ParameterizedTest` `roundsDerived()`
  - `@Test` `doesNotInventValues()`

#### `PlayerStatisticsSnapshotTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/domain/records/PlayerStatisticsSnapshotTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `preservesZeroAndFillsNull()`
  - `@Test` `rejectsForeignContext()`
  - `@Test` `representsNoData()`
  - `@Test` `usesScrapingAlone()`

#### `PlayerStatisticsCrossChannelJourneyE2ETest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/e2e/PlayerStatisticsCrossChannelJourneyE2ETest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `recorreTodosLosPendientes()`
  - `@Test` `omiteConfirmadosDelDia()`
  - `@Test` `nuevaFechaUtcAbreOtraCampana()`
  - `@Test` `conservaFechaAlCruzarMedianoche()`
  - `@Test` `canalesIndependientes()`
  - `@Test` `fallidosQuedanPendientes()`

#### `PlayerStatisticsSyncJourneyE2ETest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/e2e/PlayerStatisticsSyncJourneyE2ETest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `populationSummary()`
  - `@Test` `jsonRechazaEntradaNoPermitida()`

#### `PlayerSnapshotConsistencyPersistenceTest` (14 métodos declarados | 18 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/PlayerSnapshotConsistencyPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `preserveContradictorySubjectState()`
  - `@Test` `preserveAssociationDuringRename()`
  - `@ParameterizedTest` `preserveConflictingPlayer()`
  - `@Test` `preserveOrderIndependence()`
  - `@Test` `processOtherPlayers()`
  - `@Test` `preserveAssociationDuringConflict()`
  - `@Test` `rollBackConflictCase()`
  - `@Test` `preserveEquivalentPresentation()`
  - `@Test` `processAfterSubjectStateConflict()`
  - `@ParameterizedTest` `preservePersistedOptionalsOnConflict()`
  - `@Test` `consolidateCoherentOptionalAndRecoverLater()`
  - `@Test` `retireAfterConflictingSnapshot()`
  - `@Test` `processCoherentReferences()`
  - `@Test` `processCoherentSnapshotAfterConflict()`

#### `PlayerStatisticsCoverageTest` (9 métodos declarados | 9 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsCoverageTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `cuentaElegiblesYExcluidos()`
  - `@Test` `ordenAscendente()`
  - `@Test` `excluyeSinReferencia()`
  - `@Test` `excluyeConfirmadosYConservaFallidos()`
  - `@Test` `campanasIndependientes()`
  - `@Test` `limitaPorMaxPlayers()`
  - `@Test` `fechaSinEjecuciones()`
  - `@Test` `fallidosIncluidosEnPendientes()`
  - `@Test` `coberturaCompleta()`

#### `PlayerStatisticsMigrationTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsMigrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `removesRetiredMaximum()`
  - `@Test` `rollsBackPartialConfirmation()`
  - `@Test` `enforcesCampaignUniqueness()`
  - `@Test` `enforcesCompositeForeignKey()`
  - `@Test` `usesUnboundedNumeric()`

#### `PlayerStatisticsPersistenceTest` (12 métodos declarados | 12 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `reconfirmsResolvedScrapingWithoutValues()`
  - `@Test` `recordsOnlySanitizedIncidents()`
  - `@Test` `confirmsSingleRowForPlayerLeague()`
  - `@Test` `ignoresForeignLeagueContext()`
  - `@Test` `reconfirmsUnresolvedRowInPlace()`
  - `@Test` `keepsSingleRowWhenStillUnresolved()`
  - `@Test` `rollsBackInvalidMetric()`
  - `@Test` `selectsPendingCampaign()`
  - `@Test` `keepsOneRowPerSource()`
  - `@Test` `preservesDecimalRoundTrip()`
  - `@Test` `preservesRowsAcrossJsonDates()`
  - `@Test` `rollsBackDuplicateCampaign()`

#### `PlayerStatisticsQueryRepositoryTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/PlayerStatisticsQueryRepositoryTest.java`
- **Tag:** `integration`
- **Casos de prueba:**
  - `@Test` `selectsLatestConfirmedDate()`
  - `@Test` `retainsSnapshotDuringConcurrentExtraction()`

#### `PlayerStatisticsConfigurationTest` (2 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/config/PlayerStatisticsConfigurationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `bindsStatisticsIndependently()`
  - `@ParameterizedTest` `rejectsInvalidStatistics()`

#### `AutomaticSportsDataSchedulerConfigurationTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/scheduling/AutomaticSportsDataSchedulerConfigurationTest.java`
- **Tag:** `lightweight`
- **Casos de prueba:**
  - `@Test` `cronSemanalConZonaExplicita()`
  - `@Test` `habilitadoPorDefecto()`
  - `@Test` `perfilTestNoEjecutaOperaciones()`

#### `AutomaticSportsDataSchedulerTest` (13 métodos declarados | 15 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/infraestructure/scheduling/AutomaticSportsDataSchedulerTest.java`
- **Tag:** `unit`
- **Casos de prueba:**
  - `@Test` `ejecutaEtapasEnOrden()`
  - `@ParameterizedTest` `continuaTrasParcial()`
  - `@Test` `deshabilitadoNoEjecuta()`
  - `@Test` `scrapingRegistraDobleFalloSeguro()`
  - `@Test` `comunicaFalloDeCierre()`
  - `@Test` `interrupcionEntreEtapasDetieneSecuencia()`
  - `@Test` `interrupcionAnidadaDeEvaluacion()`
  - `@Test` `falloJsonNoDeshabilitaFuturosDisparos()`
  - `@Test` `falloScrapingDetieneEvaluacion()`
  - `@Test` `falloEvaluacionComunicaIdentidad()`
  - `@Test` `erroresNoFiltranSecretos()`
  - `@Test` `conservaInterrupcion()`
  - `@Test` `noIniciaConHiloInterrumpido()`

#### `PlayerStatisticsContractFoundationTest` (1 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/presentation/PlayerStatisticsContractFoundationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `mapsControlledFailures()`

#### `PlayerStatisticsControllerTest` (20 métodos declarados | 44 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/presentation/PlayerStatisticsControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `emptyBodyUsesDefaults()`
  - `@Test` `rejectsRetiredLimit()`
  - `@Test` `explicitDateAndLimit()`
  - `@Test` `missingBody()`
  - `@Test` `invalidDate()`
  - `@Test` `invalidMaxPlayers()`
  - `@Test` `zeroMaxPlayers()`
  - `@Test` `syncInProgress()`
  - `@Test` `internalFailure()`
  - `@Test` `headedBrowserUnavailable()`
  - `@Test` `withoutToken()`
  - `@ParameterizedTest` `rechazaMaximosInvalidos()`
  - `@ParameterizedTest` `rechazaFechasInvalidas()`
  - `@ParameterizedTest` `rechazaBodyAusenteOMalformado()`
  - `@ParameterizedTest` `aceptaFechaOpcional()`
  - `@Test` `withoutInput()`
  - `@Test` `withoutPending()`
  - `@Test` `rejectsQueryParameter()`
  - `@Test` `rejectsBody()`
  - `@ParameterizedTest` `removedCoverageHasNoHandler()`

#### `PlayerStatisticsSecurityIntegrationTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/statistics/security/PlayerStatisticsSecurityIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `scrapingSinToken()`
  - `@Test` `jsonSinToken()`
  - `@Test` `coverageRemovedWithValidToken()`
  - `@Test` `tokenExpirado()`
  - `@Test` `firmaInvalida()`
  - `@Test` `tokenVigente()`

### Módulo: `features/valuation`

#### `ValuationEvaluationServiceTest` (5 métodos declarados | 5 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/application/ValuationEvaluationServiceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rejectsMissingSnapshot()`
  - `@Test` `publishesConfirmedPopulation()`
  - `@Test` `republishesSameValuationDate()`
  - `@Test` `rejectsStructurallyFailedCampaign()`
  - `@Test` `acceptsPartialCampaignAndExcludesMissingSnapshot()`

#### `GeneralPositionTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/domain/enums/GeneralPositionTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `recognisesCatalogueDenominations()`
  - `@Test` `recognisesEnglishDenominations()`
  - `@Test` `rejectsUnknownPositions()`

#### `AttributeValuationCalculatorTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/domain/models/AttributeValuationCalculatorTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `calculatesGoalkeeperShape()`

#### `PositionalValuationCalculatorTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/domain/models/PositionalValuationCalculatorTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `omitsGoalkeeperPerformancePenalty()`

#### `ValuationMetricPipelineTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/domain/models/ValuationMetricPipelineTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `calculatesMidrankPercentile()`
  - `@Test` `calculatesEvenMedian()`
  - `@Test` `clampsAndRounds()`

#### `AttributeValuationPersistenceTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/infraestructure/AttributeValuationPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rejectsFieldAttributesForGoalkeeper()`

#### `PlayerValuationMigrationTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/infraestructure/PlayerValuationMigrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `createsTablesAndIndexes()`

#### `PositionalValuationPersistenceTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/infraestructure/PositionalValuationPersistenceTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rejectsGoalkeeperPenalty()`

#### `ValuationSnapshotQueryTest` (1 métodos declarados | 1 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/infraestructure/ValuationSnapshotQueryTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `hasCampaignIndex()`

#### `ValuationConfigurationTest` (2 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/infraestructure/config/ValuationConfigurationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `bindsInitialValues()`
  - `@ParameterizedTest` `rejectsInvalidValues()`

#### `ValuationControllerTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/presentation/ValuationControllerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `returnsSummary()`
  - `@Test` `rejectsInput()`
  - `@Test` `translatesUnavailableSnapshot()`
  - `@Test` `translatesGlobalFailure()`

#### `ValuationAuthorizationTest` (3 métodos declarados | 3 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/features/valuation/security/ValuationAuthorizationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `rejectsMissingJwt()`
  - `@Test` `rejectsInvalidJwt()`
  - `@Test` `rejectsMissingPersistedUser()`

### Módulo: `integrations/footballdata`

#### `FootballDataIntegrationTest` (27 métodos declarados | 71 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/footballdata/FootballDataIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `conservaJugadorConFechaInvalida()`
  - `@ParameterizedTest` `conservaJugadorConNacionalidadInvalida()`
  - `@Test` `leeOpcionalesValidos()`
  - `@Test` `mapeaJugadoresValidosYCuentaCadaRegistroInvalido()`
  - `@Test` `descartaJugadoresSinLigaOEquipoSinInventarValores()`
  - `@Test` `descartaJugadoresSinEquipo()`
  - `@ParameterizedTest` `insufficientIdentityRejectsSnapshot()`
  - `@Test` `truncatedTeamListRejectsSnapshot()`
  - `@ParameterizedTest` `rechazaPlantillaIncompleta()`
  - `@ParameterizedTest` `rechazaListaDeEquiposIncompleta()`
  - `@Test` `aceptaPlantillaCompletaVacia()`
  - `@Test` `esperaReinicioConPresupuestoAgotado()`
  - `@Test` `noEsperaConPresupuestoDisponible()`
  - `@Test` `conservaMargenSinAgotarPresupuesto()`
  - `@Test` `noEsperaAntesDeLaPrimeraLectura()`
  - `@ParameterizedTest` `esperaPredeterminadaAnteReinicioNoUtilizable()`
  - `@Test` `ignoraPresupuestoNoNumerico()`
  - `@Test` `sinPresupuestoMantieneReintentoAnteLimite()`
  - `@Test` `usaEsperaPredeterminadaSinCabecera()`
  - `@Test` `detieneReintentosAnteOtroError()`
  - `@ParameterizedTest` `respetaEsperaYRecupera()`
  - `@ParameterizedTest` `rechazaErroresHttpSinExponerRespuestaNiReintentar()`
  - `@Test` `reintentaElLimiteDeSolicitudesHastaElMaximoConfigurado()`
  - `@Test` `traduceTiempoDeEsperaAgotadoSinReintentar()`
  - `@ParameterizedTest` `rechazaValoresInvalidos()`
  - `@Test` `conservaPosicionesValidas()`
  - `@ParameterizedTest` `descartaJugadoresConPosicionInvalida()`

#### `FootballDataClientConfigTest` (6 métodos declarados | 11 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/footballdata/config/FootballDataClientConfigTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `rechazaUrlsInsegurasDelProveedor()`
  - `@ParameterizedTest` `rechazaLigasInvalidas()`
  - `@Test` `conservaLigasOrdenadas()`
  - `@Test` `ocultaLaClave()`
  - `@Test` `construyeCliente()`
  - `@Test` `rechazaClaveEnBlanco()`

#### `FootballDataPropertiesTest` (3 métodos declarados | 10 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/footballdata/config/FootballDataPropertiesTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `acceptsUniqueCompetitions()`
  - `@ParameterizedTest` `rechazaLigasInvalidasAlIniciar()`
  - `@Test` `rechazaAusenciaDeLigasAlIniciar()`

### Módulo: `integrations/thesportsdb`

#### `TheSportsDbIntegrationTest` (17 métodos declarados | 20 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/thesportsdb/TheSportsDbIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `searchUsesSingleResponse()`
  - `@Test` `handlesEmptyLookup()`
  - `@Test` `lookupPlayersByTeamAdaptsCandidates()`
  - `@Test` `handlesEmptySearch()`
  - `@Test` `candidateWithoutImage()`
  - `@Test` `searchTeamsAdaptsCandidates()`
  - `@Test` `searchTeamsWithoutResults()`
  - `@ParameterizedTest` `searchTeamsRejectsInvalidStructure()`
  - `@Test` `searchTeamsPropagatesRateLimit()`
  - `@Test` `searchTeamsRejectsServerError()`
  - `@Test` `rejectsPermanentHttpError()`
  - `@Test` `translatesServerError()`
  - `@Test` `translatesNetworkError()`
  - `@Test` `translatesTimeout()`
  - `@Test` `handlesRateLimitWithoutHeader()`
  - `@Test` `rejectsUntrustedImageUrls()`
  - `@Test` `rejectsMissingRoot()`

#### `TheSportsDbRequestPacerTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/thesportsdb/TheSportsDbRequestPacerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `separatesStarts()`
  - `@Test` `rejectsFastConfiguration()`
  - `@Test` `respectsRetryAfter()`
  - `@Test` `waitsConservatively()`

### Módulo: `integrations/whoscored`

#### `WhoScoredIntegrationTest` (12 métodos declarados | 24 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `translatesReadTimeout()`
  - `@Test` `boundsResponseBody()`
  - `@ParameterizedTest` `discardsInvalidIdentityOnly()`
  - `@Test` `acceptsFinalShortPage()`
  - `@ParameterizedTest` `rejectsInvalidStructures()`
  - `@Test` `rejectsContradictoryCompetition()`
  - `@Test` `rejectsPageLimitBeforeNetwork()`
  - `@Test` `acceptsJsonWithIncorrectMime()`
  - `@Test` `validatesEmptyPaging()`
  - `@ParameterizedTest` `rejectsHttpErrorsWithoutRetry()`
  - `@Test` `preservesHistoricalContexts()`
  - `@Test` `fingerprintsHistoricalProgress()`

#### `WhoScoredRequestPacerTest` (4 métodos declarados | 4 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredRequestPacerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `sharesOnePermitAcrossThreads()`
  - `@Test` `respectsHttpDate()`
  - `@Test` `spacesRequestsAndDefers()`
  - `@Test` `preservesInterruption()`

#### `WhoScoredScrapingConcurrencyTest` (2 métodos declarados | 2 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredScrapingConcurrencyTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `readsConcurrentlyWithDistinctBrowsers()`
  - `@Test` `isolatesBrowserPerThread()`

#### `WhoScoredScrapingIntegrationTest` (11 métodos declarados | 18 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredScrapingIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `waitsForInitializationBeforeClick()`
  - `@Test` `rejectsMissingTab()`
  - `@ParameterizedTest` `closesContextOnInitializationFailure()`
  - `@ParameterizedTest` `rejectsUnexpectedMode()`
  - `@Test` `doesNotRetryCategory()`
  - `@Test` `waitsForCategoryRender()`
  - `@Test` `doesNotSelectUnchangedFilters()`
  - `@Test` `preservesSelectionFailure()`
  - `@Test` `doesNotRetryTimeout()`
  - `@ParameterizedTest` `walksSummaryAndCategories()`
  - `@ParameterizedTest` `doesNotRetryBlockedPlayer()`

#### `WhoScoredScrapingTableParserTest` (13 métodos declarados | 15 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredScrapingTableParserTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `parsesValidTableWithMultipleRowsAndMetrics()`
  - `@Test` `skipsTotalsRowWithoutCompetitionLink()`
  - `@Test` `skipsColspanRow()`
  - `@Test` `skipsRowOutsideCurrentSeason()`
  - `@Test` `resolvesHighestSeasonWhenMultipleCandidatesExist()`
  - `@Test` `handlesNonNumericSeasonKeyGracefully()`
  - `@Test` `rejectsWhenTableCountNotOne()`
  - `@Test` `rejectsWhenHeadersCountLessThanTwo()`
  - `@ParameterizedTest` `rejectsWhenHeaderStatNameIsBlank()`
  - `@Test` `rejectsWhenCellCountDiffersFromHeaderCount()`
  - `@Test` `rejectsContradictoryCompetitionIds()`
  - `@Test` `rejectsContradictoryTeamIds()`
  - `@Test` `rejectsWhenNoSeasonCandidateFound()`

#### `WhoScoredStatisticsIntegrationTest` (13 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredStatisticsIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `recorreQuinceCombinaciones()`
  - `@Test` `aceptaMimeHtml()`
  - `@Test` `rechazaCombinacionEspeculativa()`
  - `@Test` `rechazaCombinacionesRetiradas()`
  - `@Test` `clasificaEstructuraCambiada()`
  - `@Test` `rechazaCuerpoNoJson()`
  - `@Test` `aceptaStatColumnsDeCadenas()`
  - `@Test` `aceptaStatColumnsDeObjetos()`
  - `@Test` `conservaMetricaSoloEnLaFila()`
  - `@Test` `descartaClavesDeIdentidad()`
  - `@Test` `reintentaSoloAnteTimeout()`
  - `@Test` `noReintentaBloqueo()`
  - `@Test` `respetaRetryAfter()`

#### `WhoScoredStatisticsRequestPacerTest` (6 métodos declarados | 6 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredStatisticsRequestPacerTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `respetaIntervaloPorWorker()`
  - `@Test` `workersIndependientes()`
  - `@Test` `interrumpeSiVenceDeadline()`
  - `@Test` `defersBeyondFormerBudgetWithoutRetry()`
  - `@Test` `aplazaSiguienteInicio()`
  - `@Test` `interrumpeSinPresupuesto()`

#### `WhoScoredStructuredDataParserTest` (3 métodos declarados | 7 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/WhoScoredStructuredDataParserTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `preservesOriginalDecimal()`
  - `@ParameterizedTest` `acceptsMissingBlock()`
  - `@Test` `preservesTrailingZeroPrecision()`

#### `WhoScoredConfigurationTest` (4 métodos declarados | 15 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/integrations/whoscored/config/WhoScoredConfigurationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `bindsValidConfiguration()`
  - `@ParameterizedTest` `rejectsInvalidConfiguration()`
  - `@Test` `acceptsAnyFiveDistinctCompetitions()`
  - `@Test` `rejectsHeaderInjection()`

### Módulo: `security`

#### `JwtAuthenticationIntegrationTest` (10 métodos declarados | 13 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/security/JwtAuthenticationIntegrationTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@Test` `documentaUsuarioActualProtegidoSinProtegerRegistroNiLogin()`
  - `@Test` `recuperaUsuarioActualYRechazaSuTokenTrasEliminarlo()`
  - `@ParameterizedTest` `rechazaJwtFirmadoSinIdentidadPersistida()`
  - `@Test` `rechazaAccesoSinToken()`
  - `@Test` `rechazaConsultaActualSinToken()`
  - `@Test` `permiteAccesoConTokenValido()`
  - `@Test` `rechazaTokenConFirmaInvalida()`
  - `@Test` `rechazaConsultaActualConFirmaInvalida()`
  - `@Test` `rechazaTokenExpirado()`
  - `@Test` `rechazaConsultaActualConTokenExpirado()`

#### `PersistedUserJwtAuthenticationConverterTest` (5 métodos declarados | 8 tests ejecutados)
- **Ruta:** `src/test/java/footballmarket/security/PersistedUserJwtAuthenticationConverterTest.java`
- **Tag:** `—`
- **Casos de prueba:**
  - `@ParameterizedTest` `lanzaInvalidBearerTokenExceptionParaSujetoInvalido()`
  - `@Test` `lanzaInvalidBearerTokenExceptionParaUsuarioInexistente()`
  - `@Test` `propagaFalloDeInfraestructuraSinEnmascarar()`
  - `@Test` `convierteYConservaAutoridadesParaUsuarioExistente()`
  - `@Test` `agregaAutoridadDeSuperusuario()`

## Apéndice: Clases de Soporte, Fixtures y Test Data

Los siguientes 22 archivos se encuentran dentro del árbol de tests (`src/test/java`) pero corresponden a utilitarios, contenedores, fixtures o generadores de datos auxiliares (no contienen `@Test` directo):

| N° | Ruta desde `backend/` | Archivo |
| :---: | :--- | :--- |
| 1 | `src/test/java/footballmarket/features/market/infraestructure/ListingRepositorySupport.java` | `ListingRepositorySupport.java` |
| 2 | `src/test/java/footballmarket/support/FinancialTestData.java` | `FinancialTestData.java` |
| 3 | `src/test/java/footballmarket/support/IdentityCatalogueFixture.java` | `IdentityCatalogueFixture.java` |
| 4 | `src/test/java/footballmarket/support/IdentityControlledProvider.java` | `IdentityControlledProvider.java` |
| 5 | `src/test/java/footballmarket/support/MarketTestData.java` | `MarketTestData.java` |
| 6 | `src/test/java/footballmarket/support/OperationHistoryTestData.java` | `OperationHistoryTestData.java` |
| 7 | `src/test/java/footballmarket/support/PlayerCatalogQueryData.java` | `PlayerCatalogQueryData.java` |
| 8 | `src/test/java/footballmarket/support/PlayerReferenceReadGate.java` | `PlayerReferenceReadGate.java` |
| 9 | `src/test/java/footballmarket/support/PlayerStatisticsQueryData.java` | `PlayerStatisticsQueryData.java` |
| 10 | `src/test/java/footballmarket/support/PortfolioTestData.java` | `PortfolioTestData.java` |
| 11 | `src/test/java/footballmarket/support/QuoteTestData.java` | `QuoteTestData.java` |
| 12 | `src/test/java/footballmarket/support/ResetPlayerCatalogListener.java` | `ResetPlayerCatalogListener.java` |
| 13 | `src/test/java/footballmarket/support/ScoreRankingTestData.java` | `ScoreRankingTestData.java` |
| 14 | `src/test/java/footballmarket/support/StatisticsCloseFailureInjector.java` | `StatisticsCloseFailureInjector.java` |
| 15 | `src/test/java/footballmarket/support/StatisticsRunTestData.java` | `StatisticsRunTestData.java` |
| 16 | `src/test/java/footballmarket/support/StatisticsScrapingSamples.java` | `StatisticsScrapingSamples.java` |
| 17 | `src/test/java/footballmarket/support/TestFixtures.java` | `TestFixtures.java` |
| 18 | `src/test/java/footballmarket/support/TestcontainersConfiguration.java` | `TestcontainersConfiguration.java` |
| 19 | `src/test/java/footballmarket/support/ValuationDatabaseSupport.java` | `ValuationDatabaseSupport.java` |
| 20 | `src/test/java/footballmarket/support/ValuationTestData.java` | `ValuationTestData.java` |
| 21 | `src/test/java/footballmarket/support/WhoScoredStatisticsPageStub.java` | `WhoScoredStatisticsPageStub.java` |
| 22 | `src/test/java/footballmarket/support/WhoScoredStatisticsProviderStub.java` | `WhoScoredStatisticsProviderStub.java` |
