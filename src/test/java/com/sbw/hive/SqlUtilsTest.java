package com.sbw.hive;

import com.sbw.hive.utils.SqlUtils;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class SqlUtilsTest {

    @Test
    public void testRemoveCommentsAndLineBreaks() {
        String sql1 = "SELECT * /* 杩欐槸娉ㄩ噴 */\nFROM table_name;";
        String expected1 = "SELECT * FROM table_name;";
        assertEquals(expected1, SqlUtils.removeCommentsAndLineBreaks(sql1));

        String sql2 = "SELECT * -- 杩欐槸鍗曡娉ㄩ噴\nFROM table_name;";
        String expected2 = "SELECT * FROM table_name;";
        assertEquals(expected2, SqlUtils.removeCommentsAndLineBreaks(sql2));

        String sql3 = "SELECT \n*\nFROM \ntable_name;";
        String expected3 = "SELECT * FROM table_name;";
        assertEquals(expected3, SqlUtils.removeCommentsAndLineBreaks(sql3));

        String sql4 = "SELECT a, b, c -- 瀛楁娉ㄩ噴\n"
                + "FROM table1 t1 /* 琛ㄦ敞閲?*/\n"
                + "JOIN table2 t2 ON t1.id = t2.id\n"
                + "WHERE t1.status = 1;";
        String expected4 = "SELECT a, b, c FROM table1 t1 JOIN table2 t2 ON t1.id = t2.id WHERE t1.status = 1;";
        assertEquals(expected4, SqlUtils.removeCommentsAndLineBreaks(sql4));

        assertNull(SqlUtils.removeCommentsAndLineBreaks(null));
        assertEquals("", SqlUtils.removeCommentsAndLineBreaks(""));
    }

    @Test
    public void testSplitStatements() {
        String sql = ""
                + "SELECT 'a;b';"
                + "SELECT 1 /* c;d */;"
                + "SELECT `semi;name`;";

        List<String> statements = SqlUtils.splitStatements(sql);

        assertEquals(3, statements.size());
        assertEquals("SELECT 'a;b'", statements.get(0));
        assertEquals("SELECT 1 /* c;d */", statements.get(1));
        assertEquals("SELECT `semi;name`", statements.get(2));
    }
}
