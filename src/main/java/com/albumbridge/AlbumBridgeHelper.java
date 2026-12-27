package com.albumbridge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;
import one.dqu.additionaladditions.feature.album.AlbumContents;
import one.dqu.additionaladditions.feature.album.AlbumItem;
import one.dqu.additionaladditions.registry.AAMisc;
import one.dqu.additionaladditions.registry.AATags;

import java.util.ArrayList;
import java.util.List;

public final class AlbumBridgeHelper {
    private AlbumBridgeHelper() {
    }

    public static boolean isAlbum(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof AlbumItem || stack.is(AATags.ALBUMS);
    }

    public static AlbumContents getAlbumContents(ItemStack stack) {
        if (!isAlbum(stack)) {
            return AlbumContents.EMPTY;
        }
        return stack.getOrDefault(AAMisc.ALBUM_CONTENTS_COMPONENT.get(), AlbumContents.EMPTY);
    }

    public static List<JukeboxSong> extractSongs(ItemStack stack) {
        List<JukeboxSong> songs = new ArrayList<>();
        AlbumContents contents = getAlbumContents(stack);
        for (ItemStack disc : contents.items()) {
            if (disc == null || disc.isEmpty()) {
                continue;
            }
            JukeboxPlayable playable = disc.get(DataComponents.JUKEBOX_PLAYABLE);
            if (playable != null) {
                songs.add(playable.song().value());
            }
        }
        return songs;
    }

    public static boolean hasPlayableSong(ItemStack stack) {
        AlbumContents contents = getAlbumContents(stack);
        for (ItemStack disc : contents.items()) {
            if (disc != null && !disc.isEmpty() && disc.has(DataComponents.JUKEBOX_PLAYABLE)) {
                return true;
            }
        }
        return false;
    }
}
