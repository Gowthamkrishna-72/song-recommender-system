package com.songrecommender.engine;

import java.util.Comparator;
import java.util.Map;

import com.songrecommender.model.Song;

public class SongScoresComparator implements Comparator<Map.Entry<Song, Double>> {
	@Override
	public int compare(Map.Entry<Song, Double> e1, Map.Entry<Song, Double> e2) {
		return Double.compare(e2.getValue(), e1.getValue());
	}
}
