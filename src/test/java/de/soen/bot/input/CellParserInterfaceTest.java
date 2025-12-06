package de.soen.bot.input;

import de.soen.bot.input.cells.FinishCellParser;
import de.soen.bot.input.cells.FloorCellParser;
import de.soen.bot.input.cells.FormCellParser;
import de.soen.bot.input.cells.WallCellParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import de.soen.bot.maze.*;
import org.junit.jupiter.api.Test;

import java.net.PasswordAuthentication;
import java.text.ParseException;

import java.text.ParseException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class CellParserInterfaceTest {
    public CellParser cellParser ;

    @Test
    public void testWALLParse() throws ParseException {
        cellParser = new WallCellParser() ;
         Cell cell =   cellParser.parse(new String[]{"WALL"});
        assertInstanceOf(Wall.class, cell);
    }
    @Test
    public void testFLOORParse() throws ParseException {
        cellParser = new FloorCellParser() ;
        Cell cell =   cellParser.parse(new String[]{"FLOOR"});
        assertInstanceOf(Floor.class, cell);
    }
    @Test
    public void testFINISHParse() throws ParseException {
        cellParser = new FinishCellParser() ;
        Cell cell =   cellParser.parse(new String[]{"FINISH","0","0"});
        assertInstanceOf(Finish.class, cell);
    }
    @Test
    public void testFORMParse() throws ParseException {
        cellParser = new FormCellParser() ;
        Cell cell =   cellParser.parse(new String[]{"FORM","0","0"});
        assertInstanceOf(Form.class, cell);
    }


    @Test
    public void testWALLParseEx() throws ParseException {
        cellParser = new FloorCellParser();
        ParseException ex = assertThrows(ParseException.class
                , () ->cellParser.parse(new String[]{"falsche String"}));
        //Cell cell = cellParser.parse(new String[]{"WALL"});
        assertEquals(ex.getMessage(),"Kein FLOOR");
    }

    @Test
    public void testFLOORParseEx() throws ParseException {
        cellParser = new FloorCellParser();
        ParseException ex = assertThrows(ParseException.class
                , () ->cellParser.parse(new String[]{"falsche string"}));
        //Cell cell = cellParser.parse(new String[]{"WALL"});
        assertEquals(ex.getMessage(),"Kein FLOOR");
    }
    @Test
    public void testFINISHParseEx() throws ParseException {
        cellParser = new FinishCellParser();
        ParseException ex = assertThrows(ParseException.class
                , () ->cellParser.parse(new String[]{"falsche string"}));
        //Cell cell = cellParser.parse(new String[]{"WALL"});
        assertEquals(ex.getMessage(),"Kein FINISH");
    }
    @Test
    public void testFORMParseEx() throws ParseException {
        cellParser = new FormCellParser();
        ParseException ex = assertThrows(ParseException.class
                , () ->cellParser.parse(new String[]{"falsche String"}));
        //Cell cell = cellParser.parse(new String[]{"WALL"});
        assertEquals(ex.getMessage(),"Kein FORM");
    }
    @Test
    public void testWALLParseKeyword() throws ParseException {
        cellParser = new WallCellParser();
        assertEquals("WALL" ,  cellParser.keyword());
    }
    @Test
    public void testFLOORParseKeyword() throws ParseException {
        cellParser = new FloorCellParser();
        assertEquals("FLOOR" ,  cellParser.keyword());
    }
    @Test
    public void testFINISHParseKeyword() throws ParseException {
        cellParser = new FinishCellParser();
        assertEquals("FINISH" ,  cellParser.keyword());
    }
    @Test
    public void testFORMParseKeyword() throws ParseException {
        cellParser = new FormCellParser();
        assertEquals("FORM" ,  cellParser.keyword());
    }
}
