package com.songrecommender.model;

public class Song extends AudioProfile {
	private int id;
	private String title;
	private String artist;
	private Genre genre;
	private String youtubeUrl;
	private double totalRating;
	private int ratingCount;

	public Song(int id, String title, String artist, Genre genre, double energy, double danceability, double positivity,
			double tempo, double totalRating, int ratingCount, String youtubeUrl) {
		super(energy, danceability, positivity, tempo);
		this.id = id;
		this.title = title;
		this.artist = artist;
		this.genre = genre;
		this.youtubeUrl = youtubeUrl;
		setAverageRating(totalRating, ratingCount);
	}

	public void addRating(int userRating) {
		this.totalRating += userRating;
		ratingCount++;
	}

	public double getAverageRating() {
		return ratingCount == 0 ? 0 : totalRating / ratingCount;
	}

	public double getTotalRating() {
		return totalRating;
	}

	public int getRatingCount() {
		return ratingCount;
	}

	public void setAverageRating(double total, int count) {
		totalRating = total;
		ratingCount = count;
	}

	public double[] getGenreVector() {
		double[] vector = new double[3];
		switch (genre) {
		case POP:
			vector[0] = 1;
			break;
		case ROCK:
			vector[1] = 1;
			break;
		case ROMANCE:
			vector[2] = 1;
			break;
		default:
			break;
		}
		return vector;
	}

	@Override
	public double[] toVector() {
		double[] genreVector = getGenreVector();
		double maxTempo = 200.0;
		return new double[] { getEnergy(), getDanceability(), getPositivity(), getTempo() / maxTempo,
				getAverageRating() / 5.0, genreVector[0], genreVector[1], genreVector[2] };
	}

	public int getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getArtist() {
		return artist;
	}

	public Genre getGenre() {
		return genre;
	}

	public boolean hasYoutubeUrl() {
		return youtubeUrl != null && !youtubeUrl.isEmpty();
	}

	public String getYoutubeUrl() {
		return youtubeUrl;
	}

	public void setYoutubeUrl(String youtubeUrl) {
		this.youtubeUrl = youtubeUrl;
	}
}