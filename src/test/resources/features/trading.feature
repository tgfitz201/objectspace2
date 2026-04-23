Feature: Trading ObjectSpace — transactional, cached, REST-exposed
  As an application using the Trading ObjectSpace,
  I want traders, books and trades persisted in Postgres,
  cached in memory, exposed over REST,
  and guarded by optimistic locking.

  Background:
    Given the trading database is empty
    And the YAML fixtures are loaded

  Scenario: fixtures seed exactly 3 traders, 3 books and 30 trades
    When I GET /api/traders
    Then the response has 3 items
    When I GET /api/books
    Then the response has 3 items
    When I GET /api/trades
    Then the response has 30 items

  Scenario: every trade resolves its trader and book
    When I GET /api/trades
    Then every trade has a non-null trader and book

  Scenario: trades per trader sum to 30
    When I sum trades per trader via REST
    Then the trade counts per trader sum to 30

  Scenario: cache returns the same instance on repeat reads
    When I read trader "Alice Chen" twice via the TradingService
    Then both reads return the same cached instance

  Scenario: optimistic locking rejects stale updates
    Given I read trader "Alice Chen" into two copies
    When I update the first copy via the service
    And I update the second copy via the service
    Then the second update is rejected as a concurrency conflict

  Scenario: deleting a trade removes it from cache and DB
    When I delete trade "T-0001" via REST
    Then GET /api/trades/T-0001 returns 404
    And the trade count is 29
