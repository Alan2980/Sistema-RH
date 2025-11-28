package com.tdsManha.rh.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

import com.tdsManha.rh.model.DataModel;
import com.tdsManha.rh.model.dao.CargoDAO;
import com.tdsManha.rh.model.dao.DepartamentoDAO;
import com.tdsManha.rh.model.entity.Cargo;
import com.tdsManha.rh.model.entity.Departamento;

public class AdminController implements Initializable {

    @FXML private ListView<Departamento> departamentoListView;
    @FXML private TextField departamentoField;
    @FXML private ListView<Cargo> cargoListView;
    @FXML private TextField cargoField;

    private final DepartamentoDAO departamentoDAO = new DepartamentoDAO();
    private final CargoDAO cargoDAO = new CargoDAO();
    private final DataModel dataModel = DataModel.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // As ListViews agora usam as listas do DataModel
        departamentoListView.setItems(dataModel.getDepartamentos());
        cargoListView.setItems(dataModel.getCargos());

        departamentoListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldV, newV) -> { if (newV != null) departamentoField.setText(newV.getNome()); });

        cargoListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldV, newV) -> { if (newV != null) cargoField.setText(newV.getNome()); });
    }

    // --- Lógica de Departamentos ---
    @FXML
    private void handleAddDepartamento() {
        String nome = departamentoField.getText();
        if (nome != null && !nome.isEmpty()) {
            departamentoDAO.addDepartamento(nome);
            // Recarrega a lista no DataModel
            dataModel.getDepartamentos().setAll(departamentoDAO.getAllDepartamentos());
            departamentoField.clear();
        }
    }

    @FXML
    private void handleUpdateDepartamento() {
        Departamento selected = departamentoListView.getSelectionModel().getSelectedItem();
        String novoNome = departamentoField.getText();
        if (selected != null && novoNome != null && !novoNome.isEmpty()) {
            selected.setNome(novoNome);
            departamentoDAO.updateDepartamento(selected);
            // Apenas atualiza a exibição, pois o objeto na lista já foi alterado
            departamentoListView.refresh();
            departamentoField.clear();
        }
    }

    @FXML
    private void handleDeleteDepartamento() {
        Departamento selected = departamentoListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            departamentoDAO.deleteDepartamento(selected.getId());
            // Remove o item da lista no DataModel
            dataModel.getDepartamentos().remove(selected);
            departamentoField.clear();
        }
    }

    // --- Lógica de Cargos ---
    @FXML
    private void handleAddCargo() {
        String nome = cargoField.getText();
        if (nome != null && !nome.isEmpty()) {
            cargoDAO.addCargo(nome);
            dataModel.getCargos().setAll(cargoDAO.getAllCargos());
            cargoField.clear();
        }
    }

    @FXML
    private void handleUpdateCargo() {
        Cargo selected = cargoListView.getSelectionModel().getSelectedItem();
        String novoNome = cargoField.getText();
        if (selected != null && novoNome != null && !novoNome.isEmpty()) {
            selected.setNome(novoNome);
            cargoDAO.updateCargo(selected);
            cargoListView.refresh();
            cargoField.clear();
        }
    }

    @FXML
    private void handleDeleteCargo() {
        Cargo selected = cargoListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cargoDAO.deleteCargo(selected.getId());
            dataModel.getCargos().remove(selected);
            cargoField.clear();
        }
    }
}