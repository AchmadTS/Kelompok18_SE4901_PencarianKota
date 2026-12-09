package model;

public class City {
	private final String city;
	private final double lat;
	private final double lng;
	private final String country;

	public City(String city, double lat, double lng, String country) {
		this.city = city;
		this.lat = lat;
		this.lng = lng;
		this.country = country;
	}

	public String getCity() {
		return city;
	}

	public double getLat() {
		return lat;
	}

	public double getLng() {
		return lng;
	}

	public String getCountry() {
		return country;
	}

	@Override
	public String toString() {
		return String.format("%s (%s) | Lat: %.4f, Lng: %.4f", city, country, lat, lng);
	}
}
