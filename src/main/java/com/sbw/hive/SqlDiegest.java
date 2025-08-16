package com.sbw.hive;
import org.apache.calcite.sql.*;
import org.apache.calcite.sql.util.SqlShuttle;
import org.checkerframework.checker.nullness.qual.Nullable;
import java.util.ArrayList;
import java.util.List;

public class SqlDiegest extends SqlShuttle {
    // 添加属性来记录关联表的信息
    private List<JoinInfo> joinInfos = new ArrayList<>();
    private List<WhereInfo> whereInfos = new ArrayList<>();
    private int joinCount = 0;



    // 获取所有连接信息的方法
    public List<JoinInfo> getJoinInfos() {
        return joinInfos;
    }
    public List<WhereInfo> getWhereInfos() {
        return whereInfos;
    }


    // 获取连接数量的方法
    public int getJoinCount() {
        return joinCount;
    }

    @Override
    public @Nullable SqlNode visit(SqlCall call) {
        if (call instanceof SqlJoin) {
            SqlJoin join = (SqlJoin) call;
            SqlNode left = join.getLeft();
            SqlNode right = join.getRight();
            SqlNode condition = join.getCondition();
            JoinType joinType = join.getJoinType();

//            System.out.println("Join Type: " + joinType);
//            System.out.println("Left: " + left);
//            System.out.println("Right: " + right);
//            System.out.println("Condition: " + condition);
//            System.out.println("---");

            // 记录连接信息
            joinInfos.add(new JoinInfo(join, left, right, joinType, condition));
            joinCount++;
        }

        /* 2. 处理语句级 WHERE */
        if (call instanceof SqlSelect) {
            SqlSelect select = (SqlSelect) call;
            captureWhere(select.getWhere());
        } else if (call instanceof SqlUpdate) {
            SqlUpdate update = (SqlUpdate) call;
            captureWhere(update.getCondition());
        } else if (call instanceof SqlDelete) {
            SqlDelete delete = (SqlDelete) call;
            captureWhere(delete.getCondition());
        }
        return super.visit(call);
    }

    /* ---------- 工具方法：统一收集 WHERE ---------- */
    private void captureWhere(@Nullable SqlNode where) {
        if (where != null) {
            whereInfos.add(new WhereInfo(where));
        }
    }

    // 内部类用于存储连接信息
    public static class JoinInfo {
        private SqlJoin joinNode;
        private SqlNode leftTable;
        private SqlNode rightTable;
        private JoinType joinType;
        private SqlNode condition;

        public JoinInfo(SqlJoin joinNode, SqlNode leftTable, SqlNode rightTable, JoinType joinType, SqlNode condition) {
            this.joinNode = joinNode;
            this.leftTable = leftTable;
            this.rightTable = rightTable;
            this.joinType = joinType;
            this.condition = condition;
        }

        // Getters
        public SqlJoin getJoinNode() {
            return joinNode;
        }

        public SqlNode getLeftTable() {
            return leftTable;
        }

        public SqlNode getRightTable() {
            return rightTable;
        }

        public JoinType getJoinType() {
            return joinType;
        }

        public SqlNode getCondition() {
            return condition;
        }

        @Override
        public String toString() {
            return "JoinInfo{" +
                    "leftTable=" + leftTable +
                    ", rightTable=" + rightTable +
                    ", joinType=" + joinType +
                    ", condition=" + condition +
                    '}';
        }
    }

    public static class WhereInfo {
        private final SqlNode condition;

        public WhereInfo(SqlNode condition) {
            this.condition = condition;
        }

        public SqlNode getCondition() {
            return condition;
        }

        @Override
        public String toString() {
            return "WhereInfo{condition=" + condition + '}';
        }
    }
}
