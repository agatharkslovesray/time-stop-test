package com.example.warriorpig.event;

import com.example.warriorpig.WarriorPigMod;
import com.example.warriorpig.entity.WarriorPigEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WarriorPigMod.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void onPigAttacked(LivingAttackEvent event) {
        if (event.getEntity().level().isClientSide) return;

        if (event.getEntity() instanceof Pig pig && !(event.getEntity() instanceof WarriorPigEntity)) {
            if (event.getSource().getEntity() instanceof Player attacker) {
                event.setCanceled(true);

                WarriorPigEntity warrior = WarriorPigMod.WARRIOR_PIG.get().create(pig.level());
                if (warrior != null) {
                    warrior.moveTo(pig.getX(), pig.getY(), pig.getZ(), pig.getYRot(), pig.getXRot());
                    warrior.yBodyRot = pig.yBodyRot;
                    warrior.yHeadRot = pig.yHeadRot;
                    warrior.setHealth(warrior.getMaxHealth());
                    warrior.setTarget(attacker);
                    warrior.startDrawAnimation();

                    pig.level().addFreshEntity(warrior);
                    pig.discard();
                }
            }
        }
    }
}
