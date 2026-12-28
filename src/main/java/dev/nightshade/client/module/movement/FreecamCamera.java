package dev.nightshade.client.module.movement;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;

/** Локальна сутність-носій камери, не додається до світу й не надсилається серверу. */
public final class FreecamCamera extends Entity {
    public FreecamCamera(Level level) { super(EntityType.MARKER, level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { }
    @Override protected void readAdditionalSaveData(ValueInput input) { }
    @Override protected void addAdditionalSaveData(ValueOutput output) { }
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
}
