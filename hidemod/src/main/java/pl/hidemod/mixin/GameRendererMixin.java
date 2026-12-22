package pl.hidemod.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pl.hidemod.Config;

import java.util.function.Predicate;

/** Celownik pomija ukryte postacie, wiec cios trafia w to, co stoi za nimi. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @ModifyArg(method = "findCrosshairTarget", index = 4, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"))
    private Predicate<Entity> hidemod$skipHidden(Predicate<Entity> original) {
        return original.and(e -> !(Config.hitThrough && Config.isHidden(e)));
    }
}
