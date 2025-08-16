package com.sbw.hive;

import com.sbw.hive.utils.SqlUtils;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * SQL工具类测试
 */
public class SqlUtilsTest {

    @Test
    public void testRemoveCommentsAndLineBreaks() {
        // 测试包含多行注释的SQL
        String sql1 = "SELECT * /* 这是注释 */\nFROM table_name;";
        String expected1 = "SELECT * FROM table_name;";
        assertEquals(expected1, SqlUtils.removeCommentsAndLineBreaks(sql1));

        // 测试包含单行注释的SQL
        String sql2 = "SELECT * -- 这是单行注释\nFROM table_name;";
        String expected2 = "SELECT * FROM table_name;";
        assertEquals(expected2, SqlUtils.removeCommentsAndLineBreaks(sql2));

        // 测试包含换行符的SQL
        String sql3 = "SELECT \n*\nFROM \ntable_name;";
        String expected3 = "SELECT * FROM table_name;";
        assertEquals(expected3, SqlUtils.removeCommentsAndLineBreaks(sql3));

        // 测试复杂SQL
        String sql4 = "SELECT a, b, c -- 字段注释\n" +
                     "FROM table1 t1 /* 表注释 */\n" +
                     "JOIN table2 t2 ON t1.id = t2.id\n" +
                     "WHERE t1.status = 1;";
        String expected4 = "SELECT a, b, c FROM table1 t1 JOIN table2 t2 ON t1.id = t2.id WHERE t1.status = 1;";
        assertEquals(expected4, SqlUtils.removeCommentsAndLineBreaks(sql4));

        // 测试null输入
        assertNull(SqlUtils.removeCommentsAndLineBreaks(null));

        // 测试空字符串输入
        assertEquals("", SqlUtils.removeCommentsAndLineBreaks(""));
    }
}