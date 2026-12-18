package com.songrecommender.model;

public class Mood extends AudioProfile {
	public Mood() {
		super();
	}

	public Mood(double energy, double danceability, double positivity, double tempo) {
		super(energy, danceability, positivity, tempo);
	}

	@Override
	public double[] toVector() {
		return new double[] { getEnergy(), getDanceability(), getPositivity(), getTempo() / 200.0 };
	}

	@Override
	public String toString() {
		return "Mood{energy=" + getEnergy() + ", danceability=" + getDanceability() + ", positivity=" + getPositivity()
				+ ", tempo=" + getTempo() + "}";
	}
}
