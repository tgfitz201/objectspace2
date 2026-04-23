package com.objectspace.trading.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.objectspace.ConcurrencyException;
import com.objectspace.trading.Book;
import com.objectspace.trading.BookRepo;
import com.objectspace.trading.Trade;
import com.objectspace.trading.TradeRepo;
import com.objectspace.trading.Trader;
import com.objectspace.trading.TraderRepo;
import com.objectspace.trading.TradingService;
import com.objectspace.trading.YamlFixtureLoader;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TradingSteps {

  @LocalServerPort int port;

  @Autowired TradingService service;
  @Autowired TraderRepo traderRepo;
  @Autowired BookRepo bookRepo;
  @Autowired TradeRepo tradeRepo;

  RestTemplate rest = new RestTemplate();

  // Scenario state
  List<?> lastResponse;
  HttpStatusCode lastStatus;
  Trader traderA;
  Trader traderB;
  Trader firstRead;
  Trader secondRead;
  Exception updateError;

  @Before
  public void reset() {
    lastResponse = null;
    lastStatus = null;
    traderA = traderB = firstRead = secondRead = null;
    updateError = null;
  }

  private String url(String path) { return "http://localhost:" + port + path; }

  @Given("the trading database is empty")
  public void dbEmpty() {
    tradeRepo.deleteAllInBatch();
    traderRepo.deleteAllInBatch();
    bookRepo.deleteAllInBatch();
    service.clearAllCaches();
  }

  @Given("the YAML fixtures are loaded")
  public void loadFixtures() {
    YamlFixtureLoader loader = new YamlFixtureLoader();
    List<Trader> traders = loader.loadTraders("yaml/traders.yaml");
    List<Book> books = loader.loadBooks("yaml/books.yaml");
    traders.forEach(service::createTrader);
    books.forEach(service::createBook);
    List<Trade> trades = loader.loadTrades("yaml/trades.yaml",
        service.listTraders(), service.listBooks());
    trades.forEach(service::createTrade);
  }

  @When("I GET \\/api\\/traders")
  public void getTraders() {
    ResponseEntity<List<Trader>> resp = rest.exchange(
        url("/api/traders"), org.springframework.http.HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Trader>>() {});
    lastStatus = resp.getStatusCode();
    lastResponse = resp.getBody();
  }

  @When("I GET \\/api\\/books")
  public void getBooks() {
    ResponseEntity<List<Book>> resp = rest.exchange(
        url("/api/books"), org.springframework.http.HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Book>>() {});
    lastStatus = resp.getStatusCode();
    lastResponse = resp.getBody();
  }

  @When("I GET \\/api\\/trades")
  public void getTrades() {
    ResponseEntity<List<Trade>> resp = rest.exchange(
        url("/api/trades"), org.springframework.http.HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Trade>>() {});
    lastStatus = resp.getStatusCode();
    lastResponse = resp.getBody();
  }

  @Then("the response has {int} items")
  public void responseHasItems(int expected) {
    assertThat(lastStatus.is2xxSuccessful()).isTrue();
    assertThat(lastResponse).hasSize(expected);
  }

  @Then("every trade has a non-null trader and book")
  public void tradesJoined() {
    assertThat(lastResponse).isNotEmpty();
    for (Object raw : lastResponse) {
      Trade t = (Trade) raw;
      assertThat(t.getTrader()).as("trader on " + t.getTradeId()).isNotNull();
      assertThat(t.getBook()).as("book on " + t.getTradeId()).isNotNull();
    }
  }

  @When("I sum trades per trader via REST")
  public void sumTradesPerTrader() {
    Map<String, Integer> counts = new HashMap<>();
    for (Trader t : service.listTraders()) {
      ResponseEntity<List<Trade>> resp = rest.exchange(
          url("/api/trades?traderKey=" + t.getKey()),
          org.springframework.http.HttpMethod.GET, null,
          new ParameterizedTypeReference<List<Trade>>() {});
      counts.put(t.getKey(), resp.getBody().size());
    }
    lastResponse = List.copyOf(counts.values());
  }

  @Then("the trade counts per trader sum to {int}")
  public void tradeCountsSum(int expected) {
    int total = 0;
    for (Object v : lastResponse) total += (Integer) v;
    assertThat(total).isEqualTo(expected);
  }

  @When("I read trader {string} twice via the TradingService")
  public void readTwice(String key) {
    firstRead = service.readTrader(key).orElseThrow();
    secondRead = service.readTrader(key).orElseThrow();
  }

  @Then("both reads return the same cached instance")
  public void sameInstance() {
    assertThat(secondRead).isSameAs(firstRead);
  }

  @Given("I read trader {string} into two copies")
  public void twoCopies(String key) {
    traderA = service.readTrader(key).orElseThrow();
    traderB = service.readTrader(key).orElseThrow();
    assertThat(traderA.getVersionId()).isEqualTo(traderB.getVersionId());
  }

  @When("I update the first copy via the service")
  public void updateFirst() {
    traderA.setRegion("UPDATED-A");
    service.updateTrader(traderA);
  }

  @And("I update the second copy via the service")
  public void updateSecond() {
    try {
      traderB.setRegion("UPDATED-B");
      service.updateTrader(traderB);
    } catch (Exception e) {
      updateError = e;
    }
  }

  @Then("the second update is rejected as a concurrency conflict")
  public void rejected() {
    assertThat(updateError).isInstanceOf(ConcurrencyException.class);
  }

  @When("I delete trade {string} via REST")
  public void deleteTrade(String key) {
    rest.delete(url("/api/trades/" + key));
  }

  @Then("GET \\/api\\/trades\\/{word} returns {int}")
  public void tradeNotFound(String key, int status) {
    try {
      rest.getForEntity(url("/api/trades/" + key), Trade.class);
      lastStatus = HttpStatus.OK;
    } catch (HttpClientErrorException e) {
      lastStatus = e.getStatusCode();
    }
    assertThat(lastStatus.value()).isEqualTo(status);
  }

  @And("the trade count is {int}")
  public void tradeCountIs(int count) {
    ResponseEntity<List<Trade>> resp = rest.exchange(
        url("/api/trades"), org.springframework.http.HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Trade>>() {});
    assertThat(resp.getBody()).hasSize(count);
  }
}
