package com.tdsManha.rh.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

import com.tdsManha.rh.model.dao.ColaboradorDAO;
import com.tdsManha.rh.model.dao.FeriasDAO;
import com.tdsManha.rh.model.entity.Colaborador;

public class DashboardController implements Initializable {

    @FXML private Label totalColaboradoresLabel;
    @FXML private Label ativosLabel;
    @FXML private Label inativosLabel;
    @FXML private PieChart departamentoPieChart;
    @FXML private ListView<String> aniversariantesListView;
    @FXML private ListView<String> feriasListView;

    private final ColaboradorDAO colaboradorDAO = new ColaboradorDAO();
    private final FeriasDAO feriasDAO = new FeriasDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Carrega os dados na primeira vez que a tela é criada
        refreshDashboard();
    }

    // MÉTODO PÚBLICO PARA ATUALIZAR OS DADOS
    public void refreshDashboard() {
        loadMetricas();
        loadAniversariantes();
        loadFerias();
        loadPieChart();
    }

    private void loadMetricas() {
        totalColaboradoresLabel.setText(String.valueOf(colaboradorDAO.countTotalColaboradores()));
        ativosLabel.setText(String.valueOf(colaboradorDAO.countColaboradoresPorStatus(Colaborador.Status.ATIVO)));
        inativosLabel.setText(String.valueOf(colaboradorDAO.countColaboradoresPorStatus(Colaborador.Status.INATIVO)));
    }

    private void loadAniversariantes() {
        aniversariantesListView.setItems(FXCollections.observableArrayList(colaboradorDAO.getProximosAniversariantes()));
    }

    private void loadFerias() {
        feriasListView.setItems(FXCollections.observableArrayList(feriasDAO.getColaboradoresEmFeriasHoje()));
    }

    private void loadPieChart() {
        Map<String, Integer> contagem = colaboradorDAO.getContagemPorDepartamento();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        for (Map.Entry<String, Integer> entry : contagem.entrySet()) {
            pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        departamentoPieChart.setData(pieChartData);
        departamentoPieChart.setTitle("Colaboradores por Departamento");
    }
}