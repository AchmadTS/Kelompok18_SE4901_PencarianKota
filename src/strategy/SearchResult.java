package strategy;

import model.City;

public class SearchResult {
	private final City city;
	private final int foundIndex;
	private final long comparisons;
	private final long executionTimeNanos;
	private final String algorithmName;

	public SearchResult(City city, int foundIndex, long comparisons, long executionTimeNanos, String algorithmName) {
		this.city = city;
		this.foundIndex = foundIndex;
		this.comparisons = comparisons;
		this.executionTimeNanos = executionTimeNanos;
		this.algorithmName = algorithmName;
	}

	public boolean isFound() {
		return city != null && foundIndex != -1;
	}

	public City getCity() {
		return city;
	}

	public int getFoundIndex() {
		return foundIndex;
	}

	public long getComparisons() {
		return comparisons;
	}

	public long getExecutionTimeNanos() {
		return executionTimeNanos;
	}

	public double getExecutionTimeMicros() {
		return executionTimeNanos / 1_000.0;
	}

	public double getExecutionTimeMillis() {
		return executionTimeNanos / 1_000_000.0;
	}

	public String getAlgorithmName() {
		return algorithmName;
	}

	@Override
	public String toString() {
		if (isFound()) {
			return String.format("[%s] DITEMUKAN di indeks %d -> %s | Langkah: %d | Waktu: %d ns (%.3f us)", algorithmName, foundIndex, city, comparisons, executionTimeNanos, getExecutionTimeMicros());
		}
		return String.format("[%s] TIDAK DITEMUKAN | Langkah: %d | Waktu: %d ns (%.3f us)", algorithmName, comparisons, executionTimeNanos, getExecutionTimeMicros());
	}
}
