package com.albumbridge.client;

import com.albumbridge.AlbumBridgeHelper;
import com.albumbridge.network.StopAlbumPayload;
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxUpgrade;
import com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxWidget;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;

import java.util.List;
import java.util.Optional;

public final class BackpackAlbumPlayer {
    public static final BackpackAlbumPlayer INSTANCE = new BackpackAlbumPlayer();

    private static final int SERVER_SYNC_GRACE_TICKS = 60;
    private static final int SOUND_START_GRACE_TICKS = 10;

    private boolean playing = false;
    private int entityId = -1;
    private int upgradeSlot = -1;
    private ItemStack albumStack = ItemStack.EMPTY;
    private List<JukeboxSong> playlist = List.of();
    private int currentTrackIndex = -1;
    private AlbumMovingSound currentSound = null;
    private boolean currentSoundSeenActive = false;
    private long ticksSinceTrackStart = 0L;
    private boolean seenServerPlaying = false;
    private int syncGraceTicks = 0;

    private BackpackAlbumPlayer() {
    }

    public void start(int entityId, int upgradeSlot, ItemStack albumStack) {
        stop(false);

        List<JukeboxSong> songs = AlbumBridgeHelper.extractSongs(albumStack);
        if (songs.isEmpty()) {
            sendStopToServer(upgradeSlot);
            return;
        }

        this.playing = true;
        this.entityId = entityId;
        this.upgradeSlot = upgradeSlot;
        this.albumStack = albumStack.copy();
        this.playlist = List.copyOf(songs);
        this.currentTrackIndex = -1;
        this.seenServerPlaying = false;
        this.syncGraceTicks = 0;

        playNextTrack();
    }

    public void stop(boolean notifyServer) {
        boolean wasPlaying = this.playing;
        int slotToNotify = this.upgradeSlot;

        if (this.currentSound != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                mc.getSoundManager().stop(this.currentSound);
            }
            this.currentSound = null;
        }

        this.playing = false;
        this.entityId = -1;
        this.upgradeSlot = -1;
        this.albumStack = ItemStack.EMPTY;
        this.playlist = List.of();
        this.currentTrackIndex = -1;
        this.currentSoundSeenActive = false;
        this.ticksSinceTrackStart = 0L;
        this.seenServerPlaying = false;
        this.syncGraceTicks = 0;

        if (notifyServer && wasPlaying && slotToNotify >= 0) {
            sendStopToServer(slotToNotify);
        }
    }

    public void tick() {
        if (!this.playing) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            stop(false);
            return;
        }

        if (mc.isPaused()) {
            return;
        }

        Entity entity = mc.level.getEntity(this.entityId);
        if (!(entity instanceof Player player) || !player.isAlive() || !AttachmentUtils.isWearingBackpack(player)) {
            stop(true);
            return;
        }

        BackpackWrapper wrapper = AttachmentUtils.getBackpackWrapper(player, AttachmentUtils.UPGRADES_ONLY.get());
        Optional<JukeboxUpgrade> jukeboxOpt = wrapper.getUpgradeManager().getUpgrade(JukeboxUpgrade.class);
        if (jukeboxOpt.isEmpty()) {
            stop(false);
            return;
        }

        JukeboxUpgrade upgrade = jukeboxOpt.get();
        if (upgrade.isPlayingRecord()) {
            this.seenServerPlaying = true;
        } else if (this.seenServerPlaying) {
            stop(false);
            return;
        } else {
            this.syncGraceTicks++;
            if (this.syncGraceTicks > SERVER_SYNC_GRACE_TICKS) {
                stop(false);
                return;
            }
        }

        ItemStack slotStack = upgrade.diskHandler.getStackInSlot(0);
        if (!ItemStack.matches(slotStack, this.albumStack)) {
            stop(false);
            return;
        }

        this.ticksSinceTrackStart++;

        if (this.currentSound == null) {
            playNextTrack();
            return;
        }

        if (this.currentSound.isStopped()) {
            stop(true);
            return;
        }

        boolean active = mc.getSoundManager().isActive(this.currentSound);
        if (active) {
            this.currentSoundSeenActive = true;
        } else if (this.currentSoundSeenActive) {
            playNextTrack();
        } else if (this.ticksSinceTrackStart >= SOUND_START_GRACE_TICKS) {
            JukeboxSong currentSong = this.playlist.get(this.currentTrackIndex);
            if (currentSong.hasFinished(this.ticksSinceTrackStart)) {
                playNextTrack();
            }
        }
    }

    private void playNextTrack() {
        Minecraft mc = Minecraft.getInstance();
        if (this.currentSound != null && mc != null && mc.getSoundManager() != null) {
            mc.getSoundManager().stop(this.currentSound);
            this.currentSound = null;
        }

        this.currentTrackIndex++;
        if (this.currentTrackIndex >= this.playlist.size()) {
            stop(true);
            return;
        }

        if (mc == null || mc.level == null) {
            stop(false);
            return;
        }

        Entity entity = mc.level.getEntity(this.entityId);
        if (entity == null || !entity.isAlive()) {
            stop(true);
            return;
        }

        JukeboxSong song = this.playlist.get(this.currentTrackIndex);
        AlbumMovingSound sound = new AlbumMovingSound(entity, song.soundEvent().value());
        mc.getSoundManager().play(sound);
        mc.gui.hud.setNowPlaying(song.description());

        this.currentSound = sound;
        this.currentSoundSeenActive = false;
        this.ticksSinceTrackStart = 0L;
    }

    private static void sendStopToServer(int upgradeSlot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getConnection() != null && ClientPlayNetworking.canSend(StopAlbumPayload.TYPE)) {
            ClientPlayNetworking.send(new StopAlbumPayload(upgradeSlot));
        }
    }

    private static final class AlbumMovingSound extends JukeboxWidget.MovingSound {
        AlbumMovingSound(Entity entity, SoundEvent soundEvent) {
            super(entity, soundEvent);
            this.x = (float) entity.getX();
            this.y = (float) entity.getY();
            this.z = (float) entity.getZ();
        }
    }
}
