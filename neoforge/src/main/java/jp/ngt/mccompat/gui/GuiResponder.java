package jp.ngt.mccompat.gui;

/** GuiPageButtonList.GuiResponder。値が変わった知らせ */
public interface GuiResponder {
    default void func_175321_a(int id, boolean value) { }

    default void func_175320_a(int id, float value) { }

    default void func_175319_a(int id, String value) { }
}
