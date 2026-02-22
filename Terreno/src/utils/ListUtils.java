package utils;

import java.util.*;

public class ListUtils
{
	
    public static String compile(String seperator, List<?> list, int start) {
        StringBuilder builder = new StringBuilder();
        if (list == null || seperator == null) {
            return null;
        }
        for (int i = start; i < list.size(); ++i) {
            builder.append(seperator + list.get(i));
        }
        String out = builder.toString();
        if (out.startsWith(seperator)) {
            out = out.substring(seperator.length(), out.length());
        }
        return out;
    }
}
