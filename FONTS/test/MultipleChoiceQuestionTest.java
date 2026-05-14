package test;

import domain.*;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.sun.source.tree.AssertTree;

import stubs.PersonStub;

public class MultipleChoiceQuestionTest {
    private MultipleChoiceQuestion mcq;

    @Before
    public void setUp() throws AppExceptions.QuestionException {
        ArrayList<String> options = new ArrayList<>();
        options.add("Option1");
        options.add("Option2");
        options.add("Option3");
        mcq = new MultipleChoiceQuestion("MCQ test", 1.0, options, 2);
    }

    /** @brief Verifica que el constructor establezca texto, id y tipo */
    @Test
    public void constructor_setsTextAndId_andType() throws Exception {
        assertEquals("MCQ test", mcq.getText());
        assertNotNull(mcq.getId());
        assertEquals(3, mcq.getTypeQuestion());
    }

    /** @brief Comprueba que `addOption` actualiza las opciones y el tipo */
    @Test
    public void addOption_updatesOptions_and_type() {
        mcq.addOption("D");
        assertEquals(4, mcq.getTypeQuestion());
        assertTrue(mcq.getOptions().contains("D"));
    }

    /** @brief Lanza excepción si el constructor recibe `maxCorrect` inválido */
    @Test(expected = AppExceptions.QuestionException.class)
    public void testConstructorInvalidMaxAnswers() throws AppExceptions.QuestionException {
        ArrayList<String> opts = new ArrayList<>();
        opts.add("A");
        opts.add("B");
        new MultipleChoiceQuestion("bad", 1.0, opts, 0);
    }

    /** @brief Lanza excepción al establecer `maxCorrectAnswers` inválido */
    @Test(expected = domain.AppExceptions.QuestionException.class)
    public void setMaxCorrectAnswers_invalid_throws() throws Exception {
        mcq.setMaxCorrectAnswers(0);
    }

    /**
     * @brief Verifica que `answerQuestion` normalice y guarde la respuesta en bits
     */
    @Test
    public void answerQuestion_setsNormalizedTextBits() throws Exception {
        PersonStub p = new PersonStub("picker");
        TextResponse tr = new TextResponse("Option1, Option3", p.getUsername());
        mcq.answerQuestion(tr);

        TextResponse stored = (TextResponse) mcq.getResponseByUsername("picker");
        assertNotNull(stored);
        assertEquals("101", stored.getNormalizedText());
    }

    /** @brief Verifica el tipo correcto de la pregunta */
    @Test
    public void getRightType() throws Exception {
        assertTrue(mcq.getTypeQuestion() > 0);
    }
}
