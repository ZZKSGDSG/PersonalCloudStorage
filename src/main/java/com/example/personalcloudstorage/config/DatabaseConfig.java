package com.example.personalcloudstorage.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class DatabaseConfig implements ApplicationListener<ApplicationStartingEvent> {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Override
    public void onApplicationEvent(ApplicationStartingEvent event) {
        // 从URL中提取数据库名称
        String databaseName = extractDatabaseName(datasourceUrl);
        
        // 创建数据库URL（不包含数据库名称）
        String dbUrlWithoutDbName = datasourceUrl.replace("/" + databaseName + "?", "/?");
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 连接到MySQL服务器（不指定数据库）
            Connection connection = DriverManager.getConnection(dbUrlWithoutDbName, username, password);
            Statement statement = connection.createStatement();
            
            // 创建数据库（如果不存在）
            String createDbSQL = "CREATE DATABASE IF NOT EXISTS " + databaseName;
            statement.executeUpdate(createDbSQL);
            System.out.println("Database created or already exists: " + databaseName);
            
            // 关闭连接
            statement.close();
            connection.close();
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String extractDatabaseName(String url) {
        // 从URL中提取数据库名称
        // 例如：jdbc:mysql://localhost:3306/pcs01?useSSL=false&serverTimezone=UTC
        // 提取出：pcs01
        int startIndex = url.lastIndexOf('/') + 1;
        int endIndex = url.indexOf('?', startIndex);
        if (endIndex == -1) {
            endIndex = url.length();
        }
        return url.substring(startIndex, endIndex);
    }
}