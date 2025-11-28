package com.tdsManha.rh.model.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.tdsManha.rh.database.DatabaseConnection;
import com.tdsManha.rh.model.entity.Avaliacao;

public class AvaliacaoDAO {

    public void addAvaliacao(Avaliacao avaliacao) {
        String sql = "INSERT INTO avaliacoes(id_colaborador, data_avaliacao, nota_desempenho, plano_acao) VALUES(?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, avaliacao.getIdColaborador());
            pstmt.setString(2, avaliacao.getDataAvaliacao().toString());
            pstmt.setDouble(3, avaliacao.getNotaDesempenho());
            pstmt.setString(4, avaliacao.getPlanoAcao());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Avaliacao> getAvaliacoesByColaboradorId(int idColaborador) {
        String sql = "SELECT * FROM avaliacoes WHERE id_colaborador = ? ORDER BY data_avaliacao DESC";
        List<Avaliacao> avaliacaoList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idColaborador);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Avaliacao avaliacao = new Avaliacao();
                avaliacao.setId(rs.getInt("id"));
                avaliacao.setIdColaborador(rs.getInt("id_colaborador"));
                avaliacao.setDataAvaliacao(LocalDate.parse(rs.getString("data_avaliacao")));
                avaliacao.setNotaDesempenho(rs.getDouble("nota_desempenho"));
                avaliacao.setPlanoAcao(rs.getString("plano_acao"));
                avaliacaoList.add(avaliacao);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return avaliacaoList;
    }
}