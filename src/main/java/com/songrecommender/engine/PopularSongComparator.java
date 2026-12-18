package com.songrecommender.engine;

import java.util.Comparator;

import com.songrecommender.model.Song;

public class PopularSongComparator implements Comparator<Song> {
	@Override
	public int compare(Song a, Song b) {
		return Double.compare(b.getAverageRating(), a.getAverageRating());
	}
}
