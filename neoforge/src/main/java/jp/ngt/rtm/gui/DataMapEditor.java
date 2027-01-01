package jp.ngt.rtm.gui;

import com.portofino.realtrainmodunofficial.client.screen.MachineConfigScreen;
import com.portofino.realtrainmodunofficial.client.screen.ModelSelectScreen;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition.CustomForm;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition.DefaultValue;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition.FormField;
import jp.ngt.rtm.modelpack.state.DataFormatter;
import jp.ngt.rtm.modelpack.state.DataMap;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/** DataMap の中身を直す画面 */
public class DataMapEditor extends MachineConfigScreen {
    private final ModelSelectScreen parentGui;

    public DataMapEditor(ModelSelectScreen gui) {
        this(gui, gui.getSelectedModelSet().dataFormatter);
    }

    private DataMapEditor(ModelSelectScreen gui, DataFormatter formatter) {
        this(gui, formatter, values(gui, formatter));
    }

    private DataMapEditor(ModelSelectScreen gui, DataFormatter formatter, DataMap map) {
        super(form(map), "DataMap Editor", definitions(map, formatter), map, values -> {
            values.forEach((key, value) -> map.set(key, "(" + map.getEntry(key).getTypeName() + ")" + value, DataMap.SYNC_FLAG | DataMap.SAVE_FLAG));
            gui.setArgument(map.getArg());
        });
        this.parentGui = gui;
    }

    private static DataMap values(ModelSelectScreen gui, DataFormatter formatter) {
        DataMap map = new DataMap();
        formatter.initDataMap(map);
        map.setArg(gui.getArgument(), true);
        return map;
    }

    /** 名前順に 1 行ずつ */
    private static CustomForm form(DataMap map) {
        List<FormField> fields = new ArrayList<>();
        for (String key : new TreeMap<>(map.getEntries()).keySet()) {
            fields.add(new FormField(key, key, null, fields.size(), 0, 1, 1));
        }
        return new CustomForm(null, 1, fields);
    }

    private static List<DefaultValue> definitions(DataMap map, DataFormatter formatter) {
        List<DefaultValue> list = new ArrayList<>();
        map.getEntries().forEach((key, entry) -> {
            String[] suggestions = formatter.getSuggestions(key);
            var element = map.getListElementType(key);
            list.add(new DefaultValue(element == null ? entry.getTypeName() : "List", element == null ? null : element.key, key, entry.toString(), List.of(),
                0, Integer.MAX_VALUE, suggestions == null ? List.of() : List.of(suggestions), new double[0], List.of()));
        });
        return list;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parentGui);
    }
}
