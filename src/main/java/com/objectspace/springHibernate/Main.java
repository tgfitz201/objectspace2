package com.objectspace.springHibernate;

import java.util.GregorianCalendar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {"com.objectspace"})
@EntityScan(basePackages = {"com.objectspace.springHibernate", "com.objectspace.beans", "com.objectspace.trading"})
@org.springframework.data.jpa.repository.config.EnableJpaRepositories(basePackages = {"com.objectspace.springHibernate", "com.objectspace.trading"})
@org.springframework.context.annotation.ComponentScan(
    basePackages = "com.objectspace",
    excludeFilters = @org.springframework.context.annotation.ComponentScan.Filter(
        type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE,
        classes = GenericMain.class))
public class Main
{
  private static final Logger log = LoggerFactory.getLogger(Main.class);

  public static void main(String[] args)
  {
    SpringApplication.run(Main.class, args);
  }

  @Bean
  CommandLineRunner demo(CourseDao courseDao, RestrictedPartyDao rpDao)
  {
    return args ->
    {
      // Create and save a Course
      var course = new Course();
      course.setKey("course" + course.getLastMod().toString());
      course.setTitle("Core Spring");
      course.setBeginDate(new GregorianCalendar(2007, 8, 1).getTime());
      course.setEndDate(new GregorianCalendar(2007, 9, 1).getTime());
      course.setFee(1000);
      courseDao.save(course);

      // Create and save a RestrictedParty
      var rp = new RestrictedParty();
      rp.setName("RestrictedParty" + rp.getLastMod().toString());
      rp.setKey(rp.getName());
      rp.setContactName("aContact");
      rpDao.save(rp);

      // Read back
      var courses = courseDao.findAll();
      var courseId = courses.getFirst().getId();

      var rpl = rpDao.findAll();
      var firstRp = rpl.getFirst();

      var foundCourse = courseDao.findById(courseId).orElseThrow();
      log.info("Course Title: {}", foundCourse.getTitle());
      log.info("Begin Date: {}", foundCourse.getBeginDate());
      log.info("End Date: {}", foundCourse.getEndDate());
      log.info("Fee: {}", foundCourse.getFee());
    };
  }
}
