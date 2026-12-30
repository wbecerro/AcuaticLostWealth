package wbe.acuaticLostWealth.rarities;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

public class RewardItem extends Reward {

    private ItemStack item;

    public RewardItem(String suffix, ItemStack item) {
        super(suffix);
        this.item = item;
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack item) {
        this.item = item;
    }

    public void giveReward(Player player, Event event, boolean doubleReward) {
        if(!(event instanceof PlayerFishEvent fishEvent)) {
            return;
        }

        if(fishEvent.getCaught() instanceof Item reward) {
            if(doubleReward) {
                ItemStack copy = new ItemStack(getItem());
                copy.setAmount(getItem().getAmount() * 2);
                reward.setItemStack(copy);
                reward.setOwner(player.getUniqueId());
            } else {
                reward.setItemStack(getItem());
                reward.setOwner(player.getUniqueId());
            }
        }
    }
}
