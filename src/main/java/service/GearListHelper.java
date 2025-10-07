package service;

import java.util.*;
import javafx.scene.control.TextField;
import org.controlsfx.control.CheckListView;

public class GearListHelper {
    private final CheckListView<String> listView;

    public GearListHelper(CheckListView<String> listView) {
        this.listView = listView;
    }

    public void addItem(TextField textField) {
        String text = textField.getText().trim();
        if (text.isEmpty()) return;
        String formatted = text.substring(0, 1).toUpperCase() + text.substring(1);
        listView.getItems().add(formatted);
        textField.clear();
    }

    public void removeSelectedItem() {
        String selected = listView.getSelectionModel().getSelectedItem();
        if (selected != null) listView.getItems().remove(selected);
    }

    public Map<String, Boolean> toMap() {
        Map<String, Boolean> map = new HashMap<>();
        for (String item : listView.getItems()) {
            map.put(item, listView.getCheckModel().isChecked(item));
        }
        return map;
    }

    public void fillFromMap(Map<String, Boolean> gearMap) {
        listView.getItems().setAll(gearMap.keySet());
        gearMap.forEach(
                (item, checked) -> {
                    if (checked) listView.getCheckModel().check(item);
                });
    }
}
