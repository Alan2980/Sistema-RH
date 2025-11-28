// Arquivo: src/main/java/com/santecweb/rh/database/DatabaseConnection.java

package com.tdsManha.rh.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:rh_database.db";

    /**
     * Cria e retorna uma NOVA conexão com o banco de dados.
     * Cada método que usar esta função deve ser responsável por fechar a conexão,
     * idealmente usando um bloco try-with-resources.
     * @return um objeto de Conexão com o banco de dados.
     */
    public static Connection getConnection() {
        try {
            // Retorna uma nova instância de conexão a cada chamada
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            // Em uma aplicação real, seria melhor lançar a exceção para ser tratada por quem chamou.
            e.printStackTrace();
            return null; // Retorna nulo se a conexão falhar
        }
    }
}