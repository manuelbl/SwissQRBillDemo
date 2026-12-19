//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.zip.ZipInputStream;

@ApplicationScoped
public class PostalCodeData {

    private static final int MAX_SUGGESTED_ITEMS = 20;

    private PostalCode[] sortedByPostalCode;
    private PostalCode[] sortedByTown;

    public List<PostalCode> suggestPostalCodes(String country, String substring) {

        if (country != null && !country.isEmpty() && !country.equals("CH"))
            return List.of();

        if (substring == null || substring.isEmpty())
            return List.of();

        checkData();

        substring = substring.trim();
        if (isNumeric(substring))
            return getMatches(sortedByPostalCode, PostalCode::code, substring);
        else
            return getMatches(sortedByTown, PostalCode::townLowercase, substring.toLowerCase(Locale.FRENCH));
    }

    /**
     * Gets the postal codes whose key starts with the substring, followed by
     * those whose key contains the substring (if few entries start with it).
     *
     * @param sorted    the postal codes, sorted by the key
     * @param key       the function extracting the key from a postal code
     * @param substring the substring to search for
     * @return the matching postal codes (at most {@link #MAX_SUGGESTED_ITEMS})
     */
    private static List<PostalCode> getMatches(PostalCode[] sorted, Function<PostalCode, String> key, String substring) {
        // Search for keys starting with the substring first
        int index = lowerBound(sorted, key, substring);
        List<PostalCode> result = new ArrayList<>();
        while (index < sorted.length && key.apply(sorted[index]).startsWith(substring)
                && result.size() < MAX_SUGGESTED_ITEMS) {
            result.add(sorted[index]);
            index++;
        }

        if (substring.length() <= 2 || result.size() >= 6)
            return result;

        // Search for keys containing the substring
        for (PostalCode pc : sorted) {
            if (key.apply(pc).contains(substring) && !result.contains(pc)) {
                result.add(pc);
                if (result.size() >= MAX_SUGGESTED_ITEMS)
                    break;
            }
        }

        return result;
    }

    private static boolean isNumeric(String str) {
        return str.chars().allMatch(ch -> ch >= '0' && ch <= '9');
    }

    /**
     * Searches the array for the specified key.
     * <p>
     * In contrast to {@link Arrays#binarySearch(Object[], Object)}, the first
     * matching element is returned if the array contains several matching ones.
     * </p>
     *
     * @param a     the array to be searched (must be sorted in ascending order of the key)
     * @param key   the function extracting the key from a postal code
     * @param value the key value to search for
     * @return the index of the first matching element (if found) or the index where
     * the element would need to be inserted to retain the order (if not
     * found)
     */
    private static int lowerBound(PostalCode[] a, Function<PostalCode, String> key, String value) {
        int lower = 0;
        int upper = a.length;

        while (lower < upper) {
            int mid = (lower + upper) >>> 1;
            if (key.apply(a[mid]).compareTo(value) < 0)
                lower = mid + 1;
            else
                upper = mid;
        }

        return lower;
    }

    private synchronized void checkData() {
        if (sortedByPostalCode == null)
            load();
    }

    @SuppressWarnings("java:S1075")
    private void load() {
        try {
            URI u = new URI("https://data.geo.admin.ch/ch.swisstopo-vd.ortschaftenverzeichnis_plz/ortschaftenverzeichnis_plz/ortschaftenverzeichnis_plz_2056.csv.zip");
            byte[] zipData;
            try (InputStream in = u.toURL().openStream()) {
                zipData = in.readAllBytes();
            }

            // They keep changing the encoding from UTF-8 to ISO-8850-1 and back. So test for both.
            List<PostalCode> postalCodeList = readCSV(zipData, StandardCharsets.UTF_8);
            if (postalCodeList == null)
                postalCodeList = readCSV(zipData, StandardCharsets.ISO_8859_1);
            if (postalCodeList == null)
                throw new PostalCodeDataException("Invalid encoding of postal code data");

            sortedByPostalCode = sortedWithoutDuplicates(postalCodeList, CODE_COMPARATOR);
            sortedByTown = sortedWithoutDuplicates(postalCodeList, TOWN_COMPARATOR);

        } catch (IOException | URISyntaxException e) {
            throw new PostalCodeDataException(e);
        }

    }

    @SuppressWarnings({"java:S2677", "java:S1168"})
    private List<PostalCode> readCSV(byte[] zipData, Charset charset) throws IOException {
        List<PostalCode> postalCodeList = new ArrayList<>();
        boolean containsZurich = false;
        try (InputStream in = new ByteArrayInputStream(zipData); ZipInputStream zis = new ZipInputStream(in)) {
            for (var entry = zis.getNextEntry(); entry != null; entry = zis.getNextEntry()) {

                InputStreamReader reader = new InputStreamReader(zis, charset);
                BufferedReader lineReader = new BufferedReader(reader);
                lineReader.readLine();

                while (true) {
                    String line = lineReader.readLine();
                    if (line == null)
                        break;

                    // "Zürich" contains an umlaut and is a good indicator for the encoding.
                    containsZurich = containsZurich || line.contains("Zürich");
                    processLine(line, postalCodeList);
                }
            }
        }

        if (!containsZurich)
            return null;

        return postalCodeList;
    }

    private void processLine(String line, List<PostalCode> postalCodeList) {
        String[] values = line.split(";");
        if (values.length >= 2)
            postalCodeList.add(PostalCode.of(values[1], values[0]));
    }

    private static PostalCode[] sortedWithoutDuplicates(List<PostalCode> postalCodeList, Comparator<PostalCode> comparator) {
        return postalCodeList.stream().distinct().sorted(comparator).toArray(PostalCode[]::new);
    }

    private static final Comparator<PostalCode> TOWN_COMPARATOR = Comparator.comparing(PostalCode::townLowercase).thenComparing(PostalCode::code);

    private static final Comparator<PostalCode> CODE_COMPARATOR = Comparator.comparing(PostalCode::code).thenComparing(PostalCode::townLowercase);

    /**
     * Postal code and town.
     *
     * @param code           the postal code
     * @param town           the town name
     * @param townLowercase  the town name in lowercase (search key)
     */
    public record PostalCode(String code, String town, String townLowercase) {

        static PostalCode of(String code, String town) {
            return new PostalCode(code, town, town.toLowerCase(Locale.FRENCH));
        }
    }

    public static class PostalCodeDataException extends RuntimeException {

        @Serial
        private static final long serialVersionUID = -3812824699087699254L;

        public PostalCodeDataException(String message) {
            super(message);
        }

        public PostalCodeDataException(Exception ex) {
            super(ex);
        }
    }
}
