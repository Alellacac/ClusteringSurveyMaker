package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;

import domaincontrollers.CtrlDomainGeneral;
import persistence.CtrlPersistence;

public class CtrlPersistenceTest {

    private CtrlPersistence cp = new CtrlPersistence();

    // PARSE_QUESTION
    @Test
    public void testParseQuestion_noOptionsNoMax() {
        String q = "What day is it today?";
        assertEquals("What day is it today?", cp.parseQuestion(q));
    }

    @Test
    public void testParseQuestion_onlyOptions() {
        String q = "Favorite color (red|blue|green)";
        assertEquals("Favorite color", cp.parseQuestion(q));
    }

    @Test
    public void testParseQuestion_onlyMax() {
        String q = "Choose fruits [2]";
        assertEquals("Choose fruits", cp.parseQuestion(q));
    }

    @Test
    public void testParseQuestion_optionsAndMax() {
        String q = "Available days (monday|tuesday|friday)[2]";
        assertEquals("Available days", cp.parseQuestion(q));
    }

    @Test
    public void testParseQuestion_extraSpaces() {
        assertEquals("Color", cp.parseQuestion("Color   (red|blue)"));
        assertEquals("Question", cp.parseQuestion("   Question   [3]"));
    }

    @Test
    public void testParseQuestion_incompleteBrackets() {
        assertEquals("Color (red|blue", cp.parseQuestion("Color (red|blue"));
        assertEquals("Color red|blue)", cp.parseQuestion("Color red|blue)"));
    }

    @Test
    public void testParseQuestion_textWithParentheses() {
        assertEquals("Chart (see figure 2)", 
                cp.parseQuestion("Chart (see figure 2) (a|b|c)"));
    }

    @Test
    public void testParseQuestion_onlyMCandMax() {
        assertEquals("", cp.parseQuestion("(a|b|c)[2]"));
    }

    // PARSE_OPTIONS
    @Test
    public void testParseOptions_simple() {
        String q = "Color (red|green|blue)";
        ArrayList<String> opts = cp.parseOptions(q);
        assertEquals(Arrays.asList("red", "green", "blue"), opts);
    }

    @Test
    public void testParseOptions_noOptions() {
        String q = "Question without options";
        assertTrue(cp.parseOptions(q).isEmpty());
    }

    @Test
    public void testParseOptions_incompleteOptions() {
        assertTrue(cp.parseOptions("Color (red|blue").isEmpty());
        assertTrue(cp.parseOptions("Color red|blue)").isEmpty());
    }

    @Test
    public void testParseOptions_emptyOption() {
        ArrayList<String> opts = cp.parseOptions("Color (red||blue)");
        assertEquals(3, opts.size());
        assertEquals("", opts.get(1)); // depends on your design
    }

    @Test
    public void testParseOptions_spacesInside() {
        ArrayList<String> opts = cp.parseOptions("Color ( red | blue | green )");
        assertEquals(Arrays.asList("red", "blue", "green"), opts);
    }

    @Test
    public void testParseOptions_textWithParentheses() {
        ArrayList<String> opts = cp.parseOptions("Chart (see figure 2) (a|b|c)");
        assertEquals(Arrays.asList("a", "b" ,"c"), opts);
    }

    // PARSE_MAX_RESPONSE
    @Test
    public void testParseMaxResponse_defaultOne() {
        String q = "Available days (mo|tu|we)";
        assertEquals(1, cp.parseMaxResponse(q));
    }

    @Test
    public void testParseMaxResponse_valid() {
        String q = "Available days (mo|tu|we)[3]";
        assertEquals(3, cp.parseMaxResponse(q));
    }

    @Test
    public void testParseMaxResponse_invalidNumber() {
        String q = "Available days [abc]";
        assertEquals(1, cp.parseMaxResponse(q));
    }

    @Test
    public void testParseMaxResponse_onlyMax() {
        String q = "Question [5]";
        assertEquals(5, cp.parseMaxResponse(q));
    }

    @Test
    public void testParseMaxResponse_spacesInside() {
        assertEquals(4, cp.parseMaxResponse("Days (mo|tu) [   4 ]"));
    }

    @Test
    public void testParseMaxResponse_invertedOrder() {
        assertEquals(2, cp.parseMaxResponse("Question [2](a|b|c)"));
    }
}
