package com.recruit.manage.config;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ReadOnlyInterceptor implements InnerInterceptor {

    private static final Set<String> READ_ONLY_TABLES = new HashSet<>(Arrays.asList(
            "archive_recruit_data",
            "archive_oper_log"
    ));

    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
    }

    @Override
    public void beforeUpdate(Executor executor, MappedStatement ms, Object parameter) throws SQLException {
        BoundSql boundSql = ms.getBoundSql(parameter);
        String sql = boundSql.getSql().toLowerCase();

        for (String table : READ_ONLY_TABLES) {
            if (sql.contains("update " + table) || sql.contains("delete from " + table)) {
                throw new SQLException("归档表 [" + table + "] 为只读表，不允许执行修改或删除操作");
            }
        }
    }
}