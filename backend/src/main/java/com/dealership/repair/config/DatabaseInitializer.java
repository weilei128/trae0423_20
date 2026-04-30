package com.dealership.repair.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

@Component
@Order(1)
public class DatabaseInitializer implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired
    private DataSource dataSource;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            // 修改数据库字符集
            executeUpdate(connection, "ALTER DATABASE db5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci");
            
            // 检查表是否存在，如果存在则修改字符集
            if (tableExists(connection, "vehicles")) {
                executeUpdate(connection, "ALTER TABLE vehicles CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
            }
            
            if (tableExists(connection, "parts")) {
                executeUpdate(connection, "ALTER TABLE parts CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
            }
            
            if (tableExists(connection, "work_orders")) {
                executeUpdate(connection, "ALTER TABLE work_orders CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
            }
            
            System.out.println("数据库字符集初始化完成");
        } catch (Exception e) {
            System.out.println("数据库字符集初始化警告: " + e.getMessage());
        }
    }

    private boolean tableExists(Connection connection, String tableName) {
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet tables = metaData.getTables(null, null, tableName, new String[]{"TABLE"})) {
                return tables.next();
            }
        } catch (Exception e) {
            return false;
        }
    }

    private void executeUpdate(Connection connection, String sql) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (Exception e) {
            // 忽略错误，继续执行
            System.out.println("执行SQL警告: " + sql + " - " + e.getMessage());
        }
    }
}
