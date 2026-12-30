package mis.campbooking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** 主程式：建立畫面和處理事件 */
public class App extends Application {
    private final Campsite[] sites = {
        new Campsite("草原區", 800, 4, "site1.png"),
        new Campsite("森林區", 900, 4, "site2.png"),
        new Campsite("溪畔區", 1100, 6, "site3.png"),
        new Campsite("雲海區", 1200, 4, "site4.png"),
        new Campsite("車泊區", 700, 5, "site5.png"),
        new Campsite("雨棚區", 1500, 8, "site6.png")
    };
    private final String[] gearNames = {"帳篷", "睡袋組", "天幕"};
    private final int[] gearPrices = {500, 200, 300};  // 每晚租金

    private final ToggleGroup siteGroup = new ToggleGroup();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final TextField nightsField = new TextField("1");
    private final TextField peopleField = new TextField("2");
    private final CheckBox[] gearBoxes = new CheckBox[gearNames.length];
    private final ListView<Booking> bookingList = new ListView<>();
    private final Label message = new Label();
    private final Label totalLabel = new Label("訂位合計：0 元");

    @Override
    public void start(Stage stage) {
        Label title = new Label("山嵐露營區訂位系統");
        title.getStyleClass().add("title");

        // 左側：營位卡片
        GridPane siteGrid = new GridPane();
        siteGrid.setHgap(10);
        siteGrid.setVgap(10);
        for (int i = 0; i < sites.length; i++) {
            siteGrid.add(createCard(sites[i]), i % 2, i / 2);
        }
        siteGroup.getToggles().get(0).setSelected(true);
        VBox left = new VBox(10, title, siteGrid,
                new Label("週五、週六晚每晚加收 " + Campsite.HOLIDAY_EXTRA + " 元"));

        // 右側：訂位表單
        datePicker.setEditable(false);  // 只能從月曆挑選，避免格式錯誤
        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("入住日期"), datePicker);
        form.addRow(1, new Label("住宿晚數"), nightsField);
        form.addRow(2, new Label("入住人數"), peopleField);
        VBox gearPane = new VBox(5);
        for (int i = 0; i < gearNames.length; i++) {
            gearBoxes[i] = new CheckBox(gearNames[i] + "（每晚 " + gearPrices[i] + " 元）");
            gearPane.getChildren().add(gearBoxes[i]);
        }
        form.addRow(3, new Label("裝備租借"), gearPane);

        Button bookButton = new Button("確認訂位");
        bookButton.getStyleClass().add("primary");
        bookButton.setOnAction(e -> book());
        nightsField.setOnAction(e -> book());  // 按 Enter 也可訂位
        peopleField.setOnAction(e -> book());

        Button cancelButton = new Button("取消所選訂位");
        cancelButton.setOnAction(e -> cancel());

        message.setWrapText(true);
        bookingList.setPrefHeight(200);
        bookingList.setPlaceholder(new Label("尚無訂位，請選營位後按「確認訂位」"));
        VBox right = new VBox(10, form, bookButton, message, bookingList,
                cancelButton, totalLabel);
        right.getStyleClass().add("panel");
        right.setPrefWidth(380);

        HBox root = new HBox(16, left, right);
        root.getStyleClass().add("root-pane");
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("露營區訂位系統");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createCard(Campsite site) {
        ImageView view = new ImageView(new Image(
                getClass().getResourceAsStream("/images/" + site.getImage())));
        view.setFitWidth(180);
        view.setPreserveRatio(true);
        RadioButton radio = new RadioButton(site.getName());
        radio.setToggleGroup(siteGroup);
        radio.setUserData(site);
        VBox card = new VBox(4, view, radio,
                new Label(site.getPrice() + " 元/晚，限 " + site.getCapacity() + " 人"));
        card.getStyleClass().add("card");
        card.setOnMouseClicked(e -> radio.setSelected(true));
        return card;
    }

    private void book() {
        try {
            int nights = Integer.parseInt(nightsField.getText().trim());
            int people = Integer.parseInt(peopleField.getText().trim());
            List<String> gear = new ArrayList<>();
            int gearPerNight = 0;
            for (int i = 0; i < gearBoxes.length; i++) {
                if (gearBoxes[i].isSelected()) {
                    gear.add(gearNames[i]);
                    gearPerNight += gearPrices[i];
                }
            }
            Campsite site = (Campsite) siteGroup.getSelectedToggle().getUserData();
            Booking booking = new Booking(site, datePicker.getValue(), nights, people,
                    gear.isEmpty() ? "無" : String.join("、", gear), gearPerNight);
            if (bookingList.getItems().stream().anyMatch(booking::overlaps)) {
                showMessage("此營位在這段日期已被訂走", true);
                return;
            }
            bookingList.getItems().add(booking);
            updateTotal();
            showMessage(String.format("訂位成功，本筆 %,d 元", booking.getTotal()), false);
        } catch (NumberFormatException ex) {
            showMessage("晚數和人數請輸入整數", true);
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage(), true);
        }
    }

    private void cancel() {
        Booking selected = bookingList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("請先在清單中點選要取消的訂位", true);
            return;
        }
        bookingList.getItems().remove(selected);
        updateTotal();
        showMessage("已取消訂位", false);
    }

    private void updateTotal() {
        int sum = bookingList.getItems().stream().mapToInt(Booking::getTotal).sum();
        totalLabel.setText(String.format("訂位合計：%,d 元", sum));
    }

    private void showMessage(String text, boolean error) {
        message.setText(text);
        message.getStyleClass().removeAll("error", "success");
        message.getStyleClass().add(error ? "error" : "success");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
