package com.songrecommender.model;

public abstract class AudioProfile {
	private double energy, danceability, positivity, tempo;

	public AudioProfile() {
	}

	public AudioProfile(double energy, double danceability, double positivity, double tempo) {
		this.energy = energy;
		this.danceability = danceability;
		this.positivity = positivity;
		this.tempo = tempo;
	}

	public abstract double[] toVector();

	public double getEnergy() {
		return energy;
	}

	public void setEnergy(double energy) {
		this.energy = energy;
	}

	public double getDanceability() {
		return danceability;
	}

	public void setDanceability(double danceability) {
		this.danceability = danceability;
	}

	public double getPositivity() {
		return positivity;
	}

	public void setPositivity(double positivity) {
		this.positivity = positivity;
	}

	public double getTempo() {
		return tempo;
	}

	public void setTempo(double tempo) {
		this.tempo = tempo;
	}
}
