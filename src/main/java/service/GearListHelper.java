package service;

import java.util.*;

import data.model.GearItem;
import javafx.scene.control.TextField;
import org.controlsfx.control.CheckListView;

public class GearListHelper {
    private final CheckListView<GearItem> listView;

    public GearListHelper(CheckListView<GearItem> listView) {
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
        for (GearItem item : listView.getItems()) {
            map.put(item, listView.getCheckModel().isChecked(item));
        }
        return map;
    }

    public void fillFromMap(Map<GearItem, Boolean> gearMap) {
        listView.getItems().setAll(gearMap.keySet());
        gearMap.forEach(
                (item, checked) -> {
                    if (checked) listView.getCheckModel().check(item);
                });
    }
}
