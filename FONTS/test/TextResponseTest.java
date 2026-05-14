package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import domain.AppExceptions;
import domain.NumericResponse;
import domain.Response;
import domain.TextResponse;
import stubs.PersonStub;

public class TextResponseTest {
  private TextResponse r1;
  private TextResponse r2;
  private TextResponse r3;
  private PersonStub p1, p2, p3, p4, p5;

  @Before
  public void setUp() {
    p1 = new PersonStub("p1");
    p2 = new PersonStub("p2");
    p3 = new PersonStub("p3");
    p4 = new PersonStub("p4");
    p5 = new PersonStub("p5");

    r1 = new TextResponse("hello", p1.getUsername());
    r2 = new TextResponse("hello", p2.getUsername());
    r3 = new TextResponse("bye", p3.getUsername());
  }

  @Test
  public void testConstructor_BasicText() {
    TextResponse response = new TextResponse("Test", p1.getUsername());
    assertEquals("Test", response.getText());
    assertEquals("test", response.getNormalizedText());
  }

  /*
   * @Test
   * public void testConstructor_WithNormalizedText() {
   * TextResponse response = new TextResponse("Option 1, Option 3", "101", p1);
   * assertEquals("Option 1, Option 3", response.getText());
   * assertEquals("101", response.getNormalizedText());
   * }
   */

  @Test
  public void testConstructor_NullText() {
    TextResponse response = new TextResponse(null, p1.getUsername());
    assertEquals(null, response.getText());
    assertEquals("", response.getNormalizedText());
  }

  @Test
  public void testCalculateDistance_SameText() {
    assertEquals(0.0, r1.calculateDistance(r2), 0.0001);
  }

  @Test
  public void testCalculateDistance_DifferentText() {
    TextResponse r4 = new TextResponse("bya", p4.getUsername());
    assertEquals((1.0) / (3.0), r3.calculateDistance(r4), 0.0001);
  }

  @Test
  public void testCalculateDistance_DifferentLength() {
    assertEquals(1.0, r1.calculateDistance(r3), 0.0001);
  }

  @Test
  public void testCalculateDistance_EmptyStrings() {
    TextResponse empty1 = new TextResponse("", p4.getUsername());
    TextResponse empty2 = new TextResponse("", p5.getUsername());
    assertEquals(0.0, empty1.calculateDistance(empty2), 0.0001);
  }

  @Test
  public void testCalculateDistance_OneEmpty() {
    TextResponse empty = new TextResponse("", p4.getUsername());
    assertEquals(1.0, empty.calculateDistance(r1), 0.0001);
    assertEquals(1.0, r1.calculateDistance(empty), 0.0001);
  }

  @Test
  public void testCalculateDistance_SingleCharacterDifference() {
    TextResponse ra = new TextResponse("cat", p1.getUsername());
    TextResponse rb = new TextResponse("car", p2.getUsername());
    assertEquals(1.0 / 3.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testCalculateDistance_Insertion() {
    TextResponse ra = new TextResponse("cat", p1.getUsername());
    TextResponse rb = new TextResponse("cats", p2.getUsername());
    assertEquals(0.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testCalculateDistance_Deletion() {
    TextResponse ra = new TextResponse("cats", p1.getUsername());
    TextResponse rb = new TextResponse("cat", p2.getUsername());
    assertEquals(0.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testCalculateDistance_CaseInsensitive() {
    TextResponse ra = new TextResponse("HELLO", p1.getUsername());
    TextResponse rb = new TextResponse("hello", p2.getUsername());
    assertEquals(0.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testCalculateDistance_WithPunctuation() {
    TextResponse ra = new TextResponse("Hello, World!", p1.getUsername());
    TextResponse rb = new TextResponse("hello world", p2.getUsername());
    assertEquals(0.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testCalculateDistance_WithExtraSpaces() {
    TextResponse ra = new TextResponse("hello   world", p1.getUsername());
    TextResponse rb = new TextResponse("hello world", p2.getUsername());
    assertEquals(0.0, ra.calculateDistance(rb), 0.0001);
  }

  /*
   * @Test
   * public void testCalculateDistance_MultipleOptions() throws
   * AppExceptions.TypeRuntimeException {
   * 
   * TextResponse ra = new TextResponse("Options", "101", p1);
   * TextResponse rb = new TextResponse("Options", "100", p2);
   * assertEquals(1.0 / 3.0, ra.calculateDistance(rb), 0.0001);
   * }
   */

  @Test(expected = AppExceptions.TypeRuntimeException.class)
  public void testCalculateDistance_WrongType() {
    NumericResponse numResponse = new NumericResponse(5.0, p1.getUsername());
    r1.calculateDistance(numResponse);
  }

  @Test
  public void testCreateMeanResponse_AllSame() {
    ArrayList<Response> candidates = new ArrayList<>();
    TextResponse rA = new TextResponse("cat", p1.getUsername());
    TextResponse rB = new TextResponse("cat", p2.getUsername());
    TextResponse rC = new TextResponse("cat", p3.getUsername());
    candidates.add(rA);
    candidates.add(rB);
    candidates.add(rC);
    Response mean = rA.createMeanResponse(candidates);
    TextResponse meanTR = (TextResponse) mean;
    assertEquals("cat", meanTR.getText());
  }

  @Test
  public void testCreateMeanResponse_Medoid() {
    ArrayList<Response> candidates = new ArrayList<>();
    TextResponse rA = new TextResponse("cat", p1.getUsername());
    TextResponse rB = new TextResponse("cats", p2.getUsername());
    TextResponse rC = new TextResponse("cat", p3.getUsername());
    candidates.add(rA);
    candidates.add(rB);
    candidates.add(rC);
    Response mean = rA.createMeanResponse(candidates);
    TextResponse meanTR = (TextResponse) mean;
    assertEquals("cat", meanTR.getText());
  }

  @Test
  public void testCreateMeanResponse_SingleCandidate() {
    ArrayList<Response> candidates = new ArrayList<>();
    TextResponse rA = new TextResponse("single", p1.getUsername());
    candidates.add(rA);

    Response mean = rA.createMeanResponse(candidates);
    TextResponse meanTR = (TextResponse) mean;
    assertEquals("single", meanTR.getText());
  }

  @Test
  public void testCreateMeanResponse_DifferentTexts() {
    ArrayList<Response> candidates = new ArrayList<>();
    TextResponse rA = new TextResponse("hello", p1.getUsername());
    TextResponse rB = new TextResponse("hallo", p2.getUsername());
    TextResponse rC = new TextResponse("hella", p3.getUsername());
    candidates.add(rA);
    candidates.add(rB);
    candidates.add(rC);
    Response mean = rA.createMeanResponse(candidates);
    assertNotNull(mean);
    assertTrue(mean instanceof TextResponse);
  }

  /*
   * @Test
   * public void testCreateMeanResponse_MultipleChoiceFormat() throws
   * AppExceptions.TypeRuntimeException {
   * ArrayList<Response> candidates = new ArrayList<>();
   * TextResponse rA = new TextResponse("Choice", "101", p1);
   * TextResponse rB = new TextResponse("Choice", "101", p2);
   * TextResponse rC = new TextResponse("Choice", "100", p3);
   * candidates.add(rA);
   * candidates.add(rB);
   * candidates.add(rC);
   * Response mean = rA.createMeanResponse(candidates);
   * TextResponse meanTR = (TextResponse) mean;
   * assertEquals("101", meanTR.getNormalizedText());
   * }
   */

  @Test(expected = AppExceptions.TypeRuntimeException.class)
  public void testCreateMeanResponse_WrongType() {
    ArrayList<Response> candidates = new ArrayList<>();
    candidates.add(r1);
    candidates.add(new NumericResponse(5.0, p2.getUsername()));
    r1.createMeanResponse(candidates);
  }

  @Test
  public void testNormalization_Lowercase() {
    TextResponse response = new TextResponse("UPPERCASE", p1.getUsername());
    assertEquals("uppercase", response.getNormalizedText());
  }

  @Test
  public void testNormalization_RemovePunctuation() {
    TextResponse response = new TextResponse("Hello, World!", p1.getUsername());
    assertEquals("hello world", response.getNormalizedText());
  }

  @Test
  public void testNormalization_RemoveSpecialCharacters() {
    TextResponse response = new TextResponse("Test@#$%Text", p1.getUsername());
    assertEquals("testtext", response.getNormalizedText());
  }

  @Test
  public void testNormalization_TrimSpaces() {
    TextResponse response = new TextResponse("  hello world  ", p1.getUsername());
    assertEquals("hello world", response.getNormalizedText());
  }

  @Test
  public void testNormalization_MultipleSpaces() {
    TextResponse response = new TextResponse("hello     world", p1.getUsername());
    assertEquals("hello world", response.getNormalizedText());
  }

  @Test
  public void testNormalization_KeepsNumbers() {
    TextResponse response = new TextResponse("Test123", p1.getUsername());
    assertEquals("test123", response.getNormalizedText());
  }

  @Test
  public void testNormalization_EmptyAfterCleaning() {
    TextResponse response = new TextResponse("@#$%", p1.getUsername());
    assertEquals("", response.getNormalizedText());
  }

  @Test
  public void testGetPrintable() {
    TextResponse response = new TextResponse("Sample text", p1.getUsername());
    assertEquals("p1: Sample text", response.getPrintable());
  }

  @Test
  public void testGetPrintable_WithSpecialCharacters() {
    TextResponse response = new TextResponse("Hello, World!", p2.getUsername());
    assertEquals("p2: Hello, World!", response.getPrintable());
  }

  @Test
  public void testGetText_RegularText() {
    TextResponse response = new TextResponse("Sample text", p1.getUsername());
    assertEquals("Sample text", response.getText());
  }

  /*
   * @Test
   * public void testToString_MultipleChoiceFormat() {
   * TextResponse response = new TextResponse("Options", "10101", p1);
   * assertEquals("10101", response.toString());
   * }
   */

  @Test
  public void testGetText_EmptyText() {
    TextResponse response = new TextResponse("", p1.getUsername());
    assertEquals("", response.getText());
  }

  @Test
  public void testGetText_NullText() {
      TextResponse response = new TextResponse(null, p1.getUsername());
      assertEquals(null, response.getText());
  }

  /*
   * @Test
   * public void testToString_BinaryString() {
   * TextResponse response = new TextResponse("Choice", "001", p1);
   * assertEquals("001", response.toString());
   * }
   * 
   * @Test
   * public void testToString_NotBinaryString() {
   * TextResponse response = new TextResponse("Choice", "abc", p1);
   * assertEquals("Choice", response.toString());
   * }
   */

  @Test
  public void testGetText() {
    TextResponse response = new TextResponse("Test text", p1.getUsername());
    assertEquals("Test text", response.getText());
  }

  @Test
  public void testGetNormalizedText() {
    TextResponse response = new TextResponse("Test Text!", p1.getUsername());
    assertEquals("test text", response.getNormalizedText());
  }

  @Test
  public void testDistance_VeryLongTexts() {
    String longText1 = "a".repeat(1000);
    String longText2 = "b".repeat(1000);
    TextResponse ra = new TextResponse(longText1, p1.getUsername());
    TextResponse rb = new TextResponse(longText2, p2.getUsername());
    assertEquals(1.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testDistance_UnicodeCharacters() {
    TextResponse ra = new TextResponse("café", p1.getUsername());
    TextResponse rb = new TextResponse("cafe", p2.getUsername());
    Double distance = ra.calculateDistance(rb);
    assertTrue(distance >= 0.0 && distance <= 1.0);
  }

  @Test
  public void testCreateMeanResponse_EmptyStrings() {
    ArrayList<Response> candidates = new ArrayList<>();
    TextResponse rA = new TextResponse("", p1.getUsername());
    TextResponse rB = new TextResponse("", p2.getUsername());
    candidates.add(rA);
    candidates.add(rB);
    Response mean = rA.createMeanResponse(candidates);
    TextResponse meanTR = (TextResponse) mean;
    assertEquals("", meanTR.getText());
  }

  @Test
  public void testDistance_OnlySpaces() {
    TextResponse ra = new TextResponse("   ", p1.getUsername());
    TextResponse rb = new TextResponse("", p2.getUsername());
    assertEquals(0.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testDistance_NumbersAndLetters() {
    TextResponse ra = new TextResponse("abc123", p1.getUsername());
    TextResponse rb = new TextResponse("abc124", p2.getUsername());
    assertEquals(1.0 / 6.0, ra.calculateDistance(rb), 0.0001);
  }

  @Test
  public void testFullWorkflow() {
    ArrayList<Response> responses = new ArrayList<>();
    responses.add(new TextResponse("The quick brown fox", p1.getUsername()));
    responses.add(new TextResponse("The quick brown dog", p2.getUsername()));
    responses.add(new TextResponse("The quick brown fox", p3.getUsername()));
    responses.add(new TextResponse("A fast brown fox", p4.getUsername()));
    Response mean = responses.get(0).createMeanResponse(responses);
    TextResponse meanTR = (TextResponse) mean;
    assertNotNull(meanTR.getText());
    for (Response r : responses) {
      Double distance = meanTR.calculateDistance(r);
      assertTrue(distance >= 0.0 && distance <= 1.0);
    }
  }

}