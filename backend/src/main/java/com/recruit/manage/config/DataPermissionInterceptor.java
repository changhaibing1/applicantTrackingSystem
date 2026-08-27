package com.recruit.manage.config;

import com.baomidou.mybatisplus.core.plugins.InterceptorIgnoreHelper;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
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
import net.sf.jsqlparser.statement.select.FromItem;
import net.sf.jsqlparser.statement.select.Join;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectBody;
import net.sf.jsqlparser.statement.select.SetOperationList;
import net.sf.jsqlparser.statement.select.SubSelect;
import net.sf.jsqlparser.statement.update.Update;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DataPermissionInterceptor implements InnerInterceptor {

    private static final Set<String> DATA_ISOLATION_TABLES = new HashSet<>(Arrays.asList(
            "recruit_data",
            "recruit_draft",
            "contract_info",
            "archive_recruit_data",
            "sys_warn_msg"
    ));

    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds,
                           ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
        if (shouldIgnore(ms)) {
            return;
        }

        Long supplierId = getCurrentSupplierId();
        if (supplierId == null) {
            return;
        }

        Set<String> isolationTables = getIsolationTables(ms);
        PluginUtils.MPBoundSql mpBs = PluginUtils.mpBoundSql(boundSql);
        String sql = mpBs.sql();
        
        System.out.println("DataPermissionInterceptor.beforeQuery: Mapper=" + ms.getId() + ", SQL=" + sql);
        
        if (!containsIsolationTable(sql, isolationTables)) {
            System.out.println("DataPermissionInterceptor.beforeQuery: Table not in isolation list, skipping");
            return;
        }
        
        mpBs.sql(parserMulti(sql, supplierId, isolationTables));
    }

    @Override
    public void beforeUpdate(Executor executor, MappedStatement ms, Object parameter) throws SQLException {
        if (shouldIgnore(ms)) {
            return;
        }

        Long supplierId = getCurrentSupplierId();
        if (supplierId == null) {
            return;
        }

        Set<String> isolationTables = getIsolationTables(ms);
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();
        String newSql = parserMulti(originalSql, supplierId, isolationTables);

        if (!originalSql.equals(newSql)) {
            try {
                Field sqlField = BoundSql.class.getDeclaredField("sql");
                sqlField.setAccessible(true);
                sqlField.set(boundSql, newSql);
            } catch (Exception e) {
                throw new RuntimeException("Failed to modify SQL", e);
            }
        }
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

            if (statement instanceof Select) {
                processSelect((Select) statement, supplierId, isolationTables);
            } else if (statement instanceof Update) {
                processUpdate((Update) statement, supplierId, isolationTables);
            } else if (statement instanceof Delete) {
                processDelete((Delete) statement, supplierId, isolationTables);
            }

            String result = statement.toString();
            if (!sql.equals(result)) {
                System.out.println("DataPermissionInterceptor: Original SQL -> " + sql);
                System.out.println("DataPermissionInterceptor: Modified SQL -> " + result);
            }
            return result;
        } catch (JSQLParserException e) {
            return sql;
        }
    }

    private void processSelect(Select select, Long supplierId, Set<String> isolationTables) {
        SelectBody selectBody = select.getSelectBody();

        if (selectBody instanceof PlainSelect) {
            PlainSelect plainSelect = (PlainSelect) selectBody;
            processPlainSelect(plainSelect, supplierId, isolationTables);
            processJoins(plainSelect, supplierId, isolationTables);
            processFromItem(plainSelect.getFromItem(), supplierId, isolationTables);
        } else if (selectBody instanceof SetOperationList) {
            SetOperationList setOperationList = (SetOperationList) selectBody;
            List<SelectBody> selectBodyList = setOperationList.getSelects();
            selectBodyList.forEach(s -> {
                if (s instanceof PlainSelect) {
                    PlainSelect plainSelect = (PlainSelect) s;
                    processPlainSelect(plainSelect, supplierId, isolationTables);
                    processJoins(plainSelect, supplierId, isolationTables);
                    processFromItem(plainSelect.getFromItem(), supplierId, isolationTables);
                }
            });
        }
    }

    private void processPlainSelect(PlainSelect plainSelect, Long supplierId, Set<String> isolationTables) {
        String tableName = getTableName(plainSelect);
        if (isIsolationTable(tableName, isolationTables)) {
            appendSupplierCondition(plainSelect, supplierId);
        }
    }

    private void processJoins(PlainSelect plainSelect, Long supplierId, Set<String> isolationTables) {
        List<Join> joins = plainSelect.getJoins();
        if (joins != null) {
            for (Join join : joins) {
                FromItem rightItem = join.getRightItem();
                if (rightItem instanceof Table) {
                    String tableName = ((Table) rightItem).getName().toLowerCase();
                    if (isIsolationTable(tableName, isolationTables)) {
                        Expression onExpression = join.getOnExpression();
                        Expression condition = createSupplierCondition(supplierId);

                        if (onExpression == null) {
                            join.setOnExpression(condition);
                        } else {
                            join.setOnExpression(new AndExpression(onExpression, condition));
                        }
                    }
                } else if (rightItem instanceof SubSelect) {
                    processSubSelect(((SubSelect) rightItem).getSelectBody(), supplierId, isolationTables);
                }
            }
        }
    }

    private void processFromItem(FromItem fromItem, Long supplierId, Set<String> isolationTables) {
        if (fromItem instanceof SubSelect) {
            processSubSelect(((SubSelect) fromItem).getSelectBody(), supplierId, isolationTables);
        }
    }

    private void processSubSelect(SelectBody selectBody, Long supplierId, Set<String> isolationTables) {
        if (selectBody instanceof PlainSelect) {
            PlainSelect plainSelect = (PlainSelect) selectBody;
            processPlainSelect(plainSelect, supplierId, isolationTables);
            processJoins(plainSelect, supplierId, isolationTables);
            processFromItem(plainSelect.getFromItem(), supplierId, isolationTables);
        } else if (selectBody instanceof SetOperationList) {
            SetOperationList setOperationList = (SetOperationList) selectBody;
            List<SelectBody> selectBodyList = setOperationList.getSelects();
            selectBodyList.forEach(s -> processSubSelect(s, supplierId, isolationTables));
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
            if (isIsolationTable(tableName, isolationTables)) {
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

    private void appendSupplierCondition(PlainSelect plainSelect, Long supplierId) {
        Expression where = plainSelect.getWhere();
        Expression condition = createSupplierCondition(supplierId);

        if (where == null) {
            plainSelect.setWhere(condition);
        } else {
            plainSelect.setWhere(new AndExpression(where, condition));
        }
    }

    private Expression createSupplierCondition(Long supplierId) {
        EqualsTo equalsTo = new EqualsTo();
        equalsTo.setLeftExpression(new Column("supplier_id"));
        equalsTo.setRightExpression(new LongValue(supplierId));
        return equalsTo;
    }

    private String getTableName(PlainSelect plainSelect) {
        if (plainSelect.getFromItem() != null && plainSelect.getFromItem() instanceof Table) {
            return ((Table) plainSelect.getFromItem()).getName().toLowerCase();
        }
        return "";
    }

    private boolean isIsolationTable(String tableName, Set<String> isolationTables) {
        return isolationTables != null && isolationTables.contains(tableName);
    }
    
    private boolean containsIsolationTable(String sql, Set<String> isolationTables) {
        if (isolationTables == null || isolationTables.isEmpty()) {
            return false;
        }
        String lowerSql = sql.toLowerCase();
        for (String table : isolationTables) {
            if (lowerSql.contains(table)) {
                return true;
            }
        }
        return false;
    }
}
