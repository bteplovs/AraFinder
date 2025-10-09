package ui.utils;

import java.util.*;
import javafx.scene.control.TextField;
import org.controlsfx.control.CheckListView;

public class GearListHelper {
    private final CheckListView<String> listView;

    public GearListHelper(CheckListView<String> listView) {
        this.listView = listView;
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

    /**
     * Handles the deletion of items from a checkListView
     *
     * @param checkListView The FXML element holding the gear and status
     */
    public void handleRemoveItem(CheckListView<String> checkListView, String itemToRemove) {
        Map<String, Boolean> gearStateBeforeDelete = createGearMap(checkListView);

        if (itemToRemove != null) {
            checkListView.getItems().remove(itemToRemove);
            gearStateBeforeDelete.remove(itemToRemove);
        }

        fillGearTable(checkListView, gearStateBeforeDelete);
    }

    /**
     * Support method to Fill gear checkListView using a map of a gear list
     *
     * @param checkListView An FXML checkListView holding the status, string of each gear item
     * @param gearList A Map<String, Boolean> where each entry is a gear item with its status in the gear list
     */
    private void fillGearTable(CheckListView<String> checkListView, Map<String, Boolean> gearList) {
        checkListView.getItems().setAll(gearList.keySet());
        gearList.forEach(
                (item, checked) -> {
                    if (checked) {
                        checkListView.getCheckModel().check(item);
                    } else {
                        checkListView.getCheckModel().clearCheck(item);
                    }
                });
    }

    private Map<String, Boolean> createGearMap(CheckListView<String> gearList) {
        Map<String, Boolean> gearState = new HashMap<>();
        for (String item : gearList.getItems()) {
            boolean checked = gearList.getCheckModel().isChecked(item);
            gearState.put(item, checked);
        }
        return gearState;
    }

    /**
     * Handles the addition of new items a listview
     *
     * @param textField The user inputted name of the item as a string
     * @param checkListView The checkBoxListView
     */
    public void handleAddItem(TextField textField, CheckListView<String> checkListView) {
        String text = textField.getText().trim();
        text = text.substring(0, 1).toUpperCase() + text.substring(1);
        if (!text.isEmpty()) {
            checkListView.getItems().add(text);
            textField.clear();
        }
    }
}
