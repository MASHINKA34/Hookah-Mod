package com.hookahmod.event;

import com.hookahmod.HookahMod;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

final class LegacyPlacement {
    private LegacyPlacement() {}

    // Early versions of Forge supply the block and the clicked face. Placement only
    // needs that face to choose the adjacent block for the worn hookah.
    static ActionResultType place(PlayerInteractEvent.RightClickBlock event) {
        var face = event.getFace();
        if (face == null) {
            HookahMod.LOGGER.debug("Ignoring worn placement without a face player={} pos={}",
                    event.getPlayer().getUUID(), event.getPos());
            return ActionResultType.PASS;
        }
        var pos = event.getPos();
        var target = new Vec3d(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5).add(face.getStepX() * .5, face.getStepY() * .5, face.getStepZ() * .5);
        var result = ServerGameplay.placeWorn(event.getPlayer(), event.getHand(), new BlockRayTraceResult(target, face, pos, false));
        HookahMod.LOGGER.debug("Checked worn placement player={} pos={} face={} result={}",
                event.getPlayer().getUUID(), pos, face, result);
        return result;
    }
}
