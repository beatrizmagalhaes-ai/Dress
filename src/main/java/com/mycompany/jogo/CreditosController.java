package com.mycompany.jogo;

import javafx.fxml.FXML;
import java.io.IOException;

public class CreditosController {

    @FXML
    private void voltarParaMenu() throws IOException {
        App.setRoot("primary");
    }
}