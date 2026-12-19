package com.fasttune.mixin;

import com.fasttune.FastTuneClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Не рисуем дальние сущности (кроме игроков) — это заметно снижает нагрузку
 * на фермах и в местах с большим количеством мобов/предметов.
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void fasttune$cullFarEntities(E entity, Frustum frustum,
                                                              double x, double y, double z,
                                                              CallbackInfoReturnable<Boolean> cir) {
        if (!FastTuneClient.isEnabled()) return;
        if (entity instanceof PlayerEntity) return;

        double limit = FastTuneClient.ENTITY_CULL_DISTANCE;
        double dx = entity.getX() - x;
        double dy = entity.getY() - y;
        double dz = entity.getZ() - z;
        // x, y, z здесь — позиция камеры
        if (dx * dx + dy * dy + dz * dz > limit * limit) {
            cir.setReturnValue(false);
        }
    }
}
