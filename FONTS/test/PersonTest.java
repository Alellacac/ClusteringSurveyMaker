package test;

import domain.*;
import stubs.SurveyStub;

import java.beans.Transient;
import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class PersonTest {
    private Person person;

    @Before
    public void setup() {
        person = new Person("StevieWonder");
    }

    @Test
    public void testConstructorUsernameNull() {
        try {
            new Person(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    public void testConstructorUsernameEmpty() {
        try {
            new Person("");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    public void testConstructorCorrect() {
        Person p = new Person("p1");
        assertEquals("p1", p.getUsername());
    }

    @Test
    public void testGetUsernameCorrect() {
        assertEquals("StevieWonder", person.getUsername());
    }

}
