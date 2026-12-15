package strategy;

import model.City;

public class BinarySearchStrategy implements SearchStrategy {
	private long comparisons;

	@Override
	public SearchResult search(City[] cities, String targetCity) {
		if (cities == null || cities.length == 0 || targetCity == null || targetCity.trim().isEmpty()) {
			return new SearchResult(null, -1, 0, 0, getName());
		}

		String target = targetCity.trim();
		comparisons = 0;

		long startTime = System.nanoTime();
		int foundIndex = binarySearchRecursive(cities, target, 0, cities.length - 1);
		long durationNs = System.nanoTime() - startTime;

		City foundCity = null;
		if (foundIndex != -1) {
			foundCity = cities[foundIndex];
		}

		return new SearchResult(foundCity, foundIndex, comparisons, durationNs, getName());
	}

	private int binarySearchRecursive(City[] cities, String target, int low, int high) {
		if (low > high) {
			return -1;
		}

		int mid = (low + high) / 2;
		comparisons++;

		String midName = cities[mid].getCity();
		int compare = midName.compareToIgnoreCase(target);

		if (compare == 0) {
			return mid;
		} else if (compare < 0) {
			return binarySearchRecursive(cities, target, mid + 1, high);
		} else {
			return binarySearchRecursive(cities, target, low, mid - 1);
		}
	}

	@Override
	public String getName() {
		return "Binary Search (Rekursif)";
	}

	@Override
	public boolean requiresSortedData() {
		return true;
	}
}
