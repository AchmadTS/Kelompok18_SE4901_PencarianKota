package strategy;

import model.City;

public interface SearchStrategy {
	SearchResult search(City[] cities, String targetCity);
	String getName();
	boolean requiresSortedData();
}
