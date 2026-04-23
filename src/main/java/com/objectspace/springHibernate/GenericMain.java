package com.objectspace.springHibernate;

import java.util.GregorianCalendar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Modernized GenericMain -- demonstrates using Spring Data JPA repositories
 * for both Course and RestrictedParty entities.
 *
 * Replaces the legacy ClassPathXmlApplicationContext / Dao / DaoType approach.
 */
/**
 * Alternative entry point -- not used as default.
 * Run directly with: mvn spring-boot:run -Dspring-boot.run.mainClass=com.objectspace.springHibernate.GenericMain
 */
@SpringBootApplication
@EntityScan(basePackages = {"com.objectspace.springHibernate", "com.objectspace.beans"})
@EnableJpaRepositories(basePackages = "com.objectspace.springHibernate")
@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = Main.class))
public class GenericMain
{
  private static final Logger log = LoggerFactory.getLogger(GenericMain.class);

  public static void main(String[] args)
  {
    SpringApplication.run(GenericMain.class, args);
  }

  @Bean
  CommandLineRunner demo(CourseDao courseDao, RestrictedPartyDao rpDao)
  {
    return args ->
    {
      // -- Write phase --
      for (int i = 0; i < 5; i++)
      {
        var course = new Course();
        course.setKey("course" + course.getLastMod().toString() + "-" + i);
        course.setTitle("Core Spring");
        course.setBeginDate(new GregorianCalendar(2007, 8, 1).getTime());
        course.setEndDate(new GregorianCalendar(2007, 9, 1).getTime());
        course.setFee(1000);
        courseDao.save(course);
      }

      var rp = new RestrictedParty();
      rp.setName("RestrictedParty" + rp.getLastMod().toString());
      rp.setKey(rp.getName());
      rp.setContactName("aContact");
      rpDao.save(rp);

      // -- Read phase --
      var courses = courseDao.findAll();
      var courseId = courses.getFirst().getId();

      var rpl = rpDao.findAll();
      var firstRp = rpl.getFirst();
      log.info("RestrictedParty: {}", firstRp.getName());

      var foundCourse = courseDao.findById(courseId).orElseThrow();
      log.info("Course Title: {}", foundCourse.getTitle());
      log.info("Begin Date: {}", foundCourse.getBeginDate());
      log.info("End Date: {}", foundCourse.getEndDate());
      log.info("Fee: {}", foundCourse.getFee());
    };
  }
}
