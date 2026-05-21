import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class POSApp{
    private TableView<Item> cartTable = new TableView<>();
    TextField scanBarcode = new TextField();
    private ObservableList<Item> cartItems = FXCollections.observableArrayList();
    private Label totalLabel = new Label("Total: $0.00");
    private Label taxLabel = new Label("Tax Total: $0.00");
    private double total = 0;
    double taxRate = 0.0625;
    private Label dateTimeLabel = new Label();


    private double tempFinalTotal;
    private double tempTaxAmount;
    private double entered;
    public int selectedItem = 0;
    public int orderNum = 1;
    private Label order = new Label("Order# " + orderNum);
    private String withOrWithoutTax;
    private double finalTotal;
    private double amountPaidSoFar;
    private boolean deletable = false;
    //bottom buttons
    private final Button settings = new Button("Settings");
    private final Button miscButton = new Button("Misc");
    private final Button taxMiscButton = new Button("Tax Misc");
    private final Button delete = new Button("Delete");
    private final Button voidCart = new Button("Void Cart");
    private final Button priceCheck = new Button("Price Check");
    private final Button quanChange = new Button("  Quan\nChange");
    private final Button saleReport = new Button("   Sale\nReport");
    private final Button receipt = new Button("Receipt");
    private final Button storeItem = new Button(" Add\nItems");

    //right panel buttons
    private final Button payButton = new Button("Payment");
    // Misc Buttons
    private final Button add = new Button("Add");
    private final Button clear = new Button("Clear");
    private Button numberMisc;
    private final Button numberZero =  new Button("0");

    public void show(Stage stage){
        BorderPane root = new BorderPane();

        root.setTop(TopBar());
        root.setLeft(cartPanel());
        root.setRight(RightPanel());
        root.setBottom(BottomBar());
        root.setCenter(null);

        Scene scene = new Scene(root);
        stage.setTitle("POS Application");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
        startClock();
    }
    private void misc(){
        StringBuilder amountBuffer = new StringBuilder();

        TextField amountField = new TextField("$0.00");
        amountField.setEditable(false);
        amountField.setStyle("-fx-font-size: 24px; -fx-alignment: center-right; -fx-pref-height: 100");

        Stage miscStage = new Stage();
        miscStage.setTitle("Misc");
        miscStage.initModality(Modality.APPLICATION_MODAL);
        miscStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        int num = 1;
        for(int row = 0; row < 3; row++){
            for(int col = 0; col < 3; col++){
                numberMisc = new Button("" + num + "");
                numberMisc.setPrefSize(130, 130);

                String digit = String.valueOf(num);
                numberMisc.setOnAction(e -> {
                    amountBuffer.append(digit);
                    miscAmountDisplay(amountField, amountBuffer);
                });
                grid.add(numberMisc, col, row);
                num++;
            }
        }
        numberZero.setPrefSize(130, 130);
        numberZero.setOnAction(e -> {
            amountBuffer.append("0");
            miscAmountDisplay(amountField, amountBuffer);
        });
        grid.add(numberZero, 1, 4);
        grid.add(clear, 2, 5);
        grid.add(add, 0, 5);

        clear.setOnAction(e -> {
            amountBuffer.setLength(0);
            amountField.setText("0.00");
        });

        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(20));

        add.setPrefSize(130, 70);
        clear.setPrefSize(130, 70);
        vBox.getChildren().addAll(amountField, grid);
        add.setOnAction(e -> {
            if (amountBuffer.length() == 0) {
                return;
            }

            double price = Double.parseDouble(amountBuffer.toString()) / 100.00;

            Item miscItem;
            if("Tax".equals(withOrWithoutTax)){
                miscItem = new Item("TAX MISC", "Tax Misc Item", 1, price, true);
            } else{
                miscItem = new Item("MISC", "Misc Item", 1, price, false);
            }
            addToCart(miscItem);
            miscStage.close();
            scanBarcode.requestFocus();
        });
        miscStage.setScene(new Scene(vBox, 450, 750));
        miscStage.show();
    }
    private void miscAmountDisplay(TextField textField, StringBuilder buffer){
        if(buffer.length() == 0){
            textField.setText("$0.00");
            return;
        }
        double value = Double.parseDouble(buffer.toString()) / 100.0;
        textField.setText(String.format("$%.2f", value));
    }
    private GridPane RightPanel(){
        GridPane rightPanel = new GridPane();
        rightPanel.setPadding(new Insets(0, 10, 10, 0));
        rightPanel.setStyle("-fx-background-color: #1a1a1a");
        rightPanel.setPrefWidth(600);
        rightPanel.setHgap(10);
        rightPanel.setVgap(10);

        payButton.setPrefSize(545, 70);
        payButton.setOnAction(e -> {
            if(finalTotal > 0){
                numberGrid();
            }
        });

        totalLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px");
        taxLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px");

        rightPanel.add(totalLabel, 0, 0);
        rightPanel.add(taxLabel, 0, 1);
        rightPanel.add(payButton, 0, 2);

        return  rightPanel;
    }
    private void numberGrid(){
        tempFinalTotal = finalTotal;

        Stage numStage = new Stage();
        numStage.setTitle("");
        numStage.setResizable(false);
        numStage.initModality(Modality.APPLICATION_MODAL);

        StringBuilder stringBuilder = new StringBuilder();

        TextField textNum = new TextField("$0.00");
        textNum.setEditable(false);
        textNum.setStyle("-fx-font-size: 24px; -fx-alignment: center-right; -fx-pref-height: 100");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        int num = 1;
        for(int row = 0; row < 3; row++){
            for(int col = 0; col < 3; col++){
                numberMisc = new Button("" + num + "");
                numberMisc.setPrefSize(130, 130);
                String digit = String.valueOf(num);
                numberMisc.setOnAction(e -> {
                    stringBuilder.append(digit);
                    miscAmountDisplay(textNum, stringBuilder);
                });
                grid.add(numberMisc, col, row);
                num++;
            }
        }
        numberZero.setPrefSize(130, 130);
        numberZero.setOnAction(e -> {
            stringBuilder.append("0");
            miscAmountDisplay(textNum, stringBuilder);
        });
        grid.add(numberZero, 1, 3);


        Label balance = new Label("Balance: $" + tempFinalTotal);
        balance.setStyle("-fx-font-size: 24px");
        grid.add(balance, 3, 0);

        Button clear = new Button("Clear");
        clear.setPrefSize(130, 130);
        clear.setOnAction(e -> {
            stringBuilder.setLength(0);
            textNum.setText("$0.00");
        });
        grid.add(clear, 0, 3);

        Button cashButton = new Button("Cash");
        cashButton.setPrefSize(260, 100);
        Button cardButton = new Button("Credit / Debit");
        cardButton.setPrefSize(260, 130);
        Button ebtButton = new Button("EBT");
        ebtButton.setPrefSize(260, 130);

        cashButton.setOnAction( e -> {
            if(stringBuilder.length() == 0) return;
            entered = Double.parseDouble(stringBuilder.toString()) / 100.0;
            amountPaidSoFar += entered;
            tempFinalTotal -= entered;
            tempFinalTotal = Math.round(tempFinalTotal * 100.0) / 100.0;

            double change = 0;
            if (tempFinalTotal < 0) {
                change = Math.abs(tempFinalTotal);
            }

            if(Math.abs(tempFinalTotal) < 0.01){
                // if amount paid full
                int orderId = Database.saveOrder(
                        finalTotal,
                        tempTaxAmount,
                        "Cash",
                        amountPaidSoFar,
                        change);
                for (Item item : cartTable.getItems()){
                    Database.saveOrderItem(
                            orderId,
                            item.getName(),
                            item.getQuantity(),
                            item.getPrice()
                    );
                }
                TestPrinter.printReceipt(
                        cartTable.getItems(),
                        finalTotal - tempTaxAmount,
                        tempTaxAmount,
                        finalTotal,
                        amountPaidSoFar,
                        change
                );

                cartTable.getItems().clear();
                updateTotal();
                orderNum++;
                order.setText("Order# " + orderNum);
                amountPaidSoFar = 0;
                tempFinalTotal = 0;
                numStage.close();
                scanBarcode.requestFocus();

            } else if(tempFinalTotal > 0){
                // if still money left
                balance.setText(String.format("Balance: $%.2f", tempFinalTotal));
                stringBuilder.setLength(0);
                textNum.setText("$0.00");
            } else{
                // if amount was over paid
                int orderId = Database.saveOrder(
                        finalTotal,
                        tempTaxAmount,
                        "Cash",
                        amountPaidSoFar,
                        change);


                for (Item item : cartTable.getItems()){
                    Database.saveOrderItem(
                            orderId,
                            item.getName(),
                            item.getQuantity(),
                            item.getPrice()
                    );
                }

                TestPrinter.printReceipt(
                        cartTable.getItems(),
                        finalTotal - tempTaxAmount,
                        tempTaxAmount,
                        finalTotal,
                        amountPaidSoFar,
                        change
                );

                balance.setText(String.format("Return: $%.2f", Math.abs(tempFinalTotal)));
                cartTable.getItems().clear();
                updateTotal();
                orderNum++;
                order.setText("Order# " + orderNum);
                amountPaidSoFar = 0;
                tempFinalTotal = 0;
                // to stop the button from being pressed
                cashButton.setDisable(true);
            }
        });
        // sill need to add it
//        cardButton.setOnAction();
        cardButton.setDisable(true);
//        ebtButton.setOnAction();
        ebtButton.setDisable(true);

        grid.add(cashButton, 3, 1);
        grid.add(cardButton, 3, 2);
        grid.add(ebtButton, 3, 3);

        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(20));
        vBox.getChildren().addAll(textNum, grid);

        numStage.setScene(new Scene(vBox, 700, 500));
        numStage.show();
    }
    private GridPane BottomBar(){
        GridPane bottomBar = new GridPane();
        bottomBar.setPadding(new Insets(0, 10, 10, 10));
        bottomBar.setStyle("-fx-background-color: #1a1a1a");
        bottomBar.setPrefHeight(150);
        bottomBar.setHgap(10);
        bottomBar.setVgap(10);

        settings.setPrefSize(100, 70);
        settings.setOnAction(e -> {

        });

        miscButton.setPrefSize(100, 70);
        miscButton.setOnAction(e -> {
            withOrWithoutTax = "Non Tax";
            misc();
        });

        taxMiscButton.setPrefSize(100, 70);
        taxMiscButton.setOnAction(e -> {
            withOrWithoutTax = "Tax";
            misc();
        });

        delete.setPrefSize(100, 70);
        delete.setOnAction(e -> {
            selectedItem = cartTable.getSelectionModel().getSelectedIndex();

            if(selectedItem != -1){
                delete();
            }
        });
        voidCart.setPrefSize(100, 70);
        voidCart.setOnAction(e -> {
            voidCart();
            scanBarcode.requestFocus();
        });

        priceCheck.setPrefSize(100, 70);
        priceCheck.setOnAction(e -> priceCheck());

        quanChange.setPrefSize(100, 70);
        quanChange.setOnAction(e -> {
            Item selected = cartTable.getSelectionModel().getSelectedItem();
            if(selected != null){
                changeQuan();
            }
        });
        storeItem.setPrefSize(100, 70);
        storeItem.setOnAction(e -> addItem());

        receipt.setPrefSize(100, 70);
        receipt.setOnAction(e -> {
            TestPrinter.reprintLast();
            scanBarcode.requestFocus();
        });

        // buttons not used yet
        saleReport.setPrefSize(100, 70);


        //top row
        bottomBar.add(delete, 0, 0);
        bottomBar.add(voidCart, 1, 0);
        bottomBar.add(priceCheck, 2, 0);
        bottomBar.add(quanChange, 3, 0);

        //bottom row
        bottomBar.add(miscButton, 0, 1);
        bottomBar.add(taxMiscButton, 1, 1);
        bottomBar.add(receipt, 2, 1);
        bottomBar.add(saleReport, 3, 1);
        bottomBar.add(storeItem, 4, 1);

        return bottomBar;
    }
    private void settings(){

    }
    private void changeQuan(){
        StringBuilder amountBuffer = new StringBuilder();

        TextField amountField = new TextField("0");
        amountField.setEditable(false);
        amountField.setStyle("-fx-font-size: 24px; -fx-alignment: center-right; -fx-pref-height: 100");

        Stage quanStage = new Stage();
        quanStage.setTitle("Quantity");
        quanStage.initModality(Modality.APPLICATION_MODAL);
        quanStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        int num = 1;
        for(int row = 0; row < 3; row++){
            for(int col = 0; col < 3; col++){
                numberMisc = new Button("" + num + "");
                numberMisc.setPrefSize(130, 130);

                String digit = String.valueOf(num);
                numberMisc.setOnAction(e -> {
                    amountBuffer.append(digit);
                    if(amountBuffer.length() == 0){
                        amountField.setText("0");
                        return;
                    }
                    int value = Integer.parseInt(amountBuffer.toString());
                    amountField.setText(String.valueOf(value));
                });
                grid.add(numberMisc, col, row);
                num++;
            }
        }
        numberZero.setPrefSize(130, 130);
        numberZero.setOnAction(e -> {
            amountBuffer.append("0");
            int value = Integer.parseInt(amountBuffer.toString());
            amountField.setText(String.valueOf(value));
        });
        grid.add(clear, 2, 5);
        grid.add(add, 0, 5);
        grid.add(numberZero, 1, 4);

        clear.setOnAction(e -> {
            amountBuffer.setLength(0);
            amountField.setText("0");
        });

        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(20));

        add.setPrefSize(130, 70);
        clear.setPrefSize(130, 70);
        vBox.getChildren().addAll(amountField, grid);
        add.setOnAction(e -> {
            Item selected = cartTable.getSelectionModel().getSelectedItem();
            if(selected != null){
                int value = Integer.parseInt(amountBuffer.toString());
                selected.setQuantity(value);
                updateTotal();
                cartTable.refresh();
                quanStage.close();
                scanBarcode.requestFocus();

            }
        });

        quanStage.setScene(new Scene(vBox, 450, 750));
        quanStage.show();
    }
    private void priceCheck(){
        Stage priceStage = new Stage();
        priceStage.setTitle("Look Up Item");
        GridPane check = new GridPane();
        check.setPadding(new Insets(10));
        check.setVgap(20);
        check.setHgap(20);
        check.setPrefSize(300, 300);
        TextField barcode = new TextField();
        Label barLabel = new Label("Enter Barcode");
        Label msg = new Label();
        msg.setPrefWidth(100);
        Button close = new Button("Close");
        close.setPrefSize(140, 30);

        check.add(barLabel,0, 0);
        check.add(barcode, 1, 0);
        check.add(msg, 0, 1);
        check.add(close, 1, 1);

        close.setOnAction(e -> {
            priceStage.close();
            scanBarcode.requestFocus();
        });

        barcode.setOnAction(e -> {
            String scanned = barcode.getText().trim();
            Item item = Item.findByBarcode(scanned);
            if(item != null){
                String price  = String.valueOf(item.getPrice());
                String name = item.getName();

                msg.setText(name + "\n$" + price);
            } else{
                msg.setText("Doesn't Exist");
            }
            barcode.clear();
            barcode.requestFocus();

        });

        priceStage.setScene(new Scene(check));
        priceStage.show();

    }
    private void addItem(){
        Button saveItem = new Button("Save");
        Button cancel = new Button("Cancel");
        Button deleteItem = new Button("Delete Item");
        Button updateItem = new Button("Update Item");
        Button clear = new Button("Clear");


        TextField barcode = new TextField();
        barcode.setPromptText("Barcode Here...");
        TextField name = new TextField();
        TextField qty = new TextField();
        TextField price = new TextField();
        CheckBox tax = new CheckBox();



        Stage addStage = new Stage();
        addStage.setTitle("Add Item");
        addStage.setResizable(false);
        addStage.initModality(Modality.APPLICATION_MODAL);

        GridPane gridPane = new GridPane();
        gridPane.setPadding(new Insets(10));
        gridPane.setPrefSize(250, 370);
        gridPane.setHgap(20);
        gridPane.setVgap(20);

        gridPane.add(new Label("BarCode"), 0, 0);
        gridPane.add(barcode, 1, 0);
        gridPane.add(new Label("Name"), 0, 1);
        gridPane.add(name, 1, 1);
        gridPane.add(new Label("Quantity"), 0, 2);
        gridPane.add(qty, 1, 2);
        gridPane.add(new Label("Price"), 0, 3);
        gridPane.add(price, 1, 3);
        gridPane.add(new Label("Taxable"), 0, 4);
        gridPane.add(tax, 1, 4);

        saveItem.setPrefWidth(150);
        cancel.setPrefWidth(150);
        deleteItem.setPrefWidth(150);
        updateItem.setPrefWidth(150);
        clear.setPrefWidth(150);

        gridPane.add(saveItem, 0, 5);
        gridPane.add(cancel, 1, 5);
        gridPane.add(deleteItem, 0, 6);
        gridPane.add(clear, 1, 6);

        saveItem.setOnAction(e -> {
            try{
                String barcodeText = barcode.getText().trim();
                String nameText = name.getText().trim();
                int qtyText = Integer.parseInt(qty.getText().trim());
                double priceText = Double.parseDouble(price.getText().trim());
                boolean taxableText = tax.isSelected();
                if(barcodeText.isEmpty() || nameText.isEmpty()){
                    return;
                }

                Item newItem = new Item(barcodeText, nameText, qtyText, priceText, taxableText);
                Item.storeItem(newItem);

                addStage.close();
                scanBarcode.requestFocus();

                barcode.clear();
                name.clear();
                qty.clear();
                price.clear();
                tax.setSelected(false);

            } catch(Exception ex){
                ex.printStackTrace();
            }
        });
        cancel.setOnAction(e -> {
            addStage.close();
            scanBarcode.requestFocus();
        });
        barcode.setOnAction(e -> {
            String scanned = barcode.getText().trim();
            Item item = Item.findByBarcode(scanned);
            if(item != null){
                barcode.setText(item.getBarCode());
                name.setText(item.getName());
                qty.setText(String.valueOf(item.getQuantity()));
                price.setText(String.valueOf(item.getPrice()));
                tax.setSelected(item.isTaxable());
                deletable = true;
                gridPane.add(updateItem, 1, 7);
            } else {
                gridPane.getChildren().remove(updateItem);
                gridPane.add(new Label("Item Doesn't Exist"), 0, 7);
                deletable = false;
            }
        });

        updateItem.setOnAction(e -> {
            String scanned = barcode.getText().trim();
            Item item = Item.findByBarcode(scanned);
            if(item != null){
                String barcodeText = barcode.getText().trim();
                String nameText = name.getText().trim();
                int qtyText = Integer.parseInt(qty.getText().trim());
                double priceText = Double.parseDouble(price.getText().trim());
                boolean taxableText = tax.isSelected();

                Item.updateItem(barcodeText, nameText, qtyText, priceText, taxableText);
            }
        });

        deleteItem.setOnAction(e -> {
            String scanned = barcode.getText().trim();

            if(deletable){
                Item.deleteItem(scanned);
            }
            deletable = false;
            addStage.close();
            scanBarcode.requestFocus();
        });
        clear.setOnAction(e -> {
            barcode.clear();
            name.clear();
            qty.clear();
            price.clear();
            tax.setSelected(false);
            barcode.requestFocus();

        });
        addStage.setScene(new Scene(gridPane));
        addStage.show();
    }
    private HBox TopBar(){
        HBox topBar = new HBox(25);

        topBar.setPadding(new Insets(10, 20, 10, 10));
        topBar.setStyle("-fx-background-color: #1a1a1a");

        Label storeName = new Label("Juovani's Convenience store");
        order.setText("Order# " + orderNum);

        storeName.setStyle("-fx-text-fill: White; -fx-font-size: 16px; -fx-font-weight: bold");
        order.setStyle("-fx-text-fill: White; -fx-font-size: 16px");

        dateTimeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
        dateTimeLabel.setPrefWidth(220);
        dateTimeLabel.setMinWidth(220);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(storeName, order, spacer, dateTimeLabel);
        return topBar;
    }
    private void startClock() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm:ss a");

        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> dateTimeLabel.setText(LocalDateTime.now().format(formatter))),
                new KeyFrame(Duration.seconds(1)));

        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    private VBox cartPanel() {
        VBox cart = new VBox(10);
        cart.setPadding(new Insets(0, 10, 10, 10));
        cart.setStyle("-fx-background-color: #1a1a1a;");
        scanBarcode.setPromptText("Scan Here....");

        TableColumn<Item, Number> idCol = new TableColumn<>("ID");
        idCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });

        TableColumn<Item, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Item, String> barcodeCol = new TableColumn<>("Barcode");
        barcodeCol.setCellValueFactory(new PropertyValueFactory<>("barCode"));
        TableColumn<Item, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        TableColumn<Item, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<Item, Double> taxPriceCol = new TableColumn<>("Tax Price");

        taxPriceCol.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();

            double taxPrice;

            if ("MISC".equals(item.getBarCode())) {
                taxPrice = item.getPrice();
            } else if("TAX MISC".equals(item.getBarCode())){
                taxPrice = item.getPrice() * (1 + taxRate);
            } else if(item.isTaxable()){
                taxPrice = item.getPrice() * (1 + taxRate);
            } else{
                taxPrice = item.getPrice();
            }
            taxPrice = Math.round(taxPrice * 100.0) / 100.0;

            return new ReadOnlyObjectWrapper<>(taxPrice);
        });

        idCol.setPrefWidth(80);
        nameCol.setPrefWidth(250);
        barcodeCol.setPrefWidth(250);
        qtyCol.setPrefWidth(80);
        priceCol.setPrefWidth(120);

        scanBarcode.setOnAction(e -> {
            String scanned = scanBarcode.getText().trim();

            Item item = Item.findByBarcode(scanned);

            if (item != null) {
                addToCart(item);
                updateTotal();
            }

            scanBarcode.clear();
            scanBarcode.requestFocus();
        });

        cartTable.getColumns().addAll(idCol, nameCol, barcodeCol, qtyCol, priceCol, taxPriceCol);
        cartTable.setItems(cartItems);

        VBox.setVgrow(cartTable, Priority.ALWAYS);

        cart.getChildren().addAll(scanBarcode, cartTable);
        return cart;
    }

    private void updateTotal() {
        double subtotal = 0;
        tempTaxAmount = 0;
        for (Item item : cartItems) {
            double itemTotal = item.getPrice() * item.getQuantity();
            subtotal += itemTotal;
            if (item.isTaxable()) {
                tempTaxAmount += itemTotal * taxRate;
                tempTaxAmount = Math.round(tempTaxAmount * 100.0) / 100.0;
            }
        }
        subtotal = Math.round(subtotal * 100.0) / 100.0;
        finalTotal = subtotal + tempTaxAmount;
        finalTotal = Math.round(finalTotal * 100.0) / 100.0;
        totalLabel.setText(String.format("Total: $%.2f", subtotal));
        taxLabel.setText(String.format("Taxed Total: $%.2f", finalTotal));
    }
    private void delete(){
        Item selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cartItems.remove(selected);
            updateTotal();
        }
    }
    private void voidCart(){
        cartTable.getItems().clear();
        updateTotal();
    }
    private void addToCart(Item newItem) {
        newItem.setQuantity(1);
        for (Item item : cartItems) {
            if(!item.getBarCode().equals("MISC") && !item.getBarCode().equals("TAX MISC")){
                if (item.getBarCode().equals(newItem.getBarCode())) {
                    item.setQuantity(item.getQuantity() + 1);
                    cartTable.refresh();
                    updateTotal();
                    return;
                }
            }
        }
        cartItems.add(newItem);
        updateTotal();
    }
}

