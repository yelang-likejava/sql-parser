package com.sbw.hive;

import com.sbw.hive.utils.SqlUtils;
import org.apache.calcite.config.Lex;
import org.apache.calcite.jdbc.CalciteSchema;
import org.apache.calcite.rel.RelRoot;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.calcite.sql.parser.SqlParser;
import org.apache.calcite.tools.FrameworkConfig;
import org.apache.calcite.tools.Frameworks;
import org.apache.calcite.tools.Planner;
import org.apache.calcite.tools.RelConversionException;
import org.apache.calcite.tools.ValidationException;

import java.util.ArrayList;
import java.util.List;

public class MultiSqlProcessor {

    private final SchemaPlus rootSchema;
    private final FrameworkConfig config;

    public MultiSqlProcessor() {
        rootSchema = CalciteSchema.createRootSchema(true).plus();
        config = Frameworks.newConfigBuilder()
                .defaultSchema(rootSchema)
                .parserConfig(createParserConfig())
                .build();
    }

    static SqlParser.Config createParserConfig() {
        return SqlParser.config()
                .withLex(Lex.MYSQL)
                .withParserFactory(DemoSqlParserImpl.FACTORY);
    }

    public List<SqlProcessResult> processMultiSql(String multiSql)
            throws SqlParseException, ValidationException, RelConversionException {
        List<SqlProcessResult> results = new ArrayList<>();
        List<String> sqlStatements = SqlUtils.splitStatements(multiSql);

        for (int i = 0; i < sqlStatements.size(); i++) {
            results.add(processSingleSql(sqlStatements.get(i), i + 1));
        }

        return results;
    }

    private SqlProcessResult processSingleSql(String sql, int statementIndex)
            throws SqlParseException, ValidationException, RelConversionException {
        SqlProcessResult result = new SqlProcessResult(statementIndex, sql);

        try {
            Planner planner = Frameworks.getPlanner(config);
            SqlParser parser = SqlParser.create(sql, createParserConfig());

            SqlNode sqlNode = parser.parseStmt();
            result.setParsed(true);

            SqlNode validatedNode = planner.validate(sqlNode);
            result.setValidated(true);

            RelRoot relRoot = planner.rel(validatedNode);
            result.setRelNode(relRoot.rel);

            SqlDiegest sqlDiegest = new SqlDiegest();
            validatedNode.accept(sqlDiegest);
            result.setJoinInfos(sqlDiegest.getJoinInfos());
            result.setJoinCount(sqlDiegest.getJoinCount());
        } catch (Exception e) {
            result.setError(e.getMessage());
        }

        return result;
    }

    public SchemaPlus getRootSchema() {
        return rootSchema;
    }

    public static class SqlProcessResult {
        private final int statementIndex;
        private final String sql;
        private boolean parsed;
        private boolean validated;
        private org.apache.calcite.rel.RelNode relNode;
        private String error;
        private int joinCount;
        private List<SqlDiegest.JoinInfo> joinInfos;

        public SqlProcessResult(int statementIndex, String sql) {
            this.statementIndex = statementIndex;
            this.sql = sql;
        }

        public int getStatementIndex() {
            return statementIndex;
        }

        public String getSql() {
            return sql;
        }

        public boolean isParsed() {
            return parsed;
        }

        public void setParsed(boolean parsed) {
            this.parsed = parsed;
        }

        public boolean isValidated() {
            return validated;
        }

        public void setValidated(boolean validated) {
            this.validated = validated;
        }

        public org.apache.calcite.rel.RelNode getRelNode() {
            return relNode;
        }

        public void setRelNode(org.apache.calcite.rel.RelNode relNode) {
            this.relNode = relNode;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }

        public int getJoinCount() {
            return joinCount;
        }

        public void setJoinCount(int joinCount) {
            this.joinCount = joinCount;
        }

        public List<SqlDiegest.JoinInfo> getJoinInfos() {
            return joinInfos;
        }

        public void setJoinInfos(List<SqlDiegest.JoinInfo> joinInfos) {
            this.joinInfos = joinInfos;
        }
    }
}
