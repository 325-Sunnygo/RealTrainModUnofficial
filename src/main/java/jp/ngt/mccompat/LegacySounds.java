package jp.ngt.mccompat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.Locale;
import java.util.Map;

/** 1.7.10 の音の名前 ("random.click" など) → 今の音 */
public final class LegacySounds {
    private static final Map<String, String> NAMES = Map.ofEntries(
        Map.entry("random.click", "block.stone_button.click_on"), Map.entry("gui.button.press", "ui.button.click"),
        Map.entry("random.wood_click", "block.wooden_button.click_on"),
        Map.entry("random.door_open", "block.wooden_door.open"), Map.entry("random.door_close", "block.wooden_door.close"),
        Map.entry("random.chestopen", "block.chest.open"), Map.entry("random.chestclosed", "block.chest.close"),
        Map.entry("random.pop", "entity.item.pickup"), Map.entry("random.orb", "entity.experience_orb.pickup"),
        Map.entry("random.levelup", "entity.player.levelup"), Map.entry("random.explode", "entity.generic.explode"),
        Map.entry("random.bow", "entity.arrow.shoot"), Map.entry("random.bowhit", "entity.arrow.hit"),
        Map.entry("random.successful_hit", "entity.arrow.hit_player"), Map.entry("random.break", "entity.item.break"),
        Map.entry("random.fizz", "block.fire.extinguish"), Map.entry("random.fuse", "entity.tnt.primed"),
        Map.entry("random.glass", "block.glass.break"), Map.entry("random.splash", "entity.generic.splash"),
        Map.entry("random.eat", "entity.generic.eat"), Map.entry("random.drink", "entity.generic.drink"),
        Map.entry("random.burp", "entity.player.burp"), Map.entry("random.breath", "entity.player.breath"),
        Map.entry("random.anvil_use", "block.anvil.use"), Map.entry("random.anvil_land", "block.anvil.land"),
        Map.entry("random.anvil_break", "block.anvil.destroy"), Map.entry("fire.ignite", "item.flintandsteel.use"),
        Map.entry("fire.fire", "block.fire.ambient"), Map.entry("tile.piston.in", "block.piston.contract"),
        Map.entry("tile.piston.out", "block.piston.extend"), Map.entry("portal.portal", "block.portal.ambient"),
        Map.entry("portal.travel", "block.portal.travel"), Map.entry("portal.trigger", "block.portal.trigger"),
        Map.entry("liquid.water", "block.water.ambient"), Map.entry("liquid.lava", "block.lava.ambient"),
        Map.entry("liquid.lavapop", "block.lava.pop"), Map.entry("minecart.base", "entity.minecart.riding"),
        Map.entry("minecart.inside", "entity.minecart.inside"), Map.entry("note.harp", "block.note_block.harp"),
        Map.entry("note.pling", "block.note_block.pling"), Map.entry("note.bass", "block.note_block.bass"),
        Map.entry("note.bassattack", "block.note_block.bass"), Map.entry("note.bd", "block.note_block.basedrum"),
        Map.entry("note.hat", "block.note_block.hat"), Map.entry("note.snare", "block.note_block.snare"),
        Map.entry("game.player.hurt", "entity.player.hurt"), Map.entry("game.player.die", "entity.player.death"),
        Map.entry("game.tnt.primed", "entity.tnt.primed"), Map.entry("creeper.primed", "entity.creeper.primed"),
        Map.entry("ambient.weather.thunder", "entity.lightning_bolt.thunder"), Map.entry("ambient.weather.rain", "weather.rain"),
        Map.entry("ambient.cave.cave", "ambient.cave"), Map.entry("fireworks.launch", "entity.firework_rocket.launch"),
        Map.entry("fireworks.blast", "entity.firework_rocket.blast"));

    private LegacySounds() {
    }

    /** 名前の音。読めない名前は null */
    public static SoundEvent find(Object name) {
        if (name instanceof SoundEvent event) {
            return event;
        }
        String text = String.valueOf(name).toLowerCase(Locale.ROOT);
        String path = text.startsWith("minecraft:") ? text.substring(10) : text;
        if (!path.contains(":")) {
            text = NAMES.getOrDefault(path, path);
            String[] parts = path.split("\\.");
            if (parts.length == 2 && (parts[0].equals("step") || parts[0].equals("dig"))) {
                String material = parts[1].equals("cloth") ? "wool" : parts[1];
                text = "block." + material + (parts[0].equals("step") ? ".step" : ".break");
            } else if (parts.length >= 2 && parts[0].equals("mob")) {
                String action = parts.length == 2 || parts[2].equals("say") || parts[2].equals("idle") ? "ambient" : parts[2];
                text = "entity." + parts[1] + "." + action;
            }
        }
        ResourceLocation id = ResourceLocation.tryParse(text);
        return id == null ? null : BuiltInRegistries.SOUND_EVENT.getOptional(id).orElseGet(() -> SoundEvent.createVariableRangeEvent(id));
    }
}
