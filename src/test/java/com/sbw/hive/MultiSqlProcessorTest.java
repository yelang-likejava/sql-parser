package com.sbw.hive;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MultiSqlProcessorTest {

    @Test
    public void testSplitStatementsIgnoresSemicolonsInStringsAndComments() throws Exception {
        MultiSqlProcessor processor = new MultiSqlProcessor();
        String multiSql = ""
                + "SELECT ';' AS literal; "
                + "SELECT 1 -- comment ; should not split\n"
                + "FROM dual; "
                + "SELECT \"semi;colon\" AS quoted_name;";

        List<MultiSqlProcessor.SqlProcessResult> results = processor.processMultiSql(multiSql);

        assertEquals(3, results.size());
        assertTrue(results.get(0).getSql().contains("';'"));
        assertTrue(results.get(1).getSql().contains("comment ; should not split"));
        assertTrue(results.get(2).getSql().contains("\"semi;colon\""));
    }

    @Test
    public void testSplitStatementsIgnoresSemicolonsInBlockComments() throws Exception {
        MultiSqlProcessor processor = new MultiSqlProcessor();
        String multiSql = ""
                + "SELECT 1 /* keep ; inside comment */ FROM dual; "
                + "SELECT 2;";

        List<MultiSqlProcessor.SqlProcessResult> results = processor.processMultiSql(multiSql);

        assertEquals(2, results.size());
        assertTrue(results.get(0).getSql().contains("/* keep ; inside comment */"));
        assertTrue(results.get(1).getSql().contains("SELECT 2"));
    }
}
