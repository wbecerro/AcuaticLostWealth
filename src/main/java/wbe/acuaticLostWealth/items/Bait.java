package wbe.acuaticLostWealth.items;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.baitEffects.BaitEffect;
import wbe.acuaticLostWealth.config.BaitType;

import java.util.ArrayList;

public class Bait extends ItemStack {

    public Bait(BaitType baitType) {
        super(baitType.getMaterial());

        ItemMeta meta;
        if(hasItemMeta()) {
            meta = getItemMeta();
        } else {
            meta = Bukkit.getItemFactory().getItemMeta(baitType.getMaterial());
        }

        meta.setDisplayName(baitType.getName());

        ArrayList<String> lore = new ArrayList<>();
        for(String line : baitType.getLore()) {
            lore.add(line.replace("&", "§"));
        }

        for(BaitEffect effect : baitType.getEffects()) {
            lore.add(effect.calculateLore().replace("&", "§"));
        }

        meta.setLore(lore);

        if(baitType.isGlow()) {
            meta.addEnchant(Enchantment.MENDING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        NamespacedKey baitKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baitType");
        meta.getPersistentDataContainer().set(baitKey, PersistentDataType.STRING, baitType.getId());

        meta.setMaxStackSize(64);

        setItemMeta(meta);
    }
}
