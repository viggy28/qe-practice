package com.practice.exercises.data;

import java.util.List;
import java.util.Map;

/**
 * EXERCISE 4 — CSV parsing with error tracking
 *
 * <p>Parse a list of CSV rows where the first row is the header. Return a
 * list of maps (header -> value).
 *
 * <p>Requirements:
 *   - Skip rows with the wrong number of columns (track count of skipped)
 *   - Trim whitespace around values
 *   - Empty values are allowed (map to empty string)
 *   - Stretch: handle quoted values with embedded commas: {@code "a,b",c}
 *
 * <p>Example:
 * <pre>
 *   header: "name, age, email"
 *   row 1:  "alice, 30, alice@x.com"   -> {name=alice, age=30, email=alice@x.com}
 *   row 2:  "bob, 25"                  -> skipped (2 cols, expected 3)
 *   row 3:  "carol, , carol@x.com"     -> {name=carol, age=, email=carol@x.com}
 * </pre>
 */
public class CsvParser {

    private int skippedCount = 0;

    public List<Map<String, String>> parse(List<String> rows) {
        int rowCount= rows.size();
        String header = rows.get(0);
        String[] headers = header.split(",");
        int headerCount= headers.length;
        List<Map<String, String>> output = new ArrayList<Map<String, String>>() ;


        for (int i=1; i< rowCount ;i++)
        {
            String row = rows.get(i);
            String[] rowvalue = header.split(",");
            if (rowvalue.length != 3)
            {
                skippedCount++;
            }
            else
            {
                output.add(headers[0]=rowvalue[0].trim(), headers[1]=rowvalue[1].trim(),headers[2]=rowvalue[2].trim());
            }
        }

        return output;
        
    }

    public int skippedCount() {
        return skippedCount;
    }
}
