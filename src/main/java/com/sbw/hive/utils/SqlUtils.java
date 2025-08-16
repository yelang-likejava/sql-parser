package com.sbw.hive.utils;

/**
 * SQL处理工具类
 */
public class SqlUtils {
    
    /**
     * 去除SQL中的注释并将换行符替换为空格
     * 
     * @param sql 原始SQL字符串
     * @return 处理后的SQL字符串
     */
    public static String removeCommentsAndLineBreaks(String sql) {
        if (sql == null || sql.isEmpty()) {
            return sql;
        }
        
        // 处理多行注释 /* ... */
        String result = sql.replaceAll("/\\*[\\s\\S]*?\\*/", " ");
        
        // 处理单行注释 -- ....
        result = result.replaceAll("--.*", " ");
        
        // 将换行符替换为空格
        result = result.replaceAll("[\\r\\n]+", " ");
        
        // 将多个连续空格替换为单个空格
        result = result.replaceAll("\\s+", " ");
        
        // 去除首尾空格
        result = result.trim();
        
        return result;
    }
}