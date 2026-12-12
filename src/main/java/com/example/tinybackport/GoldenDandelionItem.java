package com.example.tinybackport;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class GoldenDandelionItem extends BlockItem {
    private final Map<UUID, Long> lastUse = new HashMap<>();

    public GoldenDandelionItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AgeableMob mob) || !mob.isBaby() || mob instanceof AbstractVillager) {
            return InteractionResult.PASS;
        }
        if (player.level() instanceof ServerLevel level) {
            long now = level.getGameTime();
            Long last = lastUse.get(mob.getUUID());
            if (last != null && now >= last && now - last < 40) return InteractionResult.PASS;
            lastUse.put(mob.getUUID(), now);
            if (!mob.removeTag(TinyBackport.AGE_LOCK_TAG)) {
                mob.addTag(TinyBackport.AGE_LOCK_TAG);
                mob.setPersistenceRequired();
            }
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + 0.5, mob.getZ(), 12, 0.3, 0.3, 0.3, 0);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
