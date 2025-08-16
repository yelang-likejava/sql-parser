package com.sbw.hive;

import com.google.common.annotations.VisibleForTesting;
import com.sbw.hive.utils.SqlUtils;
import org.apache.calcite.jdbc.CalciteSchema;
import org.apache.calcite.rel.RelNode;
import org.apache.calcite.rel.RelRoot;
import org.apache.calcite.rel.RelShuttle;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.calcite.sql.parser.SqlParser;
import org.apache.calcite.tools.*;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class JoinRealTest {
    @Test
    public void test() throws IOException, SqlParseException, ValidationException, RelConversionException {
        BufferedReader reader = new BufferedReader(new FileReader("src/test/sql/sql1"));
        StringBuffer sql1 = new StringBuffer();

        String line;
        while ((line = reader.readLine()) != null) {
            sql1.append(line);
            sql1.append("\n");


        }
        String sql1String = sql1.toString();
        String sql = SqlUtils.removeCommentsAndLineBreaks(sql1String);
        System.out.println(sql.toString());


        SqlParser parser = SqlParser.create(sql.toString());
        SqlNode sqlNode = parser.parseQuery();

        SqlDiegest joinVisitor = new SqlDiegest(); //本质上是个vistor
        SqlNode accept = sqlNode.accept(joinVisitor);
        System.out.println(accept.toString());


    }
}
