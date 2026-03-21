package com.sbw.hive;

import com.sbw.hive.utils.SqlUtils;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JoinRealTest {
    @Test
    public void test() throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader("src/test/sql/sql1"));
        StringBuilder sqlBuilder = new StringBuilder();

        String line;
        while ((line = reader.readLine()) != null) {
            sqlBuilder.append(line).append("\n");
        }

        String sql = SqlUtils.removeCommentsAndLineBreaks(sqlBuilder.toString());
        MultiSqlProcessor processor = new MultiSqlProcessor();

        List<MultiSqlProcessor.SqlProcessResult> results = processor.processMultiSql(sql);

        assertEquals(2, results.size());
        assertTrue(results.get(0).isParsed());
        assertTrue(results.get(0).getSql().contains("left join"));
        assertTrue(results.get(1).isParsed());
    }
}
