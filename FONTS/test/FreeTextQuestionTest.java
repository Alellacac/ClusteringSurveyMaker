package test;

import domain.*;
import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import stubs.PersonStub;
import stubs.ResponseStub;

public class FreeTextQuestionTest {
    private FreeTextQuestion FreeTextQuestion;

    @Before
    public void setUp() {
        FreeTextQuestion = new FreeTextQuestion("Pregunta test", 1.0);
    }

    /** @brief Verifica constructor: texto, id y tipo */
    @Test
    public void constructor_setsTextAndId_andType() throws Exception {
        assertEquals("Pregunta test", FreeTextQuestion.getText());
        assertNotNull(FreeTextQuestion.getId());
        assertEquals(0, FreeTextQuestion.getTypeQuestion());
    }

    /** @brief Comprueba que `setText` actualiza el texto correctamente */
    @Test
    public void setText_valid_updatesText() throws Exception {
        FreeTextQuestion.setText("Nuevo texto");
        assertEquals("Nuevo texto", FreeTextQuestion.getText());
    }

    /** @brief Comprueba que `getPrintableAnswers` está vacío inicialmente */
    @Test
    public void getPrintableAnswers_initiallyEmpty() {
        assertTrue(FreeTextQuestion.getPrintableAnswers().isEmpty());
    }

    /** @brief Verifica el tipo correcto de la pregunta */
    @Test
    public void getRightType() throws Exception {
        assertEquals(FreeTextQuestion.getTypeQuestion(), 0);
    }

    /** @brief Responde la pregunta y obtiene la respuesta por persona/nombre */
    @Test
    public void answerQuestionAndGetResponseBy() throws Exception {
        ResponseStub r = new ResponseStub(1.0, "username");
        FreeTextQuestion.answerQuestion(r);

        Response respByName = FreeTextQuestion.getResponseByUsername("username");

        assertNotNull(respByName);
        assertTrue(respByName instanceof ResponseStub);
        assertEquals(1.0, ((ResponseStub) respByName).getValue(), 1e-9);
    }

    /** @brief Prueba la normalización de respuestas numéricas */
    @Test
    public void testGetNormalizedResponses() throws Exception {
        // Use NumericalQuestion to exercise numerical normalization logic
        NumericalQuestion nq = new NumericalQuestion("Num test", 1.0);
        NumericResponse nr1 = new NumericResponse(10.0, "u1");
        NumericResponse nr2 = new NumericResponse(20.0, "u2");

        nq.answerQuestion(nr1);
        nq.answerQuestion(nr2);

        ArrayList<Response> normalized = nq.getNormalizedResponses();
        assertEquals(2, normalized.size());

        // After normalization with min=10, max=20: nr1 -> 0.0, nr2 -> 1.0
        NumericResponse found1 = (NumericResponse) nq.getResponseByUsername("u1");
        NumericResponse found2 = (NumericResponse) nq.getResponseByUsername("u2");
        assertNotNull(found1);
        assertNotNull(found2);
        assertEquals(0.0, found1.getNormalizedNum(), 1e-9);
        assertEquals(1.0, found2.getNormalizedNum(), 1e-9);

        // Add a new response that changes the min to 5 -> forces recompute
        Person p3 = new Person("u3");
    /*
        nq.answerQuestion(nr3);

        ArrayList<Response> normalized2 = nq.getNormalizedResponses();
        assertEquals(3, normalized2.size());

        // New normalization: min=5, max=20 -> nr1 (10) normalized = (10-5)/(20-5) =
        // 0.333...
        NumericResponse f1b = (NumericResponse) nq.getResponseByUsername("u1");
        assertEquals((5.0) / (15.0), f1b.getNormalizedNum(), 1e-9);
        */
    }

    /** @brief Comprueba que `getPrintableAnswers` devuelve cadenas formateadas */
    @Test
    public void testGetPrintableAnswersReturnsFormattedStrings() throws Exception {
        TextResponse tr = new TextResponse("Hola mundo", "printer");
        FreeTextQuestion.answerQuestion(tr);

        ArrayList<String> printable = FreeTextQuestion.getPrintableAnswers();
        assertEquals(1, printable.size());
        assertEquals("printer: Hola mundo", printable.get(0));
    }
}