package com.example.warriorpig;

import com.example.warriorpig.entity.WarriorPigEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(WarriorPigMod.MOD_ID)
public class WarriorPigMod {
    public static final String MOD_ID = "warriorpig";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<EntityType<WarriorPigEntity>> WARRIOR_PIG = ENTITIES.register("warrior_pig",
            () -> EntityType.Builder.of(WarriorPigEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.85F)
                    .build("warrior_pig"));

    public WarriorPigMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(modEventBus);
        modEventBus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(WARRIOR_PIG.get(), WarriorPigEntity.createAttributes().build());
    }
}
