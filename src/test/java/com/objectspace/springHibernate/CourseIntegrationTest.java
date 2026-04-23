package com.objectspace.springHibernate;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;
import java.util.GregorianCalendar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = Main.class)
class CourseIntegrationTest {

    @Autowired
    private CourseDao courseDao;

    @Autowired
    private RestrictedPartyDao rpDao;

    @Test
    void testSaveAndFindCourse() {
        var course = new Course();
        course.setKey("testCourse1");
        course.setTitle("Spring Boot Testing");
        course.setBeginDate(new GregorianCalendar(2026, 0, 1).getTime());
        course.setEndDate(new GregorianCalendar(2026, 1, 1).getTime());
        course.setFee(500);

        courseDao.save(course);

        var courses = courseDao.findAll();
        assertThat(courses).isNotEmpty();

        var found = courses.stream()
            .filter(c -> "Spring Boot Testing".equals(c.getTitle()))
            .findFirst()
            .orElseThrow();
        assertThat(found.getTitle()).isEqualTo("Spring Boot Testing");
        assertThat(found.getFee()).isEqualTo(500);
        assertThat(found.getId()).isNotNull();
    }

    @Test
    void testSaveAndFindRestrictedParty() {
        var rp = new RestrictedParty();
        rp.setKey("testRP1");
        rp.setName("Test Party");
        rp.setContactName("John Doe");

        rpDao.save(rp);

        var parties = rpDao.findAll();
        assertThat(parties).isNotEmpty();

        var found = parties.stream()
            .filter(p -> "Test Party".equals(p.getName()))
            .findFirst()
            .orElseThrow();
        assertThat(found.getName()).isEqualTo("Test Party");
        assertThat(found.getContactName()).isEqualTo("John Doe");
    }

    @Test
    void testFindById() {
        var course = new Course("JPA Basics", new Date(), new Date(), 300);
        course.setKey("testCourse2");
        courseDao.save(course);

        var found = courseDao.findById(course.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("JPA Basics");
    }

    @Test
    void testDeleteCourse() {
        var course = new Course("To Delete", new Date(), new Date(), 100);
        course.setKey("testCourseDelete");
        courseDao.save(course);

        assertThat(courseDao.findById(course.getId())).isPresent();

        courseDao.delete(course);

        assertThat(courseDao.findById(course.getId())).isEmpty();
    }
}
