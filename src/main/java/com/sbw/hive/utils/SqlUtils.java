package com.sbw.hive.utils;

import java.util.ArrayList;
import java.util.List;

public class SqlUtils {

    public static String removeCommentsAndLineBreaks(String sql) {
        if (sql == null || sql.isEmpty()) {
            return sql;
        }

        String result = sql.replaceAll("/\\*[\\s\\S]*?\\*/", " ");
        result = result.replaceAll("--.*", " ");
        result = result.replaceAll("[\\r\\n]+", " ");
        result = result.replaceAll("\\s+", " ");
        return result.trim();
    }

    public static List<String> splitStatements(String sql) {
        List<String> statements = new ArrayList<>();
        if (sql == null || sql.trim().isEmpty()) {
            return statements;
        }

        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inBacktickQuote = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < sql.length(); i++) {
            char currentChar = sql.charAt(i);
            char nextChar = i + 1 < sql.length() ? sql.charAt(i + 1) : '\0';

            if (inLineComment) {
                current.append(currentChar);
                if (currentChar == '\n' || currentChar == '\r') {
                    inLineComment = false;
                }
                continue;
            }

            if (inBlockComment) {
                current.append(currentChar);
                if (currentChar == '*' && nextChar == '/') {
                    current.append(nextChar);
                    i++;
                    inBlockComment = false;
                }
                continue;
            }

            if (!inSingleQuote && !inDoubleQuote && !inBacktickQuote) {
                if (currentChar == '-' && nextChar == '-') {
                    current.append(currentChar).append(nextChar);
                    i++;
                    inLineComment = true;
                    continue;
                }
                if (currentChar == '/' && nextChar == '*') {
                    current.append(currentChar).append(nextChar);
                    i++;
                    inBlockComment = true;
                    continue;
                }
            }

            if (currentChar == '\'' && !inDoubleQuote && !inBacktickQuote) {
                current.append(currentChar);
                if (inSingleQuote && nextChar == '\'') {
                    current.append(nextChar);
                    i++;
                } else {
                    inSingleQuote = !inSingleQuote;
                }
                continue;
            }

            if (currentChar == '"' && !inSingleQuote && !inBacktickQuote) {
                current.append(currentChar);
                if (inDoubleQuote && nextChar == '"') {
                    current.append(nextChar);
                    i++;
                } else {
                    inDoubleQuote = !inDoubleQuote;
                }
                continue;
            }

            if (currentChar == '`' && !inSingleQuote && !inDoubleQuote) {
                current.append(currentChar);
                inBacktickQuote = !inBacktickQuote;
                continue;
            }

            if (currentChar == ';' && !inSingleQuote && !inDoubleQuote && !inBacktickQuote) {
                String statement = current.toString().trim();
                if (!statement.isEmpty()) {
                    statements.add(statement);
                }
                current.setLength(0);
                continue;
            }

            current.append(currentChar);
        }

        String trailingStatement = current.toString().trim();
        if (!trailingStatement.isEmpty()) {
            statements.add(trailingStatement);
        }

        return statements;
    }
}
