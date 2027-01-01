package jp.ngt.rtm.entity.npc;

import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTText;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** お品書き */
public class Menu {
    private final List<MenuEntry> menuList = new ArrayList<>();

    public Menu(String s, Role role, HolderLookup.Provider provider) {
        this.init(s, role, provider);
    }

    public Menu(String s, Role role) {
        this.init(s, role);
    }

    public boolean init(String s, Role role) {
        return this.init(s, role, LegacyItemForms.registries());
    }

    @Override
    public String toString() {
        return this.toNbtString(LegacyItemForms.registries());
    }

    public boolean exportToText() {
        File file = NGTFileLoader.saveFile(FileType.JSON);
        return file != null && NGTText.writeToText(file, this.toString());
    }

    public boolean importFromText(Role role) {
        File file = NGTFileLoader.selectFile(FileType.JSON);
        return file != null && this.init(NGTText.readText(file, false, "UTF-8"), role);
    }

    public boolean add(MenuEntry entry) {
        if (entry == null || entry.item.isEmpty()) {
            return false;
        }
        this.menuList.removeIf(e -> ItemStack.isSameItemSameComponents(e.item, entry.item)
            && e.item.getCount() == entry.item.getCount());
        return this.menuList.add(entry);
    }

    public void remove(int index) {
        if (index >= 0 && index < this.menuList.size()) {
            this.menuList.remove(index);
        }
    }

    public MenuEntry get(int index) {
        return index >= 0 && index < this.menuList.size() ? this.menuList.get(index) : null;
    }

    public List<MenuEntry> getList() {
        return this.menuList;
    }

    public boolean init(String s, Role role, HolderLookup.Provider provider) {
        this.menuList.clear();
        if (s != null && !s.isEmpty()) {
            try {
                CompoundTag nbt0 = TagParser.parseTag(s);
                ListTag list = nbt0.getList("list", 10);
                for (int i = 0; i < list.size(); ++i) {
                    MenuEntry entry = MenuEntry.readFromNBT(list.getCompound(i), provider);
                    if (entry != null) {
                        this.add(entry);
                    }
                }
                if (!this.menuList.isEmpty()) {
                    return true;
                }
            } catch (Exception e) {
                jp.ngt.ngtlib.io.NGTLog.debug("[Menu] Legacy init read failed", e);
            }
        }
        if (role == Role.SALESPERSON) {
            this.add(new MenuEntry(new ItemStack(Items.COOKIE, 10), 200));
            this.add(new MenuEntry(new ItemStack(Items.COOKED_SALMON, 5), 500));
        } else if (role == Role.BUYER) {
            this.add(new MenuEntry(new ItemStack(Items.COOKIE, 1), 20));
            this.add(new MenuEntry(new ItemStack(Items.COOKED_SALMON, 1), 100));
        }
        return false;
    }

    public String toNbtString(HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (MenuEntry entry : this.menuList) {
            list.add(entry.writeToNBT(provider));
        }
        CompoundTag nbt = new CompoundTag();
        nbt.put("list", list);
        return nbt.toString();
    }
}
