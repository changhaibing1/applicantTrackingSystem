package com.recruit.manage.config;

import com.baomidou.mybatisplus.core.plugins.InterceptorIgnoreHelper;
import com.recruit.manage.annotation.DataPermission;
import com.recruit.manage.utils.CurrentUserContext;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.update.Update;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class DataPermissionUpdateInterceptor implements Interceptor {

    private static final Set<String> DATA_ISOLATION_TABLES = new HashSet<>(Arrays.asList(
            "recruit_data",
            "recruit_draft",
            "contract_info",
            "archive_recruit_data"
    ));

    private boolean isRegistered = false;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];

        if (shouldIgnore(ms)) {
            return invocation.proceed();
        }

        Long supplierId = getCurrentSupplierId();
        if (supplierId == null) {
            return invocation.proceed();
        }

        SqlCommandType commandType = ms.getSqlCommandType();
        if (commandType == SqlCommandType.UPDATE || commandType == SqlCommandType.DELETE) {
            Set<String> isolationTables = getIsolationTables(ms);
            BoundSql boundSql = ms.getBoundSql(parameter);
            String originalSql = boundSql.getSql();
            String newSql = parserMulti(originalSql, supplierId, isolationTables);

            if (!originalSql.equals(newSql)) {
                org.apache.ibatis.mapping.SqlSource originalSqlSource = ms.getSqlSource();
                
                org.apache.ibatis.mapping.SqlSource newSqlSource = new org.apache.ibatis.mapping.SqlSource() {
                    @Override
                    public BoundSql getBoundSql(Object parameterObject) {
                        BoundSql bs = originalSqlSource.getBoundSql(parameterObject);
                        try {
                            Field sqlField = BoundSql.class.getDeclaredField("sql");
                            sqlField.setAccessible(true);
                            sqlField.set(bs, newSql);
                        } catch (Exception e) {
                        }
                        return bs;
                    }
                };
                
                Field sqlSourceField = MappedStatement.class.getDeclaredField("sqlSource");
                sqlSourceField.setAccessible(true);
                sqlSourceField.set(ms, newSqlSource);
            }
        }

        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        if (target instanceof Executor) {
            return org.apache.ibatis.plugin.Plugin.wrap(target, this);
        }
        return target;
    }

    private boolean shouldIgnore(MappedStatement ms) {
        if (InterceptorIgnoreHelper.willIgnoreDataPermission(ms.getId())) {
            return true;
        }

        DataPermission annotation = getDataPermissionAnnotation(ms);
        if (annotation != null && annotation.bypass()) {
            return CurrentUserContext.isSuperAdmin();
        }

        if (CurrentUserContext.isAdmin()) {
            return true;
        }

        if (!CurrentUserContext.isSupplier()) {
            return true;
        }

        return false;
    }

    private DataPermission getDataPermissionAnnotation(MappedStatement ms) {
        try {
            String mapperMethod = ms.getId();
            String className = mapperMethod.substring(0, mapperMethod.lastIndexOf("."));
            String methodName = mapperMethod.substring(mapperMethod.lastIndexOf(".") + 1);

            Class<?> mapperClass = Class.forName(className);
            Method[] methods = mapperClass.getMethods();

            for (Method method : methods) {
                if (method.getName().equals(methodName)) {
                    return method.getAnnotation(DataPermission.class);
                }
            }
        } catch (Exception e) {
        }
        return null;
    }

    private Set<String> getIsolationTables(MappedStatement ms) {
        try {
            DataPermission annotation = getDataPermissionAnnotation(ms);
            if (annotation != null && annotation.tables() != null && annotation.tables().length > 0) {
                Set<String> tables = new HashSet<>();
                for (String table : annotation.tables()) {
                    tables.add(table.toLowerCase());
                }
                return tables;
            }
        } catch (Exception e) {
        }
        return DATA_ISOLATION_TABLES;
    }

    private Long getCurrentSupplierId() {
        return CurrentUserContext.getSupplierId();
    }

    private String parserMulti(String sql, Long supplierId, Set<String> isolationTables) {
        try {
            Statement statement = CCJSqlParserUtil.parse(sql);

            if (statement instanceof Update) {
                processUpdate((Update) statement, supplierId, isolationTables);
            } else if (statement instanceof Delete) {
                processDelete((Delete) statement, supplierId, isolationTables);
            }

            return statement.toString();
        } catch (JSQLParserException e) {
            return sql;
        }
    }

    private void processUpdate(Update update, Long supplierId, Set<String> isolationTables) {
        Table table = update.getTable();
        if (table != null) {
            String tableName = table.getName().toLowerCase();

            for (String isolationTable : isolationTables) {
                if (tableName.equals(isolationTable) || tableName.contains(isolationTable)) {
                    Expression where = update.getWhere();
                    Expression condition = createSupplierCondition(supplierId);

                    if (where == null) {
                        update.setWhere(condition);
                    } else {
                        update.setWhere(new AndExpression(where, condition));
                    }
                    break;
                }
            }
        }
    }

    private void processDelete(Delete delete, Long supplierId, Set<String> isolationTables) {
        Table table = delete.getTable();
        if (table != null) {
            String tableName = table.getName().toLowerCase();
            if (isolationTables.contains(tableName)) {
                Expression where = delete.getWhere();
                Expression condition = createSupplierCondition(supplierId);

                if (where == null) {
                    delete.setWhere(condition);
                } else {
                    delete.setWhere(new AndExpression(where, condition));
                }
            }
        }
    }

    private Expression createSupplierCondition(Long supplierId) {
        EqualsTo equalsTo = new EqualsTo();
        equalsTo.setLeftExpression(new Column("supplier_id"));
        equalsTo.setRightExpression(new LongValue(supplierId));
        return equalsTo;
    }
}
