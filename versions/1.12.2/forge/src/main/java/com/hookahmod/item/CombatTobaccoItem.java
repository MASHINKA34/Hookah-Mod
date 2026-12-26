package com.hookahmod.item;

import com.hookahmod.combat.SmokeCone;
import com.hookahmod.combat.SmokeBlockChanges;
import com.hookahmod.config.HookahConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumFacing;
import com.hookahmod.registry.SmokeColor;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult;

import org.joml.Vector3f;

public class CombatTobaccoItem extends AbstractTobaccoItem {

    private final CombatType type;

    public CombatTobaccoItem(Properties properties, CombatType type) {
        super(properties, TobaccoCategory.COMBAT, 4);
        this.type = type;
    }

    @Override
    public void onExhale(WorldServer level, EntityPlayerMP smoker, float charge, float effectMult, float combatMult) {
        if (!HookahConfig.combatEnabled) return;
        double range = HookahConfig.combatBaseRange + combatMult * 1.5 + MathHelper.clamp(charge, 0.0f, 1.0f) * 2.0;
        spawnConeParticles(level, smoker, range, type.color());
        if (type == CombatType.HEAL) {
            applyHeal(level, smoker, range, combatMult);
        } else {
            applyHostile(level, smoker, range, combatMult);
            if (!HookahConfig.combatBlockChanges) return;
            if (type == CombatType.FIRE) igniteLookTarget(level, smoker, range);
            if (type == CombatType.ICE) freezeWaterLookTarget(level, smoker, range, combatMult);
        }
    }

    @Override
    public Vector3f smokeColor() {
        return type.color();
    }

    private void applyHostile(WorldServer level, EntityPlayerMP smoker, double range, float combatMult) {
        SmokeCone.applyCone(level, smoker, range, HookahConfig.combatConeHalfAngle,
                target -> target != smoker && !target.isOnSameTeam(smoker)
                        && (!(target instanceof EntityPlayer player) || smoker.canAttackPlayer(player)), target -> {
            switch (type) {
                case POISON -> target.addPotionEffect(new PotionEffect(MobEffects.POISON, seconds((2.0f + combatMult) * combatMult), 0, true, true));
                case FIRE -> {
                    int fireTicks = seconds(3.0f + combatMult);
                    if (target.attackEntityFrom(new net.minecraft.util.EntityDamageSource("onFire", smoker).setFireDamage(), 0.75f + combatMult * 0.5f)) {
                        target.setFire((fireTicks + 19) / 20);
                    }
                }
                case ICE -> {
                    target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, seconds(2.5f * combatMult), 1, true, true));
                    target.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, seconds(2.5f * combatMult), 0, true, true));
                    level.spawnParticle(net.minecraft.util.EnumParticleTypes.SNOWBALL, target.posX, target.posY + target.height * .5, target.posZ, 12, .3, .45, .3, .025);
                }
                default -> {}
            }
        });
    }

    private void applyHeal(WorldServer level, EntityPlayerMP smoker, double range, float combatMult) {
        smoker.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, seconds(3.0f * combatMult), 1, true, true));
        smoker.heal(1.0f + combatMult);
        SmokeCone.applyCone(level, smoker, range, HookahConfig.combatConeHalfAngle, target -> target != smoker && isFriendly(target), target -> {
            target.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, seconds(3.0f * combatMult), 1, true, true));
            target.heal(0.5f + combatMult);
        });
    }

    private static boolean isFriendly(EntityLivingBase target) {
        if (target instanceof EntityPlayer) return true;
        if (target instanceof EntityVillager) return true;
        return target instanceof EntityTameable animal && animal.isTamed();
    }

    private static int seconds(float seconds) {
        return Math.max(20, Math.round(seconds * 20.0f));
    }

    private static void igniteLookTarget(WorldServer level, EntityPlayerMP smoker, double range) {
        net.minecraft.util.math.Vec3d start = smoker.getPositionEyes(1.0F);
        net.minecraft.util.math.Vec3d end = start.add(smoker.getLookVec().scale(range));
        RayTraceResult hit = level.rayTraceBlocks(start, end, false, true, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) return;

        BlockPos hitPos = hit.getBlockPos();
        EnumFacing face = hit.sideHit;
        if (!SmokeBlockChanges.canChange(level, smoker, hitPos)) return;
        IBlockState hitState = level.getBlockState(hitPos);
        if (hitState.getBlock() instanceof BlockTNT) {
            if (SmokeBlockChanges.remove(level, smoker, hitPos)) {
                com.hookahmod.PlatformHooks.igniteTnt(level, hitPos, face, smoker, hitState);
            }
            return;
        }

        BlockPos firePos = hitPos.offset(face);
        if (!SmokeBlockChanges.canChange(level, smoker, firePos)) return;
        if (!level.getBlockState(firePos).getMaterial().isReplaceable()) return;
        IBlockState fireState = Blocks.FIRE.getDefaultState();
        if (Blocks.FIRE.canPlaceBlockAt(level, firePos)) {
            SmokeBlockChanges.place(level, smoker, firePos, fireState, face);
        }
    }

    private static void freezeWaterLookTarget(WorldServer level, EntityPlayerMP smoker, double range, float combatMult) {
        if (level.provider.doesWaterVaporize()) return;
        net.minecraft.util.math.Vec3d start = smoker.getPositionEyes(1.0F);
        net.minecraft.util.math.Vec3d end = start.add(smoker.getLookVec().scale(range));
        RayTraceResult hit = level.rayTraceBlocks(start, end, true, false, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) return;

        BlockPos center = hit.getBlockPos();
        int radius = combatMult >= 1.5f ? 2 : 1;
        BlockPos.getAllInBox(center.add(-radius, 0, -radius), center.add(radius, 0, radius)).forEach(pos -> {
            if (Math.abs(pos.getX() - center.getX()) + Math.abs(pos.getZ() - center.getZ()) > radius + 1) return;
            if (!SmokeBlockChanges.canChange(level, smoker, pos)) return;
            var state = level.getBlockState(pos);
            if (state.getBlock() != Blocks.WATER || state.getValue(net.minecraft.block.BlockLiquid.LEVEL) != 0) return;
            SmokeBlockChanges.place(level, smoker, pos.toImmutable(), Blocks.ICE.getDefaultState(), hit.sideHit);
        });
    }

    private static void spawnConeParticles(WorldServer level, EntityPlayerMP smoker, double range, Vector3f color) {
        SmokeColor smoke = SmokeColor.create(color.x(), color.y(), color.z());
        for (int i = 1; i <= 7; i++) {
            double step = range * i / 7.0;
            double spread = 0.12 + step * 0.07;
            var pos = smoker.getPositionEyes(1.0F).add(smoker.getLookVec().scale(step));
            smoke.send(level, pos.x, pos.y - 0.08, pos.z, 8, spread, spread * 0.5, spread, 0.015, null);
        }
    }

    public enum CombatType {
        POISON(new Vector3f(0.36f, 0.95f, 0.22f)),
        FIRE(new Vector3f(1.0f, 0.28f, 0.08f)),
        ICE(new Vector3f(0.55f, 0.9f, 1.0f)),
        HEAL(new Vector3f(1.0f, 0.58f, 0.78f));

        private final Vector3f color;

        CombatType(Vector3f color) {
            this.color = color;
        }

        public Vector3f color() {
            return color;
        }
    }
}
