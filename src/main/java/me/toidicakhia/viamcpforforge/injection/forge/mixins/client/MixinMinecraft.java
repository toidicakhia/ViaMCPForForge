/*
 * This file is part of ViaMCPForForge - https://github.com/toidicakhia/ViaMCPForForge
 * Copyright (C) 2024-2026 toidicakhia and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package me.toidicakhia.viamcpforforge.injection.forge.mixins.client;

import com.viaversion.viabackwards.protocol.v1_20_3to1_20_2.Protocol1_20_3To1_20_2;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_20to1_20_2.packet.ServerboundConfigurationPackets1_20_2;
import de.florianmichael.viamcp.ViaMCP;
import de.florianmichael.viamcp.fixes.AttackOrder;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    @Shadow
    public MovingObjectPosition objectMouseOver;

    @Shadow
    public EntityPlayerSP thePlayer;

    @Shadow
    public GameSettings gameSettings;

    @Unique
    private UserConnection viamcp$hypixelInfoSentFor;

    /**
     * @author FlorianMichael
     * @reason Initialize ViaMCP
     */
    @Inject(method = "startGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;checkGLError(Ljava/lang/String;)V", ordinal = 2, shift = At.Shift.AFTER))
    public void startVia(CallbackInfo ci) {
        ViaMCP.create();
        ViaMCP.INSTANCE.initAsyncSlider(5, 40, 110, 20);
    }

    /**
     * @author FlorianMichael
     * @reason Fix attack order
     */
    @Redirect(method = "clickMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;swingItem()V"))
    private void fixAttackOrder_VanillaSwing(EntityPlayerSP player) {
        AttackOrder.sendConditionalSwing(this.objectMouseOver);
    }

    /**
     * @author FlorianMichael
     * @reason Fix attack order
     */
    @Redirect(method = "clickMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;attackEntity(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)V"))
    public void fixAttackOrder_VanillaAttack(PlayerControllerMP controller, EntityPlayer player, Entity e) {
        AttackOrder.sendFixedAttack(this.thePlayer, this.objectMouseOver.entityHit);
    }

    /**
     * @author FlorianMichael (ViaMCP Hypixel join fix)
     * @reason Hypixel only allows 1.21.4+ clients and expects the vanilla brand and
     * client-information packets during the configuration phase. The upstream patch sends
     * them unconditionally at the head of every tick; here they are sent only once per
     * connection and only while the server is still in State.CONFIGURATION, which is the
     * window in which a 1.21.4+ client would send them.
     */
    @Inject(method = "runTick", at = @At("HEAD"))
    private void sendHypixelConfigurationPackets(CallbackInfo ci) {
        if (ViaMCP.INSTANCE == null) return;

        UserConnection user = ViaMCP.INSTANCE.user;
        if (user == null || user == this.viamcp$hypixelInfoSentFor) return;
        if (!ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_21_4)) return;

        try {
            if (user.getProtocolInfo() == null || user.getProtocolInfo().getServerState() != State.CONFIGURATION) {
                return;
            }

            PacketWrapper brand = PacketWrapper.create(ServerboundConfigurationPackets1_20_2.CUSTOM_PAYLOAD, user);
            brand.write(Types.STRING, "minecraft:brand");
            brand.write(Types.STRING, "vanilla");
            brand.sendToServer(Protocol1_20_3To1_20_2.class);

            int modelParts = 0;
            for (EnumPlayerModelParts parts : this.gameSettings.getModelParts()) {
                modelParts |= parts.getPartMask();
            }

            PacketWrapper clientInformation = PacketWrapper.create(ServerboundConfigurationPackets1_20_2.CLIENT_INFORMATION, user);
            clientInformation.write(Types.STRING, this.gameSettings.language.toLowerCase());
            clientInformation.write(Types.BYTE, (byte) this.gameSettings.renderDistanceChunks);
            clientInformation.write(Types.VAR_INT, this.gameSettings.chatVisibility.ordinal());
            clientInformation.write(Types.BOOLEAN, this.gameSettings.chatColours);
            clientInformation.write(Types.UNSIGNED_BYTE, (short) modelParts);
            clientInformation.write(Types.VAR_INT, 1); // Main hand
            clientInformation.write(Types.BOOLEAN, true); // Text filtering enabled
            clientInformation.write(Types.BOOLEAN, true); // Allow server listings
            clientInformation.sendToServer(Protocol1_20_3To1_20_2.class);

            this.viamcp$hypixelInfoSentFor = user;
        } catch (Throwable ignored) {
            // Not fully connected yet (or already disconnected): retry on a later tick
        }
    }
}
