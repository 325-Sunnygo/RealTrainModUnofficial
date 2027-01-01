package jp.ngt.mccompat.forge;

import java.util.List;

/** 旧 ModMetadata */
public final class ModMetadata {
    public String modId, name, version, url = "", updateUrl = "", description = "", credits = "", logoFile = "";
    public List<String> authorList = List.of();

    public ModMetadata(String modId, String name, String version) {
        this.modId = modId;
        this.name = name;
        this.version = version;
    }
}
