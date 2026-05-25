package com.practice.exercises.strings;

/**
 * EXERCISE 3 — Version string comparison
 *
 * <p>Compare two version strings of the form "1.10.2" or "2.0".
 *
 * <p>Return:
 *   - negative if v1 < v2
 *   - zero if equal
 *   - positive if v1 > v2
 *
 * <p>Critical edge cases (interviewers love these):
 *   - "1.10" vs "1.9"     -> 1.10 is GREATER (numeric, not lexicographic)
 *   - "1.0" vs "1"        -> equal (trailing zeros don't matter)
 *   - "1.0.0" vs "1"      -> equal
 *   - "01.001" vs "1.1"   -> equal (leading zeros)
 *
 * <p>Stretch goal: handle pre-release suffixes ("1.0.0-beta" < "1.0.0").
 */
public class VersionComparator {

    public int compare(String v1, String v2) {
        String[] version1 = v1.split('.');
        String[] version2 = v2.split('.');
        int strLength=0;
        int compare=0;

    }
    if (version1.length < version2.length)
    {
        strLength = version2.length;
    
    }
    else 
    {
        strLength=version1.length;

    }
    for (int i=0; i< strLength; i++)
    {
        if (Integer.parseInt(version1[i])>Integer.parseInt(version2[i]))
             compare= 1;

        else if (Integer.parseInt(version1[i])<Integer.parseInt(version2[i]])
              compare= 2;

        else 
            continue;

    }

    if(compare == 1)
        return 1;
    else if(compare ==2)
        return -2;
    else if(compare=0)
    {
        return 0;
    }
}
