package com.tdsManha.rh.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import com.tdsManha.rh.model.DataModel;
import com.tdsManha.rh.model.dao.ColaboradorDAO;
import com.tdsManha.rh.model.entity.Cargo;
import com.tdsManha.rh.model.entity.Colaborador;
import com.tdsManha.rh.model.entity.Departamento;

public class ColaboradorController implements Initializable {

    // Componentes da Tabela
    @FXML private TableView<Colaborador> colaboradorTableView;
    @FXML private TableColumn<Colaborador, Integer> idColumn;
    @FXML private TableColumn<Colaborador, String> nomeColumn;
    @FXML private TableColumn<Colaborador, String> departamentoColumn; // Alterado para String
    @FXML private TableColumn<Colaborador, String> cargoColumn; // Alterado para String
    @FXML private TableColumn<Colaborador, LocalDate> dataAdmissaoColumn;
    @FXML private TableColumn<Colaborador, Double> salarioColumn;
    @FXML private TableColumn<Colaborador, Colaborador.Status> statusColumn;

    // Componentes do Formulário
    @FXML private TextField nomeField;
    @FXML private DatePicker dataAdmissaoPicker;
    @FXML private TextField salarioField;
    @FXML private ComboBox<Departamento> departamentoComboBox; // NOVO
    @FXML private ComboBox<Cargo> cargoComboBox; // NOVO
    @FXML private ComboBox<Colaborador.Status> statusComboBox;

    private final ColaboradorDAO colaboradorDAO = new ColaboradorDAO();
    private final DataModel dataModel = DataModel.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Configura as colunas da tabela
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomeColumn.setCellValueFactory(new PropertyValueFactory<>("nome"));
        departamentoColumn.setCellValueFactory(new PropertyValueFactory<>("nomeDepartamento")); // Usa o nome
        cargoColumn.setCellValueFactory(new PropertyValueFactory<>("nomeCargo")); // Usa o nome
        dataAdmissaoColumn.setCellValueFactory(new PropertyValueFactory<>("dataAdmissao"));
        salarioColumn.setCellValueFactory(new PropertyValueFactory<>("salarioBase"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Popula as ComboBoxes com dados do DataModel
        departamentoComboBox.setItems(dataModel.getDepartamentos());
        cargoComboBox.setItems(dataModel.getCargos());
        statusComboBox.setItems(FXCollections.observableArrayList(Colaborador.Status.values()));

        // Define a tabela para usar a lista principal de colaboradores
        colaboradorTableView.setItems(dataModel.getColaboradores());

        // Listener para preencher o formulário ao selecionar na tabela
        colaboradorTableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldV, newV) -> showColaboradorDetails(newV));
    }

    private void showColaboradorDetails(Colaborador c) {
        if (c != null) {
            nomeField.setText(c.getNome());
            dataAdmissaoPicker.setValue(c.getDataAdmissao());
            salarioField.setText(String.valueOf(c.getSalarioBase()));
            statusComboBox.setValue(c.getStatus());

            // Lógica para selecionar o item correto nas ComboBoxes
            departamentoComboBox.getSelectionModel().select(
                dataModel.getDepartamentos().stream()
                        .filter(d -> d.getId().equals(c.getIdDepartamento()))
                        .findFirst().orElse(null)
            );
            cargoComboBox.getSelectionModel().select(
                dataModel.getCargos().stream()
                        .filter(cargo -> cargo.getId().equals(c.getIdCargo()))
                        .findFirst().orElse(null)
            );

        } else {
            handleClearButton();
        }
    }

    @FXML
    private void handleSaveButton() {
        // Validações básicas
        if (nomeField.getText().isEmpty() || dataAdmissaoPicker.getValue() == null || salarioField.getText().isEmpty() ||
            departamentoComboBox.getValue() == null || cargoComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Atenção", "Por favor, preencha todos os campos.");
            return;
        }

        Colaborador selectedColaborador = colaboradorTableView.getSelectionModel().getSelectedItem();

        try {
            String salarioTexto = salarioField.getText();
            String salarioLimpo = salarioTexto.replace("R$", "").replace(".", "").replace(",", ".").trim();
            double salario = Double.parseDouble(salarioLimpo);

            if (selectedColaborador == null) { // Novo Colaborador
                Colaborador newColaborador = new Colaborador();
                setColaboradorFromFields(newColaborador, salario);
                colaboradorDAO.addColaborador(newColaborador);
            } else { // Atualizar Colaborador
                setColaboradorFromFields(selectedColaborador, salario);
                colaboradorDAO.updateColaborador(selectedColaborador);
            }

            // Recarrega todos os dados para garantir consistência
            dataModel.getColaboradores().setAll(colaboradorDAO.getAllColaboradores());
            handleClearButton();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erro de Formato", "Por favor, insira um valor numérico válido para o salário.");
        }
    }

    // Método auxiliar para evitar repetição de código
    private void setColaboradorFromFields(Colaborador c, double salario) {
        c.setNome(nomeField.getText());
        c.setDataAdmissao(dataAdmissaoPicker.getValue());
        c.setSalarioBase(salario);
        c.setStatus(statusComboBox.getValue());
        c.setIdDepartamento(departamentoComboBox.getValue().getId());
        c.setIdCargo(cargoComboBox.getValue().getId());
    }

    @FXML
    private void handleDeleteButton() {
        Colaborador selected = colaboradorTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            colaboradorDAO.deleteColaborador(selected.getId());
            dataModel.getColaboradores().remove(selected);
            handleClearButton();
        }
    }

    @FXML
    private void handleClearButton() {
        colaboradorTableView.getSelectionModel().clearSelection();
        nomeField.clear();
        dataAdmissaoPicker.setValue(null);
        salarioField.clear();
        departamentoComboBox.setValue(null);
        cargoComboBox.setValue(null);
        statusComboBox.setValue(null);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
