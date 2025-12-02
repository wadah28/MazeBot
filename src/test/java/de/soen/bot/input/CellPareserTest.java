package de.soen.bot.input;

import de.soen.bot.input.cells.FinishCellParser;
import de.soen.bot.maze.*;
import org.junit.jupiter.api.Test;
import java.text.ParseException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CellPareserTest {


    @Test
    void fromline_paerseWall() throws ParseException {
        Cell cell = CellParsers.fromLine("WALL");
        assertTrue(cell instanceof Wall);
    }
    @Test
    void fromline_paerseFinish() throws ParseException {
        Cell cell = CellParsers.fromLine("FINISH 0 0");
        assertTrue(cell instanceof Finish);
    }
    @Test
    void fromline_paerseForm() throws ParseException {
        Cell cell = CellParsers.fromLine("FORM 0 0");
        assertTrue(cell instanceof Form);
    }
    @Test
    void fromline_paerseFloor() throws ParseException {
        Cell cell = CellParsers.fromLine("FLOOR");
        assertTrue(cell instanceof Floor);
    }


    //Tirm
    @Test
    void fromline_tirmWall() throws ParseException {
        Cell cell = CellParsers.fromLine("  WALL  ");
        assertTrue(cell instanceof Wall);
    }
    @Test
    void fromline_paerseTirmFinish() throws ParseException {
        Cell cell = CellParsers.fromLine("    FINISH    0     0   ");
        assertTrue(cell instanceof Finish);
    }
    @Test
    void fromline_paerseTirmForm() throws ParseException {
        Cell cell = CellParsers.fromLine("       FORM 0      0    " );
        assertTrue(cell instanceof Form);
    }
    @Test
    void fromline_paerseTirmFloor() throws ParseException {
        Cell cell = CellParsers.fromLine("     FLOOR     ");
        assertTrue(cell instanceof Floor);
    }


    //parse
    //Finish params
    @Test
    void fromline_paerseFinish_pares_fir_param() throws ParseException {
        assertThrows(ParseException.class, () ->CellParsers.fromLine(" w a d a h"));
    }
    @Test
    void fromline_paerseFinish_pares_sec_param() throws ParseException {
    assertThrows(NumberFormatException.class, () ->CellParsers.fromLine("FINISH w a"));
    }
    @Test
    void fromline_paerseFinish_pares_3ed_param() throws ParseException {
        assertThrows(NumberFormatException.class, () ->CellParsers.fromLine("FINISH 0 a"));
    }

    //form params
    @Test
    void fromline_paerseFomr_pares_fir_param() throws ParseException {
        assertThrows(ParseException.class, () ->CellParsers.fromLine(" w a d a h"));
    }
    @Test
    void fromline_paerseForm_pares_sec_param() throws ParseException {
        assertThrows(NumberFormatException.class, () ->CellParsers.fromLine("FINISH w a"));
    }
    @Test
    void fromline_paerseForm_pares_3ed_param() throws ParseException {
        assertThrows(NumberFormatException.class, () ->CellParsers.fromLine("FINISH 0 a"));
    }
    @Test
    void fromline_paerseForm_pares_4th_param() throws ParseException {
        assertThrows(ParseException.class, () ->CellParsers.fromLine("FINISH 0 1 w"));
    }



}
