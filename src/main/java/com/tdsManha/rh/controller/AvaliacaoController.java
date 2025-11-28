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
import com.tdsManha.rh.model.dao.AvaliacaoDAO;
import com.tdsManha.rh.model.entity.Avaliacao;
import com.tdsManha.rh.model.entity.Colaborador;

public class AvaliacaoController implements Initializable {

    @FXML private ComboBox<Colaborador> colaboradorComboBox;
    @FXML private DatePicker dataAvaliacaoPicker;
    @FXML private Spinner<Double> notaSpinner;
    @FXML private TextArea planoAcaoTextArea;
    @FXML private Button salvarButton;
    @FXML private TableView<Avaliacao> avaliacaoTableView;
    @FXML private TableColumn<Avaliacao, LocalDate> dataColumn;
    @FXML private TableColumn<Avaliacao, Double> notaColumn;
    @FXML private TableColumn<Avaliacao, String> planoAcaoColumn;

    // Não precisamos mais do ColaboradorDAO aqui
    private final AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO();
    private Colaborador colaboradorSelecionado;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarComponentes();
        colaboradorComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    colaboradorSelecionado = newValue;
                    atualizarTabela();
                });
    }

    private void configurarComponentes() {
        // A ComboBox agora usa a lista compartilhada do DataModel
        colaboradorComboBox.setItems(DataModel.getInstance().getColaboradores());

        SpinnerValueFactory<Double> valueFactory = new SpinnerValueFactory.DoubleSpinnerValueFactory(1.0, 5.0, 3.0, 0.5);
        notaSpinner.setValueFactory(valueFactory);

        dataColumn.setCellValueFactory(new PropertyValueFactory<>("dataAvaliacao"));
        notaColumn.setCellValueFactory(new PropertyValueFactory<>("notaDesempenho"));
        planoAcaoColumn.setCellValueFactory(new PropertyValueFactory<>("planoAcao"));
    }

    private void atualizarTabela() {
        if (colaboradorSelecionado != null) {
            avaliacaoTableView.setItems(FXCollections.observableArrayList(
                    avaliacaoDAO.getAvaliacoesByColaboradorId(colaboradorSelecionado.getId())
            ));
        } else {
            avaliacaoTableView.setItems(null);
        }
    }

    @FXML
    private void handleSalvarButton() {
        if (colaboradorSelecionado == null || dataAvaliacaoPicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Atenção", "Selecione um colaborador e uma data para a avaliação.");
            return;
        }

        Avaliacao novaAvaliacao = new Avaliacao();
        novaAvaliacao.setIdColaborador(colaboradorSelecionado.getId());
        novaAvaliacao.setDataAvaliacao(dataAvaliacaoPicker.getValue());
        novaAvaliacao.setNotaDesempenho(notaSpinner.getValue());
        novaAvaliacao.setPlanoAcao(planoAcaoTextArea.getText());

        avaliacaoDAO.addAvaliacao(novaAvaliacao);
        showAlert(Alert.AlertType.INFORMATION, "Sucesso", "Avaliação registrada com sucesso!");

        atualizarTabela();
        limparCampos();
    }

    private void limparCampos() {
        dataAvaliacaoPicker.setValue(null);
        notaSpinner.getValueFactory().setValue(3.0);
        planoAcaoTextArea.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}