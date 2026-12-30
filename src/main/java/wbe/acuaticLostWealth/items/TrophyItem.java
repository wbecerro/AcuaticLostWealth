package wbe.acuaticLostWealth.items;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;
import wbe.acuaticLostWealth.trophyEffects.addModifierScaleEffect;

import java.util.ArrayList;

public class TrophyItem extends ItemStack {

    public TrophyItem(Trophy trophy, TrophyRarity rarity) {
        super(trophy.getMaterial());

        ItemMeta meta;
        if(hasItemMeta()) {
            meta = getItemMeta();
        } else {
            meta = Bukkit.getItemFactory().getItemMeta(trophy.getMaterial());
        }

        meta.setDisplayName(trophy.getName());

        String value = String.valueOf(trophy.getEffects().get(rarity) instanceof addModifierScaleEffect ? trophy.getEffects().get(rarity).getValue() * 100 : trophy.getEffects().get(rarity).getValue());
        ArrayList<String> lore = new ArrayList<>();
        for(String line : trophy.getLore()) {
            lore.add(line.replace("%rarity%", rarity.getName()).replace("%value%", value).replace("&", "§"));
        }

        meta.setLore(lore);

        if(trophy.isGlow()) {
            meta.addEnchant(Enchantment.MENDING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        NamespacedKey trophyKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "trophy");
        NamespacedKey rarityKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "rarity");
        meta.getPersistentDataContainer().set(trophyKey, PersistentDataType.STRING, trophy.getId());
        meta.getPersistentDataContainer().set(rarityKey, PersistentDataType.STRING, rarity.getId());

        meta.setMaxStackSize(64);

        setItemMeta(meta);
    }
}
