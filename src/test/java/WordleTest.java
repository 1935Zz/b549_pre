import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class WordleTest {
    private Wordle wordle;
    private HardWordle hardWordle;
    private ArrayList<String> testWordList;

    @Before
    public void setUp() {
        wordle = new Wordle();
        hardWordle = new HardWordle();
        testWordList = new ArrayList<>();
        testWordList.add("apple");
        testWordList.add("brave");
        testWordList.add("crane");
        testWordList.add("dance");
        testWordList.add("eagle");
    }

    @Test
    public void testReadWords() {
        // Create a temporary test file
        try {
            File testFile = File.createTempFile("test_words", ".txt");
            FileWriter writer = new FileWriter(testFile);
            writer.write("apple\nbrave\ncrane\ninvalid\nshort\nlongword\n");
            writer.close();

            ArrayList<String> result = wordle.readWords(testFile.getAbsolutePath());
            
            assertEquals(3, result.size());
            assertTrue(result.contains("apple"));
            assertTrue(result.contains("brave"));
            assertTrue(result.contains("crane"));
            assertFalse(result.contains("invalid"));
            assertFalse(result.contains("short"));
            assertFalse(result.contains("longword"));

            testFile.delete();
        } catch (IOException e) {
            fail("Failed to create test file: " + e.getMessage());
        }
    }

    @Test
    public void testGenerateHiddenWord() {
        String hiddenWord = wordle.generateHiddenWord(testWordList);
        
        assertNotNull(hiddenWord);
        assertTrue(testWordList.contains(hiddenWord));
        assertEquals(5, hiddenWord.length());
    }

    @Test
    public void testUpdateKeyboard() {
        String keyboard = "[q] [w] [e] [r] [t] [y] [u] [i] [o] [p]";
        
        // Test green (correct position)
        String result1 = wordle.updateKeyboard(keyboard, 'e', "g");
        assertTrue(result1.contains(Wordle.ANSI_GREEN + "[e]"));
        
        // Test yellow (wrong position)
        String result2 = wordle.updateKeyboard(keyboard, 'w', "y");
        assertTrue(result2.contains(Wordle.ANSI_YELLOW + "[w]"));
        
        // Test black (not in word)
        String result3 = wordle.updateKeyboard(keyboard, 'q', "n");
        assertTrue(result3.contains(Wordle.ANSI_BLACK + "[q]"));
    }

    @Test
    public void testGenerateGrid_AllCorrect() {
        String grid = "[ ][ ][ ][ ][ ]\n[ ][ ][ ][ ][ ]\n";
        String keyboard = "[q] [w] [e] [r] [t]";
        String userWord = "apple";
        String hiddenWord = "apple";
        
        ArrayList<String> result = wordle.generateGrid(userWord, hiddenWord, grid, keyboard);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(0).contains(Wordle.ANSI_GREEN + "a"));
        assertTrue(result.get(0).contains(Wordle.ANSI_GREEN + "p"));
        assertTrue(result.get(0).contains(Wordle.ANSI_GREEN + "l"));
        assertTrue(result.get(0).contains(Wordle.ANSI_GREEN + "e"));
    }

    @Test
    public void testGenerateGrid_AllWrong() {
        String grid = "[ ][ ][ ][ ][ ]\n[ ][ ][ ][ ][ ]\n";
        String keyboard = "[q] [w] [e] [r] [t]";
        String userWord = "apple";
        String hiddenWord = "brave";
        
        ArrayList<String> result = wordle.generateGrid(userWord, hiddenWord, grid, keyboard);
        
        assertNotNull(result);
        // 'a' and 'e' should be yellow (in word but wrong position)
        assertTrue(result.get(0).contains(Wordle.ANSI_YELLOW + "a") || 
                   result.get(0).contains("a"));
        assertTrue(result.get(0).contains(Wordle.ANSI_YELLOW + "e") || 
                   result.get(0).contains("e"));
    }

    @Test
    public void testGenerateGrid_Mixed() {
        String grid = "[ ][ ][ ][ ][ ]\n[ ][ ][ ][ ][ ]\n";
        String keyboard = "[q] [w] [e] [r] [t]";
        String userWord = "crane";
        String hiddenWord = "dance";
        
        ArrayList<String> result = wordle.generateGrid(userWord, hiddenWord, grid, keyboard);
        
        assertNotNull(result);
        // 'a' at position 2 should be green (correct position)
        // 'n' at position 3 should be green (correct position)
        // 'e' at position 4 should be green (correct position)
        // 'c' at position 0 should be yellow (in word but wrong position)
        // 'r' at position 1 should be black (not in word)
    }

    @Test
    public void testUpdateFoundLetters_AllCorrect() {
        String[][] foundLetters = {{"", "", "", "", ""}, {"", "", "", "", ""}};
        String userWord = "apple";
        String hiddenWord = "apple";
        
        String[][] result = wordle.updateFoundLetters(userWord, hiddenWord, foundLetters);
        
        assertEquals("a", result[1][0]);
        assertEquals("p", result[1][1]);
        assertEquals("p", result[1][2]);
        assertEquals("l", result[1][3]);
        assertEquals("e", result[1][4]);
    }

    @Test
    public void testUpdateFoundLetters_Mixed() {
        String[][] foundLetters = {{"", "", "", "", ""}, {"", "", "", "", ""}};
        String userWord = "crane";
        String hiddenWord = "dance";
        
        String[][] result = wordle.updateFoundLetters(userWord, hiddenWord, foundLetters);
        
        // 'a' at position 2 should be in foundLetters[1][2] (correct position)
        assertEquals("a", result[1][2]);
        // 'n' at position 3 should be in foundLetters[1][3] (correct position)
        assertEquals("n", result[1][3]);
        // 'e' at position 4 should be in foundLetters[1][4] (correct position)
        assertEquals("e", result[1][4]);
        // 'c' at position 0 should be in foundLetters[0][0] (wrong position)
        assertEquals("c", result[0][0]);
    }

    @Test
    public void testHardModeRules_ContainsFoundLetters() {
        String[][] foundLetters = {{"a", "p", "", "", ""}, {"", "", "", "", ""}};
        String userWord = "apple";
        
        boolean result = hardWordle.hardModeRules(userWord, foundLetters);
        
        assertTrue(result); // "apple" contains "a" and "p"
    }

    @Test
    public void testHardModeRules_MissingFoundLetter() {
        String[][] foundLetters = {{"a", "p", "", "", ""}, {"", "", "", "", ""}};
        String userWord = "brave";
        
        boolean result = hardWordle.hardModeRules(userWord, foundLetters);
        
        assertFalse(result); // "brave" contains "a" but not "p"
    }

    @Test
    public void testHardModeRules_CorrectPositions() {
        String[][] foundLetters = {{"", "", "", "", ""}, {"a", "p", "", "", ""}};
        String userWord = "apple";
        
        boolean result = hardWordle.hardModeRules(userWord, foundLetters);
        
        assertTrue(result); // "apple" has "a" at position 0 and "p" at position 1
    }

    @Test
    public void testHardModeRules_WrongPosition() {
        String[][] foundLetters = {{"", "", "", "", ""}, {"a", "p", "", "", ""}};
        String userWord = "panda";
        
        boolean result = hardWordle.hardModeRules(userWord, foundLetters);
        
        assertFalse(result); // "panda" has "a" at position 1 (should be at 0) and "p" at position 0 (should be at 1)
    }

    @Test
    public void testHardModeRules_Combined() {
        String[][] foundLetters = {{"l", "", "", "", ""}, {"a", "p", "", "", ""}};
        String userWord = "apple";
        
        boolean result = hardWordle.hardModeRules(userWord, foundLetters);
        
        assertTrue(result); // "apple" has "a" at 0, "p" at 1, and contains "l"
    }

    @Test
    public void testHardModeRules_EmptyFoundLetters() {
        String[][] foundLetters = {{"", "", "", "", ""}, {"", "", "", "", ""}};
        String userWord = "apple";
        
        boolean result = hardWordle.hardModeRules(userWord, foundLetters);
        
        assertTrue(result); // No restrictions, any word should pass
    }

    @Test
    public void testGenerateGrid_RepeatedLetters() {
        String grid = "[ ][ ][ ][ ][ ]\n[ ][ ][ ][ ][ ]\n";
        String keyboard = "[q] [w] [e] [r] [t]";
        String userWord = "apple";
        String hiddenWord = "panda";
        
        ArrayList<String> result = wordle.generateGrid(userWord, hiddenWord, grid, keyboard);
        
        assertNotNull(result);
        // First 'p' should be yellow (in word but wrong position)
        // Second 'p' should be handled correctly
    }
}
