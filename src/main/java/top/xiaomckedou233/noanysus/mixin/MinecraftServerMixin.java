package top.xiaomckedou233.noanysus.mixin;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.Util;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.xiaomckedou233.noanysus.config.NoAnySUSConfig;

import java.util.List;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Unique
    private static final RandomSource random = RandomSource.create();

    @Shadow
    private PlayerList playerList;

    @Shadow
    public abstract boolean hidesOnlinePlayers();

    @Inject(method = "buildPlayerStatus",at = @At(value = "HEAD"), cancellable = true)
    private void injected(CallbackInfoReturnable<ServerStatus.Players> Silian_cir) {
        if(NoAnySUSConfig.isNoAnySUS()) {
            List<ServerPlayer> Silian_list = this.playerList.getPlayers();
            int Silian_i = this.playerList.getMaxPlayers();
            if (this.hidesOnlinePlayers()) {
               Silian_cir.setReturnValue(new ServerStatus.Players(Silian_i, Silian_list.size(), List.of()));
            } else {
                int Silian_j = Math.min(Silian_list.size(), 12);
                ObjectArrayList<GameProfile> Silian_objectArrayList = new ObjectArrayList<>(Silian_j);
                int Silian_k = Mth.nextInt(random, 0, Silian_list.size() - Silian_j);

                for(int Silian_l = 0; Silian_l < Silian_j; ++Silian_l) {
                    ServerPlayer Silian_serverPlayer = Silian_list.get(Silian_k + Silian_l);
                    Silian_objectArrayList.add(Silian_serverPlayer.getGameProfile());
                }
                Util.shuffle(Silian_objectArrayList, random);
                Silian_cir.setReturnValue(new ServerStatus.Players(Silian_i, Silian_list.size(), Silian_objectArrayList));
            }
        }
    }
}

