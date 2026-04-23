package com.objectspace.trading.bdd;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.objectspace.springHibernate.Main;

import io.cucumber.spring.CucumberContextConfiguration;

@CucumberContextConfiguration
@SpringBootTest(
    classes = Main.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.autoconfigure.exclude="
        + "de.flapdoodle.embed.mongo.spring.autoconfigure.EmbeddedMongoAutoConfiguration,"
        + "org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration,"
        + "org.springframework.boot.data.mongodb.autoconfigure.MongoDataAutoConfiguration,"
        + "org.springframework.boot.data.mongodb.autoconfigure.MongoRepositoriesAutoConfiguration,"
        + "org.springframework.boot.data.mongodb.autoconfigure.MongoReactiveDataAutoConfiguration,"
        + "org.springframework.boot.mongodb.autoconfigure.MongoReactiveAutoConfiguration")
@ActiveProfiles("postgres")
public class CucumberSpringConfig {
}
