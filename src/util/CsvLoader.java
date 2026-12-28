package util;

import model.City;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CsvLoader {

    public static City[] loadCities(String filePath) throws IOException {

        List<City> cities = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

           
            String headerLine = reader.readLine();

            if (headerLine == null) {
                return new City[0];
            }

            
            headerLine = headerLine.replace("\uFEFF", "");

            String[] headers = parseCsvLine(headerLine);

           
            int cityIndex = -1;
            int latIndex = -1;
            int lngIndex = -1;
            int countryIndex = -1;

            for (int i = 0; i < headers.length; i++) {
                String header = headers[i].trim();

                if (header.equalsIgnoreCase("city")) {
                    cityIndex = i;
                } else if (header.equalsIgnoreCase("lat")) {
                    latIndex = i;
                } else if (header.equalsIgnoreCase("lng")) {
                    lngIndex = i;
                } else if (header.equalsIgnoreCase("country")) {
                    countryIndex = i;
                }
            }

            if (cityIndex == -1 || latIndex == -1 || lngIndex == -1 || countryIndex == -1) {
                throw new IOException("Kolom CSV tidak lengkap!");
            }

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = parseCsvLine(line);

                if (data.length <= Math.max(
                    Math.max(cityIndex, latIndex),
                    Math.max(lngIndex, countryIndex))) {
                    continue;
                }

                String city = data[cityIndex].trim();
                double lat = Double.parseDouble(data[latIndex].trim());
                double lng = Double.parseDouble(data[lngIndex].trim());
                String country = data[countryIndex].trim();

                City newCity = new City(city, lat, lng, country);

                cities.add(newCity);
            }
        }

        return cities.toArray(new City[0]);
    }

  
    private static String[] parseCsvLine(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '"') {

                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (c == ',' && !insideQuotes) {

                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(c);
            }
        }

        values.add(current.toString());

        return values.toArray(new String[0]);
    }
}
