
package strategy;

import model.City;

public class LinearSearchStrategy implements SearchStrategy {

    @Override
    public SearchResult search(City[] cities, String targetCity) {
        long startTime = System.nanoTime();
        long comparisons = 0;

        for (int i = 0; i < cities.length; i++) {
            comparisons++;

            if (cities[i].getCity().equalsIgnoreCase(targetCity)) {
                long endTime = System.nanoTime();

                return new SearchResult(
                    cities[i],
                    i,
                    comparisons,
                    endTime - startTime,
                    getName()
                );
            }
        }

        long endTime = System.nanoTime();

        return new SearchResult(
            null,
            -1,
            comparisons,
            endTime - startTime,
            getName()
        );
    }

    @Override
    public String getName() {
        return "Linear Search (Iteratif)";
    }

    @Override
    public boolean requiresSortedData() {
        return false;
    }
}
